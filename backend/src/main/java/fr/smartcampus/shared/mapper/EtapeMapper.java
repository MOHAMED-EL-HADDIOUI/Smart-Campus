package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Etape;
import fr.smartcampus.shared.dto.request.EtapeRequest;
import fr.smartcampus.shared.dto.response.EtapeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EtapeMapper {

    @Mapping(target = "accreditation", ignore = true)
    Etape toEntity(EtapeRequest request);

    @Mapping(target = "accreditationId", source = "etape.accreditation.id")
    EtapeResponse toResponse(Etape etape);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accreditation", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(EtapeRequest request, @MappingTarget Etape etape);
}
