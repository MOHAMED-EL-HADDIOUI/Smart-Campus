package fr.smartcampus.domain.entity.billing;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "billing_plan_prices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillingPlanPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "amount_monthly", nullable = false, precision = 10, scale = 2)
    private BigDecimal amountMonthly;

    @Column(name = "amount_yearly", nullable = false, precision = 10, scale = 2)
    private BigDecimal amountYearly;

    @Column(name = "stripe_price_monthly_id", length = 100)
    private String stripePriceMonthlyId;

    @Column(name = "stripe_price_yearly_id", length = 100)
    private String stripePriceYearlyId;

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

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

    public BigDecimal getAmount(String billingCycle) {
        return "yearly".equals(billingCycle) ? amountYearly : amountMonthly;
    }

    public String getStripePriceId(String billingCycle) {
        return "yearly".equals(billingCycle) ? stripePriceYearlyId : stripePriceMonthlyId;
    }
}
