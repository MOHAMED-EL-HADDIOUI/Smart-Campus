package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.dto.response.DashboardStatsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final DepartementRepository departementRepository;
    private final FiliereRepository filiereRepository;
    private final AccreditationRepository accreditationRepository;
    private final ModuleRepository moduleRepository;
    private final ElementDeModuleRepository elementDeModuleRepository;
    private final ActivitePedagogiqueRepository activitePedagogiqueRepository;
    private final EnseignantRepository enseignantRepository;
    private final DiplomeRepository diplomeRepository;
    private final AnneeUniversitaireRepository anneeUniversitaireRepository;
    private final ReunionAnnuelleRepository reunionAnnuelleRepository;

    public DashboardStatsResponse getStats() {
        long totalActivities = activitePedagogiqueRepository.count();

        return DashboardStatsResponse.builder()
                .totalDepartments(departementRepository.count())
                .totalPrograms(filiereRepository.count())
                .activeAccreditations(accreditationRepository.count())
                .totalModules(moduleRepository.count())
                .totalElements(elementDeModuleRepository.count())
                .totalActivities(totalActivities)
                .totalTeachers(enseignantRepository.count())
                .totalDiplomes(diplomeRepository.count())
                .totalAcademicYears(anneeUniversitaireRepository.count())
                .upcomingActivities(totalActivities)
                .departmentStats(buildDepartmentStats())
                .monthlyTrends(buildMonthlyTrends())
                .recentActivities(new ArrayList<>())
                .build();
    }

    private List<DashboardStatsResponse.DepartmentStat> buildDepartmentStats() {
        List<Departement> departements = departementRepository.findAllWithAffectationDepts();
        return departements.stream()
                .map(d -> DashboardStatsResponse.DepartmentStat.builder()
                        .name(d.getNom())
                        .count(filiereRepository.countByDepartementId(d.getId()))
                        .build())
                .toList();
    }

    private List<DashboardStatsResponse.MonthlyTrend> buildMonthlyTrends() {
        List<DashboardStatsResponse.MonthlyTrend> trends = new ArrayList<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");

        for (int i = 5; i >= 0; i--) {
            LocalDate month = now.minusMonths(i);
            YearMonth yearMonth = YearMonth.from(month);
            LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime end = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);

            long activityCount = activitePedagogiqueRepository.countByCreatedAtBetween(start, end);
            long meetingCount = reunionAnnuelleRepository.countByDateReunionBetween(
                    yearMonth.atDay(1), yearMonth.atEndOfMonth());

            trends.add(DashboardStatsResponse.MonthlyTrend.builder()
                    .month(month.format(formatter))
                    .activities(activityCount)
                    .meetings(meetingCount)
                    .build());
        }
        return trends;
    }
}
