package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.WorkflowStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "workflows")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE workflows SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Workflow extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "trigger_config", columnDefinition = "TEXT")
    private String trigger;

    @Column(columnDefinition = "TEXT")
    private String steps;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private WorkflowStatus status = WorkflowStatus.INACTIVE;
}
