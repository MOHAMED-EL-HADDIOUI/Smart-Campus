package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Notification;
import fr.smartcampus.infrastructure.persistence.repository.NotificationRepository;
import fr.smartcampus.shared.enums.NotificationType;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification create(String title, String message, String type, Long userId, String link) {
        Notification notification = Notification.builder()
                .title(title)
                .message(message)
                .type(NotificationType.valueOf(type))
                .userId(userId)
                .link(link)
                .build();
        return notificationRepository.save(notification);
    }

    public Page<Notification> getByUserId(Long userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public Notification markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        Page<Notification> unread = notificationRepository.findByUserIdAndReadFalse(userId, Pageable.unpaged());
        unread.getContent().forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread.getContent());
    }

    @Transactional
    public void delete(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Notification", "id", id);
        }
        notificationRepository.deleteById(id);
    }
}
