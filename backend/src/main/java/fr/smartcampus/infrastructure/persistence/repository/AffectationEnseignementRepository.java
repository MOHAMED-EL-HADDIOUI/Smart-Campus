package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AffectationEnseignement;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Where(clause = "deleted = false")
public interface AffectationEnseignementRepository extends JpaRepository<AffectationEnseignement, Long> {
    Page<AffectationEnseignement> findByActivitePedagogiqueId(Long activitePedagogiqueId, Pageable pageable);
    Page<AffectationEnseignement> findByEnseignantId(Long enseignantId, Pageable pageable);
    Page<AffectationEnseignement> findByAnneeUniversitaireId(Long anneeUniversitaireId, Pageable pageable);
}
