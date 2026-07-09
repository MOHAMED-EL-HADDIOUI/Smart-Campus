package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AttendanceRecord;
import fr.smartcampus.shared.enums.AttendanceStatus;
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
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    Page<AttendanceRecord> findByAttendanceSessionId(Long attendanceSessionId, Pageable pageable);

    List<AttendanceRecord> findByAttendanceSessionId(Long attendanceSessionId);

    Page<AttendanceRecord> findByStudentId(Long studentId, Pageable pageable);

    Optional<AttendanceRecord> findByAttendanceSessionIdAndStudentId(Long attendanceSessionId, Long studentId);

    Page<AttendanceRecord> findByStatus(AttendanceStatus status, Pageable pageable);

    boolean existsByAttendanceSessionIdAndStudentId(Long attendanceSessionId, Long studentId);

    @Query("SELECT r FROM AttendanceRecord r WHERE r.attendanceSessionId = :sessionId AND r.status = :status")
    List<AttendanceRecord> findBySessionIdAndStatus(
            @Param("sessionId") Long sessionId,
            @Param("status") AttendanceStatus status);

    @Query("SELECT COUNT(r) FROM AttendanceRecord r WHERE r.attendanceSessionId = :sessionId AND r.status = :status")
    long countBySessionIdAndStatus(
            @Param("sessionId") Long sessionId,
            @Param("status") AttendanceStatus status);

    @Query("SELECT COUNT(r) FROM AttendanceRecord r WHERE r.studentId = :studentId AND r.status = :status")
    long countByStudentIdAndStatus(
            @Param("studentId") Long studentId,
            @Param("status") AttendanceStatus status);

    long countByAttendanceSessionId(Long attendanceSessionId);

    long countByStudentId(Long studentId);
}
