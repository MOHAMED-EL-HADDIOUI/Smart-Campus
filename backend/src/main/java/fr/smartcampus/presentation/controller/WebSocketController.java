package fr.smartcampus.presentation.controller;

import fr.smartcampus.shared.dto.websocket.ChatMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
@Tag(name = "WebSocket", description = "WebSocket messaging endpoints")
public class WebSocketController {

    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    @Operation(summary = "Send chat message via WebSocket")
    public ChatMessage handleChatMessage(@Payload ChatMessage message) {
        log.info("WebSocket message received from {}: {}", message.getSender(), message.getContent());
        return message;
    }
}
