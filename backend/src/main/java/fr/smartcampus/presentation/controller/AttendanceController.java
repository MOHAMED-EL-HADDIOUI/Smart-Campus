package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AttendanceRecordService;
import fr.smartcampus.application.service.AttendanceSessionService;
import fr.smartcampus.domain.entity.AttendanceRecord;
import fr.smartcampus.domain.entity.AttendanceSession;
import fr.smartcampus.shared.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Attendance management")
public class AttendanceController extends BaseApiController {

    private final AttendanceSessionService sessionService;
    private final AttendanceRecordService recordService;

    @PostMapping("/sessions")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'COORDINATOR')")
    @Operation(summary = "Create attendance session")
    public ResponseEntity<AttendanceSession> createSession(@RequestBody AttendanceSession session) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sessionService.create(session));
    }

    @GetMapping("/sessions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List attendance sessions")
    public ResponseEntity<PaginatedResponse<AttendanceSession>> getSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(sessionService.getAll(pageable));
    }

    @PostMapping("/records")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Record attendance")
    public ResponseEntity<AttendanceRecord> recordAttendance(@RequestBody AttendanceRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recordService.recordAttendance(record));
    }

    @GetMapping("/records/session/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get attendance by session")
    public ResponseEntity<PaginatedResponse<AttendanceRecord>> getBySession(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(recordService.getBySession(sessionId, pageable));
    }

    @GetMapping("/records/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get attendance by student")
    public ResponseEntity<PaginatedResponse<AttendanceRecord>> getByStudent(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(recordService.getByStudent(studentId, pageable));
    }

    @GetMapping("/stats/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get attendance stats for student")
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable Long studentId) {
        return ResponseEntity.ok(recordService.getAttendanceStats(studentId));
    }
}
