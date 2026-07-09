package fr.smartcampus.shared.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {

    private Long id;
    private String title;
    private String message;
    private String type;
    private Long userId;
    private String link;
    private LocalDateTime timestamp;

    public static NotificationMessage of(String title, String message, String type, Long userId) {
        return NotificationMessage.builder()
                .title(title)
                .message(message)
                .type(type)
                .userId(userId)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
