package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Notification;
import fr.smartcampus.infrastructure.persistence.repository.NotificationRepository;
import fr.smartcampus.shared.enums.NotificationType;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService Tests")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    @DisplayName("Should create notification and return saved entity")
    void create_shouldReturnSavedNotification() {
        Notification saved = Notification.builder()
                .id(1L)
                .title("Test Title")
                .message("Test Message")
                .type(NotificationType.INFO)
                .userId(1L)
                .link("/test")
                .build();

        when(notificationRepository.save(any(Notification.class))).thenReturn(saved);

        Notification result = notificationService.create(
                "Test Title", "Test Message", "INFO", 1L, "/test");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Test Title");
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    @DisplayName("Should return notifications by user id")
    void getByUserId_shouldReturnNotificationsForUser() {
        Notification n1 = Notification.builder().id(1L).title("Title 1").userId(1L).build();
        Notification n2 = Notification.builder().id(2L).title("Title 2").userId(1L).build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<Notification> page = new PageImpl<>(List.of(n1, n2), pageable, 2);

        when(notificationRepository.findByUserId(1L, pageable)).thenReturn(page);

        Page<Notification> result = notificationService.getByUserId(1L, pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return unread count for user")
    void getUnreadCount_shouldReturnCount() {
        when(notificationRepository.countByUserIdAndReadFalse(1L)).thenReturn(5L);

        long result = notificationService.getUnreadCount(1L);

        assertThat(result).isEqualTo(5L);
    }

    @Test
    @DisplayName("Should mark notification as read")
    void markAsRead_shouldMarkNotificationAsRead() {
        Notification notification = Notification.builder()
                .id(1L)
                .title("Title")
                .read(false)
                .build();

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        Notification result = notificationService.markAsRead(1L);

        assertThat(result.isRead()).isTrue();
        verify(notificationRepository).save(notification);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when marking non-existent notification as read")
    void markAsRead_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Notification");
    }

    @Test
    @DisplayName("Should mark all notifications as read for user")
    void markAllAsRead_shouldMarkAllUnreadAsRead() {
        Notification n1 = Notification.builder().id(1L).read(false).build();
        Notification n2 = Notification.builder().id(2L).read(false).build();
        Page<Notification> unreadPage = new PageImpl<>(List.of(n1, n2), Pageable.unpaged(), 2);

        when(notificationRepository.findByUserIdAndReadFalse(1L, Pageable.unpaged())).thenReturn(unreadPage);

        notificationService.markAllAsRead(1L);

        assertThat(n1.isRead()).isTrue();
        assertThat(n2.isRead()).isTrue();
        verify(notificationRepository).saveAll(List.of(n1, n2));
    }

    @Test
    @DisplayName("Should delete notification")
    void delete_shouldDeleteNotification() {
        when(notificationRepository.existsById(1L)).thenReturn(true);

        notificationService.delete(1L);

        verify(notificationRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent notification")
    void delete_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(notificationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> notificationService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Notification");
    }
}
