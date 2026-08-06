package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "identity_providers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE identity_providers SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class IdentityProvider extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProviderType type;

    @Column(columnDefinition = "JSONB")
    private String config;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ProviderStatus status = ProviderStatus.ACTIVE;

    public enum ProviderType {
        OAUTH2, OIDC, SAML, LDAP, SCIM
    }

    public enum ProviderStatus {
        ACTIVE, INACTIVE, CONFIGURING
    }
}
