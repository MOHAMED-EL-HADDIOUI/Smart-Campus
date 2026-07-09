package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AccessPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccessPolicyRepository extends JpaRepository<AccessPolicy, Long> {

    List<AccessPolicy> findByOrderByPriorityDesc();

    @Query("SELECT p FROM AccessPolicy p WHERE p.deleted = false ORDER BY p.priority DESC")
    List<AccessPolicy> findAllActivePolicies();

    List<AccessPolicy> findByEffect(AccessPolicy.Effect effect);
}
