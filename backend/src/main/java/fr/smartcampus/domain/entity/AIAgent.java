package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.AIAgentType;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "ai_agents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE ai_agents SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class AIAgent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private AIAgentType type = AIAgentType.CHATBOT;

    @Column(name = "model", nullable = false, length = 100)
    @Builder.Default
    private String model = "gpt-4o";

    @Column(name = "system_prompt", columnDefinition = "TEXT")
    private String systemPrompt;

    @Column(columnDefinition = "TEXT")
    private String tools;

    @Column(columnDefinition = "TEXT")
    private String config;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
}
