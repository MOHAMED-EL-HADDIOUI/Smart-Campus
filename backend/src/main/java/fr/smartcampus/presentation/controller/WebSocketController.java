package fr.smartcampus.presentation.controller;

import fr.smartcampus.shared.dto.websocket.ChatMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
@Tag(name = "WebSocket", description = "WebSocket messaging endpoints")
public class WebSocketController {

    @MessageMapping("/chat")
    @SendToUser("/queue/messages")
    @Operation(summary = "Send chat message via WebSocket (private to the sender's user)")
    public ChatMessage handleChatMessage(@Payload ChatMessage message, Principal principal) {
        // SECURITY: echo back only to the sender (per-user queue), never to
        // a shared /topic/messages broadcast that cross-tenant leakage.
        String user = principal != null ? principal.getName() : "anonymous";
        log.info("WebSocket message received from user {}: {}", user, message.getContent());
        return message;
    }
}
