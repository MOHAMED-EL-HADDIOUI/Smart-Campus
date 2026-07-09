package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.dto.response.DashboardStatsResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DashboardService Tests")
class DashboardServiceTest {

    @Mock
    private DepartementRepository departementRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @Mock
    private AccreditationRepository accreditationRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private ElementDeModuleRepository elementDeModuleRepository;

    @Mock
    private ActivitePedagogiqueRepository activitePedagogiqueRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private DiplomeRepository diplomeRepository;

    @Mock
    private AnneeUniversitaireRepository anneeUniversitaireRepository;

    @Mock
    private ReunionAnnuelleRepository reunionAnnuelleRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    @DisplayName("Should return dashboard stats with correct counts")
    void getStats_shouldReturnCorrectCounts() {
        when(departementRepository.count()).thenReturn(5L);
        when(filiereRepository.count()).thenReturn(10L);
        when(accreditationRepository.count()).thenReturn(8L);
        when(moduleRepository.count()).thenReturn(20L);
        when(elementDeModuleRepository.count()).thenReturn(60L);
        when(activitePedagogiqueRepository.count()).thenReturn(30L);
        when(enseignantRepository.count()).thenReturn(15L);
        when(diplomeRepository.count()).thenReturn(3L);
        when(anneeUniversitaireRepository.count()).thenReturn(4L);
        when(departementRepository.findAllWithAffectationDepts()).thenReturn(List.of());

        DashboardStatsResponse result = dashboardService.getStats();

        assertThat(result).isNotNull();
        assertThat(result.getTotalDepartments()).isEqualTo(5);
        assertThat(result.getTotalPrograms()).isEqualTo(10);
        assertThat(result.getActiveAccreditations()).isEqualTo(8);
        assertThat(result.getTotalModules()).isEqualTo(20);
        assertThat(result.getTotalElements()).isEqualTo(60);
        assertThat(result.getTotalActivities()).isEqualTo(30);
        assertThat(result.getTotalTeachers()).isEqualTo(15);
        assertThat(result.getTotalDiplomes()).isEqualTo(3);
        assertThat(result.getTotalAcademicYears()).isEqualTo(4);
    }

    @Test
    @DisplayName("Should include department stats when departments exist")
    void getStats_shouldIncludeDepartmentStats() {
        Departement dept1 = Departement.builder().id(1L).nom("Informatique").build();
        Departement dept2 = Departement.builder().id(2L).nom("Mathematiques").build();

        when(departementRepository.count()).thenReturn(2L);
        when(filiereRepository.count()).thenReturn(4L);
        when(accreditationRepository.count()).thenReturn(2L);
        when(moduleRepository.count()).thenReturn(6L);
        when(elementDeModuleRepository.count()).thenReturn(18L);
        when(activitePedagogiqueRepository.count()).thenReturn(12L);
        when(enseignantRepository.count()).thenReturn(8L);
        when(diplomeRepository.count()).thenReturn(1L);
        when(anneeUniversitaireRepository.count()).thenReturn(2L);
        when(departementRepository.findAllWithAffectationDepts()).thenReturn(List.of(dept1, dept2));
        when(filiereRepository.countByDepartementId(1L)).thenReturn(2L);
        when(filiereRepository.countByDepartementId(2L)).thenReturn(2L);

        DashboardStatsResponse result = dashboardService.getStats();

        assertThat(result.getDepartmentStats()).hasSize(2);
        assertThat(result.getDepartmentStats().get(0).getName()).isEqualTo("Informatique");
        assertThat(result.getDepartmentStats().get(0).getCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should include monthly trends with 6 months")
    void getStats_shouldIncludeMonthlyTrends() {
        when(departementRepository.count()).thenReturn(0L);
        when(filiereRepository.count()).thenReturn(0L);
        when(accreditationRepository.count()).thenReturn(0L);
        when(moduleRepository.count()).thenReturn(0L);
        when(elementDeModuleRepository.count()).thenReturn(0L);
        when(activitePedagogiqueRepository.count()).thenReturn(0L);
        when(enseignantRepository.count()).thenReturn(0L);
        when(diplomeRepository.count()).thenReturn(0L);
        when(anneeUniversitaireRepository.count()).thenReturn(0L);
        when(departementRepository.findAllWithAffectationDepts()).thenReturn(List.of());
        when(activitePedagogiqueRepository.countByCreatedAtBetween(any(), any())).thenReturn(0L);
        when(reunionAnnuelleRepository.countByDateReunionBetween(any(), any())).thenReturn(0L);

        DashboardStatsResponse result = dashboardService.getStats();

        assertThat(result.getMonthlyTrends()).hasSize(6);
    }

    @Test
    @DisplayName("Should handle zero counts gracefully")
    void getStats_shouldHandleZeroCounts() {
        when(departementRepository.count()).thenReturn(0L);
        when(filiereRepository.count()).thenReturn(0L);
        when(accreditationRepository.count()).thenReturn(0L);
        when(moduleRepository.count()).thenReturn(0L);
        when(elementDeModuleRepository.count()).thenReturn(0L);
        when(activitePedagogiqueRepository.count()).thenReturn(0L);
        when(enseignantRepository.count()).thenReturn(0L);
        when(diplomeRepository.count()).thenReturn(0L);
        when(anneeUniversitaireRepository.count()).thenReturn(0L);
        when(departementRepository.findAllWithAffectationDepts()).thenReturn(List.of());

        DashboardStatsResponse result = dashboardService.getStats();

        assertThat(result.getTotalDepartments()).isZero();
        assertThat(result.getTotalPrograms()).isZero();
        assertThat(result.getTotalModules()).isZero();
        assertThat(result.getTotalTeachers()).isZero();
        assertThat(result.getRecentActivities()).isEmpty();
    }
}
