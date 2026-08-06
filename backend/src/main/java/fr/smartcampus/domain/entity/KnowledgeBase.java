package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "ai_knowledge_bases")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE ai_knowledge_bases SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class KnowledgeBase extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "embedding_model", nullable = false, length = 100)
    @Builder.Default
    private String embeddingModel = "text-embedding-3-small";

    @Column(name = "chunk_size")
    @Builder.Default
    private Integer chunkSize = 1000;

    @Column(name = "chunk_overlap")
    @Builder.Default
    private Integer chunkOverlap = 200;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "document_count")
    @Builder.Default
    private Long documentCount = 0L;
}
