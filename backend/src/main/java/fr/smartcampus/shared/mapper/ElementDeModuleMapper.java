package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.shared.dto.request.ElementDeModuleRequest;
import fr.smartcampus.shared.dto.response.ElementDeModuleResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface ElementDeModuleMapper {

    @Mapping(target = "module", ignore = true)
    ElementDeModule toEntity(ElementDeModuleRequest request);

    @Mapping(target = "moduleId", source = "elementDeModule.module.id")
    ElementDeModuleResponse toResponse(ElementDeModule elementDeModule);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "module", ignore = true)
    @Mapping(target = "activitePedagogiques", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(ElementDeModuleRequest request, @MappingTarget ElementDeModule elementDeModule);

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
