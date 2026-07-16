package fr.smartcampus.infrastructure.persistence.repository.billing;

import fr.smartcampus.domain.entity.billing.BillingPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillingPlanRepository extends JpaRepository<BillingPlan, Long> {

    Optional<BillingPlan> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("SELECT p FROM BillingPlan p WHERE p.isActive = true AND p.deleted = false ORDER BY p.sortOrder")
    List<BillingPlan> findAllActive();

    @Query("SELECT p FROM BillingPlan p WHERE p.isActive = true AND p.isCustom = false AND p.deleted = false ORDER BY p.sortOrder")
    List<BillingPlan> findPublicPlans();

    @Query("SELECT p FROM BillingPlan p WHERE p.stripeProductId = :stripeProductId")
    Optional<BillingPlan> findByStripeProductId(@Param("stripeProductId") String stripeProductId);
}
