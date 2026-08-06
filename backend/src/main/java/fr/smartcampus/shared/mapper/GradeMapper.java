package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.Grade;
import fr.smartcampus.shared.dto.request.GradeRequest;
import fr.smartcampus.shared.dto.response.GradeResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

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

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
