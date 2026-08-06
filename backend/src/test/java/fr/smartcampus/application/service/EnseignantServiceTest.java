package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.EnseignantPermanent;
import fr.smartcampus.domain.entity.EnseignantVacataire;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantPermanentRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantVacataireRepository;
import fr.smartcampus.shared.enums.GradeEnum;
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
class EnseignantServiceTest {

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private EnseignantPermanentRepository enseignantPermanentRepository;

    @Mock
    private EnseignantVacataireRepository enseignantVacataireRepository;

    @InjectMocks
    private EnseignantService enseignantService;

    @Test
    void createPermanent_shouldReturnSavedEnseignant() {
        EnseignantPermanent enseignant = EnseignantPermanent.builder()
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@univ.fr")
                .grade(GradeEnum.PROFESSEUR)
                .build();
        EnseignantPermanent saved = EnseignantPermanent.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@univ.fr")
                .grade(GradeEnum.PROFESSEUR)
                .build();

        when(enseignantPermanentRepository.save(any(EnseignantPermanent.class))).thenReturn(saved);

        Enseignant result = enseignantService.createPermanent(enseignant.getNom(), enseignant.getPrenom(), enseignant.getEmail(), enseignant.getGrade());

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNom()).isEqualTo("Dupont");
        verify(enseignantPermanentRepository).save(any(EnseignantPermanent.class));
    }

    @Test
    void createPermanent_shouldThrowBadRequestWhenGradeIsNull() {
        EnseignantPermanent enseignant = EnseignantPermanent.builder()
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@univ.fr")
                .grade(null)
                .build();

        assertThatThrownBy(() -> enseignantService.createPermanent(enseignant.getNom(), enseignant.getPrenom(), enseignant.getEmail(), enseignant.getGrade()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("grade");
    }

    @Test
    void createVacataire_shouldReturnSavedEnseignant() {
        EnseignantVacataire enseignant = EnseignantVacataire.builder()
                .nom("Martin")
                .prenom("Pierre")
                .email("pierre.martin@univ.fr")
                .codeCIN("AB123456")
                .build();
        EnseignantVacataire saved = EnseignantVacataire.builder()
                .id(2L)
                .nom("Martin")
                .prenom("Pierre")
                .email("pierre.martin@univ.fr")
                .codeCIN("AB123456")
                .build();

        when(enseignantVacataireRepository.save(any(EnseignantVacataire.class))).thenReturn(saved);

        Enseignant result = enseignantService.createVacataire(enseignant.getNom(), enseignant.getPrenom(), enseignant.getEmail(), enseignant.getCodeCIN());

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        verify(enseignantVacataireRepository).save(any(EnseignantVacataire.class));
    }

    @Test
    void createVacataire_shouldThrowBadRequestWhenCodeCINIsBlank() {
        EnseignantVacataire enseignant = EnseignantVacataire.builder()
                .nom("Martin")
                .prenom("Pierre")
                .email("pierre.martin@univ.fr")
                .codeCIN("")
                .build();

        assertThatThrownBy(() -> enseignantService.createVacataire(enseignant.getNom(), enseignant.getPrenom(), enseignant.getEmail(), enseignant.getCodeCIN()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("CIN");
    }

    @Test
    void createVacataire_shouldThrowBadRequestWhenCodeCINIsNull() {
        EnseignantVacataire enseignant = EnseignantVacataire.builder()
                .nom("Martin")
                .prenom("Pierre")
                .email("pierre.martin@univ.fr")
                .codeCIN(null)
                .build();

        assertThatThrownBy(() -> enseignantService.createVacataire(enseignant.getNom(), enseignant.getPrenom(), enseignant.getEmail(), enseignant.getCodeCIN()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("CIN");
    }

    @Test
void searchByNomOrPrenom_shouldReturnMatchingEnseignants() {
        Enseignant e1 = Enseignant.builder().id(1L).nom("Dupont").prenom("Jean").email("a@b.com").build();
        Enseignant e3 = Enseignant.builder().id(3L).nom("Dupont").prenom("Marie").email("c@b.com").build();

        Pageable pageable = PageRequest.of(0, 10);
        Page<Enseignant> page = new PageImpl<>(List.of(e1, e3), pageable, 2);
        when(enseignantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                "dupont", "dupont", "dupont", pageable)).thenReturn(page);

        PaginatedResponse<Enseignant> result = enseignantService.search("dupont", pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).allMatch(e -> e.getNom().toLowerCase().contains("dupont"));
    }

    @Test
    void getById_shouldThrowResourceNotFoundExceptionWhenNotFound() {
        when(enseignantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enseignantService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Enseignant")
                .hasMessageContaining("99");
    }
}

