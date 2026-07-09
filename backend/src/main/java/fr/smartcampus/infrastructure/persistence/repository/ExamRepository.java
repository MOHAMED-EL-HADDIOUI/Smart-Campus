package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Exam;
import fr.smartcampus.shared.enums.ExamType;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface ExamRepository extends JpaRepository<Exam, Long> {
    Optional<Exam> findByExamCode(String examCode);
    List<Exam> findByExamSessionId(Long examSessionId);
    Page<Exam> findByExamSessionId(Long examSessionId, Pageable pageable);
    List<Exam> findByModule(String module);
    List<Exam> findByType(ExamType type);
    List<Exam> findByDate(LocalDate date);
    List<Exam> findByRoomId(Long roomId);
    List<Exam> findByDateBetween(LocalDate start, LocalDate end);
    List<Exam> findByExamSessionIdAndModule(Long examSessionId, String module);

    @Query("SELECT e FROM Exam e WHERE e.examSessionId = :sessionId AND e.date BETWEEN :start AND :end")
    List<Exam> findBySessionAndDateRange(@Param("sessionId") Long sessionId,
                                         @Param("start") LocalDate start,
                                         @Param("end") LocalDate end);

    @Query("SELECT e FROM Exam e WHERE e.roomId = :roomId AND e.date = :date AND e.startTime < :endTime AND e.endTime > :startTime")
    List<Exam> findConflictingExams(@Param("roomId") Long roomId,
                                    @Param("date") LocalDate date,
                                    @Param("startTime") java.time.LocalTime startTime,
                                    @Param("endTime") java.time.LocalTime endTime);
}
