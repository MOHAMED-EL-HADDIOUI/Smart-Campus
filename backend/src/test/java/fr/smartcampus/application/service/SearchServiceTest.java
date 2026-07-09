package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.dto.response.*;
import fr.smartcampus.shared.mapper.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SearchService Tests")
class SearchServiceTest {

    @Mock
    private DepartementRepository departementRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private AccreditationRepository accreditationRepository;

    @Mock
    private DepartementMapper departementMapper;

    @Mock
    private FiliereMapper filiereMapper;

    @Mock
    private ModuleMapper moduleMapper;

    @Mock
    private EnseignantMapper enseignantMapper;

    @Mock
    private AccreditationMapper accreditationMapper;

    @InjectMocks
    private SearchService searchService;

    @Test
    @DisplayName("Should search departments by query")
    void searchDepartments_shouldReturnMatchingDepartments() {
        Departement dept = Departement.builder().id(1L).nom("Informatique").build();
        DepartementResponse response = DepartementResponse.builder().id(1L).nom("Informatique").build();

        when(departementRepository.findByNomContainingIgnoreCase("Info")).thenReturn(List.of(dept));
        when(departementMapper.toResponse(dept)).thenReturn(response);

        List<DepartementResponse> result = searchService.searchDepartments("Info");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNom()).isEqualTo("Informatique");
    }

    @Test
    @DisplayName("Should return empty list when no departments match")
    void searchDepartments_shouldReturnEmptyWhenNoMatch() {
        when(departementRepository.findByNomContainingIgnoreCase("ZZZ")).thenReturn(List.of());

        List<DepartementResponse> result = searchService.searchDepartments("ZZZ");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should search filieres by query")
    void searchFilieres_shouldReturnMatchingFilieres() {
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();
        FiliereResponse response = FiliereResponse.builder().id(1L).titre("GL").build();

        when(filiereRepository.findByTitreContainingIgnoreCase("GL")).thenReturn(List.of(filiere));
        when(filiereMapper.toResponse(filiere)).thenReturn(response);

        List<FiliereResponse> result = searchService.searchFilieres("GL");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitre()).isEqualTo("GL");
    }

    @Test
    @DisplayName("Should search modules by query")
    void searchModules_shouldReturnMatchingModules() {
        Module module = Module.builder().id(1L).titre("POO").build();
        ModuleResponse response = ModuleResponse.builder().id(1L).titre("POO").build();

        when(moduleRepository.findByTitreContainingIgnoreCaseOrDescriptionContainingIgnoreCase("POO", "POO"))
                .thenReturn(List.of(module));
        when(moduleMapper.toResponse(module)).thenReturn(response);

        List<ModuleResponse> result = searchService.searchModules("POO");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitre()).isEqualTo("POO");
    }

    @Test
    @DisplayName("Should search enseignants by query")
    void searchEnseignants_shouldReturnMatchingEnseignants() {
        Enseignant enseignant = Enseignant.builder().id(1L).nom("Dupont").prenom("Jean").email("a@b.com").build();
        EnseignantResponse response = EnseignantResponse.builder().id(1L).nom("Dupont").build();

        when(enseignantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                "Dupont", "Dupont", "Dupont"))
                .thenReturn(List.of(enseignant));
        when(enseignantMapper.toResponse(enseignant)).thenReturn(response);

        List<EnseignantResponse> result = searchService.searchEnseignants("Dupont");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNom()).isEqualTo("Dupont");
    }

    @Test
    @DisplayName("Should search accreditations by valid date")
    void searchAccreditations_shouldReturnMatchingAccreditations() {
        Accreditation accreditation = Accreditation.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .build();
        AccreditationResponse response = AccreditationResponse.builder().id(1L).build();

        when(accreditationRepository.findByDateDebutBetween(LocalDate.of(2024, 9, 1), LocalDate.of(2024, 9, 1)))
                .thenReturn(List.of(accreditation));
        when(accreditationMapper.toResponse(accreditation)).thenReturn(response);

        List<AccreditationResponse> result = searchService.searchAccreditations("2024-09-01");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Should return empty accreditations for invalid date")
    void searchAccreditations_shouldReturnEmptyForInvalidDate() {
        List<AccreditationResponse> result = searchService.searchAccreditations("not-a-date");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should perform global search combining all entities")
    void globalSearch_shouldCombineAllResults() {
        Departement dept = Departement.builder().id(1L).nom("Info").build();
        DepartementResponse deptResponse = DepartementResponse.builder().id(1L).nom("Info").build();
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();
        FiliereResponse filiereResponse = FiliereResponse.builder().id(1L).titre("GL").build();
        Module module = Module.builder().id(1L).titre("Info").build();
        ModuleResponse moduleResponse = ModuleResponse.builder().id(1L).titre("Info").build();
        Enseignant enseignant = Enseignant.builder().id(1L).nom("Info").build();
        EnseignantResponse enseignantResponse = EnseignantResponse.builder().id(1L).nom("Info").build();

        when(departementRepository.findByNomContainingIgnoreCase("Info")).thenReturn(List.of(dept));
        when(departementMapper.toResponse(dept)).thenReturn(deptResponse);
        when(filiereRepository.findByTitreContainingIgnoreCase("Info")).thenReturn(List.of(filiere));
        when(filiereMapper.toResponse(filiere)).thenReturn(filiereResponse);
        when(moduleRepository.findByTitreContainingIgnoreCaseOrDescriptionContainingIgnoreCase("Info", "Info"))
                .thenReturn(List.of(module));
        when(moduleMapper.toResponse(module)).thenReturn(moduleResponse);
        when(enseignantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                "Info", "Info", "Info"))
                .thenReturn(List.of(enseignant));
        when(enseignantMapper.toResponse(enseignant)).thenReturn(enseignantResponse);

        SearchResponse result = searchService.globalSearch("Info");

        assertThat(result).isNotNull();
        assertThat(result.getDepartments()).hasSize(1);
        assertThat(result.getFilieres()).hasSize(1);
        assertThat(result.getModules()).hasSize(1);
        assertThat(result.getEnseignants()).hasSize(1);
        assertThat(result.getTotalResults()).isEqualTo(4);
    }

    @Test
    @DisplayName("Should return zero total results when no matches")
    void globalSearch_shouldReturnZeroTotalWhenNoMatches() {
        when(departementRepository.findByNomContainingIgnoreCase("ZZZ")).thenReturn(List.of());
        when(filiereRepository.findByTitreContainingIgnoreCase("ZZZ")).thenReturn(List.of());
        when(moduleRepository.findByTitreContainingIgnoreCaseOrDescriptionContainingIgnoreCase("ZZZ", "ZZZ"))
                .thenReturn(List.of());
        when(enseignantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                "ZZZ", "ZZZ", "ZZZ"))
                .thenReturn(List.of());

        SearchResponse result = searchService.globalSearch("ZZZ");

        assertThat(result.getTotalResults()).isZero();
    }
}
