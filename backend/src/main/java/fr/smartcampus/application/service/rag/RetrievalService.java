package fr.smartcampus.application.service.rag;

import fr.smartcampus.domain.entity.rag.RagChunk;
import fr.smartcampus.domain.entity.rag.RagDocument;
import fr.smartcampus.domain.entity.rag.RagEmbedding;
import fr.smartcampus.domain.entity.rag.RagSearchLog;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagChunkRepository;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagDocumentRepository;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagEmbeddingRepository;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagSearchLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Hybrid retrieval service combining semantic search, BM25 keyword search,
 * metadata filtering, and reranking for enterprise-grade RAG.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RetrievalService {

    private final RagDocumentRepository documentRepository;
    private final RagChunkRepository chunkRepository;
    private final RagEmbeddingRepository embeddingRepository;
    private final RagSearchLogRepository searchLogRepository;
    private final EmbeddingService embeddingService;

    private static final int DEFAULT_TOP_K = 10;
    private static final double SEMANTIC_WEIGHT = 0.7;
    private static final double BM25_WEIGHT = 0.3;
    private static final double BM25_K1 = 1.5;
    private static final double BM25_B = 0.75;

    /**
     * Perform hybrid search combining semantic and keyword-based retrieval.
     */
    @Transactional
    public RetrievalResult hybridSearch(Long organizationId, String query,
                                         Map<String, Object> filters, int topK) {
        long startTime = System.currentTimeMillis();

        // Generate query embedding for semantic search
        float[] queryEmbedding = embeddingService.generateEmbedding(query, "text-embedding-3-small");

        // Semantic search using cosine similarity
        List<ScoredChunk> semanticResults = semanticSearch(organizationId, queryEmbedding, topK * 2);

        // BM25 keyword search
        List<ScoredChunk> bm25Results = bm25Search(organizationId, query, topK * 2);

        // Combine and rerank results
        List<ScoredChunk> combinedResults = combineAndRerank(semanticResults, bm25Results, topK);

        // Apply metadata filters (tenant isolation)
        if (filters != null && !filters.isEmpty()) {
            combinedResults = applyFilters(combinedResults, filters, organizationId);
        }

        // Ensure tenant isolation - all results must belong to the organization
        combinedResults = combinedResults.stream()
                .filter(r -> r.chunk().getOrganizationId().equals(organizationId))
                .collect(Collectors.toList());

        // Get top K results
        List<ScoredChunk> topResults = combinedResults.stream()
                .limit(topK)
                .collect(Collectors.toList());

        long latencyMs = System.currentTimeMillis() - startTime;

        // Log search for analytics
        RagSearchLog searchLog = RagSearchLog.builder()
                .organizationId(organizationId)
                .query(query)
                .resultsCount(topResults.size())
                .latencyMs((int) latencyMs)
                .filters(filters)
                .build();
        searchLogRepository.save(searchLog);

        // Build response with source attribution
        List<RetrievalResult.Source> sources = topResults.stream()
                .map(this::toSource)
                .collect(Collectors.toList());

        return RetrievalResult.builder()
                .query(query)
                .sources(sources)
                .totalResults(sources.size())
                .latencyMs(latencyMs)
                .build();
    }

    /**
     * Semantic search using cosine similarity on embeddings.
     */
    private List<ScoredChunk> semanticSearch(Long organizationId, float[] queryEmbedding, int limit) {
        List<RagEmbedding> embeddings = embeddingRepository.findByOrganizationId(organizationId);

        List<ScoredChunk> results = new ArrayList<>();

        for (RagEmbedding embedding : embeddings) {
            double similarity = cosineSimilarity(queryEmbedding, embedding.getEmbedding());
            RagChunk chunk = chunkRepository.findById(embedding.getChunkId()).orElse(null);
            if (chunk != null) {
                results.add(new ScoredChunk(chunk, similarity * SEMANTIC_WEIGHT, "semantic"));
            }
        }

        return results.stream()
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * BM25 keyword search with IDF weighting.
     */
    private List<ScoredChunk> bm25Search(Long organizationId, String query, int limit) {
        List<RagChunk> chunks = chunkRepository.findByOrganizationId(organizationId);
        List<ScoredChunk> results = new ArrayList<>();

        String[] queryTerms = query.toLowerCase().split("\\s+");
        int totalChunks = chunks.size();

        // Calculate document frequency for each term
        Map<String, Integer> docFreq = new HashMap<>();
        for (String term : queryTerms) {
            int count = 0;
            for (RagChunk chunk : chunks) {
                if (chunk.getContent().toLowerCase().contains(term)) {
                    count++;
                }
            }
            docFreq.put(term, count);
        }

        // Calculate average document length
        double avgDocLength = chunks.stream()
                .mapToInt(c -> c.getContent().split("\\s+").length)
                .average()
                .orElse(1.0);

        // Score each chunk using BM25
        for (RagChunk chunk : chunks) {
            String content = chunk.getContent().toLowerCase();
            String[] docTerms = content.split("\\s+");
            int docLength = docTerms.length;

            double score = 0;
            for (String term : queryTerms) {
                int termFreq = 0;
                for (String docTerm : docTerms) {
                    if (docTerm.equals(term)) {
                        termFreq++;
                    }
                }

                int df = docFreq.getOrDefault(term, 0);
                double idf = Math.log((totalChunks - df + 0.5) / (df + 0.5) + 1.0);

                double tf = (termFreq * (BM25_K1 + 1)) /
                        (termFreq + BM25_K1 * (1 - BM25_B + BM25_B * docLength / avgDocLength));

                score += idf * tf;
            }

            if (score > 0) {
                results.add(new ScoredChunk(chunk, score * BM25_WEIGHT, "bm25"));
            }
        }

        return results.stream()
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Combine semantic and BM25 results with score normalization.
     */
    private List<ScoredChunk> combineAndRerank(List<ScoredChunk> semanticResults,
                                                 List<ScoredChunk> bm25Results, int limit) {
        Map<Long, ScoredChunk> combined = new LinkedHashMap<>();

        // Normalize and add semantic results
        double maxSemantic = semanticResults.stream()
                .mapToDouble(ScoredChunk::score)
                .max()
                .orElse(1.0);

        for (ScoredChunk result : semanticResults) {
            double normalizedScore = result.score() / maxSemantic;
            combined.put(result.chunk().getId(),
                    new ScoredChunk(result.chunk(), normalizedScore, "semantic"));
        }

        // Normalize and merge BM25 results
        double maxBm25 = bm25Results.stream()
                .mapToDouble(ScoredChunk::score)
                .max()
                .orElse(1.0);

        for (ScoredChunk result : bm25Results) {
            double normalizedScore = result.score() / maxBm25;
            combined.merge(result.chunk().getId(),
                    new ScoredChunk(result.chunk(), normalizedScore, "bm25"),
                    (existing, newResult) -> new ScoredChunk(
                            existing.chunk(),
                            existing.score() + newResult.score(),
                            "hybrid"));
        }

        return combined.values().stream()
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Apply metadata filters to results.
     */
    private List<ScoredChunk> applyFilters(List<ScoredChunk> results,
                                            Map<String, Object> filters,
                                            Long organizationId) {
        return results.stream()
                .filter(result -> {
                    // Always enforce tenant isolation
                    if (!result.chunk().getOrganizationId().equals(organizationId)) {
                        return false;
                    }

                    // Apply additional filters
                    for (Map.Entry<String, Object> filter : filters.entrySet()) {
                        String key = filter.getKey();
                        Object value = filter.getValue();

                        // Check chunk metadata
                        if (result.chunk().getMetadata() != null &&
                            result.chunk().getMetadata().containsKey(key)) {
                            Object chunkValue = result.chunk().getMetadata().get(key);
                            if (!chunkValue.toString().equals(value.toString())) {
                                return false;
                            }
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * Calculate cosine similarity between two vectors.
     */
    private double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) {
            return 0;
        }

        double dotProduct = 0;
        double normA = 0;
        double normB = 0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) {
            return 0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * Convert scored chunk to source for response.
     */
    private RetrievalResult.Source toSource(ScoredChunk scoredChunk) {
        RagChunk chunk = scoredChunk.chunk();
        RagDocument document = documentRepository.findById(chunk.getDocumentId()).orElse(null);

        return RetrievalResult.Source.builder()
                .chunkId(chunk.getId())
                .content(chunk.getContent())
                .score(scoredChunk.score())
                .documentId(chunk.getDocumentId())
                .documentName(document != null ? document.getName() : "Unknown")
                .documentMimeType(document != null ? document.getMimeType() : "unknown")
                .metadata(chunk.getMetadata())
                .build();
    }

    @Transactional(readOnly = true)
    public Double getAverageLatency(Long organizationId) {
        return searchLogRepository.getAverageLatency(organizationId);
    }

    @Transactional(readOnly = true)
    public long getSearchCount(Long organizationId) {
        return searchLogRepository.countByOrganizationId(organizationId);
    }

    public record ScoredChunk(RagChunk chunk, double score, String type) {}

    @lombok.Builder
    @lombok.Data
    public static class RetrievalResult {
        private String query;
        private List<Source> sources;
        private int totalResults;
        private long latencyMs;

        @lombok.Builder
        @lombok.Data
        public static class Source {
            private Long chunkId;
            private String content;
            private double score;
            private Long documentId;
            private String documentName;
            private String documentMimeType;
            private Map<String, Object> metadata;
        }
    }
}
