package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ExamSession;
import fr.smartcampus.shared.enums.ExamSessionStatus;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {
    List<ExamSession> findByStatus(ExamSessionStatus status);
    List<ExamSession> findByAnneeUniversitaireId(Long anneeUniversitaireId);
    Page<ExamSession> findByAnneeUniversitaireId(Long anneeUniversitaireId, Pageable pageable);
    List<ExamSession> findByStartDateBetween(LocalDate start, LocalDate end);
    List<ExamSession> findByStatusAndAnneeUniversitaireId(ExamSessionStatus status, Long anneeUniversitaireId);
}
