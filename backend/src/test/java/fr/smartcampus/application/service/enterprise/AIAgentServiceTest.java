package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.AIAgentService;
import fr.smartcampus.domain.entity.AIAgent;
import fr.smartcampus.domain.entity.AIExecutionLog;
import fr.smartcampus.infrastructure.ai.AIGateway;
import fr.smartcampus.infrastructure.ai.LLMProvider;
import fr.smartcampus.infrastructure.persistence.repository.AIAgentRepository;
import fr.smartcampus.infrastructure.persistence.repository.AIExecutionLogRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.AIAgentType;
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
@DisplayName("AIAgentService Tests")
class AIAgentServiceTest {

    @Mock
    private AIAgentRepository agentRepository;

    @Mock
    private AIExecutionLogRepository executionLogRepository;

    @Mock
    private AIGateway aiGateway;

    @InjectMocks
    private AIAgentService agentService;

    private AIAgent createSampleAgent() {
        return AIAgent.builder()
                .id(1L)
                .name("Student Advisor Agent")
                .description("AI agent for student academic advising")
                .type(AIAgentType.CHATBOT)
                .model("gpt-4o")
                .systemPrompt("You are a helpful student advisor.")
                .tenantId(1L)
                .createdBy(1L)
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Should create agent successfully")
    void createAgent_shouldReturnSavedAgent() {
        AIAgent agent = AIAgent.builder()
                .name("Grade Analyzer")
                .type(AIAgentType.DATA_ANALYST)
                .model("gpt-4o")
                .build();

        when(agentRepository.save(any(AIAgent.class))).thenAnswer(inv -> {
            AIAgent a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        AIAgent result = agentService.createAgent(agent);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Grade Analyzer");
        verify(agentRepository).save(any(AIAgent.class));
    }

    @Test
    @DisplayName("Should get agent by ID")
    void getAgent_shouldReturnAgent() {
        AIAgent agent = createSampleAgent();
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));

        AIAgent result = agentService.getAgent(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Student Advisor Agent");
    }

    @Test
    @DisplayName("Should throw RuntimeException when agent not found")
    void getAgent_shouldThrowWhenNotFound() {
        when(agentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> agentService.getAgent(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("AI Agent not found");
    }

    @Test
    @DisplayName("Should return paginated agents for tenant")
    void listAgents_shouldReturnPaginatedAgents() {
        AIAgent a1 = createSampleAgent();
        AIAgent a2 = AIAgent.builder().id(2L).name("Grade Predictor").type(AIAgentType.DATA_ANALYST).model("gpt-4o").tenantId(1L).isActive(true).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AIAgent> page = new PageImpl<>(List.of(a1, a2), pageable, 2);

        when(agentRepository.findByTenantId(1L, pageable)).thenReturn(page);

        PaginatedResponse<AIAgent> result = agentService.listAgents(1L, pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should list active agents")
    void listActiveAgents_shouldReturnActiveAgents() {
        AIAgent a1 = createSampleAgent();
        when(agentRepository.findByTenantIdAndIsActiveTrue(1L)).thenReturn(List.of(a1));

        List<AIAgent> result = agentService.listActiveAgents(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIsActive()).isTrue();
    }

    @Test
    @DisplayName("Should update agent fields")
    void updateAgent_shouldReturnUpdatedAgent() {
        AIAgent existing = createSampleAgent();
        AIAgent updates = AIAgent.builder()
                .name("Updated Advisor")
                .description("Updated description")
                .model("claude-3-opus")
                .build();

        when(agentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(agentRepository.save(any(AIAgent.class))).thenAnswer(inv -> inv.getArgument(0));

        AIAgent result = agentService.updateAgent(1L, updates);

        assertThat(result.getName()).isEqualTo("Updated Advisor");
        assertThat(result.getDescription()).isEqualTo("Updated description");
        assertThat(result.getModel()).isEqualTo("claude-3-opus");
        verify(agentRepository).save(any(AIAgent.class));
    }

    @Test
    @DisplayName("Should soft delete agent")
    void deleteAgent_shouldSoftDeleteAgent() {
        AIAgent agent = createSampleAgent();
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(agentRepository.save(any(AIAgent.class))).thenAnswer(inv -> inv.getArgument(0));

        agentService.deleteAgent(1L);

        verify(agentRepository).save(agent);
    }

    @Test
    @DisplayName("Should return agent stats")
    void getAgentStats_shouldReturnStatsMap() {
        when(agentRepository.countByTenantId(1L)).thenReturn(10L);
        when(agentRepository.findByTenantIdAndIsActiveTrue(1L)).thenReturn(List.of(createSampleAgent()));

        Map<String, Object> stats = agentService.getAgentStats(1L);

        assertThat(stats).containsKey("totalAgents");
        assertThat(stats.get("totalAgents")).isEqualTo(10L);
        assertThat(stats.get("activeAgents")).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return agent execution history")
    void getAgentHistory_shouldReturnPaginatedHistory() {
        AIExecutionLog log1 = AIExecutionLog.builder()
                .id(1L)
                .executionType("AGENT_EXECUTION")
                .entityId(1L)
                .entityType("AIAgent")
                .tenantId(1L)
                .success(true)
                .build();

        Pageable pageable = PageRequest.of(0, 10);
        Page<AIExecutionLog> page = new PageImpl<>(List.of(log1), pageable, 1);

        when(executionLogRepository.findByEntityIdAndEntityType(1L, "AIAgent", pageable)).thenReturn(page);

        PaginatedResponse<AIExecutionLog> result = agentService.getAgentHistory(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }
}
