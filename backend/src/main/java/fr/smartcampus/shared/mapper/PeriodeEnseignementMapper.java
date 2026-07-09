package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.PeriodeEnseignement;
import fr.smartcampus.shared.dto.request.PeriodeEnseignementRequest;
import fr.smartcampus.shared.dto.response.PeriodeEnseignementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PeriodeEnseignementMapper {

    @Mapping(target = "anneeUniversitaire", ignore = true)
    PeriodeEnseignement toEntity(PeriodeEnseignementRequest request);

    @Mapping(target = "anneeUniversitaireId", source = "periodeEnseignement.anneeUniversitaire.id")
    PeriodeEnseignementResponse toResponse(PeriodeEnseignement periodeEnseignement);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "anneeUniversitaire", ignore = true)
    @Mapping(target = "affectationEnseignements", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(PeriodeEnseignementRequest request, @MappingTarget PeriodeEnseignement periodeEnseignement);
}
