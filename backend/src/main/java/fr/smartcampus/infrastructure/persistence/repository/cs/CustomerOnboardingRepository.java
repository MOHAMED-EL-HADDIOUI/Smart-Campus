package fr.smartcampus.infrastructure.persistence.repository.cs;

import fr.smartcampus.domain.entity.cs.CustomerOnboarding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerOnboardingRepository extends JpaRepository<CustomerOnboarding, Long> {

    Optional<CustomerOnboarding> findByOrganizationId(Long organizationId);

    List<CustomerOnboarding> findByStatus(String status);

    @Query("SELECT o FROM CustomerOnboarding o WHERE o.status = :status AND o.currentStep < o.totalSteps")
    List<CustomerOnboarding> findIncompleteByStatus(@Param("status") String status);

    @Query("SELECT COUNT(o) FROM CustomerOnboarding o WHERE o.status = :status")
    long countByStatus(@Param("status") String status);

    @Query("SELECT AVG(o.currentStep * 100.0 / o.totalSteps) FROM CustomerOnboarding o WHERE o.totalSteps > 0")
    Double getAverageProgress();
}
