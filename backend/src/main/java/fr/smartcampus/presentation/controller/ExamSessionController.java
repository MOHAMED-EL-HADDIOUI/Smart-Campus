package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ExamSessionService;
import fr.smartcampus.domain.entity.ExamSession;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.ExamSessionRequest;
import fr.smartcampus.shared.dto.response.ExamSessionResponse;
import fr.smartcampus.shared.enums.ExamSessionStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/exam-sessions")
@RequiredArgsConstructor
@Tag(name = "Exam Sessions", description = "Exam session management")
public class ExamSessionController extends BaseApiController {

    private final ExamSessionService examSessionService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all exam sessions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam sessions retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ExamSessionResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<ExamSession> result = examSessionService.getAll(pageable);
        PaginatedResponse<ExamSessionResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an exam session by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam session found"),
            @ApiResponse(responseCode = "404", description = "Exam session not found")
    })
    public ResponseEntity<ExamSessionResponse> getById(@PathVariable Long id) {
        ExamSession examSession = examSessionService.getById(id);
        return ResponseEntity.ok(toResponse(examSession));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exam sessions by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam sessions retrieved successfully")
    })
    public ResponseEntity<List<ExamSessionResponse>> getByStatus(@PathVariable ExamSessionStatus status) {
        List<ExamSession> examSessions = examSessionService.getByStatus(status);
        return ResponseEntity.ok(examSessions.stream().map(this::toResponse).toList());
    }

    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get active exam sessions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active exam sessions retrieved successfully")
    })
    public ResponseEntity<List<ExamSessionResponse>> getActiveSessions() {
        List<ExamSession> examSessions = examSessionService.getActiveSessions();
        return ResponseEntity.ok(examSessions.stream().map(this::toResponse).toList());
    }

    @GetMapping("/by-annee/{anneeUniversitaireId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exam sessions by academic year")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam sessions retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ExamSessionResponse>> getByAnnee(
            @PathVariable Long anneeUniversitaireId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<ExamSession> result = examSessionService.getByAnneeUniversitaire(anneeUniversitaireId, pageable);
        PaginatedResponse<ExamSessionResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN')")
    @Operation(summary = "Create a new exam session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Exam session created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ExamSessionResponse> create(@Valid @RequestBody ExamSessionRequest request) {
        ExamSession examSession = ExamSession.builder()
                .name(request.getName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .anneeUniversitaireId(request.getAnneeUniversitaireId())
                .build();
        ExamSession created = examSessionService.create(examSession);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN')")
    @Operation(summary = "Update an exam session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam session updated successfully"),
            @ApiResponse(responseCode = "404", description = "Exam session not found")
    })
    public ResponseEntity<ExamSessionResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody ExamSessionRequest request) {
        ExamSession updated = ExamSession.builder()
                .name(request.getName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .anneeUniversitaireId(request.getAnneeUniversitaireId())
                .build();
        ExamSession result = examSessionService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN')")
    @Operation(summary = "Update exam session status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Exam session not found")
    })
    public ResponseEntity<ExamSessionResponse> updateStatus(@PathVariable Long id,
                                                             @RequestParam ExamSessionStatus status) {
        ExamSession result = examSessionService.updateStatus(id, status);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an exam session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Exam session deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Exam session not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        examSessionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ExamSessionResponse toResponse(ExamSession es) {
        return ExamSessionResponse.builder()
                .id(es.getId())
                .name(es.getName())
                .startDate(es.getStartDate())
                .endDate(es.getEndDate())
                .status(es.getStatus().name())
                .anneeUniversitaireId(es.getAnneeUniversitaireId())
                .createdAt(es.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(es.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(es.getUpdatedAt() != null ? java.time.LocalDateTime.ofInstant(es.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
