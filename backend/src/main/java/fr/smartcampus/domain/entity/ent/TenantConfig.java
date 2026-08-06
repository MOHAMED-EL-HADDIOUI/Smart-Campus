package fr.smartcampus.domain.entity.ent;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ent_tenant_config", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"organization_id", "config_key"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "config_key", nullable = false, length = 200)
    private String configKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "config_value", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> configValue;

    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "is_sensitive")
    @Builder.Default
    private boolean isSensitive = false;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void incrementVersion() {
        this.version++;
    }

    public Object getValue(String key) {
        return configValue.get(key);
    }

    public void setValue(String key, Object value) {
        configValue.put(key, value);
        incrementVersion();
    }
}
