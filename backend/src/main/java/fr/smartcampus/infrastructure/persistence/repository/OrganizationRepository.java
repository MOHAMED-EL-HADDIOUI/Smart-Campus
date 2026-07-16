package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    Optional<Organization> findBySlug(String slug);

    Optional<Organization> findByDomain(String domain);

    Optional<Organization> findByStripeCustomerId(String stripeCustomerId);

    boolean existsBySlug(String slug);

    boolean existsByDomain(String domain);

    @Query("SELECT o FROM Organization o WHERE o.isActive = true AND o.deleted = false")
    List<Organization> findAllActive();

    @Query("SELECT o FROM Organization o WHERE o.subscriptionStatus = :status")
    List<Organization> findBySubscriptionStatus(@Param("status") String status);
}
