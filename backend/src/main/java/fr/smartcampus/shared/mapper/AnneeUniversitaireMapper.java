package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.shared.dto.request.AnneeUniversitaireRequest;
import fr.smartcampus.shared.dto.response.AnneeUniversitaireResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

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
}
