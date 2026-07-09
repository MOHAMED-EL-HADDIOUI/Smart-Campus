package fr.smartcampus.shared.dto.mobile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileAttendanceResponse {

    private Long id;
    private String moduleName;
    private LocalDate date;
    private String status;
    private String sessionType;
}
