package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.GradeService;
import fr.smartcampus.domain.entity.Grade;
import fr.smartcampus.shared.dto.request.GradeRequest;
import fr.smartcampus.shared.dto.response.GPAResponse;
import fr.smartcampus.shared.dto.response.GradeResponse;
import fr.smartcampus.shared.dto.response.TranscriptResponse;
import fr.smartcampus.shared.mapper.GradeMapper;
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

@RestController
@RequestMapping("/v1/grades")
@RequiredArgsConstructor
@Tag(name = "Grades", description = "Grade management")
public class GradeController extends BaseApiController {

    private final GradeService gradeService;
    private final GradeMapper gradeMapper;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Add a new grade")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Grade created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<GradeResponse> addGrade(@Valid @RequestBody GradeRequest request) {
        Grade grade = gradeMapper.toEntity(request);
        Grade created = gradeService.addGrade(grade);
        return ResponseEntity.status(HttpStatus.CREATED).body(gradeMapper.toResponse(created));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all grades")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grades retrieved successfully")
    })
    public ResponseEntity<List<GradeResponse>> getAllGrades() {
        List<Grade> grades = gradeService.getAll();
        return ResponseEntity.ok(grades.stream().map(gradeMapper::toResponse).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get grade by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grade retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Grade not found")
    })
    public ResponseEntity<GradeResponse> getById(@PathVariable Long id) {
        Grade grade = gradeService.getById(id);
        return ResponseEntity.ok(gradeMapper.toResponse(grade));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get grades by student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grades retrieved successfully")
    })
    public ResponseEntity<List<GradeResponse>> getByStudent(@PathVariable Long studentId) {
        List<Grade> grades = gradeService.getByStudent(studentId);
        return ResponseEntity.ok(grades.stream().map(gradeMapper::toResponse).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Update a grade")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grade updated successfully"),
            @ApiResponse(responseCode = "404", description = "Grade not found")
    })
    public ResponseEntity<GradeResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody GradeRequest request) {
        Grade grade = gradeMapper.toEntity(request);
        Grade result = gradeService.updateGrade(id, grade);
        return ResponseEntity.ok(gradeMapper.toResponse(result));
    }

    @PutMapping("/{id}/validate")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Validate a grade")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grade validated successfully"),
            @ApiResponse(responseCode = "400", description = "Grade already validated"),
            @ApiResponse(responseCode = "404", description = "Grade not found")
    })
    public ResponseEntity<GradeResponse> validate(@PathVariable Long id,
                                                  @RequestParam(required = false) Long validatedBy) {
        Grade validated = gradeService.validateGrade(id, validatedBy);
        return ResponseEntity.ok(gradeMapper.toResponse(validated));
    }

    @PutMapping("/{id}/appeal")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Appeal a grade")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grade appealed successfully"),
            @ApiResponse(responseCode = "400", description = "Grade cannot be appealed"),
            @ApiResponse(responseCode = "404", description = "Grade not found")
    })
    public ResponseEntity<GradeResponse> appeal(@PathVariable Long id,
                                                @RequestParam(required = false) String comments) {
        Grade appealed = gradeService.appealGrade(id, comments);
        return ResponseEntity.ok(gradeMapper.toResponse(appealed));
    }

    @GetMapping("/student/{studentId}/transcript")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get student transcript")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transcript retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No grades found for student")
    })
    public ResponseEntity<TranscriptResponse> getTranscript(@PathVariable Long studentId) {
        TranscriptResponse transcript = gradeService.getStudentTranscript(studentId);
        return ResponseEntity.ok(transcript);
    }

    @GetMapping("/student/{studentId}/gpa")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get student GPA")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "GPA retrieved successfully")
    })
    public ResponseEntity<GPAResponse> getGPA(@PathVariable Long studentId) {
        GPAResponse gpa = gradeService.getStudentGPA(studentId);
        return ResponseEntity.ok(gpa);
    }
}
