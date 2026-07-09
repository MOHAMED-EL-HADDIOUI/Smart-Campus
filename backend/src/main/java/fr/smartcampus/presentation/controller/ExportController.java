package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AsyncExportService;
import fr.smartcampus.application.service.DepartementService;
import fr.smartcampus.application.service.EnseignantService;
import fr.smartcampus.application.service.ExportService;
import fr.smartcampus.application.service.ModuleService;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.EnseignantPermanent;
import fr.smartcampus.domain.entity.ExportJob;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.shared.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/export")
@RequiredArgsConstructor
@Tag(name = "Export", description = "Export data to PDF, Excel, CSV (sync and async)")
public class ExportController {

    private final ExportService exportService;
    private final AsyncExportService asyncExportService;
    private final DepartementService departementService;
    private final EnseignantService enseignantService;
    private final ModuleService moduleService;

    // --- Synchronous endpoints (unchanged) ---

    @GetMapping("/departments/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Export departments as PDF")
    public ResponseEntity<byte[]> exportDepartmentsPdf() {
        List<Map<String, String>> data = getDepartmentData();
        String[] headers = {"ID", "Nom"};
        byte[] pdf = exportService.exportToPdf(data, headers, "Departments Report");
        return buildPdfResponse(pdf, "departments.pdf");
    }

    @GetMapping("/departments/excel")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Export departments as Excel")
    public ResponseEntity<byte[]> exportDepartmentsExcel() {
        List<Map<String, String>> data = getDepartmentData();
        String[] headers = {"ID", "Nom"};
        byte[] excel = exportService.exportToExcel(data, headers, "Departments");
        return buildExcelResponse(excel, "departments.xlsx");
    }

    @GetMapping("/departments/csv")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Export departments as CSV")
    public ResponseEntity<byte[]> exportDepartmentsCsv() {
        List<Map<String, String>> data = getDepartmentData();
        String[] headers = {"ID", "Nom"};
        byte[] csv = exportService.exportToCsv(data, headers);
        return buildCsvResponse(csv, "departments.csv");
    }

    @GetMapping("/teachers/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Export teachers as PDF")
    public ResponseEntity<byte[]> exportTeachersPdf() {
        List<Map<String, String>> data = getTeacherData();
        String[] headers = {"ID", "Nom", "Prenom", "Email", "Type"};
        byte[] pdf = exportService.exportToPdf(data, headers, "Teachers Report");
        return buildPdfResponse(pdf, "teachers.pdf");
    }

    @GetMapping("/teachers/excel")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Export teachers as Excel")
    public ResponseEntity<byte[]> exportTeachersExcel() {
        List<Map<String, String>> data = getTeacherData();
        String[] headers = {"ID", "Nom", "Prenom", "Email", "Type"};
        byte[] excel = exportService.exportToExcel(data, headers, "Teachers");
        return buildExcelResponse(excel, "teachers.xlsx");
    }

    @GetMapping("/modules/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Export modules as PDF")
    public ResponseEntity<byte[]> exportModulesPdf() {
        List<Map<String, String>> data = getModuleData();
        String[] headers = {"ID", "Titre", "Description"};
        byte[] pdf = exportService.exportToPdf(data, headers, "Modules Report");
        return buildPdfResponse(pdf, "modules.pdf");
    }

    @GetMapping("/modules/excel")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Export modules as Excel")
    public ResponseEntity<byte[]> exportModulesExcel() {
        List<Map<String, String>> data = getModuleData();
        String[] headers = {"ID", "Titre", "Description"};
        byte[] excel = exportService.exportToExcel(data, headers, "Modules");
        return buildExcelResponse(excel, "modules.xlsx");
    }

    // --- Async export endpoints ---

    @PostMapping("/async/{resourceType}/{format}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Submit an async export job")
    public ResponseEntity<Map<String, Object>> submitAsyncExport(
            @PathVariable String resourceType,
            @PathVariable String format) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(auth);

        ExportJob.ExportFormat exportFormat = switch (format.toLowerCase()) {
            case "pdf" -> ExportJob.ExportFormat.PDF;
            case "excel", "xlsx" -> ExportJob.ExportFormat.EXCEL;
            case "csv" -> ExportJob.ExportFormat.CSV;
            default -> throw new IllegalArgumentException("Unsupported format: " + format);
        };

        List<?> data;
        String[] headers;
        String title;

        switch (resourceType.toLowerCase()) {
            case "departments" -> {
                data = getDepartmentData();
                headers = new String[]{"ID", "Nom"};
                title = "Departments Report";
            }
            case "teachers" -> {
                data = getTeacherData();
                headers = new String[]{"ID", "Nom", "Prenom", "Email", "Type"};
                title = "Teachers Report";
            }
            case "modules" -> {
                data = getModuleData();
                headers = new String[]{"ID", "Titre", "Description"};
                title = "Modules Report";
            }
            default -> throw new IllegalArgumentException("Unsupported resource: " + resourceType);
        }

        String jobId = asyncExportService.submitExportJob(userId, exportFormat, resourceType, data, headers, title);
        asyncExportService.processExportJob(jobId, data, headers, title);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jobId", jobId);
        response.put("status", "PENDING");
        response.put("message", "Export job submitted. Poll GET /v1/export/jobs/" + jobId + " for status.");
        return ResponseEntity.accepted().body(response);
    }

    @GetMapping("/jobs/{jobId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get async export job status")
    public ResponseEntity<Map<String, Object>> getJobStatus(@PathVariable String jobId) {
        ExportJob job = asyncExportService.getJobStatus(jobId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jobId", job.getJobId());
        response.put("status", job.getStatus().name());
        response.put("totalRows", job.getTotalRows());
        response.put("processedRows", job.getProcessedRows());
        response.put("format", job.getFormat().name());
        response.put("resourceType", job.getResourceType());
        response.put("filename", job.getFilename());

        if (job.getStatus() == ExportJob.ExportStatus.COMPLETED) {
            response.put("downloadUrl", "/api/v1/export/jobs/" + jobId + "/download");
        }
        if (job.getStatus() == ExportJob.ExportStatus.FAILED) {
            response.put("error", job.getErrorMessage());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/jobs/{jobId}/download")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Download completed async export file")
    public ResponseEntity<byte[]> downloadExport(@PathVariable String jobId) {
        ExportJob job = asyncExportService.getJobStatus(jobId);

        if (job.getStatus() != ExportJob.ExportStatus.COMPLETED) {
            return ResponseEntity.badRequest().build();
        }

        MediaType mediaType = switch (job.getFormat()) {
            case PDF -> MediaType.APPLICATION_PDF;
            case EXCEL -> MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            case CSV -> MediaType.parseMediaType("text/csv");
        };

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + job.getFilename() + "\"")
                .body(job.getResult());
    }

    @GetMapping("/jobs")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List current user's export jobs")
    public ResponseEntity<List<Map<String, Object>>> listUserJobs() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = getCurrentUserId(auth);
        List<ExportJob> jobs = asyncExportService.getUserJobs(userId);

        List<Map<String, Object>> response = jobs.stream().map(job -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("jobId", job.getJobId());
            map.put("status", job.getStatus().name());
            map.put("format", job.getFormat().name());
            map.put("resourceType", job.getResourceType());
            map.put("totalRows", job.getTotalRows());
            map.put("processedRows", job.getProcessedRows());
            map.put("filename", job.getFilename());
            map.put("createdAt", job.getCreatedAt());
            map.put("completedAt", job.getCompletedAt());
            return map;
        }).toList();

        return ResponseEntity.ok(response);
    }

    // --- Data helpers ---

    private List<Map<String, String>> getDepartmentData() {
        PaginatedResponse<Departement> result = departementService.getAll(PageRequest.of(0, Integer.MAX_VALUE));
        return result.getContent().stream().map(d -> {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("ID", String.valueOf(d.getId()));
            row.put("Nom", d.getNom());
            return row;
        }).toList();
    }

    private List<Map<String, String>> getTeacherData() {
        PaginatedResponse<Enseignant> result = enseignantService.getAll(PageRequest.of(0, Integer.MAX_VALUE));
        return result.getContent().stream().map(e -> {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("ID", String.valueOf(e.getId()));
            row.put("Nom", e.getNom());
            row.put("Prenom", e.getPrenom());
            row.put("Email", e.getEmail());
            row.put("Type", e instanceof EnseignantPermanent ? "Permanent" : "Vacataire");
            return row;
        }).toList();
    }

    private List<Map<String, String>> getModuleData() {
        PaginatedResponse<Module> result = moduleService.getAll(PageRequest.of(0, Integer.MAX_VALUE));
        return result.getContent().stream().map(m -> {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("ID", String.valueOf(m.getId()));
            row.put("Titre", m.getTitre());
            row.put("Description", m.getDescription() != null ? m.getDescription() : "");
            return row;
        }).toList();
    }

    private Long getCurrentUserId(Authentication auth) {
        if (auth.getPrincipal() instanceof fr.smartcampus.infrastructure.security.UserPrincipal up) {
            return up.getId();
        }
        return 0L;
    }

    private ResponseEntity<byte[]> buildPdfResponse(byte[] content, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(content);
    }

    private ResponseEntity<byte[]> buildExcelResponse(byte[] content, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(content);
    }

    private ResponseEntity<byte[]> buildCsvResponse(byte[] content, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(content);
    }
}
