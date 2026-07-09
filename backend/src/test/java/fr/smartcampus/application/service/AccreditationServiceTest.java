package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.infrastructure.persistence.repository.AccreditationRepository;
import fr.smartcampus.infrastructure.persistence.repository.FiliereRepository;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccreditationServiceTest {

    @Mock
    private AccreditationRepository accreditationRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @InjectMocks
    private AccreditationService accreditationService;

    @Test
    void create_shouldReturnSavedAccreditationWhenDatesAreValid() {
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();
        Accreditation accreditation = Accreditation.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .filiere(Filiere.builder().id(1L).build())
                .build();
        Accreditation saved = Accreditation.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2025, 6, 30))
                .filiere(filiere)
                .build();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(filiere));
        when(accreditationRepository.save(any(Accreditation.class))).thenReturn(saved);

        Accreditation result = accreditationService.create(accreditation);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDateDebut()).isEqualTo(LocalDate.of(2024, 9, 1));
        assertThat(result.getDateFin()).isEqualTo(LocalDate.of(2025, 6, 30));
    }

    @Test
    void create_shouldThrowBadRequestWhenDateFinBeforeDateDebut() {
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();
        Accreditation accreditation = Accreditation.builder()
                .dateDebut(LocalDate.of(2025, 6, 30))
                .dateFin(LocalDate.of(2024, 9, 1))
                .filiere(Filiere.builder().id(1L).build())
                .build();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(filiere));

        assertThatThrownBy(() -> accreditationService.create(accreditation))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("date de fin");
    }

    @Test
    void create_shouldThrowBadRequestWhenDateFinEqualsDateDebut() {
        Filiere filiere = Filiere.builder().id(1L).titre("GL").build();
        Accreditation accreditation = Accreditation.builder()
                .dateDebut(LocalDate.of(2024, 9, 1))
                .dateFin(LocalDate.of(2024, 9, 1))
                .filiere(Filiere.builder().id(1L).build())
                .build();

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(filiere));

        assertThatThrownBy(() -> accreditationService.create(accreditation))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("date de fin");
    }

    @Test
    void getAll_shouldReturnPaginatedResult() {
        Accreditation a1 = Accreditation.builder().id(1L).build();
        Accreditation a2 = Accreditation.builder().id(2L).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Accreditation> page = new PageImpl<>(List.of(a1, a2), pageable, 2);

        when(accreditationRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Accreditation> result = accreditationService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(accreditationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accreditationService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Accreditation")
                .hasMessageContaining("99");
    }
}

