package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "ai_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE ai_documents SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Document extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "knowledge_base_id", nullable = false)
    private Long knowledgeBaseId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String embedding;

    @Column(columnDefinition = "TEXT")
    private String metadata;

    @Column(length = 100)
    private String source;

    @Column(length = 50)
    private String sourceType;

    @Column(name = "chunk_index")
    @Builder.Default
    private Integer chunkIndex = 0;

    @Column(name = "total_chunks")
    @Builder.Default
    private Integer totalChunks = 1;

    @Column(name = "token_count")
    @Builder.Default
    private Integer tokenCount = 0;

    @Column(name = "is_indexed")
    @Builder.Default
    private Boolean isIndexed = false;
}
