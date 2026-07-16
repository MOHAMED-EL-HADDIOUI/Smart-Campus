package fr.smartcampus.infrastructure.ai;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface AiProvider {

    String getName();

    CompletableFuture<ChatResponse> chat(ChatRequest request);

    CompletableFuture<List<Float>> embed(String text, String model);

    int getMaxTokens(String model);

    double getCostPer1kTokens(String model, boolean isOutput);

    boolean isAvailable();

    default String getDefaultModel() {
        return "gpt-4";
    }

    record ChatRequest(
            String model,
            List<Message> messages,
            double temperature,
            int maxTokens,
            boolean stream
    ) {}

    record Message(
            String role,
            String content
    ) {}

    record ChatResponse(
            String content,
            String model,
            int inputTokens,
            int outputTokens,
            double cost,
            long latencyMs
    ) {}
}
