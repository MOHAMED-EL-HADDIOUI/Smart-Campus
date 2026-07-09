package fr.smartcampus.application.service;

import fr.smartcampus.shared.dto.websocket.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendToUser(Long userId, NotificationMessage message) {
        String destination = "/queue/user/" + userId;
        log.info("Sending notification to user {} at {}", userId, destination);
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                message
        );
    }

    public void broadcast(NotificationMessage message) {
        log.info("Broadcasting announcement to /topic/announcements");
        messagingTemplate.convertAndSend("/topic/announcements", message);
    }

    public void sendToTopic(String topic, Object payload) {
        log.info("Sending message to /topic/{}", topic);
        messagingTemplate.convertAndSend("/topic/" + topic, payload);
    }

    public void sendNotificationUpdate(Long userId) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications/update",
                System.currentTimeMillis()
        );
    }
}
