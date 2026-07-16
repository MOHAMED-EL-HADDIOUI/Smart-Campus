package fr.smartcampus.infrastructure.persistence.repository.billing;

import fr.smartcampus.domain.entity.billing.BillingCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillingCouponRepository extends JpaRepository<BillingCoupon, Long> {

    Optional<BillingCoupon> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT c FROM BillingCoupon c WHERE c.isActive = true")
    List<BillingCoupon> findAllActive();

    @Query("SELECT c FROM BillingCoupon c WHERE c.isActive = true AND c.validUntil > CURRENT_TIMESTAMP")
    List<BillingCoupon> findValidCoupons();
}
