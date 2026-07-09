package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ComplianceControl;
import fr.smartcampus.shared.enums.ControlStatus;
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
public interface ComplianceControlRepository extends JpaRepository<ComplianceControl, Long> {

    List<ComplianceControl> findByStandardId(Long standardId);

    List<ComplianceControl> findByAssessmentId(Long assessmentId);

    Page<ComplianceControl> findByTenantId(Long tenantId, Pageable pageable);

    List<ComplianceControl> findByStandardIdAndStatus(Long standardId, ControlStatus status);

    Optional<ComplianceControl> findByControlId(String controlId);

    long countByStandardIdAndStatus(Long standardId, ControlStatus status);

    long countByTenantIdAndStatus(Long tenantId, ControlStatus status);

    @Query("SELECT c.status, COUNT(c) FROM ComplianceControl c WHERE c.standardId = :standardId GROUP BY c.status")
    List<Object[]> countByStatusGrouped(@Param("standardId") Long standardId);

    @Query("SELECT c FROM ComplianceControl c WHERE c.tenantId = :tenantId AND c.status = 'NON_COMPLIANT'")
    List<ComplianceControl> findNonCompliantControls(@Param("tenantId") Long tenantId);
}
