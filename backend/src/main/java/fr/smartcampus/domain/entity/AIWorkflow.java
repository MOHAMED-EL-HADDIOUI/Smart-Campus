package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.AIWorkflowStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;

@Entity
@Table(name = "ai_workflows")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE ai_workflows SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@Builder
public class AIWorkflow extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "steps", nullable = false, columnDefinition = "TEXT")
    private String steps;

    @Column(name = "trigger_config", columnDefinition = "TEXT")
    private String triggerConfig;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AIWorkflowStatus status = AIWorkflowStatus.DRAFT;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "execution_count")
    @Builder.Default
    private Long executionCount = 0L;

    @Column(name = "last_executed_at")
    private java.time.LocalDateTime lastExecutedAt;

    @Column(name = "config", columnDefinition = "TEXT")
    private String config;

    @Column(name = "result", columnDefinition = "TEXT")
    private String lastResult;
}
