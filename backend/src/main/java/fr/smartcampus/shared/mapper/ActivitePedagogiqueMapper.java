package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.ActivitePedagogique;
import fr.smartcampus.shared.dto.request.ActivitePedagogiqueRequest;
import fr.smartcampus.shared.dto.response.ActivitePedagogiqueResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface ActivitePedagogiqueMapper {

    @Mapping(target = "elementDeModule", ignore = true)
    ActivitePedagogique toEntity(ActivitePedagogiqueRequest request);

    @Mapping(target = "elementDeModuleId", source = "activitePedagogique.elementDeModule.id")
    ActivitePedagogiqueResponse toResponse(ActivitePedagogique activitePedagogique);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "elementDeModule", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(ActivitePedagogiqueRequest request, @MappingTarget ActivitePedagogique activitePedagogique);

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
