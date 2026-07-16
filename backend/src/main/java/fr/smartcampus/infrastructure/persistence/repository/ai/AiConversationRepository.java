package fr.smartcampus.infrastructure.persistence.repository.ai;

import fr.smartcampus.domain.entity.ai.AiConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {

    Page<AiConversation> findByOrganizationIdAndUserIdOrderByLastMessageAtDesc(
            Long organizationId, Long userId, Pageable pageable);

    List<AiConversation> findByOrganizationIdAndUserIdAndCopilotTypeOrderByLastMessageAtDesc(
            Long organizationId, Long userId, String copilotType);

    Optional<AiConversation> findByOrganizationIdAndId(Long organizationId, Long id);

    @Query("SELECT c FROM AiConversation c WHERE c.organizationId = :orgId AND c.isPinned = true AND c.isArchived = false ORDER BY c.lastMessageAt DESC")
    List<AiConversation> findPinnedByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT c FROM AiConversation c WHERE c.organizationId = :orgId AND c.isArchived = false ORDER BY c.lastMessageAt DESC")
    List<AiConversation> findActiveByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT c FROM AiConversation c WHERE c.organizationId = :orgId AND c.status = 'active' AND c.isArchived = false ORDER BY c.lastMessageAt DESC")
    List<AiConversation> findRecentByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT COUNT(c) FROM AiConversation c WHERE c.organizationId = :orgId")
    long countByOrganizationId(@Param("orgId") Long organizationId);

    @Query("SELECT SUM(c.totalTokens) FROM AiConversation c WHERE c.organizationId = :orgId")
    Long getTotalTokensByOrganization(@Param("orgId") Long organizationId);
}
