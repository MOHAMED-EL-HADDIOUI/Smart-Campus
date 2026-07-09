package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.KnowledgeBase;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long> {

    Page<KnowledgeBase> findByTenantId(Long tenantId, Pageable pageable);

    List<KnowledgeBase> findByTenantIdAndIsActiveTrue(Long tenantId);

    long countByTenantId(Long tenantId);
}
