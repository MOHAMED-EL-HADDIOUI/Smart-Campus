package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AttendanceSession;
import fr.smartcampus.shared.enums.AttendanceSessionType;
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
public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {

    Page<AttendanceSession> findByModuleId(Long moduleId, Pageable pageable);

    Page<AttendanceSession> findByTeacherId(Long teacherId, Pageable pageable);

    Page<AttendanceSession> findByDate(LocalDate date, Pageable pageable);

    List<AttendanceSession> findByModuleIdAndDate(Long moduleId, LocalDate date);

    Optional<AttendanceSession> findByQrCode(String qrCode);

    Page<AttendanceSession> findByType(AttendanceSessionType type, Pageable pageable);

    Page<AttendanceSession> findByIsActive(boolean isActive, Pageable pageable);

    @Query("SELECT s FROM AttendanceSession s WHERE s.moduleId = :moduleId AND s.date BETWEEN :startDate AND :endDate")
    List<AttendanceSession> findByModuleIdAndDateRange(
            @Param("moduleId") Long moduleId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    long countByModuleId(Long moduleId);

    long countByTeacherId(Long teacherId);

    long countByIsActive(boolean isActive);

    boolean existsByQrCode(String qrCode);
}
