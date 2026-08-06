package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ExamMarkService;
import fr.smartcampus.domain.entity.ExamMark;
import fr.smartcampus.shared.dto.request.ExamMarkRequest;
import fr.smartcampus.shared.dto.response.ExamMarkResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/exam-marks")
@RequiredArgsConstructor
@Tag(name = "Exam Marks", description = "Exam marks management")
public class ExamMarkController extends BaseApiController {

    private final ExamMarkService examMarkService;

    @GetMapping("/exam/{examId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get marks by exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Marks retrieved successfully")
    })
    public ResponseEntity<List<ExamMarkResponse>> getByExamId(@PathVariable Long examId) {
        List<ExamMark> marks = examMarkService.getByExamId(examId);
        return ResponseEntity.ok(marks.stream().map(this::toResponse).toList());
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get marks by student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Marks retrieved successfully")
    })
    public ResponseEntity<List<ExamMarkResponse>> getByStudentId(@PathVariable Long studentId) {
        List<ExamMark> marks = examMarkService.getByStudentId(studentId);
        return ResponseEntity.ok(marks.stream().map(this::toResponse).toList());
    }

    @GetMapping("/exam/{examId}/passed/{passed}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get marks by exam and pass status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Marks retrieved successfully")
    })
    public ResponseEntity<List<ExamMarkResponse>> getByExamAndPassed(
            @PathVariable Long examId, @PathVariable Boolean passed) {
        List<ExamMark> marks = examMarkService.getByExamAndPassed(examId, passed);
        return ResponseEntity.ok(marks.stream().map(this::toResponse).toList());
    }

    @GetMapping("/exam/{examId}/statistics")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get statistics for an exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Double>> getExamStatistics(@PathVariable Long examId) {
        Double average = examMarkService.getAverageByExam(examId);
        Double max = examMarkService.getMaxByExam(examId);
        Double min = examMarkService.getMinByExam(examId);
        List<ExamMark> allMarks = examMarkService.getByExamId(examId);
        long passed = allMarks.stream().filter(ExamMark::getIsPassed).count();
        return ResponseEntity.ok(Map.of(
                "average", average != null ? average : 0.0,
                "max", max != null ? max : 0.0,
                "min", min != null ? min : 0.0,
                "passRate", allMarks.isEmpty() ? 0.0 : (double) passed / allMarks.size() * 100
        ));
    }

    @GetMapping("/student/{studentId}/average")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get average marks for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Average retrieved successfully")
    })
    public ResponseEntity<Map<String, Double>> getStudentAverage(@PathVariable Long studentId) {
        Double average = examMarkService.getAverageByStudent(studentId);
        return ResponseEntity.ok(Map.of("average", average != null ? average : 0.0));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN', 'PROFESSOR')")
    @Operation(summary = "Create a mark record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Mark created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ExamMarkResponse> create(@Valid @RequestBody ExamMarkRequest request) {
        ExamMark mark = ExamMark.builder()
                .examId(request.getExamId())
                .studentId(request.getStudentId())
                .marksObtained(request.getMarksObtained())
                .gradeLetter(request.getGradeLetter())
                .gradedBy(request.getGradedBy())
                .build();
        ExamMark created = examMarkService.create(mark);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN', 'PROFESSOR')")
    @Operation(summary = "Update a mark record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mark updated successfully"),
            @ApiResponse(responseCode = "404", description = "Mark not found")
    })
    public ResponseEntity<ExamMarkResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody ExamMarkRequest request) {
        ExamMark updated = ExamMark.builder()
                .marksObtained(request.getMarksObtained())
                .gradeLetter(request.getGradeLetter())
                .gradedBy(request.getGradedBy())
                .build();
        ExamMark result = examMarkService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a mark record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Mark deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Mark not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        examMarkService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ExamMarkResponse toResponse(ExamMark em) {
        return ExamMarkResponse.builder()
                .id(em.getId())
                .examId(em.getExamId())
                .studentId(em.getStudentId())
                .marksObtained(em.getMarksObtained())
                .gradeLetter(em.getGradeLetter())
                .isPassed(em.getIsPassed())
                .gradedBy(em.getGradedBy())
                .gradedAt(em.getGradedAt())
                .createdAt(em.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(em.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(em.getUpdatedAt() != null ? java.time.LocalDateTime.ofInstant(em.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
