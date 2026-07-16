package fr.smartcampus.domain.entity.rag;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rag_embeddings", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"chunk_id", "model"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RagEmbedding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chunk_id", nullable = false)
    private Long chunkId;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(name = "model_version", length = 50)
    private String modelVersion;

    @Column(nullable = false)
    private Integer dimensions;

    @Column(name = "embedding", columnDefinition = "vector(1536)")
    private float[] embedding;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // Model constants
    public static final String MODEL_OPENAI_ADA = "text-embedding-ada-002";
    public static final String MODEL_OPENAI_3_SMALL = "text-embedding-3-small";
    public static final String MODEL_OPENAI_3_LARGE = "text-embedding-3-large";
    public static final String MODEL_COHERE = "embed-english-v3.0";
    public static final String MODEL_LOCAL = "local-model";

    public static final int DIMENSIONS_ADA = 1536;
    public static final int DIMENSIONS_3_SMALL = 1536;
    public static final int DIMENSIONS_3_LARGE = 3072;
}
