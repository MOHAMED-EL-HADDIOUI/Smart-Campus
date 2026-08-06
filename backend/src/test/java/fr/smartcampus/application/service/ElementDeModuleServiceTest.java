package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.ElementDeModuleRepository;
import fr.smartcampus.infrastructure.persistence.repository.ModuleRepository;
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
class ElementDeModuleServiceTest {

    @Mock
    private ElementDeModuleRepository elementDeModuleRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private ElementDeModuleService elementDeModuleService;

    @Test
    void create_shouldReturnSavedElementWhenModuleHasFewerThan3Elements() {
        Module module = Module.builder().id(1L).titre("POO").build();
        ElementDeModule element = ElementDeModule.builder()
                .titre("Encapsulation")
                .module(Module.builder().id(1L).build())
                .build();
        ElementDeModule saved = ElementDeModule.builder()
                .id(1L)
                .titre("Encapsulation")
                .module(module)
                .build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(elementDeModuleRepository.findByModuleId(1L)).thenReturn(List.of());
        when(elementDeModuleRepository.save(any(ElementDeModule.class))).thenReturn(saved);

        ElementDeModule result = elementDeModuleService.create(element);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitre()).isEqualTo("Encapsulation");
    }

    @Test
    void create_shouldThrowBadRequestWhenModuleAlreadyHas3Elements() {
        Module module = Module.builder().id(1L).titre("POO").build();
        ElementDeModule element = ElementDeModule.builder()
                .titre("Heritage")
                .module(Module.builder().id(1L).build())
                .build();

        List<ElementDeModule> existingElements = List.of(
                ElementDeModule.builder().id(1L).build(),
                ElementDeModule.builder().id(2L).build(),
                ElementDeModule.builder().id(3L).build()
        );

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(elementDeModuleRepository.findByModuleId(1L)).thenReturn(existingElements);

        assertThatThrownBy(() -> elementDeModuleService.create(element))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("3");
    }

    @Test
    void create_shouldAllow2Elements() {
        Module module = Module.builder().id(1L).titre("POO").build();
        ElementDeModule element = ElementDeModule.builder()
                .titre("Encapsulation")
                .module(Module.builder().id(1L).build())
                .build();

        List<ElementDeModule> existingElements = List.of(
                ElementDeModule.builder().id(1L).build(),
                ElementDeModule.builder().id(2L).build()
        );

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(elementDeModuleRepository.findByModuleId(1L)).thenReturn(existingElements);
        when(elementDeModuleRepository.save(any(ElementDeModule.class))).thenAnswer(inv -> inv.getArgument(0));

        ElementDeModule result = elementDeModuleService.create(element);

        assertThat(result).isNotNull();
        verify(elementDeModuleRepository).save(any(ElementDeModule.class));
    }

    @Test
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(elementDeModuleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> elementDeModuleService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ElementDeModule")
                .hasMessageContaining("99");
    }

    @Test
    void delete_shouldDeleteElementDeModule() {
        ElementDeModule element = ElementDeModule.builder().id(1L).titre("Encapsulation").build();

        when(elementDeModuleRepository.findById(1L)).thenReturn(Optional.of(element));

elementDeModuleService.delete(1L);

        assertThat(element.isDeleted()).isTrue();
        verify(elementDeModuleRepository).save(element);
    }
}

