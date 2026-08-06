package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Diplome;
import fr.smartcampus.shared.dto.request.DiplomeRequest;
import fr.smartcampus.shared.dto.response.DiplomeResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface DiplomeMapper {

    @Mapping(target = "enseignantVacataire", ignore = true)
    Diplome toEntity(DiplomeRequest request);

    @Mapping(target = "enseignantVacataireId", source = "diplome.enseignantVacataire.id")
    DiplomeResponse toResponse(Diplome diplome);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enseignantVacataire", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(DiplomeRequest request, @MappingTarget Diplome diplome);

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
