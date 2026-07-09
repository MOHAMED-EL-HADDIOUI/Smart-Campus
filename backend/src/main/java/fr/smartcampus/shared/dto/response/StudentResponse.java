package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {

    private Long id;
    private String studentCode;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dateOfBirth;
    private String gender;
    private String nationality;
    private String phone;
    private String address;
    private String city;
    private String country;
    private String photoUrl;
    private String status;
    private LocalDate enrollmentDate;
    private LocalDate graduationDate;
    private String currentLevel;
    private Double gpa;
    private Integer ectsCredits;
    private Long filiereId;
    private String filiereName;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
