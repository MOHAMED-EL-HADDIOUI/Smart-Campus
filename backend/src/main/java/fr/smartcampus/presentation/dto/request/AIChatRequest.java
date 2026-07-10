package fr.smartcampus.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AIChatRequest(
        @NotBlank(message = "Message is required")
        @Size(max = 10000, message = "Message must be at most 10000 characters")
        String message,

        @Size(max = 50, message = "Chat type must be at most 50 characters")
        String chatType
) {
    public AIChatRequest {
        if (chatType == null || chatType.isBlank()) {
            chatType = "GENERAL";
        }
    }
}
