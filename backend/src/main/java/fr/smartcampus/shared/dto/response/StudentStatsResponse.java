package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentStatsResponse {

    private long totalStudents;
    private long activeStudents;
    private long graduatedStudents;
    private long inactiveStudents;
    private long suspendedStudents;
    private long transferredStudents;
    private long deferredStudents;
    private Map<String, Long> studentsByFiliere;
    private Map<String, Long> studentsByLevel;
}
