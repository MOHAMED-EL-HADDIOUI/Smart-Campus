package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Grade;
import fr.smartcampus.shared.dto.request.GradeRequest;
import fr.smartcampus.shared.dto.response.GradeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GradeMapper {

    GradeResponse toResponse(Grade grade);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "overallGrade", ignore = true)
    @Mapping(target = "gradeLetter", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "validatedAt", ignore = true)
    Grade toEntity(GradeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "overallGrade", ignore = true)
    @Mapping(target = "gradeLetter", ignore = true)
    @Mapping(target = "validatedAt", ignore = true)
    void updateEntityFromRequest(GradeRequest request, @MappingTarget Grade grade);
}
