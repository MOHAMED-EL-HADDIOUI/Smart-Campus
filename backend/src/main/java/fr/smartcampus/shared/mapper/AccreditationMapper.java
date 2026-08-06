package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.shared.dto.request.AccreditationRequest;
import fr.smartcampus.shared.dto.response.AccreditationResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface AccreditationMapper {

    @Mapping(target = "filiere", ignore = true)
    Accreditation toEntity(AccreditationRequest request);

    @Mapping(target = "filiereId", source = "accreditation.filiere.id")
    @Mapping(target = "filiereTitre", source = "accreditation.filiere.titre")
    AccreditationResponse toResponse(Accreditation accreditation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "filiere", ignore = true)
    @Mapping(target = "etapes", ignore = true)
    @Mapping(target = "modules", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(AccreditationRequest request, @MappingTarget Accreditation accreditation);

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
