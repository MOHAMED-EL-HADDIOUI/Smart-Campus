package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ActivitePedagogique;
import fr.smartcampus.domain.entity.AffectationEnseignement;
import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.infrastructure.persistence.repository.AffectationEnseignementRepository;
import fr.smartcampus.infrastructure.persistence.repository.ActivitePedagogiqueRepository;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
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
@DisplayName("AffectationEnseignementService Tests")
class AffectationEnseignementServiceTest {

    @Mock
    private AffectationEnseignementRepository affectationEnseignementRepository;

    @Mock
    private ActivitePedagogiqueRepository activitePedagogiqueRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private AnneeUniversitaireRepository anneeUniversitaireRepository;

    @InjectMocks
    private AffectationEnseignementService affectationEnseignementService;

    @Test
    @DisplayName("Should create affectation enseignement and return saved entity")
    void create_shouldReturnSavedAffectation() {
        ActivitePedagogique activite = ActivitePedagogique.builder().id(1L).build();
        Enseignant enseignant = Enseignant.builder().id(1L).nom("Dupont").build();
        AnneeUniversitaire annee = AnneeUniversitaire.builder().id(1L).libelle("2024-2025").build();

        AffectationEnseignement affectation = AffectationEnseignement.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .activitePedagogique(ActivitePedagogique.builder().id(1L).build())
                .enseignant(Enseignant.builder().id(1L).build())
                .anneeUniversitaire(AnneeUniversitaire.builder().id(1L).build())
                .build();

        AffectationEnseignement saved = AffectationEnseignement.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .activitePedagogique(activite)
                .enseignant(enseignant)
                .anneeUniversitaire(annee)
                .build();

        when(activitePedagogiqueRepository.findById(1L)).thenReturn(Optional.of(activite));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));
        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(annee));
        when(affectationEnseignementRepository.save(any(AffectationEnseignement.class))).thenReturn(saved);

        AffectationEnseignement result = affectationEnseignementService.create(affectation);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(affectationEnseignementRepository).save(affectation);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when activite pedagogique not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenActiviteNotFound() {
        AffectationEnseignement affectation = AffectationEnseignement.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .activitePedagogique(ActivitePedagogique.builder().id(99L).build())
                .enseignant(Enseignant.builder().id(1L).build())
                .anneeUniversitaire(AnneeUniversitaire.builder().id(1L).build())
                .build();

        when(activitePedagogiqueRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationEnseignementService.create(affectation))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ActivitePedagogique");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when enseignant not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenEnseignantNotFound() {
        ActivitePedagogique activite = ActivitePedagogique.builder().id(1L).build();
        AffectationEnseignement affectation = AffectationEnseignement.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .activitePedagogique(ActivitePedagogique.builder().id(1L).build())
                .enseignant(Enseignant.builder().id(99L).build())
                .anneeUniversitaire(AnneeUniversitaire.builder().id(1L).build())
                .build();

        when(activitePedagogiqueRepository.findById(1L)).thenReturn(Optional.of(activite));
        when(enseignantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationEnseignementService.create(affectation))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Enseignant");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when annee universitaire not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenAnneeNotFound() {
        ActivitePedagogique activite = ActivitePedagogique.builder().id(1L).build();
        Enseignant enseignant = Enseignant.builder().id(1L).build();
        AffectationEnseignement affectation = AffectationEnseignement.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .activitePedagogique(ActivitePedagogique.builder().id(1L).build())
                .enseignant(Enseignant.builder().id(1L).build())
                .anneeUniversitaire(AnneeUniversitaire.builder().id(99L).build())
                .build();

        when(activitePedagogiqueRepository.findById(1L)).thenReturn(Optional.of(activite));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));
        when(anneeUniversitaireRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationEnseignementService.create(affectation))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AnneeUniversitaire");
    }

    @Test
    @DisplayName("Should return affectation by id when found")
    void getById_shouldReturnAffectationWhenFound() {
        AffectationEnseignement affectation = AffectationEnseignement.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .build();

        when(affectationEnseignementRepository.findById(1L)).thenReturn(Optional.of(affectation));

        AffectationEnseignement result = affectationEnseignementService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when affectation not found by id")
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(affectationEnseignementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationEnseignementService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AffectationEnseignement")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all affectations as paginated result")
    void getAll_shouldReturnPaginatedResult() {
        AffectationEnseignement a1 = AffectationEnseignement.builder().id(1L).build();
        AffectationEnseignement a2 = AffectationEnseignement.builder().id(2L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AffectationEnseignement> page = new PageImpl<>(List.of(a1, a2), pageable, 2);

        when(affectationEnseignementRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<AffectationEnseignement> result = affectationEnseignementService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return affectations filtered by activite id")
    void getByActivite_shouldReturnAffectationsByActivite() {
        AffectationEnseignement a1 = AffectationEnseignement.builder().id(1L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AffectationEnseignement> page = new PageImpl<>(List.of(a1), pageable, 1);

        when(affectationEnseignementRepository.findByActivitePedagogiqueId(1L, pageable)).thenReturn(page);

        PaginatedResponse<AffectationEnseignement> result = affectationEnseignementService.getByActivite(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return affectations filtered by enseignant id")
    void getByEnseignant_shouldReturnAffectationsByEnseignant() {
        AffectationEnseignement a1 = AffectationEnseignement.builder().id(1L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AffectationEnseignement> page = new PageImpl<>(List.of(a1), pageable, 1);

        when(affectationEnseignementRepository.findByEnseignantId(1L, pageable)).thenReturn(page);

        PaginatedResponse<AffectationEnseignement> result = affectationEnseignementService.getByEnseignant(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should update affectation and return updated entity")
    void update_shouldUpdateAndReturnAffectation() {
        AffectationEnseignement existing = AffectationEnseignement.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .build();
        AffectationEnseignement updated = AffectationEnseignement.builder()
                .dateDebut(LocalDate.of(2025, 9, 1))
                .dateFin(LocalDate.of(2026, 6, 30))
                .build();

        when(affectationEnseignementRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(affectationEnseignementRepository.save(any(AffectationEnseignement.class))).thenAnswer(inv -> inv.getArgument(0));

        AffectationEnseignement result = affectationEnseignementService.update(1L, updated);

        assertThat(result.getDateDebut()).isEqualTo(LocalDate.of(2025, 9, 1));
        assertThat(result.getDateFin()).isEqualTo(LocalDate.of(2026, 6, 30));
        verify(affectationEnseignementRepository).save(existing);
    }

    @Test
    @DisplayName("Should delete affectation (soft delete)")
    void delete_shouldSoftDeleteAffectation() {
        AffectationEnseignement affectation = AffectationEnseignement.builder().id(1L).build();

        when(affectationEnseignementRepository.findById(1L)).thenReturn(Optional.of(affectation));

        affectationEnseignementService.delete(1L);

        assertThat(affectation.isDeleted()).isTrue();
        verify(affectationEnseignementRepository).save(affectation);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent affectation")
    void delete_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(affectationEnseignementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationEnseignementService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AffectationEnseignement");
    }

    @Test
    @DisplayName("Should restore soft-deleted affectation")
    void restore_shouldRestoreAffectation() {
        AffectationEnseignement affectation = AffectationEnseignement.builder().id(1L).build();
        affectation.softDelete();

        when(affectationEnseignementRepository.findById(1L)).thenReturn(Optional.of(affectation));

        affectationEnseignementService.restore(1L);

        assertThat(affectation.isDeleted()).isFalse();
        verify(affectationEnseignementRepository).save(affectation);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restoring non-existent affectation")
    void restore_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(affectationEnseignementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> affectationEnseignementService.restore(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AffectationEnseignement");
    }
}
