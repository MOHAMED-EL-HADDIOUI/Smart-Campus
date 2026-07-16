package fr.smartcampus.infrastructure.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Real OpenAI API provider implementation.
 * Makes actual API calls to OpenAI endpoints.
 */
@Component
@Slf4j
public class OpenAiProvider implements AiProvider {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.openai.api-key:}")
    private String apiKey;

    @Value("${ai.openai.api-url:https://api.openai.com/v1}")
    private String apiUrl;

    @Value("${ai.openai.default-model:gpt-4o-mini}")
    private String defaultModel;

    public OpenAiProvider(ObjectMapper objectMapper) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper;
    }

    @Override
    public String getName() {
        return "openai";
    }

    @Override
    public String getDefaultModel() {
        return defaultModel;
    }

    @Override
    public CompletableFuture<ChatResponse> chat(ChatRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            long startTime = System.currentTimeMillis();

            try {
                // Build request body
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", request.model() != null ? request.model() : defaultModel);
                requestBody.put("messages", buildMessagesList(request.messages()));
                requestBody.put("temperature", request.temperature());
                requestBody.put("max_tokens", request.maxTokens());

                // Make API call
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);

                HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestBody, headers);

                ResponseEntity<String> response = restTemplate.exchange(
                        apiUrl + "/chat/completions",
                        HttpMethod.POST,
                        httpEntity,
                        String.class
                );

                // Parse response
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                String content = responseJson.path("choices").get(0).path("message").path("content").asText();
                String model = responseJson.path("model").asText(defaultModel);

                // Extract usage
                JsonNode usage = responseJson.path("usage");
                int inputTokens = usage.path("prompt_tokens").asInt(0);
                int outputTokens = usage.path("completion_tokens").asInt(0);

                // Calculate cost
                double cost = calculateCost(inputTokens, outputTokens, model);
                long latencyMs = System.currentTimeMillis() - startTime;

                log.info("OpenAI chat completed: model={}, tokens={}, latency={}ms", model, inputTokens + outputTokens, latencyMs);

                return new ChatResponse(content, model, inputTokens, outputTokens, cost, latencyMs);

            } catch (HttpClientErrorException e) {
                log.error("OpenAI API error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
                throw new RuntimeException("AI provider error: " + e.getMessage(), e);
            } catch (Exception e) {
                log.error("OpenAI API error: {}", e.getMessage());
                throw new RuntimeException("AI provider error", e);
            }
        });
    }

    @Override
    public CompletableFuture<List<Float>> embed(String text, String model) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String embeddingModel = model != null ? model : "text-embedding-3-small";

                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", embeddingModel);
                requestBody.put("input", text);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiKey);

                HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(requestBody, headers);

                ResponseEntity<String> response = restTemplate.exchange(
                        apiUrl + "/embeddings",
                        HttpMethod.POST,
                        httpEntity,
                        String.class
                );

                JsonNode responseJson = objectMapper.readTree(response.getBody());
                JsonNode embeddingData = responseJson.path("data").get(0).path("embedding");

                List<Float> embedding = new ArrayList<>();
                for (JsonNode val : embeddingData) {
                    embedding.add(val.floatValue());
                }

                log.info("OpenAI embedding completed: model={}, dimensions={}", embeddingModel, embedding.size());
                return embedding;

            } catch (Exception e) {
                log.error("OpenAI embedding error: {}", e.getMessage());
                throw new RuntimeException("Embedding provider error", e);
            }
        });
    }

    @Override
    public int getMaxTokens(String model) {
        return switch (model != null ? model : defaultModel) {
            case "gpt-4o" -> 128000;
            case "gpt-4o-mini" -> 128000;
            case "gpt-4-turbo" -> 128000;
            case "gpt-4" -> 8192;
            case "gpt-3.5-turbo" -> 16385;
            default -> 4096;
        };
    }

    @Override
    public double getCostPer1kTokens(String model, boolean isOutput) {
        return switch (model != null ? model : defaultModel) {
            case "gpt-4o" -> isOutput ? 0.015 : 0.005;
            case "gpt-4o-mini" -> isOutput ? 0.0006 : 0.00015;
            case "gpt-4-turbo" -> isOutput ? 0.03 : 0.01;
            case "gpt-4" -> isOutput ? 0.03 : 0.03;
            case "gpt-3.5-turbo" -> isOutput ? 0.002 : 0.0005;
            default -> 0.001;
        };
    }

    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.isEmpty();
    }

    private List<Map<String, String>> buildMessagesList(List<Message> messages) {
        List<Map<String, String>> result = new ArrayList<>();
        for (Message msg : messages) {
            Map<String, String> messageMap = new HashMap<>();
            messageMap.put("role", msg.role());
            messageMap.put("content", msg.content());
            result.add(messageMap);
        }
        return result;
    }

    private double calculateCost(int inputTokens, int outputTokens, String model) {
        double inputCost = (inputTokens / 1000.0) * getCostPer1kTokens(model, false);
        double outputCost = (outputTokens / 1000.0) * getCostPer1kTokens(model, true);
        return inputCost + outputCost;
    }
}
