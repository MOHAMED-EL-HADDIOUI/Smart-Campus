package fr.smartcampus.infrastructure.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class AiEvaluationServiceTest {

    @InjectMocks
    private AiEvaluationService evaluationService;

    @Test
    void evaluate_shouldReturnHighGroundednessWhenContextMatches() {
        String response = "The graduation requirement is 120 credits.";
        List<String> context = List.of("Students must complete 120 credits to graduate.");

        AiEvaluationService.EvaluationResult result = evaluationService.evaluate(response, context, "graduation");

        assertThat(result.groundedness()).isGreaterThan(0.5);
    }

    @Test
    void evaluate_shouldReturnLowGroundednessWhenNoContext() {
        String response = "The graduation requirement is 120 credits.";
        List<String> context = List.of();

        AiEvaluationService.EvaluationResult result = evaluationService.evaluate(response, context, "graduation");

        assertThat(result.groundedness()).isEqualTo(0.0);
    }

    @Test
    void evaluate_shouldDetectHallucination() {
        String response = "According to my training data, the requirement is 150 credits.";
        List<String> context = List.of("Students must complete 120 credits to graduate.");

        AiEvaluationService.EvaluationResult result = evaluationService.evaluate(response, context, "graduation");

        assertThat(result.isHallucination()).isTrue();
    }

    @Test
    void evaluate_shouldNotDetectHallucinationWhenGrounded() {
        String response = "Based on the context, students need 120 credits.";
        List<String> context = List.of("Students must complete 120 credits to graduate.");

        AiEvaluationService.EvaluationResult result = evaluationService.evaluate(response, context, "graduation");

        assertThat(result.isHallucination()).isFalse();
    }

    @Test
    void evaluate_shouldCalculateCitationScore() {
        String response = "The requirement is 120 credits [1]. This is documented in the handbook [Source: Academic Policy].";
        List<String> context = List.of("Students must complete 120 credits.");

        AiEvaluationService.EvaluationResult result = evaluationService.evaluate(response, context, "graduation");

        assertThat(result.citationScore()).isGreaterThan(0.5);
    }

    @Test
    void evaluate_shouldReturnOverallScore() {
        String response = "Based on the provided context, the graduation requirement is 120 credits [1].";
        List<String> context = List.of("Students must complete 120 credits to graduate.");

        AiEvaluationService.EvaluationResult result = evaluationService.evaluate(response, context, "graduation");

        assertThat(result.overallScore()).isBetween(0.0, 1.0);
    }
}
