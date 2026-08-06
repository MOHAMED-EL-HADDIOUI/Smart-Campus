package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.shared.dto.request.AnneeUniversitaireRequest;
import fr.smartcampus.shared.dto.response.AnneeUniversitaireResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface AnneeUniversitaireMapper {

    AnneeUniversitaire toEntity(AnneeUniversitaireRequest request);

    AnneeUniversitaireResponse toResponse(AnneeUniversitaire anneeUniversitaire);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "periodeEnseignements", ignore = true)
    @Mapping(target = "reunionAnnuelles", ignore = true)
    @Mapping(target = "affectationEnseignements", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(AnneeUniversitaireRequest request, @MappingTarget AnneeUniversitaire anneeUniversitaire);

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
