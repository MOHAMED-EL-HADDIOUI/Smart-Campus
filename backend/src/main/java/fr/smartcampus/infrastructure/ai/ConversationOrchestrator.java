package fr.smartcampus.infrastructure.ai;

import fr.smartcampus.application.service.rag.RetrievalService;
import fr.smartcampus.domain.entity.ai.AiCitation;
import fr.smartcampus.domain.entity.ai.AiConversation;
import fr.smartcampus.domain.entity.ai.AiMessage;
import fr.smartcampus.domain.entity.ai.AiPromptTemplate;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiCitationRepository;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiConversationRepository;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiMessageRepository;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiPromptTemplateRepository;
import fr.smartcampus.infrastructure.security.AiRateLimiter;
import fr.smartcampus.infrastructure.security.AiResponseSanitizer;
import fr.smartcampus.infrastructure.ai.PromptSecurityFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI conversation orchestrator with enterprise security controls.
 * Implements prompt injection defense, rate limiting, and output sanitization.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ConversationOrchestrator {

    private final AiProvider aiProvider;
    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    private final AiCitationRepository citationRepository;
    private final AiPromptTemplateRepository templateRepository;
    private final RetrievalService retrievalService;
    private final PromptSecurityFilter promptSecurityFilter;
    private final AiResponseSanitizer responseSanitizer;
    private final AiRateLimiter rateLimiter;

    private static final int MAX_HISTORY_MESSAGES = 10;
    private static final int MAX_CONTEXT_LENGTH = 8000;
    private static final int MAX_MESSAGE_LENGTH = 10000;

    /**
     * Process a chat message with full security controls.
     */
    @Transactional
    public ChatResult chat(Long organizationId, Long userId, String conversationId,
                           String message, String copilotType) {
        long startTime = System.currentTimeMillis();

        // Validate input length
        if (message == null || message.length() > MAX_MESSAGE_LENGTH) {
            return createErrorResponse("Message exceeds maximum length", startTime);
        }

        // Sanitize input
        String sanitizedMessage = promptSecurityFilter.sanitizeInput(message);

        // Security: Validate input for prompt injection
        if (promptSecurityFilter.containsInjectionAttempt(sanitizedMessage)) {
            log.warn("Prompt injection detected from user {} in org {}", userId, organizationId);
            return createErrorResponse(
                    "I'm sorry, but I cannot process that request. Please ask a question about your academic work.",
                    startTime);
        }

        // Rate limiting check
        AiRateLimiter.RateLimitResult rateLimitResult = rateLimiter.checkRateLimit(userId, organizationId, 1000);
        if (!rateLimitResult.isAllowed()) {
            log.warn("Rate limit exceeded for user {} in org {}: {}", userId, organizationId, rateLimitResult.reason());
            return createErrorResponse(rateLimitResult.reason(), startTime);
        }

        try {
            // Get or create conversation
            AiConversation conversation = getOrCreateConversation(
                    organizationId, userId, conversationId, copilotType);

            // Save user message
            AiMessage userMessage = AiMessage.builder()
                    .conversationId(conversation.getId())
                    .organizationId(organizationId)
                    .role(AiMessage.ROLE_USER)
                    .content(sanitizedMessage)
                    .build();
            messageRepository.save(userMessage);

            // Retrieve context from RAG with tenant isolation
            RetrievalService.RetrievalResult retrievalResult = retrievalService.hybridSearch(
                    organizationId, sanitizedMessage, null, 5);

            // Build context from retrieved sources
            String context = buildContext(retrievalResult);

            // Get prompt template for this copilot type
            AiPromptTemplate template = getTemplate(organizationId, copilotType);

            // Prepare messages for LLM
            List<AiProvider.Message> messages = prepareMessages(
                    template, conversation, context, sanitizedMessage);

            // Call AI provider with retry logic
            AiProvider.ChatResponse chatResponse = callAiProviderWithRetry(messages);

            // SECURITY: Sanitize AI response before storing
            String sanitizedContent = responseSanitizer.sanitize(chatResponse.content());

            // Check for harmful content
            if (responseSanitizer.containsHarmfulContent(chatResponse.content())) {
                log.warn("Harmful content detected in AI response for user {}", userId);
                sanitizedContent = "I apologize, but I cannot provide that information.";
            }

            // Save assistant message
            AiMessage assistantMessage = AiMessage.builder()
                    .conversationId(conversation.getId())
                    .organizationId(organizationId)
                    .role(AiMessage.ROLE_ASSISTANT)
                    .content(sanitizedContent)
                    .tokenCount(chatResponse.outputTokens())
                    .model(chatResponse.model())
                    .provider(aiProvider.getName())
                    .latencyMs((int) chatResponse.latencyMs())
                    .build();
            messageRepository.save(assistantMessage);

            // Save citations for source attribution
            List<AiCitation> citations = saveCitations(assistantMessage, retrievalResult);

            // Update conversation metadata
            conversation.incrementMessageCount();
            conversation.addTokenUsage(chatResponse.inputTokens() + chatResponse.outputTokens(),
                    BigDecimal.valueOf(chatResponse.cost()));
            conversationRepository.save(conversation);

            long totalLatency = System.currentTimeMillis() - startTime;

            log.info("Chat completed: org={}, copilot={}, tokens={}, latency={}ms",
                    organizationId, copilotType, chatResponse.outputTokens(), totalLatency);

            return new ChatResult(
                    assistantMessage.getId(),
                    sanitizedContent,
                    citations,
                    chatResponse.inputTokens() + chatResponse.outputTokens(),
                    chatResponse.cost(),
                    totalLatency
            );

        } catch (Exception e) {
            log.error("Chat failed for org={}, user={}: {}", organizationId, userId, e.getMessage());
            return createErrorResponse(
                    "I apologize, but I encountered an error processing your request. Please try again later.",
                    startTime);
        }
    }

    private ChatResult createErrorResponse(String message, long startTime) {
        return new ChatResult(
                null,
                message,
                Collections.emptyList(),
                0, 0, System.currentTimeMillis() - startTime
        );
    }

    private AiProvider.ChatResponse callAiProviderWithRetry(List<AiProvider.Message> messages) {
        int maxRetries = 3;
        int retryCount = 0;

        while (retryCount < maxRetries) {
            try {
                AiProvider.ChatRequest chatRequest = new AiProvider.ChatRequest(
                        aiProvider.getDefaultModel(),
                        messages,
                        0.7,
                        1000,
                        false
                );

                return aiProvider.chat(chatRequest).join();

            } catch (Exception e) {
                retryCount++;
                if (retryCount >= maxRetries) {
                    throw new RuntimeException("AI provider failed after " + maxRetries + " retries", e);
                }
                log.warn("AI provider call failed (attempt {}/{}): {}", retryCount, maxRetries, e.getMessage());
                try {
                    Thread.sleep(1000L * retryCount);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted during retry", ie);
                }
            }
        }
        throw new RuntimeException("AI provider failed after retries");
    }

    private AiConversation getOrCreateConversation(Long organizationId, Long userId,
                                                     String conversationId, String copilotType) {
        if (conversationId != null && !conversationId.isEmpty()) {
            try {
                return conversationRepository.findByOrganizationIdAndId(
                        organizationId, Long.parseLong(conversationId))
                        .orElseGet(() -> createConversation(organizationId, userId, copilotType));
            } catch (NumberFormatException e) {
                return createConversation(organizationId, userId, copilotType);
            }
        }
        return createConversation(organizationId, userId, copilotType);
    }

    private AiConversation createConversation(Long organizationId, Long userId, String copilotType) {
        AiConversation conversation = AiConversation.builder()
                .organizationId(organizationId)
                .userId(userId)
                .copilotType(copilotType)
                .status(AiConversation.STATUS_ACTIVE)
                .build();
        return conversationRepository.save(conversation);
    }

    private String buildContext(RetrievalService.RetrievalResult result) {
        if (result.getSources() == null || result.getSources().isEmpty()) {
            return "No relevant context found in the knowledge base.";
        }

        StringBuilder context = new StringBuilder();
        context.append("Relevant context from the knowledge base:\n\n");

        for (RetrievalService.RetrievalResult.Source source : result.getSources()) {
            context.append(String.format("[Source: %s (relevance: %.2f)]\n%s\n\n",
                    source.getDocumentName(),
                    source.getScore(),
                    source.getContent()));
        }

        String contextStr = context.toString();
        if (contextStr.length() > MAX_CONTEXT_LENGTH) {
            contextStr = contextStr.substring(0, MAX_CONTEXT_LENGTH) + "\n\n[Context truncated...]";
        }

        return contextStr;
    }

    private AiPromptTemplate getTemplate(Long organizationId, String copilotType) {
        return templateRepository.findDefaultByTypeAndOrganization(copilotType, organizationId)
                .orElseGet(() -> templateRepository.findDefaultByTypeAndOrganization(copilotType, null)
                        .orElseThrow(() -> new RuntimeException("No template found for " + copilotType)));
    }

    private List<AiProvider.Message> prepareMessages(AiPromptTemplate template,
                                                      AiConversation conversation,
                                                      String context, String userMessage) {
        List<AiProvider.Message> messages = new ArrayList<>();

        String systemPrompt = template.renderSystemPrompt(Map.of("context", context));
        messages.add(new AiProvider.Message("system", systemPrompt));

        List<AiMessage> history = messageRepository.findByConversationIdOrderByCreatedAtAsc(
                conversation.getId());
        int start = Math.max(0, history.size() - MAX_HISTORY_MESSAGES);
        for (int i = start; i < history.size(); i++) {
            AiMessage msg = history.get(i);
            messages.add(new AiProvider.Message(msg.getRole(), msg.getContent()));
        }

        messages.add(new AiProvider.Message("user", userMessage));

        return messages;
    }

    private List<AiCitation> saveCitations(AiMessage message, RetrievalService.RetrievalResult result) {
        List<AiCitation> citations = new ArrayList<>();

        if (result.getSources() != null) {
            for (RetrievalService.RetrievalResult.Source source : result.getSources()) {
                AiCitation citation = AiCitation.builder()
                        .messageId(message.getId())
                        .chunkId(source.getChunkId())
                        .documentId(source.getDocumentId())
                        .content(source.getContent())
                        .score(source.getScore())
                        .metadata(Map.of("documentName", source.getDocumentName()))
                        .build();
                citations.add(citationRepository.save(citation));
            }
        }

        return citations;
    }

    public record ChatResult(
            Long messageId,
            String content,
            List<AiCitation> citations,
            int totalTokens,
            double cost,
            long latencyMs
    ) {}
}
