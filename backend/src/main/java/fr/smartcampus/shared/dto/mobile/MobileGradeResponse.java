package fr.smartcampus.shared.dto.mobile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileGradeResponse {

    private Long id;
    private String moduleName;
    private Integer semester;
    private Double overallGrade;
    private String gradeLetter;
    private Integer ectsCredits;
    private String status;
}
