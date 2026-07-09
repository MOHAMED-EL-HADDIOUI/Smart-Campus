package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.AIWorkflowService;
import fr.smartcampus.domain.entity.AIWorkflow;
import fr.smartcampus.infrastructure.persistence.repository.AIWorkflowRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.AIWorkflowStatus;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WorkflowService Tests (AIWorkflowService)")
class WorkflowServiceTest {

    @Mock
    private AIWorkflowRepository workflowRepository;

    @InjectMocks
    private AIWorkflowService workflowService;

    private AIWorkflow createSampleWorkflow() {
        return AIWorkflow.builder()
                .id(1L)
                .name("Student Risk Assessment")
                .description("Automated risk assessment workflow")
                .steps("[{\"type\":\"LLM\",\"prompt\":\"Analyze student {{studentId}} risk factors\",\"provider\":\"openai\",\"model\":\"gpt-4o\"}]")
                .status(AIWorkflowStatus.ACTIVE)
                .tenantId(1L)
                .createdBy(1L)
                .executionCount(0L)
                .config("{\"timeout\": 300}")
                .build();
    }

    @Test
    @DisplayName("Should create workflow successfully")
    void createWorkflow_shouldReturnSavedWorkflow() {
        AIWorkflow workflow = AIWorkflow.builder()
                .name("Grade Prediction")
                .steps("[{\"type\":\"LLM\",\"prompt\":\"Predict grades\"}]")
                .tenantId(1L)
                .build();

        when(workflowRepository.save(any(AIWorkflow.class))).thenAnswer(inv -> {
            AIWorkflow w = inv.getArgument(0);
            w.setId(1L);
            return w;
        });

        AIWorkflow result = workflowService.createWorkflow(workflow);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Grade Prediction");
        verify(workflowRepository).save(any(AIWorkflow.class));
    }

    @Test
    @DisplayName("Should get workflow by ID")
    void getWorkflow_shouldReturnWorkflow() {
        AIWorkflow workflow = createSampleWorkflow();
        when(workflowRepository.findById(1L)).thenReturn(Optional.of(workflow));

        AIWorkflow result = workflowService.getWorkflow(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Student Risk Assessment");
    }

    @Test
    @DisplayName("Should throw RuntimeException when workflow not found")
    void getWorkflow_shouldThrowWhenNotFound() {
        when(workflowRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workflowService.getWorkflow(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("AI Workflow not found");
    }

    @Test
    @DisplayName("Should return paginated workflows for tenant")
    void listWorkflows_shouldReturnPaginatedWorkflows() {
        AIWorkflow w1 = createSampleWorkflow();
        AIWorkflow w2 = AIWorkflow.builder().id(2L).name("Grade Prediction").status(AIWorkflowStatus.DRAFT).tenantId(1L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AIWorkflow> page = new PageImpl<>(List.of(w1, w2), pageable, 2);

        when(workflowRepository.findByTenantId(1L, pageable)).thenReturn(page);

        PaginatedResponse<AIWorkflow> result = workflowService.listWorkflows(1L, pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should list workflows by status")
    void listByStatus_shouldReturnWorkflowsForStatus() {
        AIWorkflow w1 = createSampleWorkflow();
        when(workflowRepository.findByTenantIdAndStatus(1L, AIWorkflowStatus.ACTIVE)).thenReturn(List.of(w1));

        List<AIWorkflow> result = workflowService.listByStatus(1L, AIWorkflowStatus.ACTIVE);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(AIWorkflowStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should update workflow fields")
    void updateWorkflow_shouldReturnUpdatedWorkflow() {
        AIWorkflow existing = createSampleWorkflow();
        AIWorkflow updates = AIWorkflow.builder()
                .name("Updated Risk Assessment")
                .description("Updated description")
                .status(AIWorkflowStatus.PAUSED)
                .build();

        when(workflowRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(workflowRepository.save(any(AIWorkflow.class))).thenAnswer(inv -> inv.getArgument(0));

        AIWorkflow result = workflowService.updateWorkflow(1L, updates);

        assertThat(result.getName()).isEqualTo("Updated Risk Assessment");
        assertThat(result.getStatus()).isEqualTo(AIWorkflowStatus.PAUSED);
        verify(workflowRepository).save(any(AIWorkflow.class));
    }

    @Test
    @DisplayName("Should delete workflow via soft delete")
    void deleteWorkflow_shouldSoftDeleteWorkflow() {
        AIWorkflow workflow = createSampleWorkflow();
        when(workflowRepository.findById(1L)).thenReturn(Optional.of(workflow));
        when(workflowRepository.save(any(AIWorkflow.class))).thenAnswer(inv -> inv.getArgument(0));

        workflowService.deleteWorkflow(1L);

        verify(workflowRepository).save(workflow);
    }

    @Test
    @DisplayName("Should activate workflow")
    void activateWorkflow_shouldSetActiveStatus() {
        AIWorkflow workflow = createSampleWorkflow();
        workflow.setStatus(AIWorkflowStatus.DRAFT);
        when(workflowRepository.findById(1L)).thenReturn(Optional.of(workflow));
        when(workflowRepository.save(any(AIWorkflow.class))).thenAnswer(inv -> inv.getArgument(0));

        AIWorkflow result = workflowService.activateWorkflow(1L);

        assertThat(result.getStatus()).isEqualTo(AIWorkflowStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should pause workflow")
    void pauseWorkflow_shouldSetPausedStatus() {
        AIWorkflow workflow = createSampleWorkflow();
        when(workflowRepository.findById(1L)).thenReturn(Optional.of(workflow));
        when(workflowRepository.save(any(AIWorkflow.class))).thenAnswer(inv -> inv.getArgument(0));

        AIWorkflow result = workflowService.pauseWorkflow(1L);

        assertThat(result.getStatus()).isEqualTo(AIWorkflowStatus.PAUSED);
    }

    @Test
    @DisplayName("Should return workflow stats")
    void getStats_shouldReturnStatsMap() {
        when(workflowRepository.countByTenantId(1L)).thenReturn(10L);
        when(workflowRepository.findByTenantIdAndStatus(1L, AIWorkflowStatus.ACTIVE)).thenReturn(List.of(createSampleWorkflow()));

        Map<String, Object> stats = workflowService.getStats(1L);

        assertThat(stats).containsKey("totalWorkflows");
        assertThat(stats.get("totalWorkflows")).isEqualTo(10L);
        assertThat(stats.get("activeWorkflows")).isEqualTo(1);
    }
}
