package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "annee_universitaire")
@Getter
@Setter
@ToString(exclude = {"periodeEnseignements", "reunionAnnuelles", "affectationEnseignements"})
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE annee_universitaire SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class AnneeUniversitaire extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String libelle;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @OneToMany(mappedBy = "anneeUniversitaire", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @BatchSize(size = 20)
    @Builder.Default
    private List<PeriodeEnseignement> periodeEnseignements = new ArrayList<>();

    @OneToMany(mappedBy = "anneeUniversitaire", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @BatchSize(size = 20)
    @Builder.Default
    private List<ReunionAnnuelle> reunionAnnuelles = new ArrayList<>();

    @OneToMany(mappedBy = "anneeUniversitaire", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @BatchSize(size = 20)
    @Builder.Default
    private List<AffectationEnseignement> affectationEnseignements = new ArrayList<>();
}
