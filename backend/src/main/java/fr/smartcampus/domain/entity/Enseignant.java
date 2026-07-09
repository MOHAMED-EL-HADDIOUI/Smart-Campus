package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "enseignant")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@ToString(exclude = {"reunionAnnuelles", "coordinations", "affectationEnseignements"})
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE enseignant SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@Builder
public class Enseignant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String email;

    @ManyToMany(mappedBy = "enseignants")
    @BatchSize(size = 20)
    @Builder.Default
    private List<ReunionAnnuelle> reunionAnnuelles = new ArrayList<>();

    @OneToMany(mappedBy = "enseignant", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 20)
    @Builder.Default
    private List<Coordination> coordinations = new ArrayList<>();

    @OneToMany(mappedBy = "enseignant", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 20)
    @Builder.Default
    private List<AffectationEnseignement> affectationEnseignements = new ArrayList<>();
}
