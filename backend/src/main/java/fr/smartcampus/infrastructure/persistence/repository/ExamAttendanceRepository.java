package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ExamAttendance;
import fr.smartcampus.shared.enums.AttendanceStatus;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface ExamAttendanceRepository extends JpaRepository<ExamAttendance, Long> {
    List<ExamAttendance> findByExamId(Long examId);
    List<ExamAttendance> findByStudentId(Long studentId);
    Optional<ExamAttendance> findByExamIdAndStudentId(Long examId, Long studentId);
    List<ExamAttendance> findByExamIdAndStatus(Long examId, AttendanceStatus status);
    List<ExamAttendance> findByStudentIdAndStatus(Long studentId, AttendanceStatus status);

    @Query("SELECT COUNT(ea) FROM ExamAttendance ea WHERE ea.examId = :examId AND ea.status = :status")
    long countByExamIdAndStatus(@Param("examId") Long examId, @Param("status") AttendanceStatus status);

    @Query("SELECT ea FROM ExamAttendance ea WHERE ea.studentId = :studentId AND ea.examId IN (SELECT e.id FROM Exam e WHERE e.examSessionId = :sessionId)")
    List<ExamAttendance> findByStudentIdAndSessionId(@Param("studentId") Long studentId, @Param("sessionId") Long sessionId);
}
