package fr.smartcampus.infrastructure.persistence.repository.billing;

import fr.smartcampus.domain.entity.billing.BillingCreditBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillingCreditBalanceRepository extends JpaRepository<BillingCreditBalance, Long> {

    List<BillingCreditBalance> findByOrganizationId(Long organizationId);

    @Query("SELECT c FROM BillingCreditBalance c WHERE c.organizationId = :orgId AND c.amount > 0")
    List<BillingCreditBalance> findActiveCredits(@Param("orgId") Long organizationId);

    @Query("SELECT COALESCE(SUM(c.amount), 0) FROM BillingCreditBalance c WHERE c.organizationId = :orgId AND c.amount > 0")
    BigDecimal getTotalCredits(@Param("orgId") Long organizationId);

    @Query("SELECT c FROM BillingCreditBalance c WHERE c.expiresAt IS NOT NULL AND c.expiresAt < CURRENT_TIMESTAMP AND c.amount > 0")
    List<BillingCreditBalance> findExpiredCredits();
}
