package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "periode_enseignement")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE periode_enseignement SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@Builder
public class PeriodeEnseignement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annee_universitaire_id", nullable = false)
    private AnneeUniversitaire anneeUniversitaire;

    @OneToMany(mappedBy = "periodeEnseignement", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @BatchSize(size = 20)
    @Builder.Default
    private List<AffectationEnseignement> affectationEnseignements = new ArrayList<>();
}
