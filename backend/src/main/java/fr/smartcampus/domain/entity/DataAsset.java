package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "data_assets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE data_assets SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class DataAsset extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DataAssetType type;

    @Column(columnDefinition = "TEXT")
    private String schemaJson;

    @Column(name = "owner", length = 100)
    private String owner;

    @Column(length = 500)
    private String tags;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private DataClassification classification = DataClassification.INTERNAL;

    @Column(name = "source_system", length = 100)
    private String sourceSystem;

    @Column(name = "row_count")
    @Builder.Default
    private Long rowCount = 0L;

    @Column(name = "last_refreshed_at")
    private java.time.LocalDateTime lastRefreshedAt;

    public enum DataAssetType {
        TABLE, VIEW, API, FILE
    }

    public enum DataClassification {
        PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED
    }
}
