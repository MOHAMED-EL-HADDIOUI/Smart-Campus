package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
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
@DisplayName("AnneeUniversitaireService Tests")
class AnneeUniversitaireServiceTest {

    @Mock
    private AnneeUniversitaireRepository anneeUniversitaireRepository;

    @InjectMocks
    private AnneeUniversitaireService anneeUniversitaireService;

    @Test
    @DisplayName("Should create anne universitaire and return saved entity")
    void create_shouldReturnSavedAnneeUniversitaire() {
        AnneeUniversitaire annee = AnneeUniversitaire.builder()
                .libelle("2024-2025")
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .build();
        AnneeUniversitaire saved = AnneeUniversitaire.builder()
                .id(1L)
                .libelle("2024-2025")
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .build();

        when(anneeUniversitaireRepository.save(any(AnneeUniversitaire.class))).thenReturn(saved);

        AnneeUniversitaire result = anneeUniversitaireService.create(annee);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getLibelle()).isEqualTo("2024-2025");
        verify(anneeUniversitaireRepository).save(annee);
    }

    @Test
    @DisplayName("Should return anne universitaire by id when found")
    void getById_shouldReturnAnneeWhenFound() {
        AnneeUniversitaire annee = AnneeUniversitaire.builder()
                .id(1L)
                .libelle("2024-2025")
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .build();

        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(annee));

        AnneeUniversitaire result = anneeUniversitaireService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getLibelle()).isEqualTo("2024-2025");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when anne universitaire not found by id")
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(anneeUniversitaireRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> anneeUniversitaireService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AnneeUniversitaire")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all annees universitaires as paginated result")
    void getAll_shouldReturnPaginatedResult() {
        AnneeUniversitaire a1 = AnneeUniversitaire.builder().id(1L).libelle("2024-2025").build();
        AnneeUniversitaire a2 = AnneeUniversitaire.builder().id(2L).libelle("2023-2024").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AnneeUniversitaire> page = new PageImpl<>(List.of(a1, a2), pageable, 2);

        when(anneeUniversitaireRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<AnneeUniversitaire> result = anneeUniversitaireService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should update anne universitaire and return updated entity")
    void update_shouldUpdateAndReturnAnneeUniversitaire() {
        AnneeUniversitaire existing = AnneeUniversitaire.builder()
                .id(1L)
                .libelle("Ancien")
                .dateDebut(LocalDate.of(2023, 9, 1))
                .dateFin(LocalDate.of(2024, 6, 30))
                .build();
        AnneeUniversitaire updated = AnneeUniversitaire.builder()
                .libelle("Nouveau")
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .build();

        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(anneeUniversitaireRepository.save(any(AnneeUniversitaire.class))).thenAnswer(inv -> inv.getArgument(0));

        AnneeUniversitaire result = anneeUniversitaireService.update(1L, updated);

        assertThat(result.getLibelle()).isEqualTo("Nouveau");
        assertThat(result.getDateDebut()).isEqualTo(LocalDate.of(2024, 9, 1));
        verify(anneeUniversitaireRepository).save(existing);
    }

    @Test
    @DisplayName("Should delete anne universitaire (soft delete)")
    void delete_shouldSoftDeleteAnneeUniversitaire() {
        AnneeUniversitaire annee = AnneeUniversitaire.builder()
                .id(1L)
                .libelle("2024-2025")
                .build();

        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(annee));

        anneeUniversitaireService.delete(1L);

        assertThat(annee.isDeleted()).isTrue();
        verify(anneeUniversitaireRepository).save(annee);
    }

    @Test
    @DisplayName("Should restore soft-deleted anne universitaire")
    void restore_shouldRestoreAnneeUniversitaire() {
        AnneeUniversitaire annee = AnneeUniversitaire.builder()
                .id(1L)
                .libelle("2024-2025")
                .build();
        annee.softDelete();

        when(anneeUniversitaireRepository.findById(1L)).thenReturn(Optional.of(annee));

        anneeUniversitaireService.restore(1L);

        assertThat(annee.isDeleted()).isFalse();
        verify(anneeUniversitaireRepository).save(annee);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restoring non-existent anne universitaire")
    void restore_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(anneeUniversitaireRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> anneeUniversitaireService.restore(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AnneeUniversitaire");
    }
}
