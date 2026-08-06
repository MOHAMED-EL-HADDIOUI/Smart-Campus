package fr.smartcampus.infrastructure.ai;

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

/**
 * Real embedding service using OpenAI API for vector generation.
 */
@Service("aiEmbeddingService")
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final RagChunkRepository chunkRepository;
    private final RagEmbeddingRepository embeddingRepository;
    private final AiProvider aiProvider;

    @Value("${ai.embedding.model:text-embedding-3-small}")
    private String defaultModel;

    @Value("${ai.embedding.dimensions:1536}")
    private int defaultDimensions;

    private final Map<String, List<Float>> embeddingCache = new ConcurrentHashMap<>();

    @Transactional
    public void generateEmbeddings(Long organizationId, List<RagChunk> chunks) {
        String model = defaultModel;
        int dimensions = defaultDimensions;

        // Process in batches of 20 to avoid API limits
        int batchSize = 20;
        for (int i = 0; i < chunks.size(); i += batchSize) {
            int end = Math.min(i + batchSize, chunks.size());
            List<RagChunk> batch = chunks.subList(i, end);

            List<String> texts = batch.stream()
                    .map(RagChunk::getContent)
                    .toList();

            try {
                // Generate embeddings for batch
                List<List<Float>> embeddings = generateEmbeddingsBatch(texts, model);

                // Save each embedding
                for (int j = 0; j < batch.size(); j++) {
                    RagChunk chunk = batch.get(j);
                    List<Float> embedding = embeddings.get(j);

                    // Check if embedding already exists
                    if (embeddingRepository.findByChunkIdAndModel(chunk.getId(), model).isPresent()) {
                        continue;
                    }

                    float[] embeddingArray = new float[embedding.size()];
                    for (int k = 0; k < embedding.size(); k++) {
                        embeddingArray[k] = embedding.get(k);
                    }

                    RagEmbedding ragEmbedding = RagEmbedding.builder()
                            .chunkId(chunk.getId())
                            .organizationId(organizationId)
                            .model(model)
                            .dimensions(dimensions)
                            .embedding(embeddingArray)
                            .build();

                    embeddingRepository.save(ragEmbedding);

                    // Update chunk
                    chunk.setEmbeddingId(String.valueOf(chunk.getId()));
                    chunkRepository.save(chunk);
                }

                log.info("Generated embeddings for batch {}/{}", end, chunks.size());

            } catch (Exception e) {
                log.error("Failed to generate embeddings for batch: {}", e.getMessage());
                // Continue with next batch instead of failing completely
            }
        }
    }

    public List<Float> generateEmbedding(String text, String model) {
        String embeddingModel = model != null ? model : defaultModel;

        // Check cache first
        String cacheKey = embeddingModel + ":" + text.hashCode();
        if (embeddingCache.containsKey(cacheKey)) {
            return embeddingCache.get(cacheKey);
        }

        // Generate embedding via OpenAI API
        List<Float> embedding = aiProvider.embed(text, embeddingModel).join();

        // Cache the result
        embeddingCache.put(cacheKey, embedding);

        return embedding;
    }

    private List<List<Float>> generateEmbeddingsBatch(List<String> texts, String model) {
        // For batch embedding, we call the API for each text
        // In production, OpenAI supports batch embedding - implement that here
        List<List<Float>> results = new ArrayList<>();
        for (String text : texts) {
            try {
                List<Float> embedding = aiProvider.embed(text, model).join();
                results.add(embedding);
            } catch (Exception e) {
                log.error("Failed to generate embedding for text: {}", e.getMessage());
                // Return zero vector as fallback
                results.add(new ArrayList<>());
            }
        }
        return results;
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
