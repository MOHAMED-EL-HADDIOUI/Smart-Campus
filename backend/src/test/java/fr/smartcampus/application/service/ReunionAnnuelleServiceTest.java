package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.ReunionAnnuelle;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
import fr.smartcampus.infrastructure.persistence.repository.ReunionAnnuelleRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReunionAnnuelleService Tests")
class ReunionAnnuelleServiceTest {

    @Mock
    private ReunionAnnuelleRepository reunionAnnuelleRepository;

    @Mock
    private AnneeUniversitaireRepository anneeUniversitaireRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @InjectMocks
    private ReunionAnnuelleService reunionAnnuelleService;

    @Test
    @DisplayName("Should create reunion annuelle and return saved entity")
    void create_shouldReturnSavedReunion() {
        AnneeUniversitaire annee = AnneeUniversitaire.builder().id(1L).libelle("2024-2025").build();
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .dateReunion(LocalDate.of(2024, 10, 15))
                .lieu("Salle A")
                .anneeUniversitaire(AnneeUniversitaire.builder().id(1L).build())
                .build();
        ReunionAnnuelle saved = ReunionAnnuelle.builder()
                .id(1L)
                .dateReunion(LocalDate.of(2024, 10, 15))
                .lieu("Salle A")
                .anneeUniversitaire(annee)
                .build();

        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(annee));
        when(reunionAnnuelleRepository.save(any(ReunionAnnuelle.class))).thenReturn(saved);

        ReunionAnnuelle result = reunionAnnuelleService.create(reunion, List.of());

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(reunionAnnuelleRepository).save(reunion);
    }

    @Test
    @DisplayName("Should create reunion with participants")
    void create_shouldCreateReunionWithParticipants() {
        AnneeUniversitaire annee = AnneeUniversitaire.builder().id(1L).build();
        Enseignant e1 = Enseignant.builder().id(1L).nom("Dupont").build();
        Enseignant e2 = Enseignant.builder().id(2L).nom("Martin").build();

        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .dateReunion(LocalDate.of(2024, 10, 15))
                .anneeUniversitaire(AnneeUniversitaire.builder().id(1L).build())
                .build();

        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(annee));
        when(enseignantRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(e1, e2));
        when(reunionAnnuelleRepository.save(any(ReunionAnnuelle.class))).thenAnswer(inv -> inv.getArgument(0));

        ReunionAnnuelle result = reunionAnnuelleService.create(reunion, List.of(1L, 2L));

        assertThat(result.getEnseignants()).hasSize(2);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when annee universitaire not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenAnneeNotFound() {
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .dateReunion(LocalDate.of(2024, 10, 15))
                .anneeUniversitaire(AnneeUniversitaire.builder().id(99L).build())
                .build();

        when(anneeUniversitaireRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reunionAnnuelleService.create(reunion, null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AnneeUniversitaire");
    }

    @Test
    @DisplayName("Should return reunion by id when found")
    void getById_shouldReturnReunionWhenFound() {
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .id(1L)
                .dateReunion(LocalDate.of(2024, 10, 15))
                .lieu("Salle A")
                .build();

        when(reunionAnnuelleRepository.findById(1L)).thenReturn(Optional.of(reunion));

        ReunionAnnuelle result = reunionAnnuelleService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getLieu()).isEqualTo("Salle A");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when reunion not found by id")
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(reunionAnnuelleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reunionAnnuelleService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ReunionAnnuelle")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all reunions as paginated result")
    void getAll_shouldReturnPaginatedResult() {
        ReunionAnnuelle r1 = ReunionAnnuelle.builder().id(1L).lieu("Salle A").build();
        ReunionAnnuelle r2 = ReunionAnnuelle.builder().id(2L).lieu("Salle B").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<ReunionAnnuelle> page = new PageImpl<>(List.of(r1, r2), pageable, 2);

        when(reunionAnnuelleRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<ReunionAnnuelle> result = reunionAnnuelleService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should add participant to reunion")
    void addParticipant_shouldAddEnseignantToReunion() {
        Enseignant enseignant = Enseignant.builder().id(2L).nom("Martin").build();
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .id(1L)
                .dateReunion(LocalDate.of(2024, 10, 15))
                .enseignants(new ArrayList<>())
                .build();

        when(reunionAnnuelleRepository.findById(1L)).thenReturn(Optional.of(reunion));
        when(enseignantRepository.findById(2L)).thenReturn(Optional.of(enseignant));
        when(reunionAnnuelleRepository.save(any(ReunionAnnuelle.class))).thenAnswer(inv -> inv.getArgument(0));

        ReunionAnnuelle result = reunionAnnuelleService.addParticipant(1L, 2L);

        assertThat(result.getEnseignants()).hasSize(1);
        assertThat(result.getEnseignants().get(0).getNom()).isEqualTo("Martin");
    }

    @Test
    @DisplayName("Should not add duplicate participant to reunion")
    void addParticipant_shouldNotAddDuplicateEnseignant() {
        Enseignant enseignant = Enseignant.builder().id(1L).nom("Dupont").build();
        List<Enseignant> existing = new ArrayList<>(List.of(enseignant));
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .id(1L)
                .enseignants(existing)
                .build();

        when(reunionAnnuelleRepository.findById(1L)).thenReturn(Optional.of(reunion));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));

        reunionAnnuelleService.addParticipant(1L, 1L);

        assertThat(reunion.getEnseignants()).hasSize(1);
    }

    @Test
    @DisplayName("Should remove participant from reunion")
    void removeParticipant_shouldRemoveEnseignantFromReunion() {
        Enseignant enseignant = Enseignant.builder().id(1L).nom("Dupont").build();
        List<Enseignant> existing = new ArrayList<>(List.of(enseignant));
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .id(1L)
                .enseignants(existing)
                .build();

        when(reunionAnnuelleRepository.findById(1L)).thenReturn(Optional.of(reunion));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));

        reunionAnnuelleService.removeParticipant(1L, 1L);

        assertThat(reunion.getEnseignants()).isEmpty();
        verify(reunionAnnuelleRepository).save(reunion);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when adding non-existent participant")
    void addParticipant_shouldThrowResourceNotFoundExceptionWhenEnseignantNotFound() {
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .id(1L)
                .enseignants(new ArrayList<>())
                .build();

        when(reunionAnnuelleRepository.findById(1L)).thenReturn(Optional.of(reunion));
        when(enseignantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reunionAnnuelleService.addParticipant(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Enseignant");
    }

    @Test
    @DisplayName("Should delete reunion (soft delete)")
    void delete_shouldSoftDeleteReunion() {
        ReunionAnnuelle reunion = ReunionAnnuelle.builder().id(1L).build();

        when(reunionAnnuelleRepository.findById(1L)).thenReturn(Optional.of(reunion));

        reunionAnnuelleService.delete(1L);

        assertThat(reunion.isDeleted()).isTrue();
        verify(reunionAnnuelleRepository).save(reunion);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent reunion")
    void delete_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(reunionAnnuelleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reunionAnnuelleService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ReunionAnnuelle");
    }
}
