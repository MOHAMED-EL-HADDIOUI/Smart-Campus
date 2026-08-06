package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "federated_identities", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"provider_id", "external_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FederatedIdentity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private IdentityProvider provider;

    @Column(name = "external_id", nullable = false, length = 255)
    private String externalId;

    @Column(columnDefinition = "JSONB")
    private String attributes;
}
