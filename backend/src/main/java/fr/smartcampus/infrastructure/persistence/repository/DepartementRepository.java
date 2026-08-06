package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Departement;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface DepartementRepository extends JpaRepository<Departement, Long> {
    List<Departement> findByNomContainingIgnoreCase(String nom);

    @EntityGraph(attributePaths = {"affectationDepts.enseignantPermanent"})
    List<Departement> findAllBy();

    @Query("SELECT d FROM Departement d LEFT JOIN FETCH d.filieres WHERE d.id = :id")
    Optional<Departement> findByIdWithFilieres(@Param("id") Long id);
}
