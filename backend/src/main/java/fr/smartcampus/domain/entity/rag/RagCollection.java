package fr.smartcampus.domain.entity.rag;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "rag_collections")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE rag_collections SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class RagCollection extends BaseEntity {

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String visibility = "private";

    @Column(name = "document_count")
    @Builder.Default
    private Integer documentCount = 0;

    @Column(name = "total_size")
    @Builder.Default
    private Long totalSize = 0L;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_by")
    private Long createdBy;

    // Visibility constants
    public static final String VISIBILITY_PRIVATE = "private";
    public static final String VISIBILITY_ORGANIZATION = "organization";
    public static final String VISIBILITY_PUBLIC = "public";

    public boolean isPrivate() {
        return VISIBILITY_PRIVATE.equals(visibility);
    }

    public boolean isOrganizationVisible() {
        return VISIBILITY_ORGANIZATION.equals(visibility);
    }
}
