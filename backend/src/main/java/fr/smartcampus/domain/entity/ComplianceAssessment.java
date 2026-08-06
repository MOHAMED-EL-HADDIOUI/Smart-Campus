package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.AssessmentStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@Table(name = "compliance_assessments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE compliance_assessments SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class ComplianceAssessment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "standard_id", nullable = false)
    private Long standardId;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private AssessmentStatus status = AssessmentStatus.PENDING;

    @Column
    private Double score;

    @Column(name = "assessed_at")
    private LocalDateTime assessedAt;

    @Column(name = "assessed_by")
    private String assessedBy;

    @Column(name = "findings", columnDefinition = "JSONB")
    private String findings;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "completion_percentage")
    @Builder.Default
    private Double completionPercentage = 0.0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standard_id", insertable = false, updatable = false)
    private ComplianceStandard standard;
}
