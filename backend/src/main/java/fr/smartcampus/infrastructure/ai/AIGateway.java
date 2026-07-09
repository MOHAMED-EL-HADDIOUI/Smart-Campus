package fr.smartcampus.infrastructure.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Flow;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Slf4j
public class AIGateway {

    private final Map<String, LLMProvider> providers = new ConcurrentHashMap<>();
    private final Map<String, ProviderStats> stats = new ConcurrentHashMap<>();

    private String defaultProvider = "openai";
    private int maxRetries = 3;

    public void registerProvider(LLMProvider provider) {
        providers.put(provider.getProviderName(), provider);
        stats.put(provider.getProviderName(), ProviderStats.builder().build());
        log.info("Registered LLM provider: {}", provider.getProviderName());
    }

    public void setDefaultProvider(String providerName) {
        if (!providers.containsKey(providerName)) {
            throw new IllegalArgumentException("Unknown provider: " + providerName);
        }
        this.defaultProvider = providerName;
    }

    public LLMProvider.ChatResponse chat(List<LLMProvider.Message> messages) {
        return chat(defaultProvider, messages);
    }

    public LLMProvider.ChatResponse chat(String providerName, List<LLMProvider.Message> messages) {
        LLMProvider provider = resolveProvider(providerName);
        return executeWithFallback(provider, p -> p.chat(messages));
    }

    public LLMProvider.ChatResponse complete(String prompt) {
        return complete(defaultProvider, prompt);
    }

    public LLMProvider.ChatResponse complete(String providerName, String prompt) {
        LLMProvider provider = resolveProvider(providerName);
        return executeWithFallback(provider, p -> p.complete(prompt));
    }

    public LLMProvider.EmbeddingResponse embed(String text) {
        return embed(defaultProvider, text);
    }

    public LLMProvider.EmbeddingResponse embed(String providerName, String text) {
        LLMProvider provider = resolveProvider(providerName);
        return executeWithFallback(provider, p -> p.embed(text));
    }

    public Flow.Publisher<LLMProvider.ChatChunk> stream(List<LLMProvider.Message> messages) {
        return stream(defaultProvider, messages);
    }

    public Flow.Publisher<LLMProvider.ChatChunk> stream(String providerName, List<LLMProvider.Message> messages) {
        LLMProvider provider = resolveProvider(providerName);
        return provider.stream(messages);
    }

    public List<String> getAvailableProviders() {
        return providers.values().stream()
                .filter(LLMProvider::isAvailable)
                .map(LLMProvider::getProviderName)
                .toList();
    }

    public Map<String, ProviderStats> getStats() {
        return Collections.unmodifiableMap(stats);
    }

    public Map<String, Object> getCostReport() {
        Map<String, Object> report = new LinkedHashMap<>();
        BigDecimal totalCost = BigDecimal.ZERO;
        long totalTokens = 0;

        for (Map.Entry<String, ProviderStats> entry : stats.entrySet()) {
            ProviderStats s = entry.getValue();
            Map<String, Object> providerReport = new LinkedHashMap<>();
            providerReport.put("totalRequests", s.getTotalRequests().get());
            providerReport.put("failedRequests", s.getFailedRequests().get());
            providerReport.put("totalTokens", s.getTotalTokens().get());
            providerReport.put("totalCost", s.getTotalCost());
            providerReport.put("failureRate", s.getFailureRate());
            report.put(entry.getKey(), providerReport);
            totalCost = totalCost.add(s.getTotalCost());
            totalTokens += s.getTotalTokens().get();
        }

        report.put("totalCost", totalCost);
        report.put("totalTokens", totalTokens);
        return report;
    }

    private LLMProvider resolveProvider(String providerName) {
        LLMProvider provider = providers.get(providerName);
        if (provider == null) {
            throw new IllegalArgumentException("Unknown provider: " + providerName);
        }
        return provider;
    }

    private <T> T executeWithFallback(LLMProvider primary, ProviderAction<T> action) {
        ProviderStats primaryStats = stats.get(primary.getProviderName());

        if (primaryStats != null && primaryStats.isRateLimited()) {
            log.warn("Provider {} is rate limited, trying fallback", primary.getProviderName());
            LLMProvider fallback = selectFallback(primary.getProviderName());
            if (fallback != null) {
                return executeSingle(fallback, action);
            }
        }

        Exception lastException = null;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return executeSingle(primary, action);
            } catch (Exception e) {
                lastException = e;
                log.warn("Provider {} failed (attempt {}/{}): {}",
                        primary.getProviderName(), attempt, maxRetries, e.getMessage());

                if (attempt < maxRetries) {
                    LLMProvider fallback = selectFallback(primary.getProviderName());
                    if (fallback != null) {
                        try {
                            return executeSingle(fallback, action);
                        } catch (Exception fallbackEx) {
                            log.warn("Fallback provider {} also failed: {}",
                                    fallback.getProviderName(), fallbackEx.getMessage());
                        }
                    }
                }
            }
        }
        throw new RuntimeException("All providers failed for request", lastException);
    }

    private <T> T executeSingle(LLMProvider provider, ProviderAction<T> action) {
        long startTime = System.currentTimeMillis();
        ProviderStats providerStats = stats.get(provider.getProviderName());

        try {
            T result = action.execute(provider);
            long elapsed = System.currentTimeMillis() - startTime;
            log.debug("Provider {} responded in {}ms", provider.getProviderName(), elapsed);

            if (providerStats != null && result instanceof LLMProvider.ChatResponse chatResp) {
                providerStats.recordSuccess(chatResp.totalTokens(), BigDecimal.valueOf(0.000002));
            } else if (providerStats != null && result instanceof LLMProvider.EmbeddingResponse) {
                providerStats.recordSuccess(1, BigDecimal.valueOf(0.000001));
            }

            return result;
        } catch (Exception e) {
            if (providerStats != null) {
                providerStats.recordFailure();
            }
            throw e;
        }
    }

    private LLMProvider excludeCurrent(String excludeName) {
        List<LLMProvider> available = providers.values().stream()
                .filter(p -> !p.getProviderName().equals(excludeName))
                .filter(LLMProvider::isAvailable)
                .toList();

        if (available.isEmpty()) {
            return null;
        }

        double totalWeight = available.size();
        int index = ThreadLocalRandom.current().nextInt(available.size());
        return available.get(index);
    }

    private LLMProvider selectFallback(String failedProviderName) {
        return excludeCurrent(failedProviderName);
    }

    @FunctionalInterface
    private interface ProviderAction<T> {
        T execute(LLMProvider provider);
    }
}
