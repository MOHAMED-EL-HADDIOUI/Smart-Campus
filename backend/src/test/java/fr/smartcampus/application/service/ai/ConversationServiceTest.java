package fr.smartcampus.application.service.ai;

import fr.smartcampus.domain.entity.ai.AiConversation;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiConversationRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {

    @Mock
    private AiConversationRepository conversationRepository;

    @Mock
    private fr.smartcampus.infrastructure.persistence.repository.ai.AiMessageRepository messageRepository;

    @InjectMocks
    private ConversationService conversationService;

    @Test
    void getConversation_shouldReturnConversationWhenFound() {
        AiConversation conversation = AiConversation.builder()
                .id(1L)
                .organizationId(1L)
                .userId(1L)
                .copilotType("student")
                .build();

        when(conversationRepository.findByOrganizationIdAndId(1L, 1L))
                .thenReturn(Optional.of(conversation));

        AiConversation result = conversationService.getConversation(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(result.getCopilotType()).isEqualTo("student");
    }

    @Test
    void getConversation_shouldThrowWhenNotFound() {
        when(conversationRepository.findByOrganizationIdAndId(1L, 99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> conversationService.getConversation(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Conversation");
    }

    @Test
    void updateTitle_shouldUpdateTitle() {
        AiConversation conversation = AiConversation.builder()
                .id(1L)
                .organizationId(1L)
                .title("Old Title")
                .build();

        when(conversationRepository.findByOrganizationIdAndId(1L, 1L))
                .thenReturn(Optional.of(conversation));
        when(conversationRepository.save(any(AiConversation.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AiConversation result = conversationService.updateTitle(1L, 1L, "New Title");

        assertThat(result.getTitle()).isEqualTo("New Title");
    }

    @Test
    void togglePin_shouldTogglePinnedStatus() {
        AiConversation conversation = AiConversation.builder()
                .id(1L)
                .organizationId(1L)
                .isPinned(false)
                .build();

        when(conversationRepository.findByOrganizationIdAndId(1L, 1L))
                .thenReturn(Optional.of(conversation));
        when(conversationRepository.save(any(AiConversation.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AiConversation result = conversationService.togglePin(1L, 1L);

        assertThat(result.isPinned()).isTrue();
    }

    @Test
    void archive_shouldSetArchivedTrue() {
        AiConversation conversation = AiConversation.builder()
                .id(1L)
                .organizationId(1L)
                .status(AiConversation.STATUS_ACTIVE)
                .isArchived(false)
                .build();

        when(conversationRepository.findByOrganizationIdAndId(1L, 1L))
                .thenReturn(Optional.of(conversation));
        when(conversationRepository.save(any(AiConversation.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AiConversation result = conversationService.archive(1L, 1L);

        assertThat(result.isArchived()).isTrue();
        assertThat(result.getStatus()).isEqualTo(AiConversation.STATUS_ARCHIVED);
    }
}
