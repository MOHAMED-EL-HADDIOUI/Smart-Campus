package fr.smartcampus.domain.entity.cs;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "cs_health_scores")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerHealthScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false, unique = true)
    private Long organizationId;

    @Column(name = "health_score", nullable = false)
    @Builder.Default
    private Integer healthScore = 50;

    @Column(name = "risk_level", nullable = false, length = 20)
    @Builder.Default
    private String riskLevel = "medium";

    @Column(name = "technical_score")
    @Builder.Default
    private Integer technicalScore = 50;

    @Column(name = "product_score")
    @Builder.Default
    private Integer productScore = 50;

    @Column(name = "business_score")
    @Builder.Default
    private Integer businessScore = 50;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> signals = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Object recommendations = new Object[0];

    @Column(name = "calculated_at")
    @Builder.Default
    private LocalDateTime calculatedAt = LocalDateTime.now();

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

    // Risk level constants
    public static final String RISK_LOW = "low";
    public static final String RISK_MEDIUM = "medium";
    public static final String RISK_HIGH = "high";
    public static final String RISK_CRITICAL = "critical";

    public boolean isHealthy() {
        return healthScore >= 70;
    }

    public boolean isAtRisk() {
        return healthScore < 50;
    }

    public void calculateHealthScore() {
        // Weighted average: technical 30%, product 40%, business 30%
        this.healthScore = (int) (
            technicalScore * 0.3 +
            productScore * 0.4 +
            businessScore * 0.3
        );

        // Determine risk level
        if (healthScore >= 80) {
            this.riskLevel = RISK_LOW;
        } else if (healthScore >= 60) {
            this.riskLevel = RISK_MEDIUM;
        } else if (healthScore >= 40) {
            this.riskLevel = RISK_HIGH;
        } else {
            this.riskLevel = RISK_CRITICAL;
        }

        this.calculatedAt = LocalDateTime.now();
    }
}
