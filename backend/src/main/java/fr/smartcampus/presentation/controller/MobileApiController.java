package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.*;
import fr.smartcampus.domain.entity.*;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.mobile.*;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mobile/v1")
@RequiredArgsConstructor
@Tag(name = "Mobile API", description = "Optimized endpoints for mobile clients")
public class MobileApiController extends BaseApiController {

    private final StudentService studentService;
    private final ModuleService moduleService;
    private final GradeService gradeService;
    private final NotificationService notificationService;
    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get compact dashboard data for mobile")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard data retrieved successfully")
    })
    public ResponseEntity<MobileDashboardResponse> getDashboard() {
        Map<String, Object> stats = dashboardService.getStats();
        return ResponseEntity.ok(MobileDashboardResponse.builder()
                .totalStudents(stats.get("totalStudents") != null ? ((Number) stats.get("totalStudents")).intValue() : 0)
                .totalModules(stats.get("totalModules") != null ? ((Number) stats.get("totalModules")).intValue() : 0)
                .totalDepartments(stats.get("totalDepartments") != null ? ((Number) stats.get("totalDepartments")).intValue() : 0)
                .totalTeachers(stats.get("totalTeachers") != null ? ((Number) stats.get("totalTeachers")).intValue() : 0)
                .build());
    }

    @GetMapping("/students")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get paginated students with minimal fields")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<MobileStudentResponse>> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = createPageable(page, size, "id", "asc");
        PaginatedResponse<Student> result = studentService.getAll(pageable);
        PaginatedResponse<MobileStudentResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toMobileStudentResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/students/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get student by ID with essential info")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student found"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<MobileStudentResponse> getStudentById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        return ResponseEntity.ok(toMobileStudentResponse(student));
    }

    @GetMapping("/modules")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get modules list with essential info")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Modules retrieved successfully")
    })
    public ResponseEntity<List<MobileModuleResponse>> getModules() {
        Pageable pageable = createPageable(0, 100, "id", "asc");
        PaginatedResponse<Module> result = moduleService.getAll(pageable);
        return ResponseEntity.ok(result.getContent().stream().map(this::toMobileModuleResponse).toList());
    }

    @GetMapping("/grades/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get grades summary for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Grades retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<List<MobileGradeResponse>> getGrades(@PathVariable Long studentId) {
        List<Grade> grades = gradeService.getByStudent(studentId);
        return ResponseEntity.ok(grades.stream().map(this::toMobileGradeResponse).toList());
    }

    @GetMapping("/schedule/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get schedule for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Schedule retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<List<MobileScheduleResponse>> getSchedule(@PathVariable Long studentId) {
        studentService.getById(studentId);
        Pageable pageable = createPageable(0, 100, "id", "asc");
        PaginatedResponse<Module> result = moduleService.getAll(pageable);
        return ResponseEntity.ok(result.getContent().stream()
                .map(m -> MobileScheduleResponse.builder()
                        .id(m.getId())
                        .moduleName(m.getTitre())
                        .build())
                .toList());
    }

    @GetMapping("/attendance/{studentId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get attendance summary for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendance retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Map<String, Object>> getAttendance(@PathVariable Long studentId) {
        studentService.getById(studentId);
        Map<String, Object> attendance = new HashMap<>();
        attendance.put("studentId", studentId);
        attendance.put("totalSessions", 0);
        attendance.put("attendedSessions", 0);
        attendance.put("attendanceRate", 0.0);
        return ResponseEntity.ok(attendance);
    }

    private MobileStudentResponse toMobileStudentResponse(Student s) {
        return MobileStudentResponse.builder()
                .id(s.getId())
                .studentCode(s.getStudentCode())
                .firstName(s.getFirstName())
                .lastName(s.getLastName())
                .email(s.getEmail())
                .status(s.getStatus() != null ? s.getStatus().name() : null)
                .currentLevel(s.getCurrentLevel())
                .gpa(s.getGpa())
                .filiereId(s.getFiliereId())
                .build();
    }

    private MobileModuleResponse toMobileModuleResponse(Module m) {
        return MobileModuleResponse.builder()
                .id(m.getId())
                .name(m.getTitre())
                .description(m.getDescription())
                .accreditationId(m.getAccreditation() != null ? m.getAccreditation().getId() : null)
                .build();
    }

    private MobileGradeResponse toMobileGradeResponse(Grade g) {
        return MobileGradeResponse.builder()
                .id(g.getId())
                .semester(g.getSemester())
                .overallGrade(g.getOverallGrade())
                .gradeLetter(g.getGradeLetter())
                .ectsCredits(g.getEctsCredits())
                .status(g.getStatus())
                .build();
    }
}
