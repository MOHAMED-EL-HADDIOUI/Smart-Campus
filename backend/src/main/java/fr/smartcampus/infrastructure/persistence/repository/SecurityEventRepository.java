package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.SecurityEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {

    Page<SecurityEvent> findAllByOrderByTimestampDesc(Pageable pageable);

    Page<SecurityEvent> findByEventTypeOrderByTimestampDesc(String eventType, Pageable pageable);

    Page<SecurityEvent> findByUsernameOrderByTimestampDesc(String username, Pageable pageable);

    @Query("SELECT COUNT(se) FROM SecurityEvent se WHERE se.eventType = :eventType AND se.username = :username AND se.timestamp > :since")
    long countByEventTypeAndUsernameSince(@Param("eventType") String eventType,
                                         @Param("username") String username,
                                         @Param("since") LocalDateTime since);

    @Query("SELECT se FROM SecurityEvent se WHERE se.username = :username AND se.eventType IN ('FAILED_LOGIN', 'SUSPICIOUS_ACTIVITY') AND se.timestamp > :since ORDER BY se.timestamp DESC")
    List<SecurityEvent> findSuspiciousActivity(@Param("username") String username,
                                               @Param("since") LocalDateTime since);
}
