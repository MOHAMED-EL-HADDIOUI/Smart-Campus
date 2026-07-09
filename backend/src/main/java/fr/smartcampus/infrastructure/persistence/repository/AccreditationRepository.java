package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Accreditation;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface AccreditationRepository extends JpaRepository<Accreditation, Long> {
    List<Accreditation> findByFiliereId(Long filiereId);
    Page<Accreditation> findByFiliereId(Long filiereId, Pageable pageable);
    List<Accreditation> findByDateDebutBetween(LocalDate start, LocalDate end);
    List<Accreditation> findByDateFinBetween(LocalDate start, LocalDate end);
}
