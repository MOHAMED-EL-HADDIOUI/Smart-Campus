package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.ReunionAnnuelle;
import fr.smartcampus.shared.dto.request.ReunionAnnuelleRequest;
import fr.smartcampus.shared.dto.response.ReunionAnnuelleResponse;
import org.mapstruct.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ReunionAnnuelleMapper {

    @Mapping(target = "anneeUniversitaire", ignore = true)
    @Mapping(target = "enseignants", ignore = true)
    ReunionAnnuelle toEntity(ReunionAnnuelleRequest request);

    @Mapping(target = "anneeUniversitaireId", source = "reunionAnnuelle.anneeUniversitaire.id")
    default ReunionAnnuelleResponse toResponse(ReunionAnnuelle reunionAnnuelle) {
        List<Long> enseignantIds = reunionAnnuelle.getEnseignants() != null
                ? reunionAnnuelle.getEnseignants().stream()
                    .map(e -> e.getId())
                    .collect(Collectors.toList())
                : Collections.emptyList();

        return ReunionAnnuelleResponse.builder()
                .id(reunionAnnuelle.getId())
                .dateReunion(reunionAnnuelle.getDateReunion())
                .lieu(reunionAnnuelle.getLieu())
                .anneeUniversitaireId(reunionAnnuelle.getAnneeUniversitaire() != null
                        ? reunionAnnuelle.getAnneeUniversitaire().getId() : null)
                .enseignantIds(enseignantIds)
                .createdAt(reunionAnnuelle.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(reunionAnnuelle.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(reunionAnnuelle.getUpdatedAt() != null ? java.time.LocalDateTime.ofInstant(reunionAnnuelle.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }

    default List<Long> mapEnseignantIds(List<fr.smartcampus.domain.entity.Enseignant> enseignants) {
        if (enseignants == null) return Collections.emptyList();
        return enseignants.stream().map(e -> e.getId()).collect(Collectors.toList());
    }

    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
