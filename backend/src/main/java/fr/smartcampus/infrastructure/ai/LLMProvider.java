package fr.smartcampus.infrastructure.ai;

import java.util.List;
import java.util.concurrent.Flow;

public interface LLMProvider {

    String getProviderName();

    ChatResponse chat(List<Message> messages);

    EmbeddingResponse embed(String text);

    ChatResponse complete(String prompt);

    Flow.Publisher<ChatChunk> stream(List<Message> messages);

    boolean isAvailable();

    record Message(String role, String content) {
        public static Message system(String content) {
            return new Message("system", content);
        }

        public static Message user(String content) {
            return new Message("user", content);
        }

        public static Message assistant(String content) {
            return new Message("assistant", content);
        }
    }

    record ChatResponse(String content, int promptTokens, int completionTokens, String model) {
        public int totalTokens() {
            return promptTokens + completionTokens;
        }
    }

    record ChatChunk(String delta, String model) {}

    record EmbeddingResponse(float[] embedding, String model) {}
}
