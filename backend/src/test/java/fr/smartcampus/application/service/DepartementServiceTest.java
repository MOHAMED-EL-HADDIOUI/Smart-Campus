package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.infrastructure.persistence.repository.DepartementRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import fr.smartcampus.shared.dto.PaginatedResponse;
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
class DepartementServiceTest {

    @Mock
    private DepartementRepository departementRepository;

    @InjectMocks
    private DepartementService departementService;

    @Test
    void create_shouldReturnSavedDepartement() {
        Departement departement = Departement.builder().nom("Informatique").build();
        Departement saved = Departement.builder().id(1L).nom("Informatique").build();

        when(departementRepository.save(any(Departement.class))).thenReturn(saved);

        Departement result = departementService.create(departement);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNom()).isEqualTo("Informatique");
        verify(departementRepository).save(departement);
    }

    @Test
    void create_shouldDelegateSaveToRepository() {
        Departement departement = Departement.builder().nom("Test").build();
        Departement saved = Departement.builder().id(5L).nom("Test").build();

        when(departementRepository.save(departement)).thenReturn(saved);

        Departement result = departementService.create(departement);

        assertThat(result).isSameAs(saved);
        verify(departementRepository).save(departement);
    }

    @Test
    void getById_shouldReturnDepartementWhenFound() {
        Departement departement = Departement.builder().id(1L).nom("Informatique").build();

        when(departementRepository.findById(1L)).thenReturn(Optional.of(departement));

        Departement result = departementService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getNom()).isEqualTo("Informatique");
    }

    @Test
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(departementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departementService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Departement")
                .hasMessageContaining("99");
    }

    @Test
    void getAll_shouldReturnPaginatedResult() {
        Departement d1 = Departement.builder().id(1L).nom("Info").build();
        Departement d2 = Departement.builder().id(2L).nom("Maths").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Departement> page = new PageImpl<>(List.of(d1, d2), pageable, 2);

        when(departementRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Departement> result = departementService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getPage()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(10);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(1);
    }

    @Test
    void update_shouldUpdateAndReturnDepartement() {
        Departement existing = Departement.builder().id(1L).nom("Ancien").build();
        Departement updated = Departement.builder().nom("Nouveau").build();

        when(departementRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(departementRepository.save(any(Departement.class))).thenAnswer(inv -> inv.getArgument(0));

        Departement result = departementService.update(1L, updated);

        assertThat(result.getNom()).isEqualTo("Nouveau");
        verify(departementRepository).save(existing);
    }

    @Test
    void delete_shouldDeleteDepartement() {
        Departement departement = Departement.builder().id(1L).nom("Info").build();

        when(departementRepository.findById(1L)).thenReturn(Optional.of(departement));

        departementService.delete(1L);

        verify(departementRepository).delete(departement);
    }
}

