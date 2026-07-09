package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.DocumentGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "Document generation (certificates, transcripts, reports)")
public class DocumentController {

    private final DocumentGenerationService documentGenerationService;

    @GetMapping("/student/{id}/certificate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Generate enrollment certificate PDF for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF generated successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<byte[]> generateCertificate(@PathVariable Long id) throws Exception {
        byte[] pdf = documentGenerationService.generateEnrollmentCertificate(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"certificate_" + id + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/student/{id}/transcript")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Generate academic transcript PDF for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF generated successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<byte[]> generateTranscript(@PathVariable Long id) throws Exception {
        byte[] pdf = documentGenerationService.generateTranscript(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"transcript_" + id + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/student/{id}/attendance")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Generate attendance report PDF for a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF generated successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<byte[]> generateAttendanceReport(@PathVariable Long id) throws Exception {
        byte[] pdf = documentGenerationService.generateAttendanceReport(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"attendance_" + id + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/teacher/{id}/workload")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Generate teacher workload report PDF")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF generated successfully"),
            @ApiResponse(responseCode = "404", description = "Teacher not found")
    })
    public ResponseEntity<byte[]> generateTeacherWorkload(@PathVariable Long id) throws Exception {
        byte[] pdf = documentGenerationService.generateTeacherWorkloadReport(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"workload_" + id + ".pdf\"")
                .body(pdf);
    }

    @GetMapping("/department/{id}/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Generate department report PDF")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF generated successfully"),
            @ApiResponse(responseCode = "404", description = "Department not found")
    })
    public ResponseEntity<byte[]> generateDepartmentReport(@PathVariable Long id) throws Exception {
        byte[] pdf = documentGenerationService.generateDepartmentReport(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"department_" + id + ".pdf\"")
                .body(pdf);
    }
}
