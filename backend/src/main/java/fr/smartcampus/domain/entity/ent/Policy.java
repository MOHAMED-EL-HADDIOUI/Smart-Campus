package fr.smartcampus.domain.entity.ent;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ent_policies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "policy_type", nullable = false, length = 100)
    private String policyType;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> rules = Map.of();

    @Column(name = "is_enabled")
    @Builder.Default
    private boolean isEnabled = true;

    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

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

    // Policy type constants
    public static final String TYPE_PASSWORD = "password";
    public static final String TYPE_MFA = "mfa";
    public static final String TYPE_RETENTION = "retention";
    public static final String TYPE_UPLOAD = "upload";
    public static final String TYPE_AI = "ai";
    public static final String TYPE_SECURITY = "security";

    public boolean appliesToTenant(Long tenantId) {
        // Global policy applies to all
        if (organizationId == null) return true;
        // Tenant-specific policy
        return organizationId.equals(tenantId);
    }

    public Object getRule(String key) {
        return rules.get(key);
    }

    public boolean getBooleanRule(String key, boolean defaultValue) {
        Object value = rules.get(key);
        if (value instanceof Boolean) return (Boolean) value;
        return defaultValue;
    }

    public int getIntRule(String key, int defaultValue) {
        Object value = rules.get(key);
        if (value instanceof Number) return ((Number) value).intValue();
        return defaultValue;
    }
}
