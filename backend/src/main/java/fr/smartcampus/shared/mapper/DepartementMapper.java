package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.shared.dto.request.DepartementRequest;
import fr.smartcampus.shared.dto.response.DepartementResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * MapStruct mapper for Departement entity conversions.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DepartementMapper {

    /**
     * Convert entity to response DTO.
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "nom", target = "nom")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    DepartementResponse toResponse(Departement entity);

    /**
     * Convert list of entities to list of response DTOs.
     */
    List<DepartementResponse> toResponseList(List<Departement> entities);

    /**
     * Convert request DTO to entity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "filieres", ignore = true)
    @Mapping(target = "affectationDepts", ignore = true)
    Departement toEntity(DepartementRequest request);

    /**
     * Update entity from request DTO.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "filieres", ignore = true)
    @Mapping(target = "affectationDepts", ignore = true)
    void updateEntityFromRequest(DepartementRequest request, @MappingTarget Departement entity);

    /**
     * Convert Instant to LocalDateTime for response DTOs.
     */
    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
