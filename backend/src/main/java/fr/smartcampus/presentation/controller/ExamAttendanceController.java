package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ExamAttendanceService;
import fr.smartcampus.domain.entity.ExamAttendance;
import fr.smartcampus.shared.dto.request.ExamAttendanceRequest;
import fr.smartcampus.shared.dto.response.ExamAttendanceResponse;
import fr.smartcampus.shared.enums.AttendanceStatus;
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
@RequestMapping("/v1/exam-attendances")
@RequiredArgsConstructor
@Tag(name = "Exam Attendances", description = "Exam attendance management")
public class ExamAttendanceController extends BaseApiController {

    private final ExamAttendanceService examAttendanceService;

    @GetMapping("/exam/{examId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get attendances by exam")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendances retrieved successfully")
    })
    public ResponseEntity<List<ExamAttendanceResponse>> getByExamId(@PathVariable Long examId) {
        List<ExamAttendance> attendances = examAttendanceService.getByExamId(examId);
        return ResponseEntity.ok(attendances.stream().map(this::toResponse).toList());
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get attendances by student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendances retrieved successfully")
    })
    public ResponseEntity<List<ExamAttendanceResponse>> getByStudentId(@PathVariable Long studentId) {
        List<ExamAttendance> attendances = examAttendanceService.getByStudentId(studentId);
        return ResponseEntity.ok(attendances.stream().map(this::toResponse).toList());
    }

    @GetMapping("/exam/{examId}/status/{status}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get attendances by exam and status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendances retrieved successfully")
    })
    public ResponseEntity<List<ExamAttendanceResponse>> getByExamAndStatus(
            @PathVariable Long examId, @PathVariable AttendanceStatus status) {
        List<ExamAttendance> attendances = examAttendanceService.getByExamAndStatus(examId, status);
        return ResponseEntity.ok(attendances.stream().map(this::toResponse).toList());
    }

    @GetMapping("/exam/{examId}/count")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Count attendances by exam and status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Count retrieved successfully")
    })
    public ResponseEntity<Map<String, Long>> countByExamAndStatus(@PathVariable Long examId) {
        long present = examAttendanceService.countByExamAndStatus(examId, AttendanceStatus.PRESENT);
        long absent = examAttendanceService.countByExamAndStatus(examId, AttendanceStatus.ABSENT);
        long late = examAttendanceService.countByExamAndStatus(examId, AttendanceStatus.LATE);
        long excused = examAttendanceService.countByExamAndStatus(examId, AttendanceStatus.EXCUSED);
        return ResponseEntity.ok(Map.of(
                "present", present,
                "absent", absent,
                "late", late,
                "excused", excused
        ));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN', 'PROFESSOR')")
    @Operation(summary = "Create an attendance record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Attendance created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ExamAttendanceResponse> create(@Valid @RequestBody ExamAttendanceRequest request) {
        ExamAttendance attendance = ExamAttendance.builder()
                .examId(request.getExamId())
                .studentId(request.getStudentId())
                .status(request.getStatus() != null ?
                        AttendanceStatus.valueOf(request.getStatus()) : AttendanceStatus.PRESENT)
                .arrivalTime(request.getArrivalTime())
                .remarks(request.getRemarks())
                .build();
        ExamAttendance created = examAttendanceService.create(attendance);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'EXAM_ADMIN', 'PROFESSOR')")
    @Operation(summary = "Update attendance status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Attendance not found")
    })
    public ResponseEntity<ExamAttendanceResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam AttendanceStatus status,
            @RequestParam(required = false) String remarks) {
        ExamAttendance result = examAttendanceService.updateStatus(id, status, remarks);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an attendance record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Attendance deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Attendance not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        examAttendanceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ExamAttendanceResponse toResponse(ExamAttendance ea) {
        return ExamAttendanceResponse.builder()
                .id(ea.getId())
                .examId(ea.getExamId())
                .studentId(ea.getStudentId())
                .status(ea.getStatus().name())
                .arrivalTime(ea.getArrivalTime())
                .remarks(ea.getRemarks())
                .createdAt(ea.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(ea.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(ea.getUpdatedAt() != null ? java.time.LocalDateTime.ofInstant(ea.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
