package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AIAgent;
import fr.smartcampus.shared.enums.AIAgentType;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface AIAgentRepository extends JpaRepository<AIAgent, Long> {

    Page<AIAgent> findByTenantId(Long tenantId, Pageable pageable);

    Page<AIAgent> findByType(AIAgentType type, Pageable pageable);

    List<AIAgent> findByTenantIdAndIsActiveTrue(Long tenantId);

    long countByTenantId(Long tenantId);
}
