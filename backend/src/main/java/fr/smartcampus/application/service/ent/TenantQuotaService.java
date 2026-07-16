package fr.smartcampus.application.service.ent;

import fr.smartcampus.domain.entity.ent.TenantQuota;
import fr.smartcampus.infrastructure.persistence.repository.ent.TenantQuotaRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TenantQuotaService {

    private final TenantQuotaRepository quotaRepository;

    public TenantQuota setQuota(Long organizationId, String quotaType, Long limit, String enforcement) {
        TenantQuota quota = quotaRepository.findByOrganizationIdAndQuotaType(organizationId, quotaType)
                .orElse(TenantQuota.builder()
                        .organizationId(organizationId)
                        .quotaType(quotaType)
                        .quotaLimit(limit)
                        .enforcement(enforcement)
                        .build());

        quota.setQuotaLimit(limit);
        if (enforcement != null) {
            quota.setEnforcement(enforcement);
        }

        return quotaRepository.save(quota);
    }

    @Transactional(readOnly = true)
    public TenantQuota getQuota(Long organizationId, String quotaType) {
        return quotaRepository.findByOrganizationIdAndQuotaType(organizationId, quotaType)
                .orElse(TenantQuota.builder()
                        .organizationId(organizationId)
                        .quotaType(quotaType)
                        .quotaLimit(0L)
                        .quotaUsed(0L)
                        .build());
    }

    @Transactional(readOnly = true)
    public List<TenantQuota> getAllQuotas(Long organizationId) {
        return quotaRepository.findByOrganizationId(organizationId);
    }

    public void consumeQuota(Long organizationId, String quotaType, long amount) {
        TenantQuota quota = getQuota(organizationId, quotaType);

        if (quota.getQuotaLimit() == 0) {
            // No limit set
            return;
        }

        if (quota.isExceeded() && "hard".equals(quota.getEnforcement())) {
            throw new BadRequestException("Quota exceeded for " + quotaType);
        }

        quota.consume(amount);
        quotaRepository.save(quota);

        if (quota.isNearLimit(0.9)) {
            log.warn("Quota {} near limit for organization {}: {}%",
                    quotaType, organizationId, quota.getUsagePercent());
        }
    }

    public void releaseQuota(Long organizationId, String quotaType, long amount) {
        TenantQuota quota = getQuota(organizationId, quotaType);
        quota.release(amount);
        quotaRepository.save(quota);
    }

    @Transactional(readOnly = true)
    public boolean checkQuota(Long organizationId, String quotaType) {
        TenantQuota quota = getQuota(organizationId, quotaType);
        return !quota.isExceeded();
    }

    @Transactional(readOnly = true)
    public List<TenantQuota> getExceededQuotas(Long organizationId) {
        return quotaRepository.findExceededQuotas(organizationId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getQuotaStats(Long organizationId) {
        List<TenantQuota> quotas = quotaRepository.findByOrganizationId(organizationId);
        Map<String, Object> stats = new java.util.HashMap<>();

        for (TenantQuota quota : quotas) {
            stats.put(quota.getQuotaType(), Map.of(
                    "limit", quota.getQuotaLimit(),
                    "used", quota.getQuotaUsed(),
                    "remaining", quota.getRemaining(),
                    "usagePercent", quota.getUsagePercent()
            ));
        }

        return stats;
    }
}
