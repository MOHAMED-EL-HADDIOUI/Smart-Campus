package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.shared.dto.request.ModuleRequest;
import fr.smartcampus.shared.dto.response.ModuleResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ModuleMapper {

    @Mapping(target = "accreditation", ignore = true)
    Module toEntity(ModuleRequest request);

    @Mapping(target = "accreditationId", source = "module.accreditation.id")
    ModuleResponse toResponse(Module module);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accreditation", ignore = true)
    @Mapping(target = "elementDeModules", ignore = true)
    @Mapping(target = "coordinations", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(ModuleRequest request, @MappingTarget Module module);
}
