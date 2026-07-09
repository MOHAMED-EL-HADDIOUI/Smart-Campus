package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AIChat;
import fr.smartcampus.infrastructure.persistence.repository.AIChatRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AIService {

    private final AIChatRepository chatRepository;
    private final StudentService studentService;
    private final DashboardService dashboardService;

    public AIChat chat(Long userId, String message, String chatType) {
        String response = generateResponse(message, chatType);
        AIChat chat = AIChat.builder()
                .userId(userId)
                .message(message)
                .response(response)
                .chatType(chatType)
                .createdAt(LocalDateTime.now())
                .build();
        log.info("AI chat from user {}: {}", userId, message);
        return chatRepository.save(chat);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AIChat> getChatHistory(Long userId, Pageable pageable) {
        Page<AIChat> page = chatRepository.findByUserId(userId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStudentRiskPrediction(Long studentId) {
        Map<String, Object> prediction = new HashMap<>();
        prediction.put("studentId", studentId);
        prediction.put("riskLevel", "LOW");
        prediction.put("factors", java.util.List.of("GPA above average", "Good attendance record"));
        prediction.put("recommendations", java.util.List.of("Continue current performance"));
        return prediction;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardInsights() {
        Map<String, Object> insights = new HashMap<>();
        insights.put("summary", "System is performing well");
        insights.put("alerts", java.util.List.of());
        insights.put("recommendations", java.util.List.of("Consider adding more faculty"));
        return insights;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> naturalLanguageQuery(String query) {
        Map<String, Object> result = new HashMap<>();
        result.put("query", query);
        result.put("answer", "Processing query: " + query);
        result.put("data", java.util.List.of());
        return result;
    }

    private String generateResponse(String message, String chatType) {
        if ("FAQ".equals(chatType)) {
            return "Based on our FAQ database, here is the answer to your question.";
        } else if ("COURSE_RECOMMENDATION".equals(chatType)) {
            return "Based on your academic profile, I recommend the following courses.";
        } else if ("RISK_PREDICTION".equals(chatType)) {
            return "Analyzing your academic risk factors...";
        }
        return "I understand your question. Let me help you with that.";
    }
}
