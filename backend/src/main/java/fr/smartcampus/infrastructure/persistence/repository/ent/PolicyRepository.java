package fr.smartcampus.infrastructure.persistence.repository.ent;

import fr.smartcampus.domain.entity.ent.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    List<Policy> findByPolicyType(String policyType);

    List<Policy> findByOrganizationId(Long organizationId);

    @Query("SELECT p FROM Policy p WHERE p.isEnabled = true AND (p.organizationId IS NULL OR p.organizationId = :orgId) ORDER BY p.priority DESC")
    List<Policy> findActivePolicies(Long orgId);

    Optional<Policy> findByOrganizationIdAndPolicyType(Long organizationId, String policyType);

    @Query("SELECT p FROM Policy p WHERE p.organizationId IS NULL AND p.isEnabled = true")
    List<Policy> findGlobalPolicies();
}
