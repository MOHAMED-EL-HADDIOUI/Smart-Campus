package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResponse {

    private Long id;
    private String examCode;
    private String title;
    private String module;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private Long roomId;
    private Long examSessionId;
    private Double maxMarks;
    private Double passMarks;
    private String type;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
