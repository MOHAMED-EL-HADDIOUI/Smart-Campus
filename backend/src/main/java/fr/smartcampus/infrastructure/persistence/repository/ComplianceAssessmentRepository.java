package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ComplianceAssessment;
import fr.smartcampus.shared.enums.AssessmentStatus;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface ComplianceAssessmentRepository extends JpaRepository<ComplianceAssessment, Long> {

    List<ComplianceAssessment> findByStandardId(Long standardId);

    Page<ComplianceAssessment> findByTenantId(Long tenantId, Pageable pageable);

    List<ComplianceAssessment> findByStatus(AssessmentStatus status);

    List<ComplianceAssessment> findByStandardIdAndTenantId(Long standardId, Long tenantId);

    List<ComplianceAssessment> findByAssessedAtAfter(LocalDateTime date);

    @Query("SELECT a FROM ComplianceAssessment a WHERE a.tenantId = :tenantId AND a.status = :status ORDER BY a.assessedAt DESC")
    List<ComplianceAssessment> findRecentByTenantAndStatus(
            @Param("tenantId") Long tenantId,
            @Param("status") AssessmentStatus status);

    @Query("SELECT AVG(a.score) FROM ComplianceAssessment a WHERE a.tenantId = :tenantId AND a.status = 'COMPLETED'")
    Double getAverageScoreByTenantId(@Param("tenantId") Long tenantId);

    long countByTenantIdAndStatus(Long tenantId, AssessmentStatus status);
}
