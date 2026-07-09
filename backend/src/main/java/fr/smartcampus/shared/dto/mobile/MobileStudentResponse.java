package fr.smartcampus.shared.dto.mobile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileStudentResponse {

    private Long id;
    private String studentCode;
    private String firstName;
    private String lastName;
    private String email;
    private String status;
    private String currentLevel;
    private Double gpa;
    private Long filiereId;
    private String filiereName;
}
