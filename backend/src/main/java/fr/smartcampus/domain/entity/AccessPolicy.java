package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "access_policies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE access_policies SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class AccessPolicy extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(columnDefinition = "JSONB", nullable = false)
    private String conditions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private Effect effect = Effect.ALLOW;

    @Column(nullable = false)
    @Builder.Default
    private int priority = 0;

    public enum Effect {
        ALLOW, DENY
    }
}
