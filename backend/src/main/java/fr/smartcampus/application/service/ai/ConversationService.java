package fr.smartcampus.application.service.ai;

import fr.smartcampus.domain.entity.ai.AiConversation;
import fr.smartcampus.domain.entity.ai.AiMessage;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiConversationRepository;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiMessageRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ConversationService {

    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;

    @Transactional(readOnly = true)
    public Page<AiConversation> getConversations(Long organizationId, Long userId, Pageable pageable) {
        return conversationRepository.findByOrganizationIdAndUserIdOrderByLastMessageAtDesc(
                organizationId, userId, pageable);
    }

    @Transactional(readOnly = true)
    public AiConversation getConversation(Long organizationId, Long conversationId) {
        return conversationRepository.findByOrganizationIdAndId(organizationId, conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation", conversationId));
    }

    @Transactional(readOnly = true)
    public List<AiMessage> getMessages(Long organizationId, Long conversationId) {
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    public AiConversation updateTitle(Long organizationId, Long conversationId, String title) {
        AiConversation conversation = getConversation(organizationId, conversationId);
        conversation.setTitle(title);
        return conversationRepository.save(conversation);
    }

    public AiConversation togglePin(Long organizationId, Long conversationId) {
        AiConversation conversation = getConversation(organizationId, conversationId);
        conversation.setPinned(!conversation.isPinned());
        return conversationRepository.save(conversation);
    }

    public AiConversation archive(Long organizationId, Long conversationId) {
        AiConversation conversation = getConversation(organizationId, conversationId);
        conversation.setStatus(AiConversation.STATUS_ARCHIVED);
        conversation.setArchived(true);
        return conversationRepository.save(conversation);
    }

    public AiConversation unarchive(Long organizationId, Long conversationId) {
        AiConversation conversation = getConversation(organizationId, conversationId);
        conversation.setStatus(AiConversation.STATUS_ACTIVE);
        conversation.setArchived(false);
        return conversationRepository.save(conversation);
    }

    public void deleteConversation(Long organizationId, Long conversationId) {
        AiConversation conversation = getConversation(organizationId, conversationId);
        conversationRepository.delete(conversation);
        log.info("Conversation {} deleted from org {}", conversationId, organizationId);
    }

    @Transactional(readOnly = true)
    public long getConversationCount(Long organizationId, Long userId) {
        return conversationRepository.findByOrganizationIdAndUserIdOrderByLastMessageAtDesc(
                organizationId, userId, Pageable.unpaged()).getTotalElements();
    }

    @Transactional(readOnly = true)
    public long getTotalTokens(Long organizationId) {
        Long tokens = conversationRepository.getTotalTokensByOrganization(organizationId);
        return tokens != null ? tokens : 0L;
    }
}
