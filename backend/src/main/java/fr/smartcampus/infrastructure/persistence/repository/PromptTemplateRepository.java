package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.PromptTemplate;
import org.hibernate.annotations.Where;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Where(clause = "deleted = false")
public interface PromptTemplateRepository extends JpaRepository<PromptTemplate, Long> {

    Page<PromptTemplate> findByTenantId(Long tenantId, Pageable pageable);

    Page<PromptTemplate> findByIsPublicTrue(Pageable pageable);

    Page<PromptTemplate> findByCategory(String category, Pageable pageable);

    List<PromptTemplate> findByTenantIdAndIsPublicTrue(Long tenantId);

    long countByTenantId(Long tenantId);
}
