package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.AffectationEnseignement;
import fr.smartcampus.shared.dto.request.AffectationEnseignementRequest;
import fr.smartcampus.shared.dto.response.AffectationEnseignementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;

@Mapper(componentModel = "spring")
public interface AffectationEnseignementMapper {

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "activitePedagogique", ignore = true)
    @Mapping(target = "enseignant", ignore = true)
    @Mapping(target = "anneeUniversitaire", ignore = true)
    AffectationEnseignement toEntity(AffectationEnseignementRequest request);

    @Mapping(target = "activitePedagogiqueId", source = "affectationEnseignement.activitePedagogique.id")
    @Mapping(target = "enseignantId", source = "affectationEnseignement.enseignant.id")
    @Mapping(target = "enseignantNom", source = "affectationEnseignement.enseignant.nom")
    @Mapping(target = "enseignantPrenom", source = "affectationEnseignement.enseignant.prenom")
    @Mapping(target = "anneeUniversitaireId", source = "affectationEnseignement.anneeUniversitaire.id")
    AffectationEnseignementResponse toResponse(AffectationEnseignement affectationEnseignement);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "activitePedagogique", ignore = true)
    @Mapping(target = "enseignant", ignore = true)
    @Mapping(target = "anneeUniversitaire", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(AffectationEnseignementRequest request, @MappingTarget AffectationEnseignement affectationEnseignement);
}
