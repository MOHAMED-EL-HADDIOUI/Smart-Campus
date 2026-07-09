package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ExamMark;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface ExamMarkRepository extends JpaRepository<ExamMark, Long> {
    List<ExamMark> findByExamId(Long examId);
    List<ExamMark> findByStudentId(Long studentId);
    Optional<ExamMark> findByExamIdAndStudentId(Long examId, Long studentId);
    List<ExamMark> findByExamIdAndIsPassed(Long examId, Boolean isPassed);

    @Query("SELECT AVG(em.marksObtained) FROM ExamMark em WHERE em.examId = :examId")
    Double findAverageMarksByExamId(@Param("examId") Long examId);

    @Query("SELECT MAX(em.marksObtained) FROM ExamMark em WHERE em.examId = :examId")
    Double findMaxMarksByExamId(@Param("examId") Long examId);

    @Query("SELECT MIN(em.marksObtained) FROM ExamMark em WHERE em.examId = :examId")
    Double findMinMarksByExamId(@Param("examId") Long examId);

    @Query("SELECT AVG(em.marksObtained) FROM ExamMark em WHERE em.studentId = :studentId")
    Double findAverageMarksByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT em FROM ExamMark em WHERE em.studentId = :studentId AND em.examId IN (SELECT e.id FROM Exam e WHERE e.examSessionId = :sessionId)")
    List<ExamMark> findByStudentIdAndSessionId(@Param("studentId") Long studentId, @Param("sessionId") Long sessionId);
}
