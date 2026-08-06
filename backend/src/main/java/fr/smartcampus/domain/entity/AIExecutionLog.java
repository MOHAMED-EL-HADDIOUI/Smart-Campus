package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "ai_execution_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE ai_execution_logs SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class AIExecutionLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "execution_type", nullable = false, length = 30)
    private String executionType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "entity_type", length = 50)
    private String entityType;

    @Column(columnDefinition = "TEXT")
    private String input;

    @Column(columnDefinition = "TEXT")
    private String output;

    @Column(name = "provider", length = 50)
    private String provider;

    @Column(name = "model", length = 100)
    private String model;

    @Column(name = "tokens_used")
    private Integer tokensUsed;

    @Column(name = "cost")
    private Double cost;

    @Column(name = "latency_ms")
    private Long latencyMs;

    @Column(name = "success")
    @Builder.Default
    private Boolean success = true;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "user_id")
    private Long userId;

    // Explicit setters for compatibility
    public void setExecutionType(String executionType) {
        this.executionType = executionType;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setTokensUsed(Integer tokensUsed) {
        this.tokensUsed = tokensUsed;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }

    public void setLatencyMs(Long latencyMs) {
        this.latencyMs = latencyMs;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    // Static factory method
    public static AIExecutionLog create(String type, Long entityId, String entityType,
                                         String input, String output, String provider,
                                         String model, int tokens, Double cost,
                                         long latencyMs, boolean success, String error,
                                         Long tenantId, Long userId) {
        AIExecutionLog log = new AIExecutionLog();
        log.setExecutionType(type);
        log.setEntityId(entityId);
        log.setEntityType(entityType);
        log.setInput(input);
        log.setOutput(output);
        log.setProvider(provider);
        log.setModel(model);
        log.setTokensUsed(tokens);
        log.setCost(cost);
        log.setLatencyMs(latencyMs);
        log.setSuccess(success);
        log.setErrorMessage(error);
        log.setTenantId(tenantId);
        log.setUserId(userId);
        return log;
    }
}
