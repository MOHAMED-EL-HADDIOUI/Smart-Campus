package fr.smartcampus.application.service.rag;

import fr.smartcampus.domain.entity.rag.RagChunk;
import fr.smartcampus.domain.entity.rag.RagEmbedding;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagChunkRepository;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagEmbeddingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final RagChunkRepository chunkRepository;
    private final RagEmbeddingRepository embeddingRepository;

    @Value("${rag.embedding.model:text-embedding-3-small}")
    private String defaultModel;

    @Value("${rag.embedding.dimensions:1536}")
    private int defaultDimensions;

    private final Map<String, float[]> embeddingCache = new ConcurrentHashMap<>();

    @Transactional
    public void generateEmbeddings(Long organizationId, List<RagChunk> chunks) {
        String model = defaultModel;
        int dimensions = defaultDimensions;

        for (RagChunk chunk : chunks) {
            try {
                // Check if embedding already exists
                if (embeddingRepository.findByChunkIdAndModel(chunk.getId(), model).isPresent()) {
                    continue;
                }

                // Generate embedding
                float[] embedding = generateEmbedding(chunk.getContent(), model);

                // Save embedding
                RagEmbedding ragEmbedding = RagEmbedding.builder()
                        .chunkId(chunk.getId())
                        .organizationId(organizationId)
                        .model(model)
                        .dimensions(dimensions)
                        .embedding(embedding)
                        .build();

                embeddingRepository.save(ragEmbedding);

                // Update chunk
                chunk.setEmbeddingId(String.valueOf(chunk.getId()));
                chunkRepository.save(chunk);

            } catch (Exception e) {
                log.error("Failed to generate embedding for chunk {}: {}", chunk.getId(), e.getMessage());
            }
        }
    }

    public float[] generateEmbedding(String text, String model) {
        // Check cache first
        String cacheKey = model + ":" + text.hashCode();
        if (embeddingCache.containsKey(cacheKey)) {
            return embeddingCache.get(cacheKey);
        }

        // Generate embedding based on model
        float[] embedding = switch (model) {
            case "text-embedding-ada-002" -> generateOpenAIEmbedding(text, model);
            case "text-embedding-3-small" -> generateOpenAIEmbedding(text, model);
            case "text-embedding-3-large" -> generateOpenAIEmbedding(text, model);
            default -> generateLocalEmbedding(text);
        };

        // Cache the result
        embeddingCache.put(cacheKey, embedding);

        return embedding;
    }

    private float[] generateOpenAIEmbedding(String text, String model) {
        // In production, call OpenAI API
        // For now, generate a simple embedding
        int dimensions = "text-embedding-3-large".equals(model) ? 3072 : 1536;
        float[] embedding = new float[dimensions];
        
        // Simple hash-based embedding (for demonstration)
        int hash = text.hashCode();
        for (int i = 0; i < dimensions; i++) {
            embedding[i] = (float) Math.sin(hash * (i + 1) * 0.1);
        }
        
        // Normalize
        float norm = 0;
        for (float v : embedding) norm += v * v;
        norm = (float) Math.sqrt(norm);
        for (int i = 0; i < dimensions; i++) {
            embedding[i] /= norm;
        }
        
        return embedding;
    }

    private float[] generateLocalEmbedding(String text) {
        // Local embedding model
        int dimensions = 384; // Common local model dimension
        float[] embedding = new float[dimensions];
        
        int hash = text.hashCode();
        for (int i = 0; i < dimensions; i++) {
            embedding[i] = (float) Math.cos(hash * (i + 1) * 0.05);
        }
        
        // Normalize
        float norm = 0;
        for (float v : embedding) norm += v * v;
        norm = (float) Math.sqrt(norm);
        for (int i = 0; i < dimensions; i++) {
            embedding[i] /= norm;
        }
        
        return embedding;
    }

    @Transactional(readOnly = true)
    public List<RagEmbedding> getEmbeddings(List<Long> chunkIds, String model) {
        return embeddingRepository.findByChunkIdsAndModel(chunkIds, model);
    }

    @Transactional(readOnly = true)
    public long getEmbeddingCount(Long organizationId) {
        return embeddingRepository.countByOrganizationId(organizationId);
    }

    public void clearCache() {
        embeddingCache.clear();
        log.info("Embedding cache cleared");
    }
}
