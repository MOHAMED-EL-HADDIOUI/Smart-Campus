package fr.smartcampus.infrastructure.persistence.repository.ai;

import fr.smartcampus.domain.entity.ai.AiMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiMessageRepository extends JpaRepository<AiMessage, Long> {

    Page<AiMessage> findByConversationIdOrderByCreatedAtAsc(Long conversationId, Pageable pageable);

    List<AiMessage> findByConversationIdOrderByCreatedAtAsc(Long conversationId);

    List<AiMessage> findByConversationIdAndRole(Long conversationId, String role);

    @Query("SELECT m FROM AiMessage m WHERE m.conversationId = :convId ORDER BY m.createdAt DESC")
    List<AiMessage> findRecentByConversation(@Param("convId") Long conversationId);

    @Query("SELECT COUNT(m) FROM AiMessage m WHERE m.conversationId = :convId")
    long countByConversationId(@Param("convId") Long conversationId);

    @Query("SELECT SUM(m.tokenCount) FROM AiMessage m WHERE m.conversationId = :convId")
    Long getTotalTokensByConversation(@Param("convId") Long conversationId);

    @Query("SELECT AVG(m.latencyMs) FROM AiMessage m WHERE m.organizationId = :orgId")
    Double getAverageLatency(@Param("orgId") Long organizationId);
}
