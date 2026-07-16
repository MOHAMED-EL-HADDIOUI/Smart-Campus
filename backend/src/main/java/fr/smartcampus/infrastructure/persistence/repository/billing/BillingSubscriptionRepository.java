package fr.smartcampus.infrastructure.persistence.repository.billing;

import fr.smartcampus.domain.entity.billing.BillingSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillingSubscriptionRepository extends JpaRepository<BillingSubscription, Long> {

    Optional<BillingSubscription> findByOrganizationId(Long organizationId);

    Optional<BillingSubscription> findByStripeSubscriptionId(String stripeSubscriptionId);

    List<BillingSubscription> findByStatus(String status);

    @Query("SELECT s FROM BillingSubscription s WHERE s.status = :status AND s.currentPeriodEnd < :now")
    List<BillingSubscription> findExpiringSubscriptions(@Param("status") String status, @Param("now") LocalDateTime now);

    @Query("SELECT s FROM BillingSubscription s WHERE s.status = 'trialing' AND s.trialEnd < :now")
    List<BillingSubscription> findExpiredTrials(@Param("now") LocalDateTime now);

    @Query("SELECT s FROM BillingSubscription s WHERE s.status = 'active' AND s.currentPeriodEnd < :now")
    List<BillingSubscription> findRenewalsDue(@Param("now") LocalDateTime now);

    @Query("SELECT s FROM BillingSubscription s WHERE s.status = 'past_due' AND s.currentPeriodEnd < :threshold")
    List<BillingSubscription> findPastDueForCancellation(@Param("threshold") LocalDateTime threshold);

    @Query("SELECT COUNT(s) FROM BillingSubscription s WHERE s.status = :status")
    long countByStatus(@Param("status") String status);
}
