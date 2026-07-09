package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AIWorkflow;
import fr.smartcampus.shared.enums.AIWorkflowStatus;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface AIWorkflowRepository extends JpaRepository<AIWorkflow, Long> {

    Page<AIWorkflow> findByTenantId(Long tenantId, Pageable pageable);

    Page<AIWorkflow> findByStatus(AIWorkflowStatus status, Pageable pageable);

    List<AIWorkflow> findByTenantIdAndStatus(Long tenantId, AIWorkflowStatus status);

    long countByTenantId(Long tenantId);
}
