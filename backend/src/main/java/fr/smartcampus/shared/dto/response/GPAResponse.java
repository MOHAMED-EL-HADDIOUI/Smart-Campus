package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GPAResponse {

    private Long studentId;
    private Double gpa;
    private Integer totalECTS;
    private Integer totalGrades;
}
