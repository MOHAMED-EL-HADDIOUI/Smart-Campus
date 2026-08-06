package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Entity
@Table(name = "plugin_versions")
@AttributeOverride(name = "version", column = @Column(name = "version_row"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE plugin_versions SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class PluginVersion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plugin_id", nullable = false)
    private Long pluginId;

    @Column(name = "version", nullable = false, length = 50)
    private String versionNumber;

    @Column(columnDefinition = "TEXT")
    private String changelog;

    @Column(name = "download_url", length = 500)
    private String downloadUrl;

    @Column(name = "published_at")
    private Instant publishedAt;
}
