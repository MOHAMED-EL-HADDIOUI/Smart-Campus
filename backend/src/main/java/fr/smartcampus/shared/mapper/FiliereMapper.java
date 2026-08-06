package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.shared.dto.request.FiliereRequest;
import fr.smartcampus.shared.dto.response.FiliereResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface FiliereMapper {

    @Mapping(target = "departement", ignore = true)
    Filiere toEntity(FiliereRequest request);

    @Mapping(target = "departementId", source = "filiere.departement.id")
    @Mapping(target = "departementNom", source = "filiere.departement.nom")
    FiliereResponse toResponse(Filiere filiere);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "departement", ignore = true)
    @Mapping(target = "accreditations", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(FiliereRequest request, @MappingTarget Filiere filiere);

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
