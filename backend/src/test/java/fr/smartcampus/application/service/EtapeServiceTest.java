package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Etape;
import fr.smartcampus.infrastructure.persistence.repository.AccreditationRepository;
import fr.smartcampus.infrastructure.persistence.repository.EtapeRepository;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EtapeServiceTest {

    @Mock
    private EtapeRepository etapeRepository;

    @Mock
    private AccreditationRepository accreditationRepository;

    @InjectMocks
    private EtapeService etapeService;

    @Test
    void create_shouldReturnSavedEtapeWhenAccreditationHasFewerThan3Etapes() {
        Accreditation accreditation = Accreditation.builder().id(1L).build();
        Etape etape = Etape.builder()
                .intitule("L3")
                .abreviation("L3")
                .accreditation(Accreditation.builder().id(1L).build())
                .build();
        Etape saved = Etape.builder()
                .id(1L)
                .intitule("L3")
                .abreviation("L3")
                .accreditation(accreditation)
                .build();

        when(accreditationRepository.findById(1L)).thenReturn(Optional.of(accreditation));
        when(etapeRepository.findByAccreditationId(1L)).thenReturn(List.of());
        when(etapeRepository.save(any(Etape.class))).thenReturn(saved);

        Etape result = etapeService.create(etape);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getIntitule()).isEqualTo("L3");
    }

    @Test
    void create_shouldThrowBadRequestWhenAccreditationAlreadyHas3Etapes() {
        Accreditation accreditation = Accreditation.builder().id(1L).build();
        Etape etape = Etape.builder()
                .intitule("M2")
                .abreviation("M2")
                .accreditation(Accreditation.builder().id(1L).build())
                .build();

        List<Etape> existingEtapes = List.of(
                Etape.builder().id(1L).build(),
                Etape.builder().id(2L).build(),
                Etape.builder().id(3L).build()
        );

        when(accreditationRepository.findById(1L)).thenReturn(Optional.of(accreditation));
        when(etapeRepository.findByAccreditationId(1L)).thenReturn(existingEtapes);

        assertThatThrownBy(() -> etapeService.create(etape))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("3");
    }

    @Test
    void create_shouldAllow2Etapes() {
        Accreditation accreditation = Accreditation.builder().id(1L).build();
        Etape etape = Etape.builder()
                .intitule("L3")
                .abreviation("L3")
                .accreditation(Accreditation.builder().id(1L).build())
                .build();

        List<Etape> existingEtapes = List.of(
                Etape.builder().id(1L).build(),
                Etape.builder().id(2L).build()
        );

        when(accreditationRepository.findById(1L)).thenReturn(Optional.of(accreditation));
        when(etapeRepository.findByAccreditationId(1L)).thenReturn(existingEtapes);
        when(etapeRepository.save(any(Etape.class))).thenAnswer(inv -> inv.getArgument(0));

        Etape result = etapeService.create(etape);

        assertThat(result).isNotNull();
        verify(etapeRepository).save(any(Etape.class));
    }

    @Test
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(etapeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> etapeService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Etape")
                .hasMessageContaining("99");
    }

    @Test
    void delete_shouldDeleteEtape() {
        Etape etape = Etape.builder().id(1L).intitule("L3").build();

        when(etapeRepository.findById(1L)).thenReturn(Optional.of(etape));

        etapeService.delete(1L);

        assertThat(etape.isDeleted()).isTrue();
        verify(etapeRepository).save(etape);
    }
}

