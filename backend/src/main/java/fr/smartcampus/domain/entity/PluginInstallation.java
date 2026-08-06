package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity(name = "CampusPluginInstallation")
@Table(name = "plugin_installations")
@AttributeOverride(name = "optimisticLockVersion", column = @Column(name = "version_row"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE plugin_installations SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class PluginInstallation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plugin_id", nullable = false)
    private Long pluginId;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "installed_at")
    private LocalDateTime installedAt;

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(columnDefinition = "TEXT")
    private String config;
}
