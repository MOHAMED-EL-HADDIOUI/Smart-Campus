package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "System analytics and reporting")
public class AnalyticsController extends BaseApiController {

    private final AnalyticsService analyticsService;

    @GetMapping("/enrollment")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get enrollment analytics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Analytics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getEnrollmentAnalytics() {
        return ResponseEntity.ok(analyticsService.getEnrollmentAnalytics());
    }

    @GetMapping("/graduation")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get graduation analytics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Analytics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getGraduationAnalytics() {
        return ResponseEntity.ok(analyticsService.getGraduationAnalytics());
    }

    @GetMapping("/teacher-workload")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get teacher workload analytics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Analytics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getTeacherWorkloadAnalytics() {
        return ResponseEntity.ok(analyticsService.getTeacherWorkloadAnalytics());
    }

    @GetMapping("/department-performance")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get department performance analytics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Analytics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getDepartmentPerformanceAnalytics() {
        return ResponseEntity.ok(analyticsService.getDepartmentPerformanceAnalytics());
    }

    @GetMapping("/student-success")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get student success analytics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Analytics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getStudentSuccessAnalytics() {
        return ResponseEntity.ok(analyticsService.getStudentSuccessAnalytics());
    }

    @GetMapping("/overview")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get overview analytics combining all metrics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Overview analytics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getOverviewAnalytics() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("enrollment", analyticsService.getEnrollmentAnalytics());
        overview.put("graduation", analyticsService.getGraduationAnalytics());
        overview.put("teacherWorkload", analyticsService.getTeacherWorkloadAnalytics());
        overview.put("departmentPerformance", analyticsService.getDepartmentPerformanceAnalytics());
        overview.put("studentSuccess", analyticsService.getStudentSuccessAnalytics());
        return ResponseEntity.ok(overview);
    }
}
