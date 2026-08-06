package fr.smartcampus.domain.entity.billing;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.Map;

@Entity
@Table(name = "billing_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE billing_plans SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class BillingPlan extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 50)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "is_custom")
    @Builder.Default
    private boolean isCustom = false;

    @Column(name = "trial_days")
    @Builder.Default
    private Integer trialDays = 14;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> features = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> limits = Map.of();

    @Column(name = "stripe_price_monthly_id", length = 100)
    private String stripePriceMonthlyId;

    @Column(name = "stripe_price_yearly_id", length = 100)
    private String stripePriceYearlyId;

    @Column(name = "stripe_product_id", length = 100)
    private String stripeProductId;

    @Column(name = "price_amount", precision = 10, scale = 2)
    private BigDecimal priceAmount;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    public boolean hasFeature(String feature) {
        return features.containsKey(feature) && Boolean.TRUE.equals(features.get(feature));
    }

    public Integer getLimit(String key) {
        Object value = limits.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        return null;
    }
}
