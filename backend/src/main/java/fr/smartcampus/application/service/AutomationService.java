package fr.smartcampus.application.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.*;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.enums.*;
import fr.smartcampus.shared.exception.InvalidWebhookSignatureException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import fr.smartcampus.shared.security.WebhookSignatureVerifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AutomationService {

    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository workflowExecutionRepository;
    private final WorkflowStepRepository workflowStepRepository;
    private final AutomationTriggerRepository automationTriggerRepository;
    private final RuleEngineService ruleEngineService;
    private final ObjectMapper objectMapper;

    @Transactional
    public WorkflowExecution executeWorkflow(Long workflowId, Map<String, Object> input) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", "id", workflowId));

        if (workflow.getStatus() != WorkflowStatus.ACTIVE) {
            throw new IllegalStateException("Workflow is not active: " + workflow.getName());
        }

        WorkflowExecution execution = WorkflowExecution.builder()
                .workflowId(workflowId)
                .status(WorkflowExecutionStatus.RUNNING)
                .input(toJson(input))
                .startedAt(LocalDateTime.now())
                .build();
        execution = workflowExecutionRepository.save(execution);

        try {
            List<WorkflowStep> steps = workflowStepRepository.findByWorkflowIdOrderByStepOrderAsc(workflowId);
            Map<String, Object> context = new HashMap<>(input);

            for (WorkflowStep step : steps) {
                step.setStatus(WorkflowStepStatus.RUNNING);
                workflowStepRepository.save(step);

                try {
                    processStep(step, context);
                    step.setStatus(WorkflowStepStatus.COMPLETED);
                } catch (Exception e) {
                    log.error("Step {} failed: {}", step.getId(), e.getMessage());
                    step.setStatus(WorkflowStepStatus.FAILED);
                    workflowStepRepository.save(step);

                    execution.setStatus(WorkflowExecutionStatus.FAILED);
                    execution.setError("Step " + step.getStepOrder() + " failed: " + e.getMessage());
                    execution.setCompletedAt(LocalDateTime.now());
                    return workflowExecutionRepository.save(execution);
                }
                workflowStepRepository.save(step);
            }

            execution.setStatus(WorkflowExecutionStatus.COMPLETED);
            execution.setOutput(toJson(context));
            execution.setCompletedAt(LocalDateTime.now());
        } catch (Exception e) {
            log.error("Workflow execution {} failed: {}", execution.getId(), e.getMessage());
            execution.setStatus(WorkflowExecutionStatus.FAILED);
            execution.setError(e.getMessage());
            execution.setCompletedAt(LocalDateTime.now());
        }

        return workflowExecutionRepository.save(execution);
    }

    @Transactional
    public AutomationTrigger processTrigger(Long triggerId, Map<String, Object> eventData) {
        AutomationTrigger trigger = automationTriggerRepository.findById(triggerId)
                .orElseThrow(() -> new ResourceNotFoundException("AutomationTrigger", "id", triggerId));

        log.info("Processing trigger: {} (type: {})", trigger.getName(), trigger.getType());

        return trigger;
    }

    /**
     * Handles an inbound webhook. The raw request body is verified against the
     * trigger's configured {@code webhookSecret} using an HMAC-SHA256 signature
     * (header {@code X-Webhook-Signature}). Requests without a valid signature
     * are rejected with 401.
     */
    @Transactional
    public Map<String, Object> handleWebhook(String webhookId, String rawBody, String signature) {
        log.info("Received webhook: {}", webhookId);

        if (rawBody == null || signature == null || signature.isBlank()) {
            throw new InvalidWebhookSignatureException("Missing webhook signature");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("received", true);
        result.put("timestamp", LocalDateTime.now().toString());

        List<AutomationTrigger> webhookTriggers = automationTriggerRepository.findByType(TriggerType.WEBHOOK);
        boolean verified = false;
        boolean triggered = false;

        for (AutomationTrigger trigger : webhookTriggers) {
            try {
                Map<String, Object> config = objectMapper.readValue(
                        trigger.getConfig(), new TypeReference<>() {});
                String configuredWebhookId = (String) config.get("webhookId");
                String configuredSecret = (String) config.get("webhookSecret");

                if (webhookId.equals(configuredWebhookId)) {
                    // SECURITY: only a request carrying the correct HMAC of the raw
                    // body is allowed to trigger the workflow.
                    if (configuredSecret == null || !WebhookSignatureVerifier.isValid(configuredSecret, rawBody, signature)) {
                        throw new InvalidWebhookSignatureException("Invalid webhook signature for " + webhookId);
                    }
                    verified = true;

                    Map<String, Object> payload = objectMapper.readValue(rawBody, new TypeReference<>() {});
                    executeWorkflow(trigger.getWorkflowId(), payload);
                    triggered = true;
                    result.put("triggered", true);
                    result.put("workflowId", trigger.getWorkflowId());
                }
            } catch (InvalidWebhookSignatureException e) {
                throw e;
            } catch (Exception e) {
                log.error("Failed to process webhook trigger {}: {}", trigger.getId(), e.getMessage());
            }
        }

        if (!verified) {
            throw new InvalidWebhookSignatureException("No webhook trigger found or signature invalid");
        }

        result.put("triggered", triggered);
        return result;
    }

    /**
     * Kept for internal tests / trigger simulation with an authenticated caller.
     */
    @Transactional
    public Map<String, Object> simulateWebhook(String webhookId, Map<String, Object> payload) {
        Map<String, Object> result = new HashMap<>();
        result.put("received", true);
        result.put("timestamp", LocalDateTime.now().toString());
        result.put("payloadKeys", payload.keySet());

        List<AutomationTrigger> webhookTriggers = automationTriggerRepository.findByType(TriggerType.WEBHOOK);
        for (AutomationTrigger trigger : webhookTriggers) {
            try {
                Map<String, Object> config = objectMapper.readValue(
                        trigger.getConfig(), new TypeReference<>() {});
                String configuredWebhookId = (String) config.get("webhookId");
                if (webhookId.equals(configuredWebhookId)) {
                    executeWorkflow(trigger.getWorkflowId(), payload);
                    result.put("triggered", true);
                    result.put("workflowId", trigger.getWorkflowId());
                }
            } catch (Exception e) {
                log.error("Failed to process webhook trigger {}: {}", trigger.getId(), e.getMessage());
            }
        }

        return result;
    }

    @Transactional
    public void scheduleJob(Long workflowId, String cronExpression, Map<String, Object> config) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", "id", workflowId));

        Map<String, Object> triggerConfig = new HashMap<>();
        triggerConfig.put("cron", cronExpression);
        triggerConfig.putAll(config);

        AutomationTrigger trigger = AutomationTrigger.builder()
                .name("Scheduled: " + workflow.getName())
                .type(TriggerType.SCHEDULE)
                .config(toJson(triggerConfig))
                .workflowId(workflowId)
                .build();

        automationTriggerRepository.save(trigger);
        log.info("Scheduled job for workflow {} with cron: {}", workflowId, cronExpression);
    }

    private void processStep(WorkflowStep step, Map<String, Object> context) throws Exception {
        Map<String, Object> config = step.getConfig() != null
                ? objectMapper.readValue(step.getConfig(), new TypeReference<>() {})
                : new HashMap<>();

        switch (step.getType()) {
            case HTTP_REQUEST -> processHttpRequest(config, context);
            case SEND_NOTIFICATION -> processNotification(config, context);
            case UPDATE_DATABASE -> processDatabaseUpdate(config, context);
            case EXECUTE_SCRIPT -> processScriptExecution(config, context);
            case WAIT -> processWait(config, context);
            case CONDITIONAL -> processConditional(config, context);
            case PARALLEL -> processParallel(config, context);
            case TRANSFORM_DATA -> processTransformData(config, context);
        }
    }

    private void processHttpRequest(Map<String, Object> config, Map<String, Object> context) {
        String url = (String) config.get("url");
        String method = (String) config.getOrDefault("method", "GET");
        log.info("HTTP request: {} {}", method, url);
        context.put("httpResponse", Map.of("status", 200, "url", url));
    }

    private void processNotification(Map<String, Object> config, Map<String, Object> context) {
        String title = (String) config.get("title");
        String message = (String) config.get("message");
        log.info("Sending notification: {} - {}", title, message);
    }

    private void processDatabaseUpdate(Map<String, Object> config, Map<String, Object> context) {
        log.info("Database update: {}", config.get("query"));
    }

    private void processScriptExecution(Map<String, Object> config, Map<String, Object> context) {
        String script = (String) config.get("script");
        log.info("Executing script: {}", script != null ? script.substring(0, Math.min(50, script.length())) : "null");
    }

    private void processWait(Map<String, Object> config, Map<String, Object> context) {
        Integer seconds = (Integer) config.getOrDefault("seconds", 1);
        log.info("Waiting {} seconds", seconds);
    }

    private void processConditional(Map<String, Object> config, Map<String, Object> context) {
        log.info("Evaluating conditional step");
    }

    private void processParallel(Map<String, Object> config, Map<String, Object> context) {
        log.info("Processing parallel steps");
    }

    private void processTransformData(Map<String, Object> config, Map<String, Object> context) {
        log.info("Transforming data");
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
