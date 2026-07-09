package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.infrastructure.persistence.repository.DepartementRepository;
import fr.smartcampus.infrastructure.persistence.repository.FiliereRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FiliereService Tests")
class FiliereServiceTest {

    @Mock
    private FiliereRepository filiereRepository;

    @Mock
    private DepartementRepository departementRepository;

    @InjectMocks
    private FiliereService filiereService;

    @Test
    @DisplayName("Should create filiere and return saved entity")
    void create_shouldReturnSavedFiliere() {
        Departement departement = Departement.builder().id(1L).nom("Informatique").build();
        Filiere filiere = Filiere.builder().titre("GL").departement(Departement.builder().id(1L).build()).build();
        Filiere saved = Filiere.builder().id(1L).titre("GL").departement(departement).build();

        when(departementRepository.findById(1L)).thenReturn(Optional.of(departement));
        when(filiereRepository.save(any(Filiere.class))).thenReturn(saved);

        Filiere result = filiereService.create(filiere);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitre()).isEqualTo("GL");
        verify(filiereRepository).save(filiere);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when departement not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenDepartementNotFound() {
        Filiere filiere = Filiere.builder().titre("GL").departement(Departement.builder().id(99L).build()).build();

        when(departementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> filiereService.create(filiere))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Departement")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return filiere by id when found")
    void getById_shouldReturnFiliereWhenFound() {
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(filiere));

        Filiere result = filiereService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getTitre()).isEqualTo("GL");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when filiere not found by id")
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(filiereRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> filiereService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Filiere")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all filieres as paginated result")
    void getAll_shouldReturnPaginatedResult() {
        Filiere f1 = Filiere.builder().id(1L).titre("GL").build();
        Filiere f2 = Filiere.builder().id(2L).titre("IA").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Filiere> page = new PageImpl<>(List.of(f1, f2), pageable, 2);

        when(filiereRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Filiere> result = filiereService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getPage()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should return filieres filtered by departement id")
    void getByDepartement_shouldReturnFiliereByDepartement() {
        Filiere f1 = Filiere.builder().id(1L).titre("GL").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Filiere> page = new PageImpl<>(List.of(f1), pageable, 1);

        when(filiereRepository.findByDepartementId(1L, pageable)).thenReturn(page);

        PaginatedResponse<Filiere> result = filiereService.getByDepartement(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should update filiere and return updated entity")
    void update_shouldUpdateAndReturnFiliere() {
        Filiere existing = Filiere.builder().id(1L).titre("Ancien").build();
        Filiere updated = Filiere.builder().titre("Nouveau").build();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(filiereRepository.save(any(Filiere.class))).thenAnswer(inv -> inv.getArgument(0));

        Filiere result = filiereService.update(1L, updated);

        assertThat(result.getTitre()).isEqualTo("Nouveau");
        verify(filiereRepository).save(existing);
    }

    @Test
    @DisplayName("Should update filiere with new departement")
    void update_shouldUpdateDepartementWhenProvided() {
        Departement newDept = Departement.builder().id(2L).nom("Maths").build();
        Filiere existing = Filiere.builder().id(1L).titre("GL").build();
        Filiere updated = Filiere.builder().titre("Nouveau").departement(Departement.builder().id(2L).build()).build();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(departementRepository.findById(2L)).thenReturn(Optional.of(newDept));
        when(filiereRepository.save(any(Filiere.class))).thenAnswer(inv -> inv.getArgument(0));

        Filiere result = filiereService.update(1L, updated);

        assertThat(result.getDepartement().getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should delete filiere (soft delete)")
    void delete_shouldSoftDeleteFiliere() {
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(filiere));

        filiereService.delete(1L);

        assertThat(filiere.isDeleted()).isTrue();
        verify(filiereRepository).save(filiere);
    }

    @Test
    @DisplayName("Should restore soft-deleted filiere")
    void restore_shouldRestoreFiliere() {
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();
        filiere.softDelete();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(filiere));

        filiereService.restore(1L);

        assertThat(filiere.isDeleted()).isFalse();
        verify(filiereRepository).save(filiere);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restoring non-existent filiere")
    void restore_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(filiereRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> filiereService.restore(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Filiere");
    }
}
