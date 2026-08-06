package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import fr.smartcampus.shared.enums.ComplianceStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "compliance_standards")
@AttributeOverride(name = "version", column = @Column(name = "version_col"))
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE compliance_standards SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class ComplianceStandard extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "version", length = 20)
    private String standardVersion;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ComplianceStandardCategory category;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private ComplianceStatus status = ComplianceStatus.ACTIVE;

    @Column(name = "requirements", columnDefinition = "JSONB")
    private String requirements;

    @Column(name = "tenant_id")
    private Long tenantId;
}
