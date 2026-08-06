package fr.smartcampus.domain.entity.ops;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ops_alert_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String service;

    @Column(nullable = false, length = 200)
    private String metric;

    @Column(nullable = false, length = 50)
    private String condition;

    @Column(nullable = false)
    private Double threshold;

    @Column(name = "duration_seconds")
    @Builder.Default
    private Integer durationSeconds = 0;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String severity = "warning";

    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(name = "notification_channels", columnDefinition = "text[]")
    @Builder.Default
    private String[] notificationChannels = {"email"};

    @Column(name = "escalation_policy_id")
    private Long escalationPolicyId;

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

    // Condition constants
    public static final String CONDITION_GT = "gt";
    public static final String CONDITION_GTE = "gte";
    public static final String CONDITION_LT = "lt";
    public static final String CONDITION_LTE = "lte";
    public static final String CONDITION_EQ = "eq";

    public boolean evaluate(double value) {
        return switch (condition) {
            case CONDITION_GT -> value > threshold;
            case CONDITION_GTE -> value >= threshold;
            case CONDITION_LT -> value < threshold;
            case CONDITION_LTE -> value <= threshold;
            case CONDITION_EQ -> Math.abs(value - threshold) < 0.001;
            default -> false;
        };
    }
}
