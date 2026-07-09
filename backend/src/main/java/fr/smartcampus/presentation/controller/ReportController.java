package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Generate detailed PDF reports")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/departments/{id}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Generate department report as PDF")
    public ResponseEntity<byte[]> generateDepartmentReport(@PathVariable Long id) {
        byte[] pdf = reportService.generateDepartmentReport(id);
        return buildPdfResponse(pdf, "department-report-" + id + ".pdf");
    }

    @GetMapping("/teachers/{id}/workload/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Generate teacher workload report as PDF")
    public ResponseEntity<byte[]> generateTeacherWorkloadReport(@PathVariable Long id) {
        byte[] pdf = reportService.generateTeacherWorkloadReport(id);
        return buildPdfResponse(pdf, "teacher-workload-report-" + id + ".pdf");
    }

    @GetMapping("/academic-years/{id}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Generate academic year report as PDF")
    public ResponseEntity<byte[]> generateAcademicYearReport(@PathVariable Long id) {
        byte[] pdf = reportService.generateAcademicYearReport(id);
        return buildPdfResponse(pdf, "academic-year-report-" + id + ".pdf");
    }

    @GetMapping("/modules/{id}/coordination/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Generate module coordination report as PDF")
    public ResponseEntity<byte[]> generateModuleCoordinationReport(@PathVariable Long id) {
        byte[] pdf = reportService.generateModuleCoordinationReport(id);
        return buildPdfResponse(pdf, "module-coordination-report-" + id + ".pdf");
    }

    private ResponseEntity<byte[]> buildPdfResponse(byte[] content, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(content);
    }
}
