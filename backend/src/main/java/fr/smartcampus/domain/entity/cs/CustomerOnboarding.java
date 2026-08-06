package fr.smartcampus.domain.entity.cs;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "cs_onboarding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerOnboarding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false, unique = true)
    private Long organizationId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "registered";

    @Column(name = "current_step")
    @Builder.Default
    private Integer currentStep = 0;

    @Column(name = "total_steps")
    @Builder.Default
    private Integer totalSteps = 8;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> checklist = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "institution_profile", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> institutionProfile = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "academic_config", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> academicConfig = Map.of();

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "assigned_to")
    private Long assignedTo;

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
    public static final String STATUS_REGISTERED = "registered";
    public static final String STATUS_CONFIGURING = "configuring";
    public static final String STATUS_DATA_IMPORT = "data_import";
    public static final String STATUS_TRAINING = "training";
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_SUSPENDED = "suspended";
    public static final String STATUS_COMPLETED = "completed";

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    public double getProgressPercent() {
        if (totalSteps == null || totalSteps == 0) return 0;
        return (double) currentStep / totalSteps * 100;
    }

    public void advanceStep() {
        if (currentStep < totalSteps) {
            currentStep++;
        }
    }
}
