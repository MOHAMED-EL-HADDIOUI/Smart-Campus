package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.Coordination;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
import fr.smartcampus.infrastructure.persistence.repository.CoordinationRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
import fr.smartcampus.infrastructure.persistence.repository.ModuleRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CoordinationService Tests")
class CoordinationServiceTest {

    @Mock
    private CoordinationRepository coordinationRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private AnneeUniversitaireRepository anneeUniversitaireRepository;

    @InjectMocks
    private CoordinationService coordinationService;

    @Test
    @DisplayName("Should create coordination and return saved entity")
    void create_shouldReturnSavedCoordination() {
        Module module = Module.builder().id(1L).titre("POO").build();
        Enseignant enseignant = Enseignant.builder().id(1L).nom("Dupont").build();
        AnneeUniversitaire annee = AnneeUniversitaire.builder().id(1L).libelle("2024-2025").build();

        Coordination coordination = Coordination.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .module(Module.builder().id(1L).build())
                .enseignant(Enseignant.builder().id(1L).build())
                .anneeUniversitaire(AnneeUniversitaire.builder().id(1L).build())
                .build();

        Coordination saved = Coordination.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .module(module)
                .enseignant(enseignant)
                .anneeUniversitaire(annee)
                .build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));
        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(annee));
        when(coordinationRepository.save(any(Coordination.class))).thenReturn(saved);

        Coordination result = coordinationService.create(coordination);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(coordinationRepository).save(coordination);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when module not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenModuleNotFound() {
        Coordination coordination = Coordination.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .module(Module.builder().id(99L).build())
                .enseignant(Enseignant.builder().id(1L).build())
                .build();

        when(moduleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coordinationService.create(coordination))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Module");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when enseignant not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenEnseignantNotFound() {
        Module module = Module.builder().id(1L).build();
        Coordination coordination = Coordination.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .module(Module.builder().id(1L).build())
                .enseignant(Enseignant.builder().id(99L).build())
                .build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(enseignantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coordinationService.create(coordination))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Enseignant");
    }

    @Test
    @DisplayName("Should return coordination by id when found")
    void getById_shouldReturnCoordinationWhenFound() {
        Coordination coordination = Coordination.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .build();

        when(coordinationRepository.findById(1L)).thenReturn(Optional.of(coordination));

        Coordination result = coordinationService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when coordination not found by id")
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(coordinationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coordinationService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Coordination")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all coordinations as paginated result")
    void getAll_shouldReturnPaginatedResult() {
        Coordination c1 = Coordination.builder().id(1L).build();
        Coordination c2 = Coordination.builder().id(2L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Coordination> page = new PageImpl<>(List.of(c1, c2), pageable, 2);

        when(coordinationRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Coordination> result = coordinationService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return coordinations filtered by module id")
    void getByModule_shouldReturnCoordinationsByModule() {
        Coordination c1 = Coordination.builder().id(1L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Coordination> page = new PageImpl<>(List.of(c1), pageable, 1);

        when(coordinationRepository.findByModuleId(1L, pageable)).thenReturn(page);

        PaginatedResponse<Coordination> result = coordinationService.getByModule(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return coordinations filtered by enseignant id")
    void getByEnseignant_shouldReturnCoordinationsByEnseignant() {
        Coordination c1 = Coordination.builder().id(1L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Coordination> page = new PageImpl<>(List.of(c1), pageable, 1);

        when(coordinationRepository.findByEnseignantId(1L, pageable)).thenReturn(page);

        PaginatedResponse<Coordination> result = coordinationService.getByEnseignant(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should update coordination and return updated entity")
    void update_shouldUpdateAndReturnCoordination() {
        Coordination existing = Coordination.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .build();
        Coordination updated = Coordination.builder()
                .dateDebut(LocalDate.of(2025, 9, 1))
                .dateFin(LocalDate.of(2026, 6, 30))
                .build();

        when(coordinationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(coordinationRepository.save(any(Coordination.class))).thenAnswer(inv -> inv.getArgument(0));

        Coordination result = coordinationService.update(1L, updated);

        assertThat(result.getDateDebut()).isEqualTo(LocalDate.of(2025, 9, 1));
        assertThat(result.getDateFin()).isEqualTo(LocalDate.of(2026, 6, 30));
        verify(coordinationRepository).save(existing);
    }

    @Test
    @DisplayName("Should delete coordination (soft delete)")
    void delete_shouldSoftDeleteCoordination() {
        Coordination coordination = Coordination.builder().id(1L).build();

        when(coordinationRepository.findById(1L)).thenReturn(Optional.of(coordination));

        coordinationService.delete(1L);

        assertThat(coordination.isDeleted()).isTrue();
        verify(coordinationRepository).save(coordination);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent coordination")
    void delete_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(coordinationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coordinationService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Coordination");
    }
}
