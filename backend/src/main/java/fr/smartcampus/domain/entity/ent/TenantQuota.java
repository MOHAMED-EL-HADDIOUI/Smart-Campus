package fr.smartcampus.domain.entity.ent;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ent_tenant_quotas", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"organization_id", "quota_type"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantQuota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "quota_type", nullable = false, length = 100)
    private String quotaType;

    @Column(name = "quota_limit", nullable = false)
    private Long quotaLimit;

    @Column(name = "quota_used")
    @Builder.Default
    private Long quotaUsed = 0L;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String enforcement = "hard";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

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

    // Quota type constants
    public static final String QUOTA_USERS = "users";
    public static final String QUOTA_STORAGE = "storage";
    public static final String QUOTA_API_CALLS = "api_calls";
    public static final String QUOTA_AI_TOKENS = "ai_tokens";
    public static final String QUOTA_DOCUMENTS = "documents";

    // Enforcement constants
    public static final String ENFORCEMENT_HARD = "hard";
    public static final String ENFORCEMENT_SOFT = "soft";

    public boolean isExceeded() {
        return quotaUsed >= quotaLimit;
    }

    public boolean isNearLimit(double threshold) {
        double usage = (double) quotaUsed / quotaLimit;
        return usage >= threshold;
    }

    public long getRemaining() {
        return Math.max(0, quotaLimit - quotaUsed);
    }

    public double getUsagePercent() {
        if (quotaLimit == 0) return 0;
        return (double) quotaUsed / quotaLimit * 100;
    }

    public void consume(long amount) {
        quotaUsed = Math.min(quotaUsed + amount, quotaLimit);
    }

    public void release(long amount) {
        quotaUsed = Math.max(0, quotaUsed - amount);
    }
}
