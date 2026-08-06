package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AutomationService;
import fr.smartcampus.application.service.RuleEngineService;
import fr.smartcampus.domain.entity.*;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.*;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/v1/automation")
@RequiredArgsConstructor
@Tag(name = "Automation", description = "Automation platform management")
public class AutomationController extends BaseApiController {

    private final AutomationService automationService;
    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository workflowExecutionRepository;
    private final WorkflowStepRepository workflowStepRepository;
    private final BusinessRuleRepository businessRuleRepository;
    private final AutomationTriggerRepository automationTriggerRepository;
    private final RuleEngineService ruleEngineService;
    private final ObjectMapper objectMapper;

    // ========== Workflow CRUD ==========

    @GetMapping("/workflows")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all workflows")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workflows retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<Workflow>> listWorkflows(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        Page<Workflow> result = workflowRepository.findAll(pageable);
        return ResponseEntity.ok(PaginatedResponse.of(result));
    }

    @GetMapping("/workflows/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get workflow by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workflow retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Workflow not found")
    })
    public ResponseEntity<Workflow> getWorkflow(@PathVariable Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", "id", id));
        return ResponseEntity.ok(workflow);
    }

    @PostMapping("/workflows")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new workflow")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Workflow created successfully")
    })
    public ResponseEntity<Workflow> createWorkflow(@RequestBody Workflow workflow) {
        workflow.setStatus(WorkflowStatus.INACTIVE);
        Workflow saved = workflowRepository.save(workflow);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/workflows/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update a workflow")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workflow updated successfully"),
            @ApiResponse(responseCode = "404", description = "Workflow not found")
    })
    public ResponseEntity<Workflow> updateWorkflow(@PathVariable Long id, @RequestBody Workflow updated) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow", "id", id));
        workflow.setName(updated.getName());
        workflow.setDescription(updated.getDescription());
        workflow.setTrigger(updated.getTrigger());
        workflow.setSteps(updated.getSteps());
        workflow.setStatus(updated.getStatus());
        return ResponseEntity.ok(workflowRepository.save(workflow));
    }

    @DeleteMapping("/workflows/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete a workflow")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Workflow deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Workflow not found")
    })
    public ResponseEntity<Void> deleteWorkflow(@PathVariable Long id) {
        if (!workflowRepository.existsById(id)) {
            throw new ResourceNotFoundException("Workflow", "id", id);
        }
        workflowStepRepository.deleteByWorkflowId(id);
        automationTriggerRepository.findByWorkflowId(id)
                .forEach(t -> automationTriggerRepository.deleteById(t.getId()));
        workflowRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Workflow Execution ==========

    @PostMapping("/workflows/{id}/execute")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Execute a workflow")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Workflow execution started"),
            @ApiResponse(responseCode = "404", description = "Workflow not found")
    })
    public ResponseEntity<WorkflowExecution> executeWorkflow(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> input) {
        WorkflowExecution execution = automationService.executeWorkflow(id, input != null ? input : new HashMap<>());
        return ResponseEntity.ok(execution);
    }

    @GetMapping("/workflows/{id}/executions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get workflow executions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Executions retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<WorkflowExecution>> getExecutions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        Page<WorkflowExecution> result = workflowExecutionRepository.findByWorkflowId(id, pageable);
        return ResponseEntity.ok(PaginatedResponse.of(result));
    }

    // ========== Workflow Steps ==========

    @GetMapping("/workflows/{id}/steps")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get workflow steps")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Steps retrieved successfully")
    })
    public ResponseEntity<List<WorkflowStep>> getWorkflowSteps(@PathVariable Long id) {
        List<WorkflowStep> steps = workflowStepRepository.findByWorkflowIdOrderByStepOrderAsc(id);
        return ResponseEntity.ok(steps);
    }

    @PostMapping("/workflows/{id}/steps")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Add a step to workflow")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Step added successfully")
    })
    public ResponseEntity<WorkflowStep> addWorkflowStep(@PathVariable Long id, @RequestBody WorkflowStep step) {
        if (!workflowRepository.existsById(id)) {
            throw new ResourceNotFoundException("Workflow", "id", id);
        }
        step.setWorkflowId(id);
        step.setStatus(WorkflowStepStatus.PENDING);
        return ResponseEntity.ok(workflowStepRepository.save(step));
    }

    // ========== Business Rules ==========

    @GetMapping("/rules")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all business rules")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rules retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<BusinessRule>> listRules(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "priority") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        Page<BusinessRule> result = businessRuleRepository.findAll(pageable);
        return ResponseEntity.ok(PaginatedResponse.of(result));
    }

    @GetMapping("/rules/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get business rule by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rule retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Rule not found")
    })
    public ResponseEntity<BusinessRule> getRule(@PathVariable Long id) {
        BusinessRule rule = businessRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BusinessRule", "id", id));
        return ResponseEntity.ok(rule);
    }

    @PostMapping("/rules")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a business rule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rule created successfully")
    })
    public ResponseEntity<BusinessRule> createRule(@RequestBody BusinessRule rule) {
        return ResponseEntity.ok(businessRuleRepository.save(rule));
    }

    @PutMapping("/rules/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update a business rule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rule updated successfully"),
            @ApiResponse(responseCode = "404", description = "Rule not found")
    })
    public ResponseEntity<BusinessRule> updateRule(@PathVariable Long id, @RequestBody BusinessRule updated) {
        BusinessRule rule = businessRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BusinessRule", "id", id));
        rule.setName(updated.getName());
        rule.setDescription(updated.getDescription());
        rule.setConditions(updated.getConditions());
        rule.setActions(updated.getActions());
        rule.setPriority(updated.getPriority());
        rule.setEnabled(updated.isEnabled());
        return ResponseEntity.ok(businessRuleRepository.save(rule));
    }

    @DeleteMapping("/rules/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete a business rule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rule deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Rule not found")
    })
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        if (!businessRuleRepository.existsById(id)) {
            throw new ResourceNotFoundException("BusinessRule", "id", id);
        }
        businessRuleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/rules/evaluate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Evaluate rules against context")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rules evaluated successfully")
    })
    public ResponseEntity<List<BusinessRule>> evaluateRules(@RequestBody Map<String, Object> context) {
        List<BusinessRule> matched = ruleEngineService.evaluateRules(context);
        return ResponseEntity.ok(matched);
    }

    // ========== Triggers ==========

    @GetMapping("/triggers")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all triggers")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Triggers retrieved successfully")
    })
    public ResponseEntity<List<AutomationTrigger>> listTriggers() {
        return ResponseEntity.ok(automationTriggerRepository.findAll());
    }

    @PostMapping("/triggers")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a trigger (webhook triggers get an auto-generated secret)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Trigger created successfully")
    })
    public ResponseEntity<AutomationTrigger> createTrigger(@RequestBody AutomationTrigger trigger) {
        if (trigger.getType() == TriggerType.WEBHOOK) {
            try {
                Map<String, Object> config = trigger.getConfig() != null
                        ? objectMapper.readValue(trigger.getConfig(), new TypeReference<>() {})
                        : new HashMap<>();
                // SECURITY: auto-generate a per-trigger webhook secret used to
                // verify HMAC signatures on incoming webhook calls.
                config.putIfAbsent("webhookSecret", generateWebhookSecret());
                trigger.setConfig(objectMapper.writeValueAsString(config));
            } catch (Exception e) {
                throw new IllegalStateException("Invalid webhook trigger config", e);
            }
        }
        return ResponseEntity.ok(automationTriggerRepository.save(trigger));
    }

    private static String generateWebhookSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @DeleteMapping("/triggers/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete a trigger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Trigger deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Trigger not found")
    })
    public ResponseEntity<Void> deleteTrigger(@PathVariable Long id) {
        if (!automationTriggerRepository.existsById(id)) {
            throw new ResourceNotFoundException("AutomationTrigger", "id", id);
        }
        automationTriggerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/triggers/test")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Test a trigger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trigger tested successfully")
    })
    public ResponseEntity<Map<String, Object>> testTrigger(@RequestBody Map<String, Object> payload) {
        Map<String, Object> result = automationService.simulateWebhook(
                (String) payload.get("webhookId"),
                payload);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/triggers/{id}/process")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Process a trigger")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trigger processed successfully"),
            @ApiResponse(responseCode = "404", description = "Trigger not found")
    })
    public ResponseEntity<AutomationTrigger> processTrigger(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> eventData) {
        AutomationTrigger trigger = automationService.processTrigger(id, eventData != null ? eventData : new HashMap<>());
        return ResponseEntity.ok(trigger);
    }

    // ========== Webhooks ==========

    @PostMapping("/webhooks/{webhookId}")
    @Operation(summary = "Receive webhook (HMAC-SHA256 signature required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Webhook received"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid signature")
    })
    public ResponseEntity<Map<String, Object>> handleWebhook(
            @PathVariable String webhookId,
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature,
            @RequestBody String rawBody) {
        Map<String, Object> result = automationService.handleWebhook(webhookId, rawBody, signature);
        return ResponseEntity.ok(result);
    }
}
