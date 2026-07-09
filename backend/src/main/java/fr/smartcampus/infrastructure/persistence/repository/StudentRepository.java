package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Student;
import fr.smartcampus.shared.enums.StudentStatus;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByStudentCode(String studentCode);

    Optional<Student> findByEmail(String email);

    Page<Student> findByFiliereId(Long filiereId, Pageable pageable);

    Page<Student> findByStatus(StudentStatus status, Pageable pageable);

    Page<Student> findByCurrentLevel(String level, Pageable pageable);

    @Query("SELECT s FROM Student s WHERE LOWER(s.firstName) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(s.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Student> searchByFirstNameOrLastNameOrEmail(@Param("query") String query, Pageable pageable);

    long countByFiliereId(Long filiereId);

    long countByStatus(StudentStatus status);

    List<Student> findByFiliereId(Long filiereId);

    @Query("SELECT s.currentLevel, COUNT(s) FROM Student s WHERE s.status = 'ACTIVE' GROUP BY s.currentLevel")
    List<Object[]> countActiveByLevel();
}
