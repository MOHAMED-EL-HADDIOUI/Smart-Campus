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
public class DashboardStatsResponse {

    private long totalDepartments;
    private long totalPrograms;
    private long totalModules;
    private long totalTeachers;
    private long totalElements;
    private long totalActivities;
    private long activeAccreditations;
    private long totalDiplomes;
    private long totalAcademicYears;
    private long upcomingActivities;
    private List<DepartmentStat> departmentStats;
    private List<MonthlyTrend> monthlyTrends;
    private List<RecentActivity> recentActivities;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentStat {
        private String name;
        private long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyTrend {
        private String month;
        private long activities;
        private long meetings;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivity {
        private Long id;
        private String title;
        private String type;
        private String scheduledDate;
        private String status;
    }
}
