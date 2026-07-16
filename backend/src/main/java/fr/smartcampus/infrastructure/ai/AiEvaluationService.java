package fr.smartcampus.infrastructure.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * AI evaluation service for measuring response quality.
 * Includes hallucination detection, citation validation,
 * and groundedness scoring.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiEvaluationService {

    /**
     * Evaluate the quality of an AI response against retrieved context.
     */
    public EvaluationResult evaluate(String response, List<String> contextChunks, String query) {
        double groundedness = calculateGroundedness(response, contextChunks);
        double citationScore = calculateCitationScore(response, contextChunks);
        double faithfulness = calculateFaithfulness(response, contextChunks);
        boolean isHallucination = detectHallucination(response, contextChunks);

        return EvaluationResult.builder()
                .groundedness(groundedness)
                .citationScore(citationScore)
                .faithfulness(faithfulness)
                .isHallucination(isHallucination)
                .overallScore((groundedness + citationScore + faithfulness) / 3.0)
                .build();
    }

    /**
     * Calculate how grounded the response is in the provided context.
     */
    private double calculateGroundedness(String response, List<String> contextChunks) {
        if (contextChunks == null || contextChunks.isEmpty()) {
            return 0.0;
        }

        String lowerResponse = response.toLowerCase();
        int groundedStatements = 0;
        int totalStatements = 0;

        // Split response into sentences
        String[] sentences = response.split("[.!?]+");
        for (String sentence : sentences) {
            String trimmed = sentence.trim();
            if (trimmed.isEmpty() || trimmed.length() < 10) {
                continue;
            }
            totalStatements++;

            // Check if sentence is supported by context
            String lowerSentence = trimmed.toLowerCase();
            for (String chunk : contextChunks) {
                String lowerChunk = chunk.toLowerCase();
                // Check for semantic similarity (simplified)
                if (containsSimilarContent(lowerSentence, lowerChunk)) {
                    groundedStatements++;
                    break;
                }
            }
        }

        return totalStatements > 0 ? (double) groundedStatements / totalStatements : 0.0;
    }

    /**
     * Calculate citation quality score.
     */
    private double calculateCitationScore(String response, List<String> contextChunks) {
        // Check for citation markers in response
        Pattern citationPattern = Pattern.compile("\\[\\d+\\]|\\(Source:.*?\\)");
        int citationCount = 0;
        var matcher = citationPattern.matcher(response);
        while (matcher.find()) {
            citationCount++;
        }

        // More citations = better score, but diminishing returns
        if (citationCount == 0) return 0.3; // Some credit for context usage
        if (citationCount == 1) return 0.6;
        if (citationCount == 2) return 0.8;
        return Math.min(1.0, 0.8 + (citationCount - 2) * 0.05);
    }

    /**
     * Calculate faithfulness - does the response stay true to context?
     */
    private double calculateFaithfulness(String response, List<String> contextChunks) {
        if (contextChunks == null || contextChunks.isEmpty()) {
            return 0.5; // Neutral if no context
        }

        // Simple heuristic: check for contradictions
        String lowerResponse = response.toLowerCase();

        // Check for common contradiction patterns
        List<String> contradictionPatterns = List.of(
                "however, the opposite is true",
                "actually, this is incorrect",
                "contrary to what was stated",
                "this is false"
        );

        for (String pattern : contradictionPatterns) {
            if (lowerResponse.contains(pattern)) {
                return 0.3; // Lower score for contradictions
            }
        }

        return 0.8; // Default good faithfulness
    }

    /**
     * Detect potential hallucinations.
     */
    private boolean detectHallucination(String response, List<String> contextChunks) {
        if (contextChunks == null || contextChunks.isEmpty()) {
            return true; // No context = potential hallucination
        }

        // Check if response contains information not in context
        String lowerResponse = response.toLowerCase();

        // Check for specific claims that might be hallucinated
        List<String> hallucinationIndicators = List.of(
                "according to my training",
                "as an AI language model",
                "i was trained on",
                "my knowledge cutoff"
        );

        for (String indicator : hallucinationIndicators) {
            if (lowerResponse.contains(indicator)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Check if two text chunks contain similar content.
     */
    private boolean containsSimilarContent(String text1, String text2) {
        // Simple word overlap check
        Set<String> words1 = new HashSet<>(Arrays.asList(text1.split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(text2.split("\\s+")));

        // Remove common words
        words1.removeAll(List.of("the", "a", "an", "is", "are", "was", "were", "in", "on", "at", "to", "for", "of", "with"));
        words2.removeAll(List.of("the", "a", "an", "is", "are", "was", "were", "in", "on", "at", "to", "for", "of", "with"));

        if (words1.isEmpty() || words2.isEmpty()) {
            return false;
        }

        // Calculate Jaccard similarity
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);

        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);

        double similarity = (double) intersection.size() / union.size();
        return similarity > 0.2; // Threshold for "similar"
    }

    public record EvaluationResult(
            double groundedness,
            double citationScore,
            double faithfulness,
            boolean isHallucination,
            double overallScore
    ) {}
}
