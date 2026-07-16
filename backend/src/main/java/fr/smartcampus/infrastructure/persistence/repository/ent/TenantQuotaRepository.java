package fr.smartcampus.infrastructure.persistence.repository.ent;

import fr.smartcampus.domain.entity.ent.TenantQuota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantQuotaRepository extends JpaRepository<TenantQuota, Long> {

    List<TenantQuota> findByOrganizationId(Long organizationId);

    Optional<TenantQuota> findByOrganizationIdAndQuotaType(Long organizationId, String quotaType);

    @Query("SELECT q FROM TenantQuota q WHERE q.organizationId = :orgId AND q.quotaUsed >= q.quotaLimit")
    List<TenantQuota> findExceededQuotas(Long orgId);

    @Query("SELECT q FROM TenantQuota q WHERE q.quotaUsed >= q.quotaLimit * 0.9")
    List<TenantQuota> findNearLimit();
}
