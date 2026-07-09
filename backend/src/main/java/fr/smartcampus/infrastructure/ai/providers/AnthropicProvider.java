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
public class AnthropicProvider implements LLMProvider {

    @Value("${ai.anthropic.api-key:}")
    private String apiKey;

    @Value("${ai.anthropic.model:claude-sonnet-4-20250514}")
    private String defaultModel;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private boolean available = false;

    @PostConstruct
    public void init() {
        this.available = apiKey != null && !apiKey.isBlank();
        if (!available) {
            log.warn("Anthropic provider disabled: no API key configured");
        }
    }

    @Override
    public String getProviderName() {
        return "anthropic";
    }

    @Override
    public ChatResponse chat(List<Message> messages) {
        String systemPrompt = "";

        ArrayNode messagesArray = objectMapper.createArrayNode();
        for (Message m : messages) {
            if ("system".equals(m.role())) {
                systemPrompt = m.content();
                continue;
            }
            ObjectNode msgNode = messagesArray.addObject();
            msgNode.put("role", m.role());
            msgNode.put("content", m.content());
        }

        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", defaultModel);
            root.put("max_tokens", 4096);
            root.set("messages", messagesArray);
            if (!systemPrompt.isEmpty()) {
                root.put("system", systemPrompt);
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.anthropic.com/v1/messages"))
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseChatResponse(response.body());
            }
            throw new RuntimeException("Anthropic API error: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("Anthropic request failed", e);
        }
    }

    @Override
    public EmbeddingResponse embed(String text) {
        throw new UnsupportedOperationException("Anthropic does not provide embeddings API");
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
            root.put("max_tokens", 4096);
            root.put("stream", true);

            ArrayNode messagesArray = root.putArray("messages");
            for (Message m : messages) {
                if ("system".equals(m.role())) continue;
                ObjectNode msgNode = messagesArray.addObject();
                msgNode.put("role", m.role());
                msgNode.put("content", m.content());
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.anthropic.com/v1/messages"))
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(root)))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                    .thenAccept(response -> {
                        response.body().forEach(line -> {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6).trim();
                                try {
                                    if (data.contains("\"type\":\"content_block_delta\"")) {
                                        String delta = extractJsonField(data, "text");
                                        if (delta != null) {
                                            publisher.submit(new ChatChunk(delta, defaultModel));
                                        }
                                    } else if (data.contains("\"type\":\"message_stop\"")) {
                                        publisher.close();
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

    private ChatResponse parseChatResponse(String body) {
        String content = "";
        int idx = body.indexOf("\"text\":\"");
        if (idx != -1) {
            int start = idx + 8;
            int end = body.indexOf("\"", start);
            content = body.substring(start, end).replace("\\n", "\n");
        }

        int promptTokens = extractInt(body, "input_tokens");
        int completionTokens = extractInt(body, "output_tokens");

        return new ChatResponse(content, promptTokens, completionTokens, defaultModel);
    }

    private String extractJsonField(String json, String field) {
        int idx = json.indexOf("\"" + field + "\":");
        if (idx == -1) return null;
        int start = idx + field.length() + 3;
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
