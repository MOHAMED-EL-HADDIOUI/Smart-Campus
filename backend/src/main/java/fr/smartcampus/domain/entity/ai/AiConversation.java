package fr.smartcampus.domain.entity.ai;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ai_conversations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE ai_conversations SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class AiConversation extends BaseEntity {

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "copilot_type", nullable = false, length = 50)
    private String copilotType;

    @Column(length = 200)
    private String title;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "active";

    @Column(name = "is_pinned")
    @Builder.Default
    private boolean isPinned = false;

    @Column(name = "is_archived")
    @Builder.Default
    private boolean isArchived = false;

    @Column(name = "message_count")
    @Builder.Default
    private Integer messageCount = 0;

    @Column(name = "total_tokens")
    @Builder.Default
    private Integer totalTokens = 0;

    @Column(name = "total_cost", precision = 10, scale = 6)
    @Builder.Default
    private java.math.BigDecimal totalCost = java.math.BigDecimal.ZERO;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;

    // Copilot type constants
    public static final String TYPE_STUDENT = "student";
    public static final String TYPE_PROFESSOR = "professor";
    public static final String TYPE_REGISTRAR = "registrar";
    public static final String TYPE_ADMINISTRATOR = "administrator";

    // Status constants
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_ARCHIVED = "archived";

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    public void incrementMessageCount() {
        this.messageCount++;
        this.lastMessageAt = LocalDateTime.now();
    }

    public void addTokenUsage(int tokens, java.math.BigDecimal cost) {
        this.totalTokens += tokens;
        this.totalCost = this.totalCost.add(cost);
    }
}
