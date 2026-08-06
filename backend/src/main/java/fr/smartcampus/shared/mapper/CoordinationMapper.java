package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Coordination;
import fr.smartcampus.shared.dto.request.CoordinationRequest;
import fr.smartcampus.shared.dto.response.CoordinationResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface CoordinationMapper {

    @Mapping(target = "module", ignore = true)
    @Mapping(target = "enseignant", ignore = true)
    Coordination toEntity(CoordinationRequest request);

    @Mapping(target = "moduleId", source = "coordination.module.id")
    @Mapping(target = "moduleTitre", source = "coordination.module.titre")
    @Mapping(target = "enseignantId", source = "coordination.enseignant.id")
    @Mapping(target = "enseignantNom", source = "coordination.enseignant.nom")
    @Mapping(target = "enseignantPrenom", source = "coordination.enseignant.prenom")
    CoordinationResponse toResponse(Coordination coordination);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "module", ignore = true)
    @Mapping(target = "enseignant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(CoordinationRequest request, @MappingTarget Coordination coordination);

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
