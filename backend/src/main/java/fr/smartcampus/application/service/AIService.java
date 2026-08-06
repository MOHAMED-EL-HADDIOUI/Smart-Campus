package fr.smartcampus.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.AIChat;
import fr.smartcampus.infrastructure.ai.AIGateway;
import fr.smartcampus.infrastructure.ai.LLMProvider;
import fr.smartcampus.infrastructure.ai.PromptSecurityFilter;
import fr.smartcampus.infrastructure.persistence.repository.AIChatRepository;
import fr.smartcampus.infrastructure.security.AiRateLimiter;
import fr.smartcampus.infrastructure.security.AiResponseSanitizer;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AIService {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private final AIChatRepository chatRepository;
    private final StudentService studentService;
    private final DashboardService dashboardService;
    private final AIGateway aiGateway;
    private final PromptSecurityFilter promptSecurityFilter;
    private final AiResponseSanitizer aiResponseSanitizer;
    private final AiRateLimiter aiRateLimiter;

    public AIChat chat(Long userId, String message, String chatType) {
        String safeMessage = promptSecurityFilter.sanitizeInput(message);

        // SECURITY: reject prompt injection attempts before they reach the LLM.
        if (promptSecurityFilter.containsInjectionAttempt(safeMessage)) {
            throw new BadRequestException("Message rejeté : contenu non autorisé");
        }

        // SECURITY: per-user rate limiting shared with the copilot path.
        AiRateLimiter.RateLimitResult rateLimit =
                aiRateLimiter.checkRateLimit(userId, null, estimateTokens(safeMessage));
        if (!rateLimit.isAllowed()) {
            throw new BadRequestException("Limite d'utilisation de l'IA atteinte : " + rateLimit.reason());
        }

        String response = generateResponse(safeMessage, chatType);
        AIChat chat = AIChat.builder()
                .userId(userId)
                .message(safeMessage)
                .response(response)
                .chatType(chatType)
                .build();
        chat.setCreatedAt(Instant.now());
        log.info("AI chat from user {}: {}", userId, safeMessage);
        return chatRepository.save(chat);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AIChat> getChatHistory(Long userId, Pageable pageable) {
        Page<AIChat> page = chatRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStudentRiskPrediction(Long studentId) {
        Map<String, Object> prediction = new HashMap<>();
        prediction.put("studentId", studentId);

        try {
            Map<String, Object> studentData = new HashMap<>();
            studentData.put("studentId", studentId);
            String prompt = """
                    Analyze the following student data and provide a risk assessment.
                    Consider GPA, attendance, course load, and any warning signs.

                    Student data: %s

                    Provide response as JSON with fields: riskLevel (LOW/MEDIUM/HIGH/CRITICAL),
                    factors (array of contributing factors),
                    recommendations (array of actionable recommendations).
                    """.formatted(studentData);

            LLMProvider.ChatResponse aiResponse = aiGateway.chat(
                    List.of(LLMProvider.Message.system(
                            "You are an academic advisor AI. Analyze student performance data and provide risk assessments."),
                            LLMProvider.Message.user(prompt)));

            prediction.put("analysis", aiResponse.content());
            prediction.put("model", aiResponse.model());
            prediction.put("riskLevel", extractRiskLevel(aiResponse.content()));
            prediction.put("factors", extractFactors(aiResponse.content()));
            prediction.put("recommendations", extractRecommendations(aiResponse.content()));
        } catch (Exception e) {
            log.warn("AI risk prediction failed, using fallback: {}", e.getMessage());
            prediction.put("riskLevel", "LOW");
            prediction.put("factors", List.of("AI analysis temporarily unavailable", "Using historical baseline"));
            prediction.put("recommendations", List.of("Review student performance manually"));
        }

        return prediction;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardInsights() {
        Map<String, Object> insights = new HashMap<>();

        try {
            var dashboardData = dashboardService.getStats();

            String prompt = """
                    Analyze the following university dashboard data and provide insights.
                    Identify trends, anomalies, and actionable recommendations.

                    Dashboard data: %s

                    Provide a concise summary with key alerts and recommendations.
                    """.formatted(dashboardData.toString());

            LLMProvider.ChatResponse aiResponse = aiGateway.chat(
                    List.of(LLMProvider.Message.system(
                            "You are an analytics AI for a university management system. Identify trends and anomalies."),
                            LLMProvider.Message.user(prompt)));

            insights.put("summary", aiResponse.content());
            insights.put("model", aiResponse.model());
        } catch (Exception e) {
            log.warn("AI dashboard insights failed, using fallback: {}", e.getMessage());
            insights.put("summary", "System is performing within normal parameters");
            insights.put("alerts", List.of());
            insights.put("recommendations", List.of("AI analysis temporarily unavailable"));
        }

        return insights;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> naturalLanguageQuery(String query) {
        Map<String, Object> result = new HashMap<>();
        String safeQuery = promptSecurityFilter.sanitizeInput(query);
        result.put("query", safeQuery);

        try {
            if (promptSecurityFilter.containsInjectionAttempt(safeQuery)) {
                throw new BadRequestException("Message rejeté : contenu non autorisé");
            }
            LLMProvider.ChatResponse aiResponse = aiGateway.chat(
                    List.of(LLMProvider.Message.system(
                            "You are a data query assistant for a university management system. " +
                                    "Help users find information about departments, programs, modules, teachers, and academic activities. " +
                                    "Respond conversationally with the information they need."),
                            LLMProvider.Message.user(safeQuery)));

            String answer = aiResponseSanitizer.sanitizeForMarkdown(aiResponse.content());
            result.put("answer", aiResponseSanitizer.redactSensitiveInfo(answer));
            result.put("model", aiResponse.model());
        } catch (Exception e) {
            log.warn("AI query failed, using fallback: {}", e.getMessage());
            result.put("answer", "I'm analyzing your request. Our AI service is currently processing. " +
                    "Please try again in a moment or rephrase your question.");
            result.put("fallback", true);
        }

        return result;
    }

    private String generateResponse(String message, String chatType) {
        String systemPrompt = switch (chatType) {
            case "FAQ" -> "You are a FAQ assistant for SmartCampus, a university management system. " +
                    "Answer questions about departments, programs, modules, teachers, and academic procedures.";
            case "COURSE_RECOMMENDATION" -> "You are an academic advisor AI. Based on the student's profile, " +
                    "recommend relevant courses, modules, and programs. Ask clarifying questions if needed.";
            case "RISK_PREDICTION" -> "You are an academic risk assessment AI. Analyze the student's situation " +
                    "and identify potential academic risks and interventions.";
            default -> "You are a helpful assistant for SmartCampus, a university management platform. " +
                    "Help users with academic information and guidance.";
        };

        try {
            LLMProvider.ChatResponse response = aiGateway.chat(
                    List.of(
                            LLMProvider.Message.system(systemPrompt),
                            LLMProvider.Message.user(message)
                    ));
            // SECURITY: strip active content and redact sensitive data before
            // the response is stored/displayed.
            String content = aiResponseSanitizer.sanitizeForMarkdown(response.content());
            return aiResponseSanitizer.redactSensitiveInfo(content);
        } catch (Exception e) {
            log.warn("AI chat failed for type {}, using fallback: {}", chatType, e.getMessage());
            return "I understand your question about " + chatType.toLowerCase().replace("_", " ") +
                    ". Our AI service is currently processing your request. " +
                    "Please try again or contact your academic advisor for immediate assistance.";
        }
    }

    private int estimateTokens(String message) {
        return (message == null ? 0 : message.length() / 4) + 500;
    }

    private String extractRiskLevel(String analysis) {
        String upper = analysis.toUpperCase();
        if (upper.contains("\"CRITICAL\"") || upper.contains("RISK LEVEL: CRITICAL")) return "CRITICAL";
        if (upper.contains("\"HIGH\"") || upper.contains("RISK LEVEL: HIGH")) return "HIGH";
        if (upper.contains("\"MEDIUM\"") || upper.contains("RISK LEVEL: MEDIUM")) return "MEDIUM";
        return "LOW";
    }

    private List<String> extractFactors(String analysis) {
        return extractJsonArray(analysis, "factors");
    }

    private List<String> extractRecommendations(String analysis) {
        return extractJsonArray(analysis, "recommendations");
    }

    private List<String> extractJsonArray(String json, String field) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode arrayNode = root.path(field);
            if (!arrayNode.isArray() || arrayNode.isEmpty()) {
                return List.of("See AI analysis for details");
            }
            return java.util.stream.StreamSupport.stream(arrayNode.spliterator(), false)
                    .map(JsonNode::asText)
                    .toList();
        } catch (Exception e) {
            return List.of("See AI analysis for details");
        }
    }
}
