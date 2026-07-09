package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranscriptResponse {

    private Long studentId;
    private String studentName;
    private Double cumulativeGPA;
    private Integer totalECTS;
    private List<SemesterGrades> semesters;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SemesterGrades {
        private Integer semester;
        private Double semesterGPA;
        private Integer semesterECTS;
        private List<GradeResponse> grades;
    }
}
