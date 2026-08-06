package fr.smartcampus.infrastructure.persistence.repository.ai;

import fr.smartcampus.domain.entity.ai.AiCitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiCitationRepository extends JpaRepository<AiCitation, Long> {

    List<AiCitation> findByMessageId(Long messageId);

    List<AiCitation> findByDocumentId(Long documentId);
}
