package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Enseignant;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
    List<Enseignant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String nom, String prenom, String email);
    Page<Enseignant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String nom, String prenom, String email, Pageable pageable);

    @EntityGraph(attributePaths = {"coordinations.module", "coordinations.anneeUniversitaire", "affectationEnseignements.activitePedagogique", "affectationEnseignements.anneeUniversitaire"})
    @Query("SELECT e FROM Enseignant e WHERE e.id = :id")
    Optional<Enseignant> findByIdWithCoordinationsAndAffectations(@Param("id") Long id);

    @Query("SELECT e FROM Enseignant e LEFT JOIN FETCH e.coordinations c LEFT JOIN FETCH c.module m LEFT JOIN FETCH c.anneeUniversitaire LEFT JOIN FETCH e.affectationEnseignements ae LEFT JOIN FETCH ae.activitePedagogique LEFT JOIN FETCH ae.anneeUniversitaire WHERE e.id = :id")
    Optional<Enseignant> findByIdWithAllRelations(Long id);
}
