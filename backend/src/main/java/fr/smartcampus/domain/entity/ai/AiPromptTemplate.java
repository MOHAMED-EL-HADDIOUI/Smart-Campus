package fr.smartcampus.domain.entity.ai;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "ai_copilot_templates")
@AttributeOverride(name = "version", column = @Column(name = "version_col"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE ai_copilot_templates SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class AiPromptTemplate extends BaseEntity {

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "copilot_type", nullable = false, length = 50)
    private String copilotType;

    @Column(name = "system_prompt", nullable = false, columnDefinition = "TEXT")
    private String systemPrompt;

    @Column(name = "user_prompt_template", columnDefinition = "TEXT")
    private String userPromptTemplate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> variables = Map.of();

    @Column(name = "is_default")
    @Builder.Default
    private boolean isDefault = false;

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer templateVersion = 1;

    public String renderSystemPrompt(Map<String, String> vars) {
        String result = systemPrompt;
        if (vars != null) {
            for (Map.Entry<String, String> entry : vars.entrySet()) {
                result = result.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return result;
    }

    public String renderUserPrompt(Map<String, String> vars) {
        if (userPromptTemplate == null) return "";
        String result = userPromptTemplate;
        if (vars != null) {
            for (Map.Entry<String, String> entry : vars.entrySet()) {
                result = result.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        return result;
    }
}
