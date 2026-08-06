package fr.smartcampus.shared.dto.response;

import fr.smartcampus.shared.enums.AttendanceMethod;
import fr.smartcampus.shared.enums.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecordResponse {

    private Long id;
    private Long attendanceSessionId;
    private Long studentId;
    private AttendanceStatus status;
    private Instant checkInTime;
    private AttendanceMethod method;
    private boolean isLate;
    private Integer lateMinutes;
    private boolean justified;
    private String justification;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
