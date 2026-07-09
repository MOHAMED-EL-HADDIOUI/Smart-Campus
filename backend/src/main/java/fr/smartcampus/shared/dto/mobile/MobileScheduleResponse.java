package fr.smartcampus.shared.dto.mobile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileScheduleResponse {

    private Long id;
    private String moduleName;
    private String activityType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String classroom;
    private String teacherName;
}
