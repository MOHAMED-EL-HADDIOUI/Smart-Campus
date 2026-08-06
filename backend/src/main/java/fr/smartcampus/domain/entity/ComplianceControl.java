package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.ControlStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "compliance_controls")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE compliance_controls SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class ComplianceControl extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "standard_id", nullable = false)
    private Long standardId;

    @Column(name = "control_id", nullable = false, length = 50)
    private String controlId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private ControlStatus status = ControlStatus.NOT_ASSESSED;

    @Column(name = "evidence", columnDefinition = "JSONB")
    private String evidence;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "assessment_id")
    private Long assessmentId;

    @Column(name = "control_owner")
    private String controlOwner;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standard_id", insertable = false, updatable = false)
    private ComplianceStandard standard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", insertable = false, updatable = false)
    private ComplianceAssessment assessment;
}
