package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.shared.dto.request.ElementDeModuleRequest;
import fr.smartcampus.shared.dto.response.ElementDeModuleResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ElementDeModuleMapper {

    @Mapping(target = "module", ignore = true)
    ElementDeModule toEntity(ElementDeModuleRequest request);

    @Mapping(target = "moduleId", source = "elementDeModule.module.id")
    ElementDeModuleResponse toResponse(ElementDeModule elementDeModule);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "module", ignore = true)
    @Mapping(target = "activitePedagogiques", ignore = true)
    @Mapping(target = "affectationEnseignements", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(ElementDeModuleRequest request, @MappingTarget ElementDeModule elementDeModule);
}
