package fr.smartcampus.infrastructure.ai.providers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.smartcampus.infrastructure.ai.LLMProvider;
import fr.smartcampus.infrastructure.ai.AIGateway;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.Flow;
import java.util.concurrent.SubmissionPublisher;

@Component
@Slf4j
public class OpenAIProvider implements LLMProvider {

    @Value("${ai.openai.api-key:}")
    private String apiKey;

    @Value("${ai.openai.api-url:https://api.openai.com/v1}")
    private String apiUrl;

    @Value("${ai.openai.model:gpt-4o}")
    private String defaultModel;

    @Value("${ai.openai.embedding-model:text-embedding-3-small}")
    private String embeddingModel;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private boolean available = false;

    @PostConstruct
    public void init() {
        this.available = apiKey != null && !apiKey.isBlank();
        if (!available) {
            log.warn("OpenAI provider disabled: no API key configured");
        }
    }

    @Override
    public String getProviderName() {
        return "openai";
    }

    @Override
    public ChatResponse chat(List<Message> messages) {
        return completeWithModel(defaultModel, messages);
    }

    @Override
    public EmbeddingResponse embed(String text) {
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", embeddingModel);
            requestBody.put("input", text);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "/embeddings"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                float[] embedding = parseEmbedding(response.body());
                return new EmbeddingResponse(embedding, embeddingModel);
            }
            throw new RuntimeException("OpenAI embedding failed: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("OpenAI embedding request failed", e);
        }
    }

    @Override
    public ChatResponse complete(String prompt) {
        List<Message> messages = List.of(Message.user(prompt));
        return chat(messages);
    }

    @Override
    public Flow.Publisher<ChatChunk> stream(List<Message> messages) {
        SubmissionPublisher<ChatChunk> publisher = new SubmissionPublisher<>();

        String requestBody = buildChatRequest(defaultModel, messages, true);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "/chat/completions"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                    .thenAccept(response -> {
                        response.body().forEach(line -> {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6).trim();
                                if ("[DONE]".equals(data)) {
                                    publisher.close();
                                } else {
                                    try {
                                        String delta = parseStreamDelta(data);
                                        if (delta != null) {
                                            publisher.submit(new ChatChunk(delta, defaultModel));
                                        }
                                    } catch (Exception e) {
                                        log.error("Failed to parse stream chunk", e);
                                    }
                                }
                            }
                        });
                    })
                    .exceptionally(ex -> {
                        publisher.close();
                        return null;
                    });
        } catch (Exception e) {
            log.error("Failed to initiate OpenAI stream", e);
            publisher.close();
        }

        return publisher;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    private ChatResponse completeWithModel(String model, List<Message> messages) {
        String requestBody = buildChatRequest(model, messages, false);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "/chat/completions"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseChatResponse(response.body(), model);
            }
            throw new RuntimeException("OpenAI API error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("OpenAI request failed", e);
        }
    }

    private String buildChatRequest(String model, List<Message> messages, boolean stream) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", model);
            root.put("stream", stream);

            ArrayNode messagesArray = root.putArray("messages");
            for (Message m : messages) {
                ObjectNode msgNode = messagesArray.addObject();
                msgNode.put("role", m.role());
                msgNode.put("content", m.content());
            }

            return objectMapper.writeValueAsString(root);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build OpenAI chat request", e);
        }
    }

    private ChatResponse parseChatResponse(String body, String model) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            int promptTokens = root.path("usage").path("prompt_tokens").asInt(0);
            int completionTokens = root.path("usage").path("completion_tokens").asInt(0);
            return new ChatResponse(content, promptTokens, completionTokens, model);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse OpenAI chat response", e);
        }
    }

    private float[] parseEmbedding(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode embeddingData = root.path("data").path(0).path("embedding");
            float[] result = new float[embeddingData.size()];
            for (int i = 0; i < embeddingData.size(); i++) {
                result[i] = embeddingData.get(i).floatValue();
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse OpenAI embedding response", e);
        }
    }

    private String parseStreamDelta(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            String content = root.path("choices").path(0).path("delta").path("content").asText(null);
            return content;
        } catch (Exception e) {
            return null;
        }
    }
}
