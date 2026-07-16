package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "plugins", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"name"})
})
@AttributeOverride(name = "optimisticLockVersion", column = @Column(name = "version_row"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plugin extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(nullable = false, length = 50)
    private String version;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 150)
    private String author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PluginType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PluginStatus status = PluginStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String config;

    @Column(columnDefinition = "TEXT")
    private String permissions;

    @Column(columnDefinition = "TEXT")
    private String manifest;

    @Column(name = "download_url", length = 500)
    private String downloadUrl;

    @Column(name = "install_count")
    @Builder.Default
    private Long installCount = 0L;

    @Column
    @Builder.Default
    private Double rating = 0.0;
}
