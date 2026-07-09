package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AIExecutionLog;
import fr.smartcampus.domain.entity.AIWorkflow;
import fr.smartcampus.infrastructure.ai.AIGateway;
import fr.smartcampus.infrastructure.ai.LLMProvider;
import fr.smartcampus.infrastructure.persistence.repository.AIExecutionLogRepository;
import fr.smartcampus.infrastructure.persistence.repository.AIWorkflowRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.AIWorkflowStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AIWorkflowService {

    private final AIWorkflowRepository workflowRepository;
    private final AIExecutionLogRepository executionLogRepository;
    private final AIGateway aiGateway;

    public AIWorkflow createWorkflow(AIWorkflow workflow) {
        AIWorkflow saved = workflowRepository.save(workflow);
        log.info("Created AI workflow: {} (status={})", saved.getName(), saved.getStatus());
        return saved;
    }

    @Transactional(readOnly = true)
    public AIWorkflow getWorkflow(Long id) {
        return workflowRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AI Workflow not found: " + id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AIWorkflow> listWorkflows(Long tenantId, Pageable pageable) {
        Page<AIWorkflow> page = workflowRepository.findByTenantId(tenantId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<AIWorkflow> listByStatus(Long tenantId, AIWorkflowStatus status) {
        return workflowRepository.findByTenantIdAndStatus(tenantId, status);
    }

    public AIWorkflow updateWorkflow(Long id, AIWorkflow updates) {
        AIWorkflow workflow = getWorkflow(id);
        if (updates.getName() != null) workflow.setName(updates.getName());
        if (updates.getDescription() != null) workflow.setDescription(updates.getDescription());
        if (updates.getSteps() != null) workflow.setSteps(updates.getSteps());
        if (updates.getTriggerConfig() != null) workflow.setTriggerConfig(updates.getTriggerConfig());
        if (updates.getStatus() != null) workflow.setStatus(updates.getStatus());
        if (updates.getConfig() != null) workflow.setConfig(updates.getConfig());
        return workflowRepository.save(workflow);
    }

    public void deleteWorkflow(Long id) {
        AIWorkflow workflow = getWorkflow(id);
        workflow.softDelete();
        workflowRepository.save(workflow);
        log.info("Soft-deleted AI workflow: {}", id);
    }

    public AIWorkflow activateWorkflow(Long id) {
        AIWorkflow workflow = getWorkflow(id);
        workflow.setStatus(AIWorkflowStatus.ACTIVE);
        return workflowRepository.save(workflow);
    }

    public AIWorkflow pauseWorkflow(Long id) {
        AIWorkflow workflow = getWorkflow(id);
        workflow.setStatus(AIWorkflowStatus.PAUSED);
        return workflowRepository.save(workflow);
    }

    public Map<String, Object> executeWorkflow(Long workflowId, Map<String, Object> input, Long userId) {
        long startTime = System.currentTimeMillis();
        AIWorkflow workflow = getWorkflow(workflowId);

        if (workflow.getStatus() != AIWorkflowStatus.ACTIVE) {
            throw new RuntimeException("Workflow is not active: " + workflow.getStatus());
        }

        try {
            List<Map<String, Object>> steps = parseSteps(workflow.getSteps());
            List<Map<String, Object>> results = new ArrayList<>();
            Map<String, Object> context = new HashMap<>(input);

            for (int i = 0; i < steps.size(); i++) {
                Map<String, Object> step = steps.get(i);
                String stepType = (String) step.get("type");
                String prompt = (String) step.get("prompt");
                String provider = (String) step.getOrDefault("provider", "openai");
                String model = (String) step.getOrDefault("model", "gpt-4o");

                String resolvedPrompt = resolveVariables(prompt, context);

                List<LLMProvider.Message> messages = List.of(
                        LLMProvider.Message.user(resolvedPrompt)
                );

                LLMProvider.ChatResponse response = aiGateway.chat(provider, messages);

                Map<String, Object> stepResult = new LinkedHashMap<>();
                stepResult.put("step", i + 1);
                stepResult.put("type", stepType);
                stepResult.put("prompt", resolvedPrompt);
                stepResult.put("output", response.content());
                stepResult.put("model", response.model());
                stepResult.put("tokens", response.totalTokens());

                results.add(stepResult);
                context.put("step_" + (i + 1), response.content());
            }

            long latencyMs = System.currentTimeMillis() - startTime;

            workflow.setExecutionCount(workflow.getExecutionCount() + 1);
            workflow.setLastExecutedAt(LocalDateTime.now());
            workflow.setLastResult(results.toString());
            workflowRepository.save(workflow);

            logExecution("WORKFLOW_EXECUTION", workflowId, "AIWorkflow",
                    input.toString(), results.toString(),
                    "multi", "multi", 0, null, latencyMs, true, null,
                    workflow.getTenantId(), userId);

            return Map.of(
                    "workflowId", workflowId,
                    "workflowName", workflow.getName(),
                    "status", "completed",
                    "steps", results,
                    "latencyMs", latencyMs
            );
        } catch (Exception e) {
            long latencyMs = System.currentTimeMillis() - startTime;
            workflow.setStatus(AIWorkflowStatus.FAILED);
            workflowRepository.save(workflow);

            logExecution("WORKFLOW_EXECUTION", workflowId, "AIWorkflow",
                    input.toString(), null, "multi", "multi", 0, null, latencyMs,
                    false, e.getMessage(), workflow.getTenantId(), userId);
            throw new RuntimeException("Workflow execution failed", e);
        }
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AIExecutionLog> getWorkflowHistory(Long workflowId, Pageable pageable) {
        Page<AIExecutionLog> page = executionLogRepository.findByEntityIdAndEntityType(workflowId, "AIWorkflow", pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStats(Long tenantId) {
        return Map.of(
                "totalWorkflows", workflowRepository.countByTenantId(tenantId),
                "activeWorkflows", workflowRepository.findByTenantIdAndStatus(tenantId, AIWorkflowStatus.ACTIVE).size()
        );
    }

    private List<Map<String, Object>> parseSteps(String stepsJson) {
        List<Map<String, Object>> steps = new ArrayList<>();
        String cleaned = stepsJson.replaceAll("[\\[\\]]", "").trim();
        if (cleaned.isEmpty()) return steps;

        String[] stepParts = cleaned.split("\\},\\s*\\{");
        for (String part : stepParts) {
            part = part.replaceAll("[{}]", "").trim();
            Map<String, Object> step = new LinkedHashMap<>();
            String[] pairs = part.split(",\\s*");
            for (String pair : pairs) {
                String[] kv = pair.split(":\\s*", 2);
                if (kv.length == 2) {
                    String key = kv[0].trim().replaceAll("\"", "");
                    String value = kv[1].trim().replaceAll("^\"|\"$", "");
                    step.put(key, value);
                }
            }
            steps.add(step);
        }
        return steps;
    }

    private String resolveVariables(String template, Map<String, Object> context) {
        if (template == null) return "";
        String result = template;
        for (Map.Entry<String, Object> entry : context.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}",
                    entry.getValue() != null ? entry.getValue().toString() : "");
        }
        return result;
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
