package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.AnalyticsService;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.enums.StudentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AnalyticsService Tests")
class AnalyticsServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private DepartementRepository departementRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @Test
    @DisplayName("Should return enrollment analytics")
    void getEnrollmentAnalytics_shouldReturnEnrollmentData() {
        when(studentRepository.count()).thenReturn(500L);
        when(studentRepository.countByStatus(StudentStatus.ACTIVE)).thenReturn(400L);
        when(studentRepository.countByStatus(StudentStatus.GRADUATED)).thenReturn(50L);
        when(filiereRepository.count()).thenReturn(12L);

        Map<String, Object> result = analyticsService.getEnrollmentAnalytics();

        assertThat(result.get("totalStudents")).isEqualTo(500L);
        assertThat(result.get("activeStudents")).isEqualTo(400L);
        assertThat(result.get("graduatedStudents")).isEqualTo(50L);
        assertThat(result.get("totalPrograms")).isEqualTo(12L);
    }

    @Test
    @DisplayName("Should return graduation analytics")
    void getGraduationAnalytics_shouldReturnGraduationRate() {
        when(studentRepository.count()).thenReturn(200L);
        when(studentRepository.countByStatus(StudentStatus.GRADUATED)).thenReturn(150L);

        Map<String, Object> result = analyticsService.getGraduationAnalytics();

        assertThat(result.get("totalGraduated")).isEqualTo(150L);
        assertThat(result.get("graduationRate")).isEqualTo(75.0);
    }

    @Test
    @DisplayName("Should handle zero students in graduation analytics")
    void getGraduationAnalytics_shouldHandleZeroStudents() {
        when(studentRepository.count()).thenReturn(0L);
        when(studentRepository.countByStatus(StudentStatus.GRADUATED)).thenReturn(0L);

        Map<String, Object> result = analyticsService.getGraduationAnalytics();

        assertThat(result.get("graduationRate")).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Should return teacher workload analytics")
    void getTeacherWorkloadAnalytics_shouldReturnWorkloadData() {
        when(enseignantRepository.count()).thenReturn(50L);

        Map<String, Object> result = analyticsService.getTeacherWorkloadAnalytics();

        assertThat(result.get("totalTeachers")).isEqualTo(50L);
        assertThat(result).containsKey("averageWorkload");
    }

    @Test
    @DisplayName("Should return department performance analytics")
    void getDepartmentPerformanceAnalytics_shouldReturnDepartmentData() {
        when(departementRepository.count()).thenReturn(8L);
        when(moduleRepository.count()).thenReturn(45L);

        Map<String, Object> result = analyticsService.getDepartmentPerformanceAnalytics();

        assertThat(result.get("totalDepartments")).isEqualTo(8L);
        assertThat(result.get("totalModules")).isEqualTo(45L);
    }

    @Test
    @DisplayName("Should return student success analytics")
    void getStudentSuccessAnalytics_shouldReturnSuccessData() {
        when(studentRepository.count()).thenReturn(300L);

        Map<String, Object> result = analyticsService.getStudentSuccessAnalytics();

        assertThat(result.get("totalStudents")).isEqualTo(300L);
        assertThat(result.get("averageGPA")).isEqualTo(12.5);
        assertThat(result.get("passRate")).isEqualTo(85.0);
    }

    @Test
    @DisplayName("Should return complete overview with all analytics")
    void getOverview_shouldReturnAllAnalytics() {
        when(studentRepository.count()).thenReturn(500L);
        when(studentRepository.countByStatus(StudentStatus.ACTIVE)).thenReturn(400L);
        when(studentRepository.countByStatus(StudentStatus.GRADUATED)).thenReturn(100L);
        when(filiereRepository.count()).thenReturn(12L);
        when(enseignantRepository.count()).thenReturn(50L);
        when(departementRepository.count()).thenReturn(8L);
        when(moduleRepository.count()).thenReturn(45L);

        Map<String, Object> overview = analyticsService.getOverview();

        assertThat(overview).containsKey("enrollment");
        assertThat(overview).containsKey("graduation");
        assertThat(overview).containsKey("teacherWorkload");
        assertThat(overview).containsKey("departmentPerformance");
        assertThat(overview).containsKey("studentSuccess");

        @SuppressWarnings("unchecked")
        Map<String, Object> enrollment = (Map<String, Object>) overview.get("enrollment");
        assertThat(enrollment.get("totalStudents")).isEqualTo(500L);

        @SuppressWarnings("unchecked")
        Map<String, Object> graduation = (Map<String, Object>) overview.get("graduation");
        assertThat(graduation.get("totalGraduated")).isEqualTo(100L);
    }
}
