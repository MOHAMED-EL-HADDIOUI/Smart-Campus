package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "plugin_versions")
@AttributeOverride(name = "optimisticLockVersion", column = @Column(name = "version_row"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE plugin_versions SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@Builder
public class PluginVersion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plugin_id", nullable = false)
    private Long pluginId;

    @Column(nullable = false, length = 50)
    private String version;

    @Column(columnDefinition = "TEXT")
    private String changelog;

    @Column(name = "download_url", length = 500)
    private String downloadUrl;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;
}
