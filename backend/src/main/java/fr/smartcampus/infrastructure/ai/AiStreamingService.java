package fr.smartcampus.infrastructure.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI streaming service for Server-Sent Events (SSE) responses.
 * Enables real-time streaming of AI responses to clients.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiStreamingService {

    private final ObjectMapper objectMapper;

    @Value("${ai.openai.api-key:}")
    private String apiKey;

    @Value("${ai.openai.api-url:https://api.openai.com/v1}")
    private String apiUrl;

    @Value("${ai.openai.default-model:gpt-4o-mini}")
    private String defaultModel;

    // SECURITY: bounded fixed pool (unbounded cached pool allowed thread
    // exhaustion from concurrent streaming requests).
    private final ExecutorService executor = Executors.newFixedThreadPool(
            Math.max(2, Math.min(Runtime.getRuntime().availableProcessors(), 16)),
            new java.util.concurrent.ThreadFactory() {
                private final java.util.concurrent.atomic.AtomicInteger counter =
                        new java.util.concurrent.atomic.AtomicInteger(0);

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "ai-streaming-" + counter.incrementAndGet());
                    t.setDaemon(true);
                    return t;
                }
            });

    @jakarta.annotation.PreDestroy
    void shutdownExecutor() {
        executor.shutdownNow();
    }

    /**
     * Create an SSE emitter for streaming AI responses.
     */
    public SseEmitter createStreamingChat(List<Map<String, String>> messages, String model) {
        SseEmitter emitter = new SseEmitter(120000L); // 2 minute timeout

        executor.submit(() -> {
            try {
                String usedModel = model != null ? model : defaultModel;

                // Build request body for streaming
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", usedModel);
                requestBody.put("messages", messages);
                requestBody.put("stream", true);
                requestBody.put("temperature", 0.7);
                requestBody.put("max_tokens", 1000);

                // Make streaming request
                URL url = new URL(apiUrl + "/chat/completions");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                connection.setDoOutput(true);
                connection.setChunkedStreamingMode(1024);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(60000);

                // Write request body
                String jsonBody = objectMapper.writeValueAsString(requestBody);
                byte[] payload = jsonBody.getBytes(StandardCharsets.UTF_8);
                connection.getOutputStream().write(payload);
                connection.getOutputStream().flush();

                // Read streaming response
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()))) {
                    String line;
                    StringBuilder contentBuilder = new StringBuilder();

                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith("data: ")) {
                            String data = line.substring(6).trim();
                            if (data.equals("[DONE]")) {
                                // Send completion event
                                emitter.send(SseEmitter.event()
                                        .name("done")
                                        .data(Map.of("content", contentBuilder.toString())));
                                break;
                            }

                            try {
                                JsonNode chunk = objectMapper.readTree(data);
                                JsonNode choices = chunk.path("choices");
                                if (choices.isArray() && choices.size() > 0) {
                                    JsonNode delta = choices.get(0).path("delta");
                                    String content = delta.path("content").asText("");
                                    if (!content.isEmpty()) {
                                        contentBuilder.append(content);
                                        // Send token event
                                        emitter.send(SseEmitter.event()
                                                .name("token")
                                                .data(Map.of("content", content)));
                                    }
                                }
                            } catch (Exception e) {
                                log.debug("Failed to parse SSE chunk: {}", data);
                            }
                        }
                    }
                }

                emitter.complete();

            } catch (Exception e) {
                log.error("Streaming chat error", e);
                try {
                    // SECURITY: do not leak internal exception details to the client.
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data(Map.of("error", "Streaming failed. Please try again later.")));
                    emitter.complete();
                } catch (Exception ex) {
                    emitter.completeWithError(ex);
                }
            }
        });

        return emitter;
    }
}
