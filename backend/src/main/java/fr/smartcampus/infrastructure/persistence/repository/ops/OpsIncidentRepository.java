package fr.smartcampus.infrastructure.persistence.repository.ops;

import fr.smartcampus.domain.entity.ops.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository("opsIncidentRepository")
public interface OpsIncidentRepository extends JpaRepository<Incident, Long> {

    Optional<Incident> findByIncidentNumber(String incidentNumber);

    Page<Incident> findByOrderByDetectedAtDesc(Pageable pageable);

    List<Incident> findByStatus(String status);

    List<Incident> findBySeverity(String severity);

    @Query("SELECT i FROM Incident i WHERE i.status NOT IN ('resolved') ORDER BY i.severity DESC, i.detectedAt DESC")
    List<Incident> findActiveIncidents();

    @Query("SELECT i FROM Incident i WHERE i.service = :service AND i.status NOT IN ('resolved')")
    List<Incident> findActiveByService(@Param("service") String service);

    @Query("SELECT i FROM Incident i WHERE i.detectedAt >= :since")
    List<Incident> findSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(i) FROM Incident i WHERE i.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT COUNT(i) FROM Incident i WHERE i.detectedAt >= :since")
    long countSince(@Param("since") LocalDateTime since);

    @Query("SELECT AVG(TIMESTAMPDIFF(SECOND, i.detectedAt, i.resolvedAt)) FROM Incident i WHERE i.resolvedAt IS NOT NULL AND i.detectedAt >= :since")
    Double getAverageResolutionTime(@Param("since") LocalDateTime since);
}
