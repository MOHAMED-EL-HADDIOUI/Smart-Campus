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
public class OllamaProvider implements LLMProvider {

    @Value("${ai.ollama.base-url:http://localhost:11434}")
    private String baseUrl;

    @Value("${ai.ollama.model:llama3.1}")
    private String defaultModel;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private boolean available = false;

    @PostConstruct
    public void init() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/tags"))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            this.available = response.statusCode() == 200;
            if (available) {
                log.info("Ollama provider connected at {}", baseUrl);
            }
        } catch (Exception e) {
            this.available = false;
            log.warn("Ollama provider unavailable at {}: {}", baseUrl, e.getMessage());
        }
    }

    @Override
    public String getProviderName() {
        return "ollama";
    }

    @Override
    public ChatResponse chat(List<Message> messages) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", defaultModel);
            root.put("stream", false);
            ArrayNode messagesArray = root.putArray("messages");
            for (Message m : messages) {
                ObjectNode msgNode = messagesArray.addObject();
                msgNode.put("role", m.role());
                msgNode.put("content", m.content());
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/chat"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseChatResponse(response.body());
            }
            throw new RuntimeException("Ollama API error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("Ollama request failed", e);
        }
    }

    @Override
    public EmbeddingResponse embed(String text) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", defaultModel);
            root.put("prompt", text);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/embeddings"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                float[] embedding = parseEmbedding(response.body());
                return new EmbeddingResponse(embedding, defaultModel);
            }
            throw new RuntimeException("Ollama embedding error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("Ollama embedding request failed", e);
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
            root.put("model", defaultModel);
            root.put("stream", true);
            ArrayNode messagesArray = root.putArray("messages");
            for (Message m : messages) {
                ObjectNode msgNode = messagesArray.addObject();
                msgNode.put("role", m.role());
                msgNode.put("content", m.content());
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/chat"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                    .thenAccept(response -> {
                        response.body().forEach(line -> {
                            if (line.isBlank()) return;
                            try {
                                String content = extractJsonField(line, "content");
                                if (content != null) {
                                    publisher.submit(new ChatChunk(content, defaultModel));
                                }
                                if (line.contains("\"done\":true")) {
                                    publisher.close();
                                }
                            } catch (Exception e) {
                                log.debug("Stream parse skip: {}", e.getMessage());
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

    private ChatResponse parseChatResponse(String body) {
        String content = extractJsonField(body, "content");
        int promptTokens = extractInt(body, "prompt_eval_count");
        int completionTokens = extractInt(body, "eval_count");
        return new ChatResponse(content != null ? content : "", promptTokens, completionTokens, defaultModel);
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

    private String extractJsonField(String json, String field) {
        int idx = json.indexOf("\"" + field + "\":");
        if (idx == -1) return null;
        int start = idx + field.length() + 3;
        int end = json.indexOf("\"", start);
        if (end <= start) return null;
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
