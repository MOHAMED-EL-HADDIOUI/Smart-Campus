package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Incident;
import fr.smartcampus.shared.enums.IncidentSeverity;
import fr.smartcampus.shared.enums.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Page<Incident> findAllByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    Page<Incident> findByStatus(IncidentStatus status, Pageable pageable);

    Page<Incident> findBySeverity(IncidentSeverity severity, Pageable pageable);

    Page<Incident> findByAssignedTo(String assignedTo, Pageable pageable);

    @Query("SELECT i FROM CampusIncident i WHERE i.status IN ('OPEN', 'INVESTIGATING') AND i.deleted = false ORDER BY CASE i.severity WHEN 'P1' THEN 1 WHEN 'P2' THEN 2 WHEN 'P3' THEN 3 ELSE 4 END")
    List<Incident> findActiveIncidents();

    @Query("SELECT COUNT(i) FROM CampusIncident i WHERE i.status = :status AND i.deleted = false")
    long countByStatus(@Param("status") IncidentStatus status);

    @Query("SELECT i.severity, COUNT(i) FROM CampusIncident i WHERE i.deleted = false GROUP BY i.severity")
    List<Object[]> countBySeverityGrouped();
}
