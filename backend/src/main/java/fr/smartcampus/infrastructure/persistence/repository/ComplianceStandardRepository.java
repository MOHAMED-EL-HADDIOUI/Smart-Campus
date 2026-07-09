package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.ComplianceStandard;
import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import fr.smartcampus.shared.enums.ComplianceStatus;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Where(clause = "deleted = false")
public interface ComplianceStandardRepository extends JpaRepository<ComplianceStandard, Long> {

    Optional<ComplianceStandard> findByName(String name);

    List<ComplianceStandard> findByStatus(ComplianceStatus status);

    Page<ComplianceStandard> findByCategory(ComplianceStandardCategory category, Pageable pageable);

    List<ComplianceStandard> findByTenantId(Long tenantId);

    long countByStatus(ComplianceStatus status);
}
