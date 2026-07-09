package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.ReunionAnnuelle;
import fr.smartcampus.shared.dto.request.ReunionAnnuelleRequest;
import fr.smartcampus.shared.dto.response.ReunionAnnuelleResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
                .createdAt(reunionAnnuelle.getCreatedAt())
                .updatedAt(reunionAnnuelle.getUpdatedAt())
                .build();
    }

    default List<Long> mapEnseignantIds(List<fr.smartcampus.domain.entity.Enseignant> enseignants) {
        if (enseignants == null) return Collections.emptyList();
        return enseignants.stream().map(e -> e.getId()).collect(Collectors.toList());
    }
}
