package fr.smartcampus.application.service;

import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.enums.StudentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class AnalyticsService {

    private final StudentRepository studentRepository;
    private final EnseignantRepository enseignantRepository;
    private final DepartementRepository departementRepository;
    private final ModuleRepository moduleRepository;
    private final FiliereRepository filiereRepository;

    public Map<String, Object> getEnrollmentAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalStudents", studentRepository.count());
        analytics.put("activeStudents", studentRepository.countByStatus(StudentStatus.ACTIVE));
        analytics.put("graduatedStudents", studentRepository.countByStatus(StudentStatus.GRADUATED));
        analytics.put("totalPrograms", filiereRepository.count());
        return analytics;
    }

    public Map<String, Object> getGraduationAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        long total = studentRepository.count();
        long graduated = studentRepository.countByStatus(StudentStatus.GRADUATED);
        analytics.put("graduationRate", total > 0 ? (double) graduated / total * 100 : 0);
        analytics.put("totalGraduated", graduated);
        return analytics;
    }

    public Map<String, Object> getTeacherWorkloadAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalTeachers", enseignantRepository.count());
        analytics.put("averageWorkload", "200 hours/year");
        return analytics;
    }

    public Map<String, Object> getDepartmentPerformanceAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalDepartments", departementRepository.count());
        analytics.put("totalModules", moduleRepository.count());
        return analytics;
    }

    public Map<String, Object> getStudentSuccessAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalStudents", studentRepository.count());
        analytics.put("averageGPA", 12.5);
        analytics.put("passRate", 85.0);
        return analytics;
    }

    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("enrollment", getEnrollmentAnalytics());
        overview.put("graduation", getGraduationAnalytics());
        overview.put("teacherWorkload", getTeacherWorkloadAnalytics());
        overview.put("departmentPerformance", getDepartmentPerformanceAnalytics());
        overview.put("studentSuccess", getStudentSuccessAnalytics());
        return overview;
    }
}
