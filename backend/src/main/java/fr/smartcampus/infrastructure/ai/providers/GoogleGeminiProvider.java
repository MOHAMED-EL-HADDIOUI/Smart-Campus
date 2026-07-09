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
public class GoogleGeminiProvider implements LLMProvider {

    @Value("${ai.gemini.api-key:}")
    private String apiKey;

    @Value("${ai.gemini.model:gemini-1.5-flash}")
    private String defaultModel;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private boolean available = false;

    @PostConstruct
    public void init() {
        this.available = apiKey != null && !apiKey.isBlank();
        if (!available) {
            log.warn("Google Gemini provider disabled: no API key configured");
        }
    }

    @Override
    public String getProviderName() {
        return "google-gemini";
    }

    @Override
    public ChatResponse chat(List<Message> messages) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            ArrayNode contents = root.putArray("contents");
            for (Message m : messages) {
                String role = "assistant".equals(m.role()) ? "model" : m.role();
                ObjectNode contentNode = contents.addObject();
                contentNode.put("role", role);
                ArrayNode parts = contentNode.putArray("parts");
                ObjectNode part = parts.addObject();
                part.put("text", m.content());
            }
            ObjectNode genConfig = root.putObject("generationConfig");
            genConfig.put("maxOutputTokens", 4096);

            String url = String.format("https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s",
                    defaultModel, apiKey);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseChatResponse(response.body());
            }
            throw new RuntimeException("Gemini API error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("Gemini request failed", e);
        }
    }

    @Override
    public EmbeddingResponse embed(String text) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", "models/text-embedding-004");
            ObjectNode content = root.putObject("content");
            ArrayNode parts = content.putArray("parts");
            ObjectNode part = parts.addObject();
            part.put("text", text);

            String url = String.format("https://generativelanguage.googleapis.com/v1beta/models/text-embedding-004:embedContent?key=%s", apiKey);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                float[] embedding = parseEmbedding(response.body());
                return new EmbeddingResponse(embedding, "text-embedding-004");
            }
            throw new RuntimeException("Gemini embedding error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("Gemini embedding request failed", e);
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
            ArrayNode contents = root.putArray("contents");
            for (Message m : messages) {
                String role = "assistant".equals(m.role()) ? "model" : m.role();
                ObjectNode contentNode = contents.addObject();
                contentNode.put("role", role);
                ArrayNode parts = contentNode.putArray("parts");
                ObjectNode part = parts.addObject();
                part.put("text", m.content());
            }
            ObjectNode genConfig = root.putObject("generationConfig");
            genConfig.put("maxOutputTokens", 4096);

            String url = String.format("https://generativelanguage.googleapis.com/v1beta/models/%s:streamGenerateContent?alt=sse&key=%s",
                    defaultModel, apiKey);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                    .thenAccept(response -> {
                        response.body().forEach(line -> {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6).trim();
                                try {
                                    String text = extractTextFromParts(data);
                                    if (text != null && !text.isEmpty()) {
                                        publisher.submit(new ChatChunk(text, defaultModel));
                                    }
                                } catch (Exception e) {
                                    log.debug("Stream parse skip: {}", e.getMessage());
                                }
                            }
                        });
                        publisher.close();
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
        int idx = body.indexOf("\"text\":\"");
        String content = "";
        if (idx != -1) {
            int start = idx + 8;
            int end = body.indexOf("\"", start);
            content = body.substring(start, end).replace("\\n", "\n");
        }
        return new ChatResponse(content, 0, 0, defaultModel);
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

    private String extractTextFromParts(String data) {
        int idx = data.indexOf("\"text\":\"");
        if (idx == -1) return null;
        int start = idx + 8;
        int end = data.indexOf("\"", start);
        if (end <= start) return "";
        return data.substring(start, end).replace("\\n", "\n");
    }
}
