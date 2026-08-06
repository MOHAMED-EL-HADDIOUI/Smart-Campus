package fr.smartcampus.domain.entity.ent;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ent_feature_flags")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String key;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_enabled")
    @Builder.Default
    private boolean isEnabled = false;

    @Column(name = "flag_type", length = 20)
    @Builder.Default
    private String flagType = "global";

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "percentage_rollout")
    @Builder.Default
    private Integer percentageRollout = 100;

    @Column(name = "scheduled_activation")
    private LocalDateTime scheduledActivation;

    @Column(name = "scheduled_expiration")
    private LocalDateTime scheduledExpiration;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Object dependencies = new Object[0];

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

    // Flag type constants
    public static final String TYPE_GLOBAL = "global";
    public static final String TYPE_TENANT = "tenant";
    public static final String TYPE_USER = "user";

    public boolean isActive() {
        if (!isEnabled) return false;
        
        LocalDateTime now = LocalDateTime.now();
        if (scheduledActivation != null && now.isBefore(scheduledActivation)) return false;
        if (scheduledExpiration != null && now.isAfter(scheduledExpiration)) return false;
        
        return true;
    }

    public boolean evaluateForUser(Long userId) {
        if (!isActive()) return false;
        
        // Check user-specific flag
        if (TYPE_USER.equals(flagType) && this.userId != null) {
            return this.userId.equals(userId);
        }
        
        // Check percentage rollout
        if (percentageRollout < 100) {
            int hash = (key + userId).hashCode() % 100;
            return hash < percentageRollout;
        }
        
        return true;
    }
}
