package fr.smartcampus.infrastructure.persistence.repository.ai;

import fr.smartcampus.domain.entity.ai.AiPromptTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiPromptTemplateRepository extends JpaRepository<AiPromptTemplate, Long> {

    List<AiPromptTemplate> findByOrganizationId(Long organizationId);

    List<AiPromptTemplate> findByCopilotType(String copilotType);

    Optional<AiPromptTemplate> findByOrganizationIdAndCopilotTypeAndIsDefaultTrue(
            Long organizationId, String copilotType);

    @Query("SELECT t FROM AiPromptTemplate t WHERE t.copilotType = :type AND (t.organizationId = :orgId OR t.organizationId IS NULL) AND t.isDefault = true")
    Optional<AiPromptTemplate> findDefaultByTypeAndOrganization(@Param("type") String copilotType, @Param("orgId") Long organizationId);

    @Query("SELECT t FROM AiPromptTemplate t WHERE t.organizationId = :orgId AND t.copilotType = :type")
    List<AiPromptTemplate> findByOrganizationAndType(@Param("orgId") Long organizationId, @Param("type") String copilotType);
}
