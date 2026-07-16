package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ai.ConversationService;
import fr.smartcampus.application.service.ai.FeedbackService;
import fr.smartcampus.domain.entity.ai.AiConversation;
import fr.smartcampus.domain.entity.ai.AiFeedback;
import fr.smartcampus.domain.entity.ai.AiMessage;
import fr.smartcampus.infrastructure.ai.ConversationOrchestrator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/ai")
@RequiredArgsConstructor
@Tag(name = "AI Copilot", description = "AI assistant operations")
public class AiCopilotController extends BaseApiController {

    private final ConversationOrchestrator orchestrator;
    private final ConversationService conversationService;
    private final FeedbackService feedbackService;

    @PostMapping("/chat/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Chat with AI copilot")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Response generated"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<Map<String, Object>> chat(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        
        String message = (String) request.get("message");
        String conversationId = (String) request.get("conversationId");
        String copilotType = (String) request.getOrDefault("copilotType", "student");
        Long userId = getCurrentUserId();

        ConversationOrchestrator.ChatResult result = orchestrator.chat(
                organizationId, userId, conversationId, message, copilotType);

        return ResponseEntity.ok(Map.of(
                "messageId", result.messageId(),
                "content", result.content(),
                "citations", result.citations(),
                "tokens", result.totalTokens(),
                "cost", result.cost(),
                "latencyMs", result.latencyMs()
        ));
    }

    @GetMapping("/conversations/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List conversations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversations retrieved")
    })
    public ResponseEntity<Page<AiConversation>> getConversations(
            @PathVariable Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(conversationService.getConversations(
                organizationId, userId, PageRequest.of(page, size)));
    }

    @GetMapping("/conversations/{organizationId}/{conversationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversation found")
    })
    public ResponseEntity<AiConversation> getConversation(
            @PathVariable Long organizationId,
            @PathVariable Long conversationId) {
        return ResponseEntity.ok(conversationService.getConversation(organizationId, conversationId));
    }

    @GetMapping("/conversations/{organizationId}/{conversationId}/messages")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get conversation messages")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Messages retrieved")
    })
    public ResponseEntity<List<AiMessage>> getMessages(
            @PathVariable Long organizationId,
            @PathVariable Long conversationId) {
        return ResponseEntity.ok(conversationService.getMessages(organizationId, conversationId));
    }

    @PutMapping("/conversations/{organizationId}/{conversationId}/title")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update conversation title")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Title updated")
    })
    public ResponseEntity<AiConversation> updateTitle(
            @PathVariable Long organizationId,
            @PathVariable Long conversationId,
            @RequestBody Map<String, String> request) {
        String title = request.get("title");
        return ResponseEntity.ok(conversationService.updateTitle(organizationId, conversationId, title));
    }

    @PostMapping("/conversations/{organizationId}/{conversationId}/pin")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Toggle pin conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pin toggled")
    })
    public ResponseEntity<AiConversation> togglePin(
            @PathVariable Long organizationId,
            @PathVariable Long conversationId) {
        return ResponseEntity.ok(conversationService.togglePin(organizationId, conversationId));
    }

    @PostMapping("/conversations/{organizationId}/{conversationId}/archive")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Archive conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversation archived")
    })
    public ResponseEntity<AiConversation> archive(
            @PathVariable Long organizationId,
            @PathVariable Long conversationId) {
        return ResponseEntity.ok(conversationService.archive(organizationId, conversationId));
    }

    @DeleteMapping("/conversations/{organizationId}/{conversationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete conversation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Conversation deleted")
    })
    public ResponseEntity<Void> deleteConversation(
            @PathVariable Long organizationId,
            @PathVariable Long conversationId) {
        conversationService.deleteConversation(organizationId, conversationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/feedback")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Submit feedback")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feedback submitted")
    })
    public ResponseEntity<AiFeedback> submitFeedback(@RequestBody Map<String, Object> request) {
        Long messageId = Long.valueOf(request.get("messageId").toString());
        Long organizationId = Long.valueOf(request.get("organizationId").toString());
        Integer rating = request.get("rating") != null ? 
                Integer.valueOf(request.get("rating").toString()) : null;
        String comment = (String) request.get("comment");
        Integer citationRating = request.get("citationRating") != null ?
                Integer.valueOf(request.get("citationRating").toString()) : null;
        boolean isHallucination = Boolean.TRUE.equals(request.get("isHallucination"));

        Long userId = getCurrentUserId();
        return ResponseEntity.ok(feedbackService.submitFeedback(
                messageId, organizationId, userId, rating, comment, citationRating, isHallucination));
    }

    @GetMapping("/feedback/{organizationId}/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get feedback statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getFeedbackStats(@PathVariable Long organizationId) {
        return ResponseEntity.ok(feedbackService.getFeedbackStats(organizationId));
    }

    @GetMapping("/stats/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get AI statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable Long organizationId) {
        long conversations = conversationService.getConversationCount(organizationId, getCurrentUserId());
        long tokens = conversationService.getTotalTokens(organizationId);
        Map<String, Object> feedbackStats = feedbackService.getFeedbackStats(organizationId);

        return ResponseEntity.ok(Map.of(
                "conversations", conversations,
                "totalTokens", tokens,
                "feedback", feedbackStats
        ));
    }

    private Long getCurrentUserId() {
        return 1L; // Simplified - extract from JWT
    }
}
