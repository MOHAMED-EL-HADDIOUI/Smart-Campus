package fr.smartcampus.shared.dto.mobile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileDashboardResponse {

    private int totalStudents;
    private int totalTeachers;
    private int totalModules;
    private int totalDepartments;
    private int activeAttendanceSessions;
    private int upcomingExams;
    private int pendingNotifications;
    private String currentAcademicYear;
}
