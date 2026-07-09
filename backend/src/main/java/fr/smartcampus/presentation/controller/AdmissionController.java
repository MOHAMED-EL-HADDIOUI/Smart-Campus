package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AdmissionService;
import fr.smartcampus.domain.entity.AdmissionApplication;
import fr.smartcampus.domain.entity.Student;
import fr.smartcampus.shared.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/admissions")
@RequiredArgsConstructor
@Tag(name = "Admissions", description = "Admission management")
public class AdmissionController extends BaseApiController {

    private final AdmissionService admissionService;

    @PostMapping
    @Operation(summary = "Submit admission application")
    public ResponseEntity<AdmissionApplication> submitApplication(@Valid @RequestBody AdmissionApplication application) {
        return ResponseEntity.status(HttpStatus.CREATED).body(admissionService.submitApplication(application));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all applications")
    public ResponseEntity<PaginatedResponse<AdmissionApplication>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(admissionService.getAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get application by ID")
    public ResponseEntity<AdmissionApplication> getById(@PathVariable Long id) {
        return ResponseEntity.ok(admissionService.getById(id));
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Review application")
    public ResponseEntity<AdmissionApplication> reviewApplication(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        return ResponseEntity.ok(admissionService.reviewApplication(id, request.get("decision"), request.get("notes")));
    }

    @PutMapping("/{id}/enroll")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Enroll accepted student")
    public ResponseEntity<Student> enrollStudent(@PathVariable Long id) {
        return ResponseEntity.ok(admissionService.enrollStudent(id));
    }

    @GetMapping("/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get admission statistics")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(admissionService.getAdmissionStats());
    }
}
