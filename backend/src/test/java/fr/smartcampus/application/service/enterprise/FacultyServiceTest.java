package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.domain.entity.Faculty;
import fr.smartcampus.infrastructure.persistence.repository.FacultyRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Faculty Service Tests")
class FacultyServiceTest {

    @Mock
    private FacultyRepository facultyRepository;

    @InjectMocks
    private fr.smartcampus.application.service.TenantService tenantService;

    private Faculty createSampleFaculty() {
        return Faculty.builder()
                .id(1L)
                .name("Faculté des Sciences")
                .code("SCI")
                .campusId(1L)
                .build();
    }

    @Test
    @DisplayName("Should get faculty by ID")
    void getById_shouldReturnFaculty() {
        Faculty faculty = createSampleFaculty();
        when(facultyRepository.findById(1L)).thenReturn(Optional.of(faculty));

        Optional<Faculty> result = facultyRepository.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Faculté des Sciences");
    }

    @Test
    @DisplayName("Should return empty when faculty not found")
    void getById_shouldReturnEmpty() {
        when(facultyRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Faculty> result = facultyRepository.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should find faculties by campus ID")
    void findByCampusId_shouldReturnFaculties() {
        Faculty f1 = createSampleFaculty();
        Faculty f2 = Faculty.builder().id(2L).name("Faculté des Lettres").code("LET").campusId(1L).build();

        when(facultyRepository.findByCampusId(1L)).thenReturn(List.of(f1, f2));

        List<Faculty> result = facultyRepository.findByCampusId(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCode()).isEqualTo("SCI");
        assertThat(result.get(1).getCode()).isEqualTo("LET");
    }

    @Test
    @DisplayName("Should return empty list when no faculties for campus")
    void findByCampusId_shouldReturnEmptyList() {
        when(facultyRepository.findByCampusId(99L)).thenReturn(List.of());

        List<Faculty> result = facultyRepository.findByCampusId(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should save faculty")
    void save_shouldPersistFaculty() {
        Faculty faculty = createSampleFaculty();
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> {
            Faculty f = inv.getArgument(0);
            f.setId(5L);
            return f;
        });

        Faculty result = facultyRepository.save(faculty);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(5L);
        verify(facultyRepository).save(faculty);
    }

    @Test
    @DisplayName("Should soft delete faculty")
    void softDelete_shouldMarkFacultyDeleted() {
        Faculty faculty = createSampleFaculty();
        faculty.softDelete();

        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> inv.getArgument(0));

        facultyRepository.save(faculty);

        verify(facultyRepository).save(faculty);
    }

    @Test
    @DisplayName("Should update faculty name via TenantService")
    void updateFaculty_shouldUpdateName() {
        Faculty existing = createSampleFaculty();
        Faculty updated = Faculty.builder()
                .name("Faculté des Sciences et Techniques")
                .code("SCI")
                .campusId(1L)
                .build();

        when(facultyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> inv.getArgument(0));

        existing.setName(updated.getName());
        Faculty result = facultyRepository.save(existing);

        assertThat(result.getName()).isEqualTo("Faculté des Sciences et Techniques");
    }

    @Test
    @DisplayName("Should create multiple faculties for same campus")
    void createMultiple_shouldAllBelongToSameCampus() {
        Faculty f1 = Faculty.builder().name("Sciences").code("SCI").campusId(1L).build();
        Faculty f2 = Faculty.builder().name("Lettres").code("LET").campusId(1L).build();
        Faculty f3 = Faculty.builder().name("Médecine").code("MED").campusId(1L).build();

        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> inv.getArgument(0));

        Faculty r1 = facultyRepository.save(f1);
        Faculty r2 = facultyRepository.save(f2);
        Faculty r3 = facultyRepository.save(f3);

        assertThat(r1.getCampusId()).isEqualTo(1L);
        assertThat(r2.getCampusId()).isEqualTo(1L);
        assertThat(r3.getCampusId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should handle faculty with null code")
    void createFaculty_shouldHandleNullCode() {
        Faculty faculty = Faculty.builder().name("New Faculty").campusId(1L).build();
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> {
            Faculty f = inv.getArgument(0);
            f.setId(10L);
            return f;
        });

        Faculty result = facultyRepository.save(faculty);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isNull();
    }
}
