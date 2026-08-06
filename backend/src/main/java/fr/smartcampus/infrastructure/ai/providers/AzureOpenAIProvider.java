package fr.smartcampus.infrastructure.ai.providers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.smartcampus.infrastructure.ai.LLMProvider;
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
public class AzureOpenAIProvider implements LLMProvider {

    @Value("${ai.azure-openai.endpoint:}")
    private String endpoint;

    @Value("${ai.azure-openai.api-key:}")
    private String apiKey;

    @Value("${ai.azure-openai.deployment-name:gpt-4o}")
    private String deploymentName;

    @Value("${ai.azure-openai.api-version:2024-02-01}")
    private String apiVersion;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private boolean available = false;

    @PostConstruct
    public void init() {
        this.available = endpoint != null && !endpoint.isBlank() && apiKey != null && !apiKey.isBlank();
        if (!available) {
            log.warn("Azure OpenAI provider disabled: no endpoint/key configured");
        }
    }

    @Override
    public String getProviderName() {
        return "azure-openai";
    }

    @Override
    public ChatResponse chat(List<Message> messages) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("max_tokens", 4096);
            ArrayNode messagesArray = root.putArray("messages");
            for (Message m : messages) {
                ObjectNode msgNode = messagesArray.addObject();
                msgNode.put("role", m.role());
                msgNode.put("content", m.content());
            }

            String url = String.format("%s/openai/deployments/%s/chat/completions?api-version=%s",
                    endpoint, deploymentName, apiVersion);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseChatResponse(response.body(), deploymentName);
            }
            throw new RuntimeException("Azure OpenAI API error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("Azure OpenAI request failed", e);
        }
    }

    @Override
    public EmbeddingResponse embed(String text) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("input", text);

            String url = String.format("%s/openai/deployments/%s/embeddings?api-version=%s",
                    endpoint, "text-embedding-ada-002", apiVersion);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                float[] embedding = parseEmbedding(response.body());
                return new EmbeddingResponse(embedding, "text-embedding-ada-002");
            }
            throw new RuntimeException("Azure embedding error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("Azure embedding request failed", e);
        }
    }

    @Override
    public ChatResponse complete(String prompt) {
        return chat(List.of(Message.user(prompt)));
    }

    @Override
    public Flow.Publisher<ChatChunk> stream(List<Message> messages) {
        SubmissionPublisher<ChatChunk> publisher = new SubmissionPublisher<>();

        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("max_tokens", 4096);
            root.put("stream", true);
            ArrayNode messagesArray = root.putArray("messages");
            for (Message m : messages) {
                ObjectNode msgNode = messagesArray.addObject();
                msgNode.put("role", m.role());
                msgNode.put("content", m.content());
            }

            String url = String.format("%s/openai/deployments/%s/chat/completions?api-version=%s",
                    endpoint, deploymentName, apiVersion);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                    .thenAccept(response -> {
                        response.body().forEach(line -> {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6).trim();
                                if ("[DONE]".equals(data)) {
                                    publisher.close();
                                    return;
                                }
                                try {
                                    String delta = extractDelta(data);
                                    if (delta != null) {
                                        publisher.submit(new ChatChunk(delta, deploymentName));
                                    }
                                } catch (Exception e) {
                                    log.debug("Stream parse skip: {}", e.getMessage());
                                }
                            }
                        });
                    })
                    .exceptionally(ex -> {
                        publisher.close();
                        return null;
                    });
        } catch (Exception e) {
            publisher.close();
        }

        return publisher;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    private ChatResponse parseChatResponse(String body, String model) {
        try {
            JsonNode root = objectMapper.readTree(body);
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            int promptTokens = root.path("usage").path("prompt_tokens").asInt(0);
            int completionTokens = root.path("usage").path("completion_tokens").asInt(0);
            return new ChatResponse(content, promptTokens, completionTokens, model);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Azure OpenAI chat response", e);
        }
    }

    private float[] parseEmbedding(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode data = root.path("data").path(0).path("embedding");
            float[] result = new float[data.size()];
            for (int i = 0; i < data.size(); i++) {
                result[i] = data.get(i).floatValue();
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Azure OpenAI embedding response", e);
        }
    }

    private String extractDelta(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            return root.path("choices").path(0).path("delta").path("content").asText(null);
        } catch (Exception e) {
            return null;
        }
    }
}
