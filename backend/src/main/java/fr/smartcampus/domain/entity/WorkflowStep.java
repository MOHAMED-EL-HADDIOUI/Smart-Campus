package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.StepType;
import fr.smartcampus.shared.enums.WorkflowStepStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "workflow_steps")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE workflow_steps SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class WorkflowStep extends BaseEntity {

    @Column(name = "workflow_id", nullable = false)
    private Long workflowId;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StepType type;

    @Column(columnDefinition = "TEXT")
    private String config;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private WorkflowStepStatus status = WorkflowStepStatus.PENDING;
}
