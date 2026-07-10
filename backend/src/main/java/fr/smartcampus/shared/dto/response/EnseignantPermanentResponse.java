package fr.smartcampus.shared.dto.response;

import fr.smartcampus.shared.enums.GradeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnseignantPermanentResponse extends EnseignantResponse {

    private GradeEnum grade;
}
