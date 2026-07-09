package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ReunionAnnuelle;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface ReunionAnnuelleRepository extends JpaRepository<ReunionAnnuelle, Long> {
    List<ReunionAnnuelle> findByAnneeUniversitaireId(Long anneeUniversitaireId);
    long countByDateReunionBetween(LocalDate start, LocalDate end);
}
