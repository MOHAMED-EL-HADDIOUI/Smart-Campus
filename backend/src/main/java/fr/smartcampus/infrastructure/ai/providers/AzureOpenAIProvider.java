package fr.smartcampus.infrastructure.ai.providers;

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
    private final ObjectMapper objectMapper = new ObjectMapper();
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
        int promptTokens = extractInt(body, "prompt_tokens");
        int completionTokens = extractInt(body, "completion_tokens");
        String content = extractContent(body);
        return new ChatResponse(content, promptTokens, completionTokens, model);
    }

    private float[] parseEmbedding(String body) {
        int start = body.indexOf("[");
        int end = body.indexOf("]") + 1;
        String values = body.substring(start, end).replaceAll("[\\s\\[\\]]", "");
        String[] parts = values.split(",");
        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Float.parseFloat(parts[i].trim());
        }
        return result;
    }

    private String extractContent(String body) {
        int idx = body.indexOf("\"content\":\"");
        if (idx == -1) return "";
        int start = idx + 11;
        int end = body.indexOf("\"", start);
        return body.substring(start, end).replace("\\n", "\n");
    }

    private String extractDelta(String json) {
        int idx = json.indexOf("\"delta\":{");
        if (idx == -1) return null;
        int contentIdx = json.indexOf("\"content\":\"", idx);
        if (contentIdx == -1) return null;
        int start = contentIdx + 11;
        int end = json.indexOf("\"", start);
        if (end <= start) return "";
        return json.substring(start, end).replace("\\n", "\n");
    }

    private int extractInt(String body, String key) {
        int idx = body.indexOf("\"" + key + "\":");
        if (idx == -1) return 0;
        int start = idx + key.length() + 3;
        int end = start;
        while (end < body.length() && Character.isDigit(body.charAt(end))) end++;
        try {
            return Integer.parseInt(body.substring(start, end));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
