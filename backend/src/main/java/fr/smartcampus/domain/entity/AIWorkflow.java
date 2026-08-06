package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.AIWorkflowStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "ai_workflows")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE ai_workflows SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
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

    // Explicit getters for compatibility
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSteps() {
        return steps;
    }

    public AIWorkflowStatus getStatus() {
        return status;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public Long getExecutionCount() {
        return executionCount;
    }

    public String getConfig() {
        return config;
    }

    public String getLastResult() {
        return lastResult;
    }

    // Explicit setters for compatibility
    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSteps(String steps) {
        this.steps = steps;
    }

    public void setStatus(AIWorkflowStatus status) {
        this.status = status;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public void setExecutionCount(Long executionCount) {
        this.executionCount = executionCount;
    }

    public void setConfig(String config) {
        this.config = config;
    }

    public void setLastResult(String lastResult) {
        this.lastResult = lastResult;
    }

    public void setLastExecutedAt(java.time.LocalDateTime lastExecutedAt) {
        this.lastExecutedAt = lastExecutedAt;
    }

    public String getTriggerConfig() {
        return triggerConfig;
    }

    public void setTriggerConfig(String triggerConfig) {
        this.triggerConfig = triggerConfig;
    }

    public String getJsonConfig() {
        return config;
    }

    public void setJsonConfig(String config) {
        this.config = config;
    }
}
