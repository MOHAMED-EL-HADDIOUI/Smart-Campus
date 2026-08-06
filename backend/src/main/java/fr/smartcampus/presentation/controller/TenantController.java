package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.TenantService;
import fr.smartcampus.domain.entity.Campus;
import fr.smartcampus.domain.entity.Faculty;
import fr.smartcampus.domain.entity.Tenant;
import fr.smartcampus.shared.dto.request.CampusRequest;
import fr.smartcampus.shared.dto.request.FacultyRequest;
import fr.smartcampus.shared.dto.request.TenantRequest;
import fr.smartcampus.shared.dto.response.CampusResponse;
import fr.smartcampus.shared.dto.response.FacultyResponse;
import fr.smartcampus.shared.dto.response.TenantResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenants", description = "Multi-tenant management")
public class TenantController extends BaseApiController {

    private final TenantService tenantService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all tenants")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tenants retrieved successfully")
    })
    public ResponseEntity<Page<TenantResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Tenant> tenants = tenantService.getAll(createPageable(page, size, "id", "asc"));
        Page<TenantResponse> response = tenants.map(this::toResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a tenant by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tenant found"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<TenantResponse> getById(@PathVariable Long id) {
        Tenant tenant = tenantService.getById(id);
        return ResponseEntity.ok(toResponse(tenant));
    }

    @GetMapping("/by-domain/{domain}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a tenant by domain")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tenant found"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<TenantResponse> getByDomain(@PathVariable String domain) {
        Tenant tenant = tenantService.getByDomain(domain);
        return ResponseEntity.ok(toResponse(tenant));
    }

    @GetMapping("/{id}/campuses")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get campuses by tenant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Campuses retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<List<CampusResponse>> getCampusesByTenant(@PathVariable Long id) {
        List<Campus> campuses = tenantService.getCampusesByTenant(id);
        return ResponseEntity.ok(campuses.stream().map(this::toCampusResponse).toList());
    }

    @GetMapping("/campuses/{campusId}/faculties")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get faculties by campus")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Faculties retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Campus not found")
    })
    public ResponseEntity<List<FacultyResponse>> getFacultiesByCampus(@PathVariable Long campusId) {
        List<Faculty> faculties = tenantService.getFacultiesByCampus(campusId);
        return ResponseEntity.ok(faculties.stream().map(this::toFacultyResponse).toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new tenant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tenant created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<TenantResponse> create(@Valid @RequestBody TenantRequest request) {
        Tenant tenant = Tenant.builder()
                .name(request.getName())
                .code(request.getCode())
                .domain(request.getDomain())
                .logoUrl(request.getLogoUrl())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        Tenant created = tenantService.create(tenant);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a tenant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tenant updated successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<TenantResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody TenantRequest request) {
        Tenant updated = Tenant.builder()
                .name(request.getName())
                .domain(request.getDomain())
                .logoUrl(request.getLogoUrl())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        Tenant result = tenantService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a tenant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tenant deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Tenant not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tenantService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/campuses")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a campus")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Campus created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<CampusResponse> createCampus(@Valid @RequestBody CampusRequest request) {
        Campus campus = Campus.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .tenantId(request.getTenantId())
                .build();
        Campus created = tenantService.createCampus(campus);
        return ResponseEntity.status(HttpStatus.CREATED).body(toCampusResponse(created));
    }

    @DeleteMapping("/campuses/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a campus")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Campus deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Campus not found")
    })
    public ResponseEntity<Void> deleteCampus(@PathVariable Long id) {
        tenantService.deleteCampus(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/faculties")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a faculty")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Faculty created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<FacultyResponse> createFaculty(@Valid @RequestBody FacultyRequest request) {
        Faculty faculty = Faculty.builder()
                .name(request.getName())
                .code(request.getCode())
                .campusId(request.getCampusId())
                .build();
        Faculty created = tenantService.createFaculty(faculty);
        return ResponseEntity.status(HttpStatus.CREATED).body(toFacultyResponse(created));
    }

    @DeleteMapping("/faculties/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a faculty")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Faculty deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Faculty not found")
    })
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id) {
        tenantService.deleteFaculty(id);
        return ResponseEntity.noContent().build();
    }

    private TenantResponse toResponse(Tenant t) {
        return TenantResponse.builder()
                .id(t.getId())
                .name(t.getName())
                .code(t.getCode())
                .domain(t.getDomain())
                .logoUrl(t.getLogoUrl())
                .isActive(t.isActive())
                .createdAt(t.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(t.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(t.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(t.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }

    private CampusResponse toCampusResponse(Campus c) {
        return CampusResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .address(c.getAddress())
                .city(c.getCity())
                .tenantId(c.getTenantId())
                .createdAt(c.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(c.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(c.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(c.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }

    private FacultyResponse toFacultyResponse(Faculty f) {
        return FacultyResponse.builder()
                .id(f.getId())
                .name(f.getName())
                .code(f.getCode())
                .campusId(f.getCampusId())
                .createdAt(f.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(f.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(f.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(f.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
