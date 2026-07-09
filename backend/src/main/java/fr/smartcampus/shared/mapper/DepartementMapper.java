package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.shared.dto.request.DepartementRequest;
import fr.smartcampus.shared.dto.response.DepartementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DepartementMapper {

    Departement toEntity(DepartementRequest request);

    DepartementResponse toResponse(Departement departement);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "filieres", ignore = true)
    @Mapping(target = "affectationDepts", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(DepartementRequest request, @MappingTarget Departement departement);
}
