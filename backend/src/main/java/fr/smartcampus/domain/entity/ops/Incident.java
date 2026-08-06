package fr.smartcampus.domain.entity.ops;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ops_incidents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_number", nullable = false, unique = true, length = 20)
    private String incidentNumber;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String severity = "medium";

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "open";

    @Column(length = 100)
    private String source;

    @Column(length = 100)
    private String service;

    @Column(length = 20)
    @Builder.Default
    private String environment = "production";

    @Column(name = "impact_description", columnDefinition = "TEXT")
    private String impactDescription;

    @Column(name = "root_cause", columnDefinition = "TEXT")
    private String rootCause;

    @Column(columnDefinition = "TEXT")
    private String resolution;

    @Column(name = "detected_at")
    @Builder.Default
    private LocalDateTime detectedAt = LocalDateTime.now();

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "mitigated_at")
    private LocalDateTime mitigatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "sla_breach_at")
    private LocalDateTime slaBreachAt;

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "responders", columnDefinition = "bigint[]")
    private Long[] responders;

    @Column(name = "postmortem_id")
    private Long postmortemId;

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

    // Severity constants
    public static final String SEVERITY_LOW = "low";
    public static final String SEVERITY_MEDIUM = "medium";
    public static final String SEVERITY_HIGH = "high";
    public static final String SEVERITY_CRITICAL = "critical";

    // Status constants
    public static final String STATUS_OPEN = "open";
    public static final String STATUS_ACKNOWLEDGED = "acknowledged";
    public static final String STATUS_INVESTIGATING = "investigating";
    public static final String STATUS_IDENTIFIED = "identified";
    public static final String STATUS_MONITORING = "monitoring";
    public static final String STATUS_RESOLVED = "resolved";

    public boolean isOpen() {
        return !STATUS_RESOLVED.equals(status);
    }

    public void acknowledge(Long userId) {
        this.status = STATUS_ACKNOWLEDGED;
        this.acknowledgedAt = LocalDateTime.now();
        this.assignedTo = userId;
    }

    public void mitigate() {
        this.status = STATUS_MONITORING;
        this.mitigatedAt = LocalDateTime.now();
    }

    public void resolve(String resolution) {
        this.status = STATUS_RESOLVED;
        this.resolution = resolution;
        this.resolvedAt = LocalDateTime.now();
    }

    public long getDurationMinutes() {
        LocalDateTime end = resolvedAt != null ? resolvedAt : LocalDateTime.now();
        return java.time.Duration.between(detectedAt, end).toMinutes();
    }
}
