package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AIExecutionLog;
import fr.smartcampus.domain.entity.Document;
import fr.smartcampus.domain.entity.KnowledgeBase;
import fr.smartcampus.infrastructure.ai.AIGateway;
import fr.smartcampus.infrastructure.ai.LLMProvider;
import fr.smartcampus.infrastructure.persistence.repository.AIExecutionLogRepository;
import fr.smartcampus.infrastructure.persistence.repository.DocumentRepository;
import fr.smartcampus.infrastructure.persistence.repository.KnowledgeBaseRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

// FIXME(AI-002): Embeddings are stored as stringified float arrays in a TEXT column.
//  Migrate to pgvector type for proper indexed ANN search:
//  1. CREATE EXTENSION vector;
//  2. ALTER TABLE ai_documents ADD COLUMN embedding_vector vector(1536);
//  3. CREATE INDEX ON ai_documents USING ivfflat (embedding_vector vector_cosine_ops);
//  4. Update Java code to store/query via pgvector JDBC type.
//  Current approach loads ALL documents and computes cosine similarity in-memory (O(n)).

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RAGService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;
    private final DocumentRepository documentRepository;
    private final AIExecutionLogRepository executionLogRepository;
    private final AIGateway aiGateway;

    // --- Knowledge Base Management ---

    public KnowledgeBase createKnowledgeBase(KnowledgeBase kb) {
        KnowledgeBase saved = knowledgeBaseRepository.save(kb);
        log.info("Created knowledge base: {} (model={})", saved.getName(), saved.getEmbeddingModel());
        return saved;
    }

    @Transactional(readOnly = true)
    public KnowledgeBase getKnowledgeBase(Long id) {
        return knowledgeBaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Knowledge base not found: " + id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<KnowledgeBase> listKnowledgeBases(Long tenantId, Pageable pageable) {
        Page<KnowledgeBase> page = knowledgeBaseRepository.findByTenantId(tenantId, pageable);
        return PaginatedResponse.of(page);
    }

    public KnowledgeBase updateKnowledgeBase(Long id, KnowledgeBase updates) {
        KnowledgeBase kb = getKnowledgeBase(id);
        if (updates.getName() != null) kb.setName(updates.getName());
        if (updates.getDescription() != null) kb.setDescription(updates.getDescription());
        if (updates.getEmbeddingModel() != null) kb.setEmbeddingModel(updates.getEmbeddingModel());
        if (updates.getChunkSize() != null) kb.setChunkSize(updates.getChunkSize());
        if (updates.getChunkOverlap() != null) kb.setChunkOverlap(updates.getChunkOverlap());
        return knowledgeBaseRepository.save(kb);
    }

    public void deleteKnowledgeBase(Long id) {
        KnowledgeBase kb = getKnowledgeBase(id);
        documentRepository.deleteByKnowledgeBaseId(id);
        kb.softDelete();
        knowledgeBaseRepository.save(kb);
        log.info("Soft-deleted knowledge base: {}", id);
    }

    // --- Document Ingestion ---

    public List<Document> ingestDocument(Long knowledgeBaseId, String title, String content,
                                         String source, String sourceType, Map<String, Object> metadata) {
        KnowledgeBase kb = getKnowledgeBase(knowledgeBaseId);
        List<Document> chunks = chunkDocument(content, kb.getChunkSize(), kb.getChunkOverlap());

        List<Document> savedDocs = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            chunk.setKnowledgeBaseId(knowledgeBaseId);
            chunk.setTitle(title);
            chunk.setSource(source);
            chunk.setSourceType(sourceType);
            chunk.setChunkIndex(i);
            chunk.setTotalChunks(chunks.size());
            chunk.setMetadata(metadata != null ? metadata.toString() : null);

            try {
                LLMProvider.EmbeddingResponse embedding = aiGateway.embed(kb.getEmbeddingModel(), chunk.getContent());
                chunk.setEmbedding(Arrays.toString(embedding.embedding()));
                chunk.setIsIndexed(true);
                chunk.setTokenCount(chunk.getContent().split("\\s+").length);
            } catch (Exception e) {
                log.error("Failed to generate embedding for chunk {}: {}", i, e.getMessage());
                chunk.setIsIndexed(false);
            }

            savedDocs.add(documentRepository.save(chunk));
        }

        kb.setDocumentCount(kb.getDocumentCount() + 1);
        knowledgeBaseRepository.save(kb);

        log.info("Ingested {} chunks for document '{}' in KB {}", chunks.size(), title, knowledgeBaseId);
        return savedDocs;
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Document> listDocuments(Long knowledgeBaseId, Pageable pageable) {
        Page<Document> page = documentRepository.findByKnowledgeBaseId(knowledgeBaseId, pageable);
        return PaginatedResponse.of(page);
    }

    public void deleteDocument(Long documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found: " + documentId));
        doc.softDelete();
        documentRepository.save(doc);
    }

    // --- Semantic Search ---

    @Transactional(readOnly = true)
    public List<Map<String, Object>> search(Long knowledgeBaseId, String query, int topK) {
        KnowledgeBase kb = getKnowledgeBase(knowledgeBaseId);

        LLMProvider.EmbeddingResponse queryEmbedding;
        try {
            queryEmbedding = aiGateway.embed(kb.getEmbeddingModel(), query);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate query embedding", e);
        }

        List<Document> indexedDocs = documentRepository.findByKnowledgeBaseIdAndIsIndexedTrue(knowledgeBaseId);

        List<Map<String, Object>> results = indexedDocs.stream()
                .map(doc -> {
                    double similarity = cosineSimilarity(queryEmbedding.embedding(), parseEmbedding(doc.getEmbedding()));
                    return Map.<String, Object>of(
                            "documentId", doc.getId(),
                            "title", doc.getTitle(),
                            "content", doc.getContent(),
                            "source", doc.getSource() != null ? doc.getSource() : "",
                            "score", similarity,
                            "chunkIndex", doc.getChunkIndex()
                    );
                })
                .filter(r -> (double) r.get("score") > 0.5)
                .sorted(Comparator.comparingDouble((Map<String, Object> r) -> (double) r.get("score")).reversed())
                .limit(topK)
                .collect(Collectors.toList());

        logExecution("RAG_SEARCH", knowledgeBaseId, "KnowledgeBase", query, results.size() + " results",
                kb.getEmbeddingModel(), kb.getEmbeddingModel(), 0, null, 0L, true, null, kb.getTenantId(), null);

        return results;
    }

    // --- RAG Query ---

    @Transactional(readOnly = true)
    public Map<String, Object> queryWithRAG(Long knowledgeBaseId, String query, Long userId) {
        long startTime = System.currentTimeMillis();
        List<Map<String, Object>> context = search(knowledgeBaseId, query, 5);

        StringBuilder contextBuilder = new StringBuilder();
        for (Map<String, Object> doc : context) {
            contextBuilder.append("---\nTitle: ").append(doc.get("title"))
                    .append("\nContent: ").append(doc.get("content"))
                    .append("\nSource: ").append(doc.get("source"))
                    .append("\nRelevance: ").append(String.format("%.2f", doc.get("score")))
                    .append("\n");
        }

        String systemPrompt = "You are a helpful assistant. Use the provided context to answer the user's question. " +
                "If the context doesn't contain enough information, say so clearly. " +
                "Always cite the source when possible.\n\nContext:\n" + contextBuilder;

        List<LLMProvider.Message> messages = List.of(
                LLMProvider.Message.system(systemPrompt),
                LLMProvider.Message.user(query)
        );

        try {
            LLMProvider.ChatResponse response = aiGateway.chat(messages);
            long latencyMs = System.currentTimeMillis() - startTime;

            return Map.of(
                    "answer", response.content(),
                    "sources", context,
                    "model", response.model(),
                    "tokensUsed", response.totalTokens(),
                    "latencyMs", latencyMs
            );
        } catch (Exception e) {
            throw new RuntimeException("RAG query failed", e);
        }
    }

    // --- Helpers ---

    private List<Document> chunkDocument(String content, int chunkSize, int chunkOverlap) {
        List<Document> chunks = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return chunks;
        }

        String[] words = content.split("\\s+");
        int start = 0;

        while (start < words.length) {
            int end = Math.min(start + chunkSize, words.length);
            String chunkText = String.join(" ", Arrays.copyOfRange(words, start, end));

            chunks.add(Document.builder()
                    .content(chunkText)
                    .tokenCount(end - start)
                    .build());

            start = end - chunkOverlap;
            if (start >= end) break;
        }

        return chunks;
    }

    private float[] parseEmbedding(String embeddingStr) {
        if (embeddingStr == null || embeddingStr.isBlank()) return new float[0];
        String cleaned = embeddingStr.replaceAll("[\\[\\]\\s]", "");
        String[] values = cleaned.split(",");
        float[] result = new float[values.length];
        for (int i = 0; i < values.length; i++) {
            try {
                result[i] = Float.parseFloat(values[i].trim());
            } catch (NumberFormatException e) {
                result[i] = 0f;
            }
        }
        return result;
    }

    private double cosineSimilarity(float[] a, float[] b) {
        if (a.length == 0 || b.length == 0 || a.length != b.length) return 0.0;

        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private void logExecution(String type, Long entityId, String entityType, String input,
                              String output, String provider, String model, int tokens,
                              Double cost, long latencyMs, boolean success, String error,
                              Long tenantId, Long userId) {
        AIExecutionLog logEntry = AIExecutionLog.builder()
                .executionType(type)
                .entityId(entityId)
                .entityType(entityType)
                .input(input)
                .output(output)
                .provider(provider)
                .model(model)
                .tokensUsed(tokens)
                .cost(cost)
                .latencyMs(latencyMs)
                .success(success)
                .errorMessage(error)
                .tenantId(tenantId)
                .userId(userId)
                .build();
        executionLogRepository.save(logEntry);
    }
}
