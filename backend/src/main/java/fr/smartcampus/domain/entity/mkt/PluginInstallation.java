package fr.smartcampus.domain.entity.mkt;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.type.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "mkt_installations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"organization_id", "plugin_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PluginInstallation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "plugin_id", nullable = false)
    private Long pluginId;

    @Column(name = "version_id")
    private Long versionId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "pending";

    @Column(name = "installed_at")
    private LocalDateTime installedAt;

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "uninstalled_at")
    private LocalDateTime uninstalledAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> config = Map.of();

    @Column(name = "license_key", length = 100)
    private String licenseKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // Status constants
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_INSTALLING = "installing";
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_UPDATING = "updating";
    public static final String STATUS_ERROR = "error";
    public static final String STATUS_UNINSTALLED = "uninstalled";

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    public void install() {
        this.status = STATUS_ACTIVE;
        this.installedAt = LocalDateTime.now();
    }

    public void uninstall() {
        this.status = STATUS_UNINSTALLED;
        this.uninstalledAt = LocalDateTime.now();
    }

    public void update() {
        this.status = STATUS_UPDATING;
        this.updatedAt = LocalDateTime.now();
    }
}
