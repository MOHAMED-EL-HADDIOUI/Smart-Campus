package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.EnseignantPermanent;
import fr.smartcampus.domain.entity.EnseignantVacataire;
import fr.smartcampus.shared.dto.request.CreateEnseignantPermanentRequest;
import fr.smartcampus.shared.dto.request.CreateEnseignantVacataireRequest;
import fr.smartcampus.shared.dto.response.EnseignantPermanentResponse;
import fr.smartcampus.shared.dto.response.EnseignantResponse;
import fr.smartcampus.shared.dto.response.EnseignantVacataireResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;

@Mapper(componentModel = "spring")
public interface EnseignantMapper {

    // TODO: Fix Lombok builder inheritance issues
    // @Mapping(target = "id", ignore = true)
    // @Mapping(target = "reunionAnnuelles", ignore = true)
    // @Mapping(target = "coordinations", ignore = true)
    // @Mapping(target = "affectationEnseignements", ignore = true)
    // @Mapping(target = "affectationDepts", ignore = true)
    // @Mapping(target = "createdAt", ignore = true)
    // @Mapping(target = "updatedAt", ignore = true)
    // EnseignantPermanent toPermanentEntity(CreateEnseignantPermanentRequest request);

    // TODO: Fix Lombok builder inheritance issues
    // @Mapping(target = "id", ignore = true)
    // @Mapping(target = "reunionAnnuelles", ignore = true)
    // @Mapping(target = "coordinations", ignore = true)
    // @Mapping(target = "affectationEnseignements", ignore = true)
    // @Mapping(target = "diplomes", ignore = true)
    // @Mapping(target = "createdAt", ignore = true)
    // @Mapping(target = "updatedAt", ignore = true)
    // EnseignantVacataire toVacataireEntity(CreateEnseignantVacataireRequest request);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "type", expression = "java(enseignant instanceof fr.smartcampus.domain.entity.EnseignantPermanent ? \"PERMANENT\" : \"VACATAIRE\")")
    EnseignantResponse toResponse(Enseignant enseignant);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "type", constant = "PERMANENT")
    @Mapping(target = "grade", source = "grade")
    EnseignantPermanentResponse toPermanentResponse(EnseignantPermanent enseignant);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "type", constant = "VACATAIRE")
    @Mapping(target = "codeCIN", source = "codeCIN")
    EnseignantVacataireResponse toVacataireResponse(EnseignantVacataire enseignant);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reunionAnnuelles", ignore = true)
    @Mapping(target = "coordinations", ignore = true)
    @Mapping(target = "affectationEnseignements", ignore = true)
    @Mapping(target = "affectationDepts", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updatePermanentEntityFromRequest(CreateEnseignantPermanentRequest request, @MappingTarget EnseignantPermanent enseignant);

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reunionAnnuelles", ignore = true)
    @Mapping(target = "coordinations", ignore = true)
    @Mapping(target = "affectationEnseignements", ignore = true)
    @Mapping(target = "diplomes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateVacataireEntityFromRequest(CreateEnseignantVacataireRequest request, @MappingTarget EnseignantVacataire enseignant);
}

