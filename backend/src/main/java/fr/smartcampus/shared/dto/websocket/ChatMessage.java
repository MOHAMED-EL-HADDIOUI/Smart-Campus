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
public class ChatMessage {

    private String content;
    private String sender;
    private Long senderId;
    private Long recipientId;
    private String type;
    private LocalDateTime timestamp;

    public static ChatMessage of(String content, String sender, Long senderId) {
        return ChatMessage.builder()
                .content(content)
                .sender(sender)
                .senderId(senderId)
                .type("CHAT")
                .timestamp(LocalDateTime.now())
                .build();
    }
}
