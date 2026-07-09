package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.PeriodeEnseignement;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface PeriodeEnseignementRepository extends JpaRepository<PeriodeEnseignement, Long> {
    List<PeriodeEnseignement> findByAnneeUniversitaireId(Long anneeUniversitaireId);
    Page<PeriodeEnseignement> findByAnneeUniversitaireId(Long anneeUniversitaireId, Pageable pageable);
}
