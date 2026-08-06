package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.TypeDiplome;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Year;

@Entity
@Table(name = "diplome")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE diplome SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Diplome extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "annee_obtention", nullable = false)
    private Year anneeObtention;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeDiplome type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_vacataire_id", nullable = false)
    private EnseignantVacataire enseignantVacataire;
}
