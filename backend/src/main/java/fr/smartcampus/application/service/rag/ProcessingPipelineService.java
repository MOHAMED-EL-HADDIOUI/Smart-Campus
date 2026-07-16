package fr.smartcampus.application.service.rag;

import fr.smartcampus.domain.entity.rag.RagChunk;
import fr.smartcampus.domain.entity.rag.RagDocument;
import fr.smartcampus.domain.entity.rag.RagProcessingJob;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagChunkRepository;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagDocumentRepository;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagProcessingJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessingPipelineService {

    private final RagDocumentRepository documentRepository;
    private final RagChunkRepository chunkRepository;
    private final RagProcessingJobRepository jobRepository;
    private final EmbeddingService embeddingService;

    private static final int CHUNK_SIZE = 1000;
    private static final int CHUNK_OVERLAP = 200;

    @Async
    public void queueProcessing(Long documentId) {
        RagProcessingJob job = RagProcessingJob.builder()
                .organizationId(documentRepository.findById(documentId)
                        .map(RagDocument::getOrganizationId)
                        .orElse(0L))
                .documentId(documentId)
                .jobType(RagProcessingJob.TYPE_TEXT_EXTRACTION)
                .build();
        
        job.start();
        RagProcessingJob savedJob = jobRepository.save(job);
        
        try {
            processDocument(documentId, savedJob.getId());
        } catch (Exception e) {
            log.error("Processing failed for document {}: {}", documentId, e.getMessage());
            savedJob.fail(e.getMessage());
            jobRepository.save(savedJob);
        }
    }

    @Transactional
    public void processDocument(Long documentId, Long jobId) {
        RagDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        RagProcessingJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        try {
            // Step 1: Update document status
            document.setStatus(RagDocument.STATUS_PROCESSING);
            documentRepository.save(document);

            // Step 2: Extract text
            String text = extractText(document);
            job.setProgress(20);
            jobRepository.save(job);

            // Step 3: Chunk text
            List<RagChunk> chunks = chunkText(document, text);
            job.setProgress(50);
            jobRepository.save(job);

            // Step 4: Generate embeddings
            embeddingService.generateEmbeddings(document.getOrganizationId(), chunks);
            job.setProgress(80);
            jobRepository.save(job);

            // Step 5: Update document
            document.setStatus(RagDocument.STATUS_INDEXED);
            document.setChunkCount(chunks.size());
            document.setEmbeddingCount(chunks.size());
            document.setProcessedAt(java.time.LocalDateTime.now());
            documentRepository.save(document);

            // Complete job
            job.complete();
            jobRepository.save(job);

            log.info("Document {} processed successfully: {} chunks", documentId, chunks.size());

        } catch (Exception e) {
            document.setStatus(RagDocument.STATUS_FAILED);
            documentRepository.save(document);
            throw e;
        }
    }

    private String extractText(RagDocument document) {
        // Simplified text extraction - in production, use Apache Tika
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(document.getStoragePath());
            if (java.nio.file.Files.exists(path)) {
                return java.nio.file.Files.readString(path, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            log.warn("Could not extract text from document {}: {}", document.getId(), e.getMessage());
        }
        return "Sample text content for document: " + document.getName();
    }

    private List<RagChunk> chunkText(RagDocument document, String text) {
        List<RagChunk> chunks = new ArrayList<>();
        
        if (text == null || text.isEmpty()) {
            return chunks;
        }

        int start = 0;
        int chunkIndex = 0;

        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            
            // Try to break at sentence or word boundary
            if (end < text.length()) {
                int lastSpace = text.lastIndexOf(' ', end);
                int lastPeriod = text.lastIndexOf('.', end);
                if (lastPeriod > start + CHUNK_SIZE / 2) {
                    end = lastPeriod + 1;
                } else if (lastSpace > start + CHUNK_SIZE / 2) {
                    end = lastSpace;
                }
            }

            String chunkContent = text.substring(start, end).trim();
            
            if (!chunkContent.isEmpty()) {
                String contentHash = computeHash(chunkContent);
                
                RagChunk chunk = RagChunk.builder()
                        .documentId(document.getId())
                        .organizationId(document.getOrganizationId())
                        .chunkIndex(chunkIndex)
                        .content(chunkContent)
                        .contentHash(contentHash)
                        .tokenCount(chunkContent.split("\\s+").length)
                        .build();
                
                chunks.add(chunk);
                chunkIndex++;
            }

            start = end - CHUNK_OVERLAP;
            if (start >= text.length()) break;
        }

        return chunkRepository.saveAll(chunks);
    }

    private String computeHash(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return String.valueOf(content.hashCode());
        }
    }
}
