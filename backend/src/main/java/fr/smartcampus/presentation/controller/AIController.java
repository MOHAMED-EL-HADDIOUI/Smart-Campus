package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AIService;
import fr.smartcampus.domain.entity.AIChat;
import fr.smartcampus.shared.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/ai")
@RequiredArgsConstructor
@Tag(name = "AI Services", description = "AI-powered chat and analytics")
public class AIController extends BaseApiController {

    private final AIService aiService;

    @PostMapping("/chat")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Send a chat message to AI")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Chat response generated"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<AIChat> chat(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        String message = (String) body.get("message");
        String chatType = (String) body.getOrDefault("chatType", "GENERAL");
        AIChat response = aiService.chat(userId, message, chatType);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/chat/history")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get AI chat history for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chat history retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<AIChat>> getChatHistory(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<AIChat> result = aiService.getChatHistory(userId, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/student/{id}/risk")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get student risk prediction")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Risk prediction generated"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Map<String, Object>> getStudentRisk(@PathVariable Long id) {
        return ResponseEntity.ok(aiService.getStudentRiskPrediction(id));
    }

    @GetMapping("/dashboard/insights")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get AI-powered dashboard insights")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Insights generated successfully")
    })
    public ResponseEntity<Map<String, Object>> getDashboardInsights() {
        return ResponseEntity.ok(aiService.getDashboardInsights());
    }

    @PostMapping("/query")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Execute a natural language query")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Query processed successfully")
    })
    public ResponseEntity<Map<String, Object>> naturalLanguageQuery(@RequestBody Map<String, String> body) {
        String query = body.get("query");
        return ResponseEntity.ok(aiService.naturalLanguageQuery(query));
    }
}
