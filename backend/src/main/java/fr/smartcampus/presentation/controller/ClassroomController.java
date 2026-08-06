package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ClassroomService;
import fr.smartcampus.domain.entity.Classroom;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.ClassroomRequest;
import fr.smartcampus.shared.dto.response.ClassroomResponse;
import fr.smartcampus.shared.enums.ClassroomType;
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

import java.util.List;

@RestController
@RequestMapping("/v1/classrooms")
@RequiredArgsConstructor
@Tag(name = "Classrooms", description = "Classroom management")
public class ClassroomController extends BaseApiController {

    private final ClassroomService classroomService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all classrooms")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classrooms retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ClassroomResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Classroom> result = classroomService.getAll(pageable);
        PaginatedResponse<ClassroomResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a classroom by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classroom found"),
            @ApiResponse(responseCode = "404", description = "Classroom not found")
    })
    public ResponseEntity<ClassroomResponse> getById(@PathVariable Long id) {
        Classroom classroom = classroomService.getById(id);
        return ResponseEntity.ok(toResponse(classroom));
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a classroom by code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classroom found"),
            @ApiResponse(responseCode = "404", description = "Classroom not found")
    })
    public ResponseEntity<ClassroomResponse> getByCode(@PathVariable String code) {
        Classroom classroom = classroomService.getByCode(code);
        return ResponseEntity.ok(toResponse(classroom));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get classrooms by type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classrooms retrieved successfully")
    })
    public ResponseEntity<List<ClassroomResponse>> getByType(@PathVariable ClassroomType type) {
        List<Classroom> classrooms = classroomService.getByType(type);
        return ResponseEntity.ok(classrooms.stream().map(this::toResponse).toList());
    }

    @GetMapping("/building/{building}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get classrooms by building")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classrooms retrieved successfully")
    })
    public ResponseEntity<List<ClassroomResponse>> getByBuilding(@PathVariable String building) {
        List<Classroom> classrooms = classroomService.getByBuilding(building);
        return ResponseEntity.ok(classrooms.stream().map(this::toResponse).toList());
    }

    @GetMapping("/available")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get available classrooms by minimum capacity")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classrooms retrieved successfully")
    })
    public ResponseEntity<List<ClassroomResponse>> getAvailableByCapacity(
            @RequestParam Integer minCapacity) {
        List<Classroom> classrooms = classroomService.getAvailableByCapacity(minCapacity);
        return ResponseEntity.ok(classrooms.stream().map(this::toResponse).toList());
    }

    @GetMapping("/projector")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get classrooms with projector")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classrooms retrieved successfully")
    })
    public ResponseEntity<List<ClassroomResponse>> getWithProjector() {
        List<Classroom> classrooms = classroomService.getWithProjector();
        return ResponseEntity.ok(classrooms.stream().map(this::toResponse).toList());
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search classrooms by keyword")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classrooms retrieved successfully")
    })
    public ResponseEntity<List<ClassroomResponse>> search(@RequestParam String keyword) {
        List<Classroom> classrooms = classroomService.search(keyword);
        return ResponseEntity.ok(classrooms.stream().map(this::toResponse).toList());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACILITY_MANAGER')")
    @Operation(summary = "Create a new classroom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Classroom created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ClassroomResponse> create(@Valid @RequestBody ClassroomRequest request) {
        Classroom classroom = Classroom.builder()
                .code(request.getCode())
                .name(request.getName())
                .capacity(request.getCapacity())
                .building(request.getBuilding())
                .floor(request.getFloor())
                .hasProjector(request.getHasProjector() != null ? request.getHasProjector() : false)
                .hasWhiteboard(request.getHasWhiteboard() != null ? request.getHasWhiteboard() : false)
                .type(request.getType() != null ? ClassroomType.valueOf(request.getType()) : ClassroomType.LECTURE_HALL)
                .build();
        Classroom created = classroomService.create(classroom);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACILITY_MANAGER')")
    @Operation(summary = "Update a classroom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Classroom updated successfully"),
            @ApiResponse(responseCode = "404", description = "Classroom not found")
    })
    public ResponseEntity<ClassroomResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody ClassroomRequest request) {
        Classroom updated = Classroom.builder()
                .name(request.getName())
                .capacity(request.getCapacity())
                .building(request.getBuilding())
                .floor(request.getFloor())
                .hasProjector(request.getHasProjector())
                .hasWhiteboard(request.getHasWhiteboard())
                .type(request.getType() != null ? ClassroomType.valueOf(request.getType()) : null)
                .build();
        Classroom result = classroomService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a classroom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Classroom deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Classroom not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        classroomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ClassroomResponse toResponse(Classroom c) {
        return ClassroomResponse.builder()
                .id(c.getId())
                .code(c.getCode())
                .name(c.getName())
                .capacity(c.getCapacity())
                .building(c.getBuilding())
                .floor(c.getFloor())
                .hasProjector(c.getHasProjector())
                .hasWhiteboard(c.getHasWhiteboard())
                .type(c.getType().name())
                .createdAt(c.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(c.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(c.getUpdatedAt() != null ? java.time.LocalDateTime.ofInstant(c.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
