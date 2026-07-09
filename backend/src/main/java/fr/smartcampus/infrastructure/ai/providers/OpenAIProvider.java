package fr.smartcampus.infrastructure.ai.providers;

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

    @Value("${ai.openai.model:gpt-4o}")
    private String defaultModel;

    @Value("${ai.openai.embedding-model:text-embedding-3-small}")
    private String embeddingModel;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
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
                    .uri(URI.create("https://api.openai.com/v1/embeddings"))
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
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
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
                    .uri(URI.create("https://api.openai.com/v1/chat/completions"))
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
        int promptTokens = extractInt(body, "prompt_tokens");
        int completionTokens = extractInt(body, "completion_tokens");
        String content = extractContent(body);
        return new ChatResponse(content, promptTokens, completionTokens, model);
    }

    private float[] parseEmbedding(String body) {
        int start = body.indexOf("\"data\"");
        if (start == -1) start = body.indexOf("[{");
        int end = body.indexOf("}]", start) + 2;
        String embeddingStr = body.substring(body.indexOf("[", start), body.indexOf("]", body.indexOf("[", start)) + 1);

        String cleaned = embeddingStr.replaceAll("[\\[\\]\\s]", "");
        String[] values = cleaned.split(",");
        float[] result = new float[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = Float.parseFloat(values[i].trim());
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

    private String parseStreamDelta(String json) {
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
