package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface AnneeUniversitaireRepository extends JpaRepository<AnneeUniversitaire, Long> {

    @EntityGraph(attributePaths = {"affectationEnseignements.enseignant", "affectationEnseignements.activitePedagogique"})
    Optional<AnneeUniversitaire> findByIdWithAffectations(Long id);
}
