package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.AccreditationRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ModuleService Tests")
class ModuleServiceTest {

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private AccreditationRepository accreditationRepository;

    @InjectMocks
    private ModuleService moduleService;

    @Test
    @DisplayName("Should create module and return saved entity")
    void create_shouldReturnSavedModule() {
        Accreditation accreditation = Accreditation.builder().id(1L).build();
        Module module = Module.builder().titre("POO").accreditation(Accreditation.builder().id(1L).build()).build();
        Module saved = Module.builder().id(1L).titre("POO").accreditation(accreditation).build();

        when(accreditationRepository.findById(1L)).thenReturn(Optional.of(accreditation));
        when(moduleRepository.save(any(Module.class))).thenReturn(saved);

        Module result = moduleService.create(module);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitre()).isEqualTo("POO");
        verify(moduleRepository).save(module);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when accreditation not found during create")
    void create_shouldThrowResourceNotFoundExceptionWhenAccreditationNotFound() {
        Module module = Module.builder().titre("POO").accreditation(Accreditation.builder().id(99L).build()).build();

        when(accreditationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> moduleService.create(module))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Accreditation")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return module by id when found")
    void getById_shouldReturnModuleWhenFound() {
        Module module = Module.builder().id(1L).titre("POO").build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));

        Module result = moduleService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getTitre()).isEqualTo("POO");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when module not found by id")
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(moduleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> moduleService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Module")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should return all modules as paginated result")
    void getAll_shouldReturnPaginatedResult() {
        Module m1 = Module.builder().id(1L).titre("POO").build();
        Module m2 = Module.builder().id(2L).titre("BDD").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Module> page = new PageImpl<>(List.of(m1, m2), pageable, 2);

        when(moduleRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Module> result = moduleService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return modules filtered by accreditation id")
    void getByAccreditation_shouldReturnModulesByAccreditation() {
        Module m1 = Module.builder().id(1L).titre("POO").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Module> page = new PageImpl<>(List.of(m1), pageable, 1);

        when(moduleRepository.findByAccreditationId(1L, pageable)).thenReturn(page);

        PaginatedResponse<Module> result = moduleService.getByAccreditation(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should update module and return updated entity")
    void update_shouldUpdateAndReturnModule() {
        Module existing = Module.builder().id(1L).titre("Ancien").description("Old desc").build();
        Module updated = Module.builder().titre("Nouveau").description("New desc").build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(moduleRepository.save(any(Module.class))).thenAnswer(inv -> inv.getArgument(0));

        Module result = moduleService.update(1L, updated);

        assertThat(result.getTitre()).isEqualTo("Nouveau");
        assertThat(result.getDescription()).isEqualTo("New desc");
        verify(moduleRepository).save(existing);
    }

    @Test
    @DisplayName("Should update module with new accreditation")
    void update_shouldUpdateAccreditationWhenProvided() {
        Accreditation newAccred = Accreditation.builder().id(2L).build();
        Module existing = Module.builder().id(1L).titre("POO").build();
        Module updated = Module.builder().titre("Nouveau").accreditation(Accreditation.builder().id(2L).build()).build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(accreditationRepository.findById(2L)).thenReturn(Optional.of(newAccred));
        when(moduleRepository.save(any(Module.class))).thenAnswer(inv -> inv.getArgument(0));

        Module result = moduleService.update(1L, updated);

        assertThat(result.getAccreditation().getId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should delete module (soft delete)")
    void delete_shouldSoftDeleteModule() {
        Module module = Module.builder().id(1L).titre("POO").build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));

        moduleService.delete(1L);

        assertThat(module.isDeleted()).isTrue();
        verify(moduleRepository).save(module);
    }

    @Test
    @DisplayName("Should restore soft-deleted module")
    void restore_shouldRestoreModule() {
        Module module = Module.builder().id(1L).titre("POO").build();
        module.softDelete();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));

        moduleService.restore(1L);

        assertThat(module.isDeleted()).isFalse();
        verify(moduleRepository).save(module);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restoring non-existent module")
    void restore_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(moduleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> moduleService.restore(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Module");
    }
}
