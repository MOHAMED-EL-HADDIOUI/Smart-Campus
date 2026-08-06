package fr.smartcampus.domain.entity.rag;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "rag_documents")
@AttributeOverride(name = "version", column = @Column(name = "version_lock"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE rag_documents SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class RagDocument extends BaseEntity {

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "collection_id")
    private Long collectionId;

    @Column(nullable = false, length = 500)
    private String name;

    @Column(name = "original_name", nullable = false, length = 500)
    private String originalName;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "storage_path", nullable = false, length = 1000)
    private String storagePath;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "pending";

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer docVersion = 1;

    @Column(length = 10)
    private String language;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(columnDefinition = "text[]")
    @Builder.Default
    private String[] tags = new String[0];

    @Column(name = "chunk_count")
    @Builder.Default
    private Integer chunkCount = 0;

    @Column(name = "embedding_count")
    @Builder.Default
    private Integer embeddingCount = 0;

    @Column(name = "uploaded_by")
    private Long uploadedBy;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Status constants
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_PROCESSING = "processing";
    public static final String STATUS_INDEXED = "indexed";
    public static final String STATUS_FAILED = "failed";
    public static final String STATUS_DELETED = "deleted";

    public boolean isProcessed() {
        return STATUS_INDEXED.equals(status);
    }

    public boolean isProcessing() {
        return STATUS_PROCESSING.equals(status);
    }

    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public void incrementVersion() {
        this.docVersion++;
    }
}
