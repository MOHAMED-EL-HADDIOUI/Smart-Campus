package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.StudentService;
import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.domain.entity.Student;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.StudentRequest;
import fr.smartcampus.shared.dto.response.StudentResponse;
import fr.smartcampus.shared.enums.Gender;
import fr.smartcampus.shared.enums.StudentStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/students")
@RequiredArgsConstructor
@Tag(name = "Students", description = "Student management")
public class StudentController extends BaseApiController {

    private final StudentService studentService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all students")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<StudentResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Student> result = studentService.getAll(pageable);
        PaginatedResponse<StudentResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a student by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student found"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentResponse> getById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        return ResponseEntity.ok(toResponse(student));
    }

    @GetMapping("/by-filiere/{filiereId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List students by filiere")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Filiere not found")
    })
    public ResponseEntity<PaginatedResponse<StudentResponse>> getByFiliere(
            @PathVariable Long filiereId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Student> result = studentService.getByFiliere(filiereId, pageable);
        PaginatedResponse<StudentResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-status/{status}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List students by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<StudentResponse>> getByStatus(
            @PathVariable StudentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Student> result = studentService.getByStatus(status, pageable);
        PaginatedResponse<StudentResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search students by name or email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<StudentResponse>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Student> result = studentService.search(q, pageable);
        PaginatedResponse<StudentResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get student statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(studentService.getStudentStats());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SECRETARY')")
    @Operation(summary = "Create a new student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Student created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        Student student = Student.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .dateOfBirth(request.getDateOfBirth())
                .gender(convertToGender(request.getGender()))
                .nationality(request.getNationality())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .country(request.getCountry())
                .photoUrl(request.getPhotoUrl())
                .enrollmentDate(request.getEnrollmentDate())
                .currentLevel(request.getCurrentLevel())
                .filiereId(request.getFiliereId())
                .userId(request.getUserId())
                .build();
        Student created = studentService.create(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SECRETARY')")
    @Operation(summary = "Update a student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student updated successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody StudentRequest request) {
        Student updated = Student.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .dateOfBirth(request.getDateOfBirth())
                .gender(convertToGender(request.getGender()))
                .nationality(request.getNationality())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .country(request.getCountry())
                .photoUrl(request.getPhotoUrl())
                .enrollmentDate(request.getEnrollmentDate())
                .currentLevel(request.getCurrentLevel())
                .filiereId(request.getFiliereId())
                .userId(request.getUserId())
                .build();
        Student result = studentService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a student (soft delete)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Student deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Restore a soft-deleted student")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student restored successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentResponse> restore(@PathVariable Long id) {
        studentService.restore(id);
        Student student = studentService.getById(id);
        return ResponseEntity.ok(toResponse(student));
    }

    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasAnyRole('ADMIN', 'SECRETARY')")
    @Operation(summary = "Transfer a student to another filiere")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Student transferred successfully"),
            @ApiResponse(responseCode = "404", description = "Student or Filiere not found")
    })
    public ResponseEntity<StudentResponse> transfer(@PathVariable Long id,
                                                    @RequestBody Map<String, Long> body) {
        Long newFiliereId = body.get("filiereId");
        if (newFiliereId == null) {
            return ResponseEntity.badRequest().build();
        }
        Student transferred = studentService.transfer(id, newFiliereId);
        return ResponseEntity.ok(toResponse(transferred));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SECRETARY')")
    @Operation(summary = "Update student status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentResponse> updateStatus(@PathVariable Long id,
                                                        @RequestBody Map<String, String> body) {
        StudentStatus status = StudentStatus.valueOf(body.get("status"));
        Student updated = studentService.updateStatus(id, status);
        return ResponseEntity.ok(toResponse(updated));
    }

    private StudentResponse toResponse(Student s) {
        return StudentResponse.builder()
                .id(s.getId())
                .studentCode(s.getStudentCode())
                .firstName(s.getFirstName())
                .lastName(s.getLastName())
                .email(s.getEmail())
                .dateOfBirth(s.getDateOfBirth())
                .gender(s.getGender() != null ? s.getGender().name() : null)
                .nationality(s.getNationality())
                .phone(s.getPhone())
                .address(s.getAddress())
                .city(s.getCity())
                .country(s.getCountry())
                .photoUrl(s.getPhotoUrl())
                .status(s.getStatus() != null ? s.getStatus().name() : null)
                .enrollmentDate(s.getEnrollmentDate())
                .graduationDate(s.getGraduationDate())
                .currentLevel(s.getCurrentLevel())
                .gpa(s.getGpa())
                .ectsCredits(s.getEctsCredits())
                .filiereId(s.getFiliereId())
                .userId(s.getUserId())
                .createdAt(s.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(s.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(s.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(s.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }

    private Gender convertToGender(String gender) {
        if (gender == null) return null;
        try {
            return Gender.valueOf(gender.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Gender.OTHER; // Default to OTHER if invalid
        }
    }
}
