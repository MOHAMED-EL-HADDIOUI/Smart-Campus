package fr.smartcampus.application.service.rag;

import fr.smartcampus.domain.entity.rag.RagDocument;
import fr.smartcampus.infrastructure.persistence.repository.rag.RagDocumentRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentService {

    private final RagDocumentRepository documentRepository;
    private final ProcessingPipelineService processingPipeline;

    private static final List<String> ALLOWED_TYPES = List.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/csv",
            "text/plain",
            "text/markdown",
            "text/html"
    );

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB

    public RagDocument uploadDocument(Long organizationId, Long collectionId,
                                       MultipartFile file, Long userId) throws IOException {
        // Validate file
        validateFile(file);

        // Generate storage path
        String storagePath = generateStoragePath(organizationId, file.getOriginalFilename());

        // Save file to storage
        Path path = Paths.get(storagePath);
        Files.createDirectories(path.getParent());
        file.transferTo(path.toFile());

        // Create document record
        RagDocument document = RagDocument.builder()
                .organizationId(organizationId)
                .collectionId(collectionId)
                .name(extractName(file.getOriginalFilename()))
                .originalName(file.getOriginalFilename())
                .mimeType(file.getContentType())
                .fileSize(file.getSize())
                .storagePath(storagePath)
                .status(RagDocument.STATUS_PENDING)
                .uploadedBy(userId)
                .build();

        RagDocument saved = documentRepository.save(document);

        // Queue processing
        processingPipeline.queueProcessing(saved.getId());

        log.info("Document uploaded: {} (org={})", saved.getName(), organizationId);
        return saved;
    }

    @Transactional(readOnly = true)
    public RagDocument getDocument(Long organizationId, Long documentId) {
        return documentRepository.findByOrganizationIdAndId(organizationId, documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));
    }

    @Transactional(readOnly = true)
    public Page<RagDocument> getDocuments(Long organizationId, Pageable pageable) {
        return documentRepository.findByOrganizationId(organizationId, pageable);
    }

    @Transactional(readOnly = true)
    public List<RagDocument> getDocumentsByCollection(Long organizationId, Long collectionId) {
        return documentRepository.findByOrganizationIdAndCollectionId(organizationId, collectionId);
    }

    @Transactional(readOnly = true)
    public List<RagDocument> searchDocuments(Long organizationId, String query) {
        return documentRepository.searchByName(organizationId, query);
    }

    @Transactional(readOnly = true)
    public List<RagDocument> getDocumentsByTag(Long organizationId, String tag) {
        return documentRepository.findByTag(organizationId, tag);
    }

    public RagDocument updateDocument(Long organizationId, Long documentId, String name, String[] tags) {
        RagDocument document = getDocument(organizationId, documentId);
        
        if (name != null) {
            document.setName(name);
        }
        if (tags != null) {
            document.setTags(tags);
        }
        
        document.incrementVersion();
        return documentRepository.save(document);
    }

    public void deleteDocument(Long organizationId, Long documentId) {
        RagDocument document = getDocument(organizationId, documentId);
        document.setStatus(RagDocument.STATUS_DELETED);
        document.setDeletedAt(LocalDateTime.now());
        documentRepository.save(document);
        
        log.info("Document deleted: {} (org={})", documentId, organizationId);
    }

    @Transactional(readOnly = true)
    public long getDocumentCount(Long organizationId) {
        return documentRepository.countByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public long getTotalSize(Long organizationId) {
        Long size = documentRepository.getTotalSizeByOrganizationId(organizationId);
        return size != null ? size : 0L;
    }

    @Transactional(readOnly = true)
    public List<RagDocument> getExpiredDocuments() {
        return documentRepository.findExpiredDocuments();
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("File size exceeds maximum limit of 50MB");
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new BadRequestException("File type not supported: " + file.getContentType());
        }
    }

    private String generateStoragePath(Long organizationId, String filename) {
        String extension = "";
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0) {
            extension = filename.substring(lastDot);
        }
        return String.format("uploads/%d/%s%s", 
                organizationId, UUID.randomUUID(), extension);
    }

    private String extractName(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0) {
            return filename.substring(0, lastDot);
        }
        return filename;
    }
}
