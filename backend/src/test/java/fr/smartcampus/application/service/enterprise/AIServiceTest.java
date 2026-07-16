package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.AIService;
import fr.smartcampus.application.service.DashboardService;
import fr.smartcampus.application.service.StudentService;
import fr.smartcampus.domain.entity.AIChat;
import fr.smartcampus.infrastructure.persistence.repository.AIChatRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AIService Tests")
class AIServiceTest {

    @Mock
    private AIChatRepository chatRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private AIService aiService;

    private AIChat createSampleChat() {
        return AIChat.builder()
                .id(1L)
                .userId(1L)
                .message("What courses should I take?")
                .response("Based on your academic profile, I recommend the following courses.")
                .chatType("COURSE_RECOMMENDATION")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should chat and save conversation")
    void chat_shouldReturnSavedChat() {
        when(chatRepository.save(any(AIChat.class))).thenAnswer(inv -> {
            AIChat chat = inv.getArgument(0);
            chat.setId(1L);
            return chat;
        });

        AIChat result = aiService.chat(1L, "What courses should I take?", "COURSE_RECOMMENDATION");

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getMessage()).isEqualTo("What courses should I take?");
        assertThat(result.getResponse()).isNotEmpty();
        assertThat(result.getChatType()).isEqualTo("COURSE_RECOMMENDATION");
        verify(chatRepository).save(any(AIChat.class));
    }

    @Test
    @DisplayName("Should generate FAQ response")
    void chat_shouldGenerateFAQResponse() {
        when(chatRepository.save(any(AIChat.class))).thenAnswer(inv -> inv.getArgument(0));

        AIChat result = aiService.chat(1L, "How to enroll?", "FAQ");

        assertThat(result.getResponse()).contains("FAQ database");
    }

    @Test
    @DisplayName("Should generate RISK_PREDICTION response")
    void chat_shouldGenerateRiskPredictionResponse() {
        when(chatRepository.save(any(AIChat.class))).thenAnswer(inv -> inv.getArgument(0));

        AIChat result = aiService.chat(1L, "Am I at risk?", "RISK_PREDICTION");

        assertThat(result.getResponse()).contains("risk factors");
    }

    @Test
    @DisplayName("Should generate general response for unknown chat type")
    void chat_shouldGenerateGeneralResponse() {
        when(chatRepository.save(any(AIChat.class))).thenAnswer(inv -> inv.getArgument(0));

        AIChat result = aiService.chat(1L, "Hello", "GENERAL");

        assertThat(result.getResponse()).contains("I understand your question");
    }

    @Test
    @DisplayName("Should get chat history with pagination")
    void getChatHistory_shouldReturnPaginatedChats() {
        Pageable pageable = PageRequest.of(0, 10);
        AIChat chat = createSampleChat();
        Page<AIChat> page = new PageImpl<>(List.of(chat), pageable, 1);

        when(chatRepository.findByUserIdOrderByCreatedAtDesc(1L, pageable)).thenReturn(page);

        PaginatedResponse<AIChat> result = aiService.getChatHistory(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return student risk prediction")
    void getStudentRiskPrediction_shouldReturnPredictionMap() {
        Map<String, Object> result = aiService.getStudentRiskPrediction(10L);

        assertThat(result).containsKey("studentId");
        assertThat(result.get("studentId")).isEqualTo(10L);
        assertThat(result).containsKey("riskLevel");
        assertThat(result.get("riskLevel")).isEqualTo("LOW");
        assertThat(result).containsKey("factors");
        assertThat(result).containsKey("recommendations");
    }

    @Test
    @DisplayName("Should return dashboard insights")
    void getDashboardInsights_shouldReturnInsightsMap() {
        Map<String, Object> result = aiService.getDashboardInsights();

        assertThat(result).containsKey("summary");
        assertThat(result).containsKey("alerts");
        assertThat(result).containsKey("recommendations");
        assertThat(result.get("summary")).isEqualTo("System is performing well");
    }

    @Test
    @DisplayName("Should process natural language query")
    void naturalLanguageQuery_shouldReturnResultMap() {
        Map<String, Object> result = aiService.naturalLanguageQuery("How many students are enrolled?");

        assertThat(result).containsKey("query");
        assertThat(result.get("query")).isEqualTo("How many students are enrolled?");
        assertThat(result).containsKey("answer");
        assertThat(result).containsKey("data");
        assertThat(result.get("answer").toString()).contains("How many students are enrolled?");
    }
}
