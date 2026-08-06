package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.TriggerType;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "automation_triggers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE automation_triggers SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class AutomationTrigger extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TriggerType type;

    @Column(columnDefinition = "TEXT")
    private String config;

    @Column(name = "workflow_id", nullable = false)
    private Long workflowId;
}
