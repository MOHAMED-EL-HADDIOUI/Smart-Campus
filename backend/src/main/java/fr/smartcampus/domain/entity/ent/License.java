package fr.smartcampus.domain.entity.ent;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ent_licenses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class License {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "license_key", nullable = false, unique = true, length = 100)
    private String licenseKey;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "license_type", nullable = false, length = 50)
    private String licenseType;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "active";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> features = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> limits = Map.of();

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    @Column(name = "max_seats")
    private Integer maxSeats;

    @Column(name = "used_seats")
    @Builder.Default
    private Integer usedSeats = 0;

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

    // License type constants
    public static final String TYPE_TRIAL = "trial";
    public static final String TYPE_PROFESSIONAL = "professional";
    public static final String TYPE_ENTERPRISE = "enterprise";
    public static final String TYPE_EDUCATION = "education";

    // Status constants
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_EXPIRED = "expired";
    public static final String STATUS_SUSPENDED = "suspended";
    public static final String STATUS_REVOKED = "revoked";

    public boolean isValid() {
        if (!STATUS_ACTIVE.equals(status)) return false;
        if (validUntil != null && LocalDateTime.now().isAfter(validUntil)) return false;
        return true;
    }

    public boolean hasFeature(String feature) {
        return features.containsKey(feature) && Boolean.TRUE.equals(features.get(feature));
    }

    public boolean hasSeatsAvailable() {
        if (maxSeats == null) return true;
        return usedSeats < maxSeats;
    }

    public void assignSeat() {
        if (maxSeats != null && usedSeats < maxSeats) {
            usedSeats++;
        }
    }

    public void releaseSeat() {
        if (usedSeats > 0) {
            usedSeats--;
        }
    }

    public boolean isExpired() {
        return validUntil != null && LocalDateTime.now().isAfter(validUntil);
    }
}
