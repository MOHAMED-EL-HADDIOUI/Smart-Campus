package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AIAgent;
import fr.smartcampus.domain.entity.AIExecutionLog;
import fr.smartcampus.infrastructure.ai.AIGateway;
import fr.smartcampus.infrastructure.ai.LLMProvider;
import fr.smartcampus.infrastructure.persistence.repository.AIAgentRepository;
import fr.smartcampus.infrastructure.persistence.repository.AIExecutionLogRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.AIAgentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AIAgentService {

    private final AIAgentRepository agentRepository;
    private final AIExecutionLogRepository executionLogRepository;
    private final AIGateway aiGateway;

    public AIAgent createAgent(AIAgent agent) {
        AIAgent saved = agentRepository.save(agent);
        log.info("Created AI agent: {} (type={})", saved.getName(), saved.getType());
        return saved;
    }

    @Transactional(readOnly = true)
    public AIAgent getAgent(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AI Agent not found: " + id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AIAgent> listAgents(Long tenantId, Pageable pageable) {
        Page<AIAgent> page = agentRepository.findByTenantId(tenantId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<AIAgent> listActiveAgents(Long tenantId) {
        return agentRepository.findByTenantIdAndIsActiveTrue(tenantId);
    }

    public AIAgent updateAgent(Long id, AIAgent updates) {
        AIAgent agent = getAgent(id);
        if (updates.getName() != null) agent.setName(updates.getName());
        if (updates.getDescription() != null) agent.setDescription(updates.getDescription());
        if (updates.getModel() != null) agent.setModel(updates.getModel());
        if (updates.getSystemPrompt() != null) agent.setSystemPrompt(updates.getSystemPrompt());
        if (updates.getTools() != null) agent.setTools(updates.getTools());
        if (updates.getConfig() != null) agent.setConfig(updates.getConfig());
        if (updates.getType() != null) agent.setType(updates.getType());
        if (updates.getIsActive() != null) agent.setIsActive(updates.getIsActive());
        return agentRepository.save(agent);
    }

    public void deleteAgent(Long id) {
        AIAgent agent = getAgent(id);
        agent.softDelete();
        agentRepository.save(agent);
        log.info("Soft-deleted AI agent: {}", id);
    }

    public Map<String, Object> executeAgent(Long agentId, String input, Long userId) {
        long startTime = System.currentTimeMillis();
        AIAgent agent = getAgent(agentId);

        List<LLMProvider.Message> messages = new ArrayList<>();
        if (agent.getSystemPrompt() != null && !agent.getSystemPrompt().isBlank()) {
            messages.add(LLMProvider.Message.system(agent.getSystemPrompt()));
        }
        messages.add(LLMProvider.Message.user(input));

        String provider = agent.getModel().contains("claude") ? "anthropic"
                : agent.getModel().contains("gemini") ? "google-gemini"
                : agent.getModel().contains("mistral") ? "mistral"
                : "openai";

        try {
            LLMProvider.ChatResponse response = aiGateway.chat(provider, messages);
            long latencyMs = System.currentTimeMillis() - startTime;

            logExecution("AGENT_EXECUTION", agentId, "AIAgent", input, response.content(),
                    provider, agent.getModel(), response.totalTokens(), null, latencyMs, true, null, agent.getTenantId(), userId);

            return Map.of(
                    "agentId", agentId,
                    "agentName", agent.getName(),
                    "response", response.content(),
                    "model", response.model(),
                    "tokensUsed", response.totalTokens(),
                    "latencyMs", latencyMs
            );
        } catch (Exception e) {
            long latencyMs = System.currentTimeMillis() - startTime;
            logExecution("AGENT_EXECUTION", agentId, "AIAgent", input, null,
                    provider, agent.getModel(), 0, 0.0, latencyMs, false, e.getMessage(), agent.getTenantId(), userId);
            throw new RuntimeException("Agent execution failed", e);
        }
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AIExecutionLog> getAgentHistory(Long agentId, Pageable pageable) {
        Page<AIExecutionLog> page = executionLogRepository.findByEntityIdAndEntityType(agentId, "AIAgent", pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAgentStats(Long tenantId) {
        return Map.of(
                "totalAgents", agentRepository.countByTenantId(tenantId),
                "activeAgents", agentRepository.findByTenantIdAndIsActiveTrue(tenantId).size()
        );
    }

    private void logExecution(String type, Long entityId, String entityType, String input,
                              String output, String provider, String model, int tokens,
                              Double cost, long latencyMs, boolean success, String error,
                              Long tenantId, Long userId) {
        AIExecutionLog logEntry = AIExecutionLog.builder()
                .executionType(type)
                .entityId(entityId)
                .entityType(entityType)
                .input(input)
                .output(output)
                .provider(provider)
                .model(model)
                .tokensUsed(tokens)
                .cost(cost)
                .latencyMs(latencyMs)
                .success(success)
                .errorMessage(error)
                .tenantId(tenantId)
                .userId(userId)
                .build();
        executionLogRepository.save(logEntry);
    }
}
