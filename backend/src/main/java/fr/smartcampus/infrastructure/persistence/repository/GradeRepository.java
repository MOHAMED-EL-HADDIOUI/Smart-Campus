package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Grade;
import org.hibernate.annotations.Where;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findByStudentId(Long studentId);

    List<Grade> findByStudentIdAndSemester(Long studentId, Integer semester);

    List<Grade> findByElementDeModuleId(Long elementDeModuleId);

    @Query("SELECT AVG(g.overallGrade) FROM Grade g WHERE g.studentId = :studentId AND g.status = 'VALIDATED'")
    Double calculateStudentGPA(@Param("studentId") Long studentId);

    @Query("SELECT SUM(g.ectsCredits) FROM Grade g WHERE g.studentId = :studentId AND g.status = 'VALIDATED'")
    Integer calculateStudentECTS(@Param("studentId") Long studentId);

    @Query("SELECT AVG(g.overallGrade) FROM Grade g WHERE g.studentId = :studentId AND g.semester = :semester AND g.status = 'VALIDATED'")
    Double calculateStudentGPABySemester(@Param("studentId") Long studentId, @Param("semester") Integer semester);

    @Query("SELECT SUM(g.ectsCredits) FROM Grade g WHERE g.studentId = :studentId AND g.semester = :semester AND g.status = 'VALIDATED'")
    Integer calculateStudentECTSBySemester(@Param("studentId") Long studentId, @Param("semester") Integer semester);
}
