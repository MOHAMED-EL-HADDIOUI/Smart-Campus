package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ExamService;
import fr.smartcampus.domain.entity.Exam;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.ExamRequest;
import fr.smartcampus.shared.dto.response.ExamResponse;
import fr.smartcampus.shared.enums.ExamType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/v1/exams")
@RequiredArgsConstructor
@Tag(name = "Exams", description = "Exam management")
public class ExamController extends BaseApiController {

    private final ExamService examService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all exams")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ExamResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Exam> result = examService.getAll(pageable);
        PaginatedResponse<ExamResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an exam by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam found"),
            @ApiResponse(responseCode = "404", description = "Exam not found")
    })
    public ResponseEntity<ExamResponse> getById(@PathVariable Long id) {
        Exam exam = examService.getById(id);
        return ResponseEntity.ok(toResponse(exam));
    }

    @GetMapping("/code/{examCode}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an exam by code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam found"),
            @ApiResponse(responseCode = "404", description = "Exam not found")
    })
    public ResponseEntity<ExamResponse> getByCode(@PathVariable String examCode) {
        Exam exam = examService.getByCode(examCode);
        return ResponseEntity.ok(toResponse(exam));
    }

    @GetMapping("/session/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exams by session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ExamResponse>> getBySession(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Exam> result = examService.getBySession(sessionId, pageable);
        PaginatedResponse<ExamResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/module/{module}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exams by module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully")
    })
    public ResponseEntity<List<ExamResponse>> getByModule(@PathVariable String module) {
        List<Exam> exams = examService.getByModule(module);
        return ResponseEntity.ok(exams.stream().map(this::toResponse).toList());
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exams by type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully")
    })
    public ResponseEntity<List<ExamResponse>> getByType(@PathVariable ExamType type) {
        List<Exam> exams = examService.getByType(type);
        return ResponseEntity.ok(exams.stream().map(this::toResponse).toList());
    }

    @GetMapping("/date/{date}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exams by date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully")
    })
    public ResponseEntity<List<ExamResponse>> getByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Exam> exams = examService.getByDate(date);
        return ResponseEntity.ok(exams.stream().map(this::toResponse).toList());
    }

    @GetMapping("/date-range")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exams by date range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully")
    })
    public ResponseEntity<List<ExamResponse>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<Exam> exams = examService.getByDateRange(start, end);
        return ResponseEntity.ok(exams.stream().map(this::toResponse).toList());
    }

    @GetMapping("/room/{roomId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get exams by room")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exams retrieved successfully")
    })
    public ResponseEntity<List<ExamResponse>> getByRoom(@PathVariable Long roomId) {
        List<Exam> exams = examService.getByRoom(roomId);
        return ResponseEntity.ok(exams.stream().map(this::toResponse).toList());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN')")
    @Operation(summary = "Create a new exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Exam created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ExamResponse> create(@Valid @RequestBody ExamRequest request) {
        Exam exam = Exam.builder()
                .examCode(request.getExamCode())
                .title(request.getTitle())
                .module(request.getModule())
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .roomId(request.getRoomId())
                .examSessionId(request.getExamSessionId())
                .maxMarks(request.getMaxMarks() != null ? request.getMaxMarks() : 20.0)
                .passMarks(request.getPassMarks() != null ? request.getPassMarks() : 10.0)
                .type(request.getType() != null ? ExamType.valueOf(request.getType()) : ExamType.FINAL)
                .build();
        Exam created = examService.create(exam);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN')")
    @Operation(summary = "Update an exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exam updated successfully"),
            @ApiResponse(responseCode = "404", description = "Exam not found")
    })
    public ResponseEntity<ExamResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody ExamRequest request) {
        Exam updated = Exam.builder()
                .title(request.getTitle())
                .module(request.getModule())
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .roomId(request.getRoomId())
                .maxMarks(request.getMaxMarks())
                .passMarks(request.getPassMarks())
                .type(request.getType() != null ? ExamType.valueOf(request.getType()) : null)
                .build();
        Exam result = examService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Exam deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Exam not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        examService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ExamResponse toResponse(Exam e) {
        return ExamResponse.builder()
                .id(e.getId())
                .examCode(e.getExamCode())
                .title(e.getTitle())
                .module(e.getModule())
                .date(e.getDate())
                .startTime(e.getStartTime())
                .endTime(e.getEndTime())
                .roomId(e.getRoomId())
                .examSessionId(e.getExamSessionId())
                .maxMarks(e.getMaxMarks())
                .passMarks(e.getPassMarks())
                .type(e.getType().name())
                .createdAt(e.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(e.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(e.getUpdatedAt() != null ? java.time.LocalDateTime.ofInstant(e.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
