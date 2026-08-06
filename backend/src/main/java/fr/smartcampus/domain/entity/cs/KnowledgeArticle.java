package fr.smartcampus.domain.entity.cs;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;

@Entity
@Table(name = "cs_knowledge_articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE cs_knowledge_articles SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class KnowledgeArticle extends BaseEntity {

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(columnDefinition = "text[]")
    @Builder.Default
    private String[] tags = new String[0];

    @Column(length = 10)
    @Builder.Default
    private String language = "en";

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "draft";

    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "helpful_count")
    @Builder.Default
    private Integer helpfulCount = 0;

    @Column(name = "not_helpful_count")
    @Builder.Default
    private Integer notHelpfulCount = 0;

    @Column(name = "author_id")
    private Long authorId;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    // Status constants
    public static final String STATUS_DRAFT = "draft";
    public static final String STATUS_PUBLISHED = "published";
    public static final String STATUS_ARCHIVED = "archived";

    public boolean isPublished() {
        return STATUS_PUBLISHED.equals(status);
    }

    public void publish() {
        this.status = STATUS_PUBLISHED;
        this.publishedAt = LocalDateTime.now();
    }

    public void incrementViews() {
        this.viewCount++;
    }

    public void markHelpful() {
        this.helpfulCount++;
    }

    public void markNotHelpful() {
        this.notHelpfulCount++;
    }

    public double getHelpfulnessRatio() {
        int total = helpfulCount + notHelpfulCount;
        if (total == 0) return 0;
        return (double) helpfulCount / total;
    }
}
