# ADR-004: AI Gateway Design

**Status:** Accepted  
**Date:** 2026-07-07  
**Deciders:** SmartCampus Architecture Team

## Context

SmartCampus needs AI capabilities (summarization, classification, semantic search, analytics) exposed through a unified API without coupling directly to specific LLM providers.

## Decision

We design an **AI Gateway** that abstracts LLM provider details and provides a consistent interface for AI operations.

### Architecture

```
┌─────────────────────────────────────────────────┐
│                  AI Gateway                      │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐│
│  │ Semantic  │ │ Text Gen │ │  Classification  ││
│  │ Search    │ │          │ │                  ││
│  └──────────┘ └──────────┘ └──────────────────┘│
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐│
│  │Analytics  │ │Anomaly   │ │  NLP Pipeline    ││
│  │ Engine    │ │Detection │ │                  ││
│  └──────────┘ └──────────┘ └──────────────────┘│
├─────────────────────────────────────────────────┤
│              Provider Adapters                   │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐│
│  │ OpenAI   │ │ Local    │ │  Custom Models   ││
│  │ Adapter  │ │ Adapter  │ │  Adapter         ││
│  └──────────┘ └──────────┘ └──────────────────┘│
└─────────────────────────────────────────────────┘
```

### Provider Abstraction

```java
public interface AIProvider {
    TextResponse generateText(TextRequest request);
    EmbeddingResponse embed(EmbeddingRequest request);
    ClassificationResponse classify(ClassificationRequest request);
}

// Provider selection via configuration
@Configuration
public class AIConfig {
    @Bean
    public AIProvider aiProvider(@Value("${ai.provider}") String provider) {
        return switch (provider) {
            case "openai" -> new OpenAIProvider(apiKey);
            case "local" -> new LocalModelProvider(modelPath);
            default -> new OpenAIProvider(apiKey);
        };
    }
}
```

### Caching Strategy

- Embeddings cached with TTL (24h)
- Classification results cached per input hash
- Generation results NOT cached (non-deterministic)

### Rate Limiting

- Per-user: 100 requests/hour for text generation
- Per-user: 500 requests/hour for embeddings
- Global: Provider-specific limits enforced

## Consequences

### Positive
- Provider-agnostic AI features
- Easy to switch or add providers
- Centralized cost monitoring
- Consistent rate limiting

### Negative
- Additional abstraction layer
- Provider-specific features may not map cleanly
- Need to handle provider outages gracefully

## Supported Operations

| Operation | Description | Providers |
|-----------|-------------|-----------|
| `summarize` | Text summarization | OpenAI, Local |
| `classify` | Document classification | OpenAI, Local |
| `embed` | Text embedding | OpenAI, Local |
| `query` | Natural language Q&A | OpenAI, Local |
| `analyze` | Structured data analysis | Custom |
| `detectAnomalies` | Anomaly detection in metrics | Custom |

## References

- [SmartCampus AI Platform](../../AI_PLATFORM.md)
- [LLM Gateway Patterns - Microsoft](https://learn.microsoft.com/en-us/azure/architecture/patterns/gateway-aggregation)
