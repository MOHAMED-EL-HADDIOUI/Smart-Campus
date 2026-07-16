package fr.smartcampus.domain.entity.billing;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "billing_coupons")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillingCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String type = "percentage";

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal value;

    @Column(name = "max_uses")
    private Integer maxUses;

    @Column(name = "used_count")
    @Builder.Default
    private Integer usedCount = 0;

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private String appliesTo = "{}";

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "stripe_coupon_id", length = 100)
    private String stripeCouponId;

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

    // Coupon type constants
    public static final String TYPE_PERCENTAGE = "percentage";
    public static final String TYPE_FIXED_AMOUNT = "fixed_amount";

    public boolean isValid() {
        if (!isActive) return false;
        if (validFrom != null && LocalDateTime.now().isBefore(validFrom)) return false;
        if (validUntil != null && LocalDateTime.now().isAfter(validUntil)) return false;
        if (maxUses != null && usedCount >= maxUses) return false;
        return true;
    }

    public boolean isPercentage() {
        return TYPE_PERCENTAGE.equals(type);
    }

    public boolean isFixedAmount() {
        return TYPE_FIXED_AMOUNT.equals(type);
    }

    public BigDecimal calculateDiscount(BigDecimal amount) {
        if (isPercentage()) {
            return amount.multiply(value).divide(BigDecimal.valueOf(100));
        } else {
            return value.min(amount); // Don't discount more than the amount
        }
    }

    public void incrementUsage() {
        usedCount++;
    }
}
