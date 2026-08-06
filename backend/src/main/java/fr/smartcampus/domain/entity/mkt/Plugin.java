package fr.smartcampus.domain.entity.mkt;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "mkt_plugins")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE mkt_plugins SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class Plugin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @Column(name = "developer_id")
    private Long developerId;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String type = "plugin";

    @Column(nullable = false, length = 50)
    private String version;

    @Column(name = "min_platform_version", length = 50)
    private String minPlatformVersion;

    @Column(name = "max_platform_version", length = 50)
    private String maxPlatformVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> manifest = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Object permissions = new Object[0];

    @Column(name = "pricing_model", length = 20)
    @Builder.Default
    private String pricingModel = "free";

    @Column(name = "price_monthly", precision = 10, scale = 2)
    private BigDecimal priceMonthly;

    @Column(name = "price_yearly", precision = 10, scale = 2)
    private BigDecimal priceYearly;

    @Column(name = "icon_url", length = 500)
    private String iconUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Object screenshots = new Object[0];

    @Column(name = "documentation_url", length = 500)
    private String documentationUrl;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(name = "license_type", length = 50)
    @Builder.Default
    private String licenseType = "proprietary";

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "draft";

    @Column(name = "is_featured")
    @Builder.Default
    private boolean isFeatured = false;

    @Column(name = "is_verified")
    @Builder.Default
    private boolean isVerified = false;

    @Column(name = "install_count")
    @Builder.Default
    private Integer installCount = 0;

    @Column(name = "rating_avg", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal ratingAvg = BigDecimal.ZERO;

    @Column(name = "rating_count")
    @Builder.Default
    private Integer ratingCount = 0;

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

    // Status constants
    public static final String STATUS_DRAFT = "draft";
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_PUBLISHED = "published";
    public static final String STATUS_REJECTED = "rejected";
    public static final String STATUS_SUSPENDED = "suspended";

    // Pricing constants
    public static final String PRICING_FREE = "free";
    public static final String PRICING_PAID = "paid";
    public static final String PRICING_SUBSCRIPTION = "subscription";

    public boolean isPublished() {
        return STATUS_PUBLISHED.equals(status);
    }

    public boolean isFree() {
        return PRICING_FREE.equals(pricingModel);
    }

    public void incrementInstalls() {
        installCount++;
    }

    public void updateRating(int newRating) {
        double currentTotal = ratingAvg.doubleValue() * ratingCount;
        ratingCount++;
        double newTotal = currentTotal + newRating;
        ratingAvg = BigDecimal.valueOf(newTotal / ratingCount).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
