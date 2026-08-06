package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity(name = "CampusPlugin")
@Table(name = "plugins", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"name"})
})
@AttributeOverride(name = "version", column = @Column(name = "version_row"))
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Plugin extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "version", nullable = false, length = 50)
    private String versionNumber;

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

    public String getPermissions() {
        return permissions;
    }

    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }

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

    // Explicit getters/setters — Lombok @Getter/@Setter fails on fields after @Builder.Default
    // when combined with @SuperBuilder on a subclass of BaseEntity.
    public String getManifest() { return manifest; }
    public void setManifest(String manifest) { this.manifest = manifest; }
    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }
    public Long getInstallCount() { return installCount; }
    public void setInstallCount(Long installCount) { this.installCount = installCount; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public PluginStatus getStatus() { return status; }
    public void setStatus(PluginStatus status) { this.status = status; }
    public PluginType getType() { return type; }
    public void setType(PluginType type) { this.type = type; }
    public String getConfig() { return config; }
    public void setConfig(String config) { this.config = config; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
