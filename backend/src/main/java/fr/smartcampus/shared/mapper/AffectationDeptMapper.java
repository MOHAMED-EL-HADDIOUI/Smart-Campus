package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.AffectationDept;
import fr.smartcampus.shared.dto.request.AffectationDeptRequest;
import fr.smartcampus.shared.dto.response.AffectationDeptResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface AffectationDeptMapper {

    @Mapping(target = "enseignantPermanent", ignore = true)
    @Mapping(target = "departement", ignore = true)
    AffectationDept toEntity(AffectationDeptRequest request);

    @Mapping(target = "enseignantPermanentId", source = "affectationDept.enseignantPermanent.id")
    @Mapping(target = "enseignantNom", source = "affectationDept.enseignantPermanent.nom")
    @Mapping(target = "enseignantPrenom", source = "affectationDept.enseignantPermanent.prenom")
    @Mapping(target = "departementId", source = "affectationDept.departement.id")
    @Mapping(target = "departementNom", source = "affectationDept.departement.nom")
    AffectationDeptResponse toResponse(AffectationDept affectationDept);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enseignantPermanent", ignore = true)
    @Mapping(target = "departement", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(AffectationDeptRequest request, @MappingTarget AffectationDept affectationDept);

    /**
     * Convert Instant to LocalDateTime for response DTO.
     */
    default LocalDateTime instantToLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
