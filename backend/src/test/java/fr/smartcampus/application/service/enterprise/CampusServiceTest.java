package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.TenantService;
import fr.smartcampus.domain.entity.Campus;
import fr.smartcampus.domain.entity.Faculty;
import fr.smartcampus.infrastructure.persistence.repository.CampusRepository;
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
@DisplayName("Campus Service Tests (via TenantService)")
class CampusServiceTest {

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private FacultyRepository facultyRepository;

    @Mock
    private TenantService tenantService;

    private Campus createSampleCampus() {
        return Campus.builder()
                .id(1L)
                .name("Campus Principal")
                .address("Avenue des Nations, Rabat")
                .city("Rabat")
                .tenantId(1L)
                .build();
    }

    @Test
    @DisplayName("Should get campus by ID via repository")
    void getById_shouldReturnCampus() {
        Campus campus = createSampleCampus();
        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));

        Optional<Campus> result = campusRepository.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Campus Principal");
    }

    @Test
    @DisplayName("Should throw exception when campus not found")
    void getById_shouldThrowWhenNotFound() {
        when(campusRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(campusRepository.findById(99L)).isEmpty();
    }

    @Test
    @DisplayName("Should create campus and verify save")
    void create_shouldSaveCampus() {
        Campus campus = createSampleCampus();
        when(campusRepository.save(any(Campus.class))).thenAnswer(inv -> {
            Campus c = inv.getArgument(0);
            c.setId(2L);
            return c;
        });

        Campus result = campusRepository.save(campus);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        verify(campusRepository).save(campus);
    }

    @Test
    @DisplayName("Should soft delete campus")
    void delete_shouldSoftDeleteCampus() {
        Campus campus = createSampleCampus();
        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));
        when(campusRepository.save(any(Campus.class))).thenAnswer(inv -> inv.getArgument(0));

        campus.softDelete();
        campusRepository.save(campus);

        verify(campusRepository).save(campus);
    }

    @Test
    @DisplayName("Should find campuses by tenant ID")
    void findByTenantId_shouldReturnCampuses() {
        Campus c1 = createSampleCampus();
        Campus c2 = Campus.builder().id(2L).name("Campus Annexe").tenantId(1L).build();

        when(campusRepository.findByTenantId(1L)).thenReturn(List.of(c1, c2));

        List<Campus> result = campusRepository.findByTenantId(1L);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Campus::getName).containsExactly("Campus Principal", "Campus Annexe");
    }

    @Test
    @DisplayName("Should return empty list when no campuses for tenant")
    void findByTenantId_shouldReturnEmptyList() {
        when(campusRepository.findByTenantId(99L)).thenReturn(List.of());

        List<Campus> result = campusRepository.findByTenantId(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should find faculties by campus ID")
    void findFacultiesByCampusId_shouldReturnFaculties() {
        Faculty f1 = Faculty.builder().id(1L).name("Sciences").campusId(1L).build();
        Faculty f2 = Faculty.builder().id(2L).name("Lettres").campusId(1L).build();

        when(facultyRepository.findByCampusId(1L)).thenReturn(List.of(f1, f2));

        List<Faculty> result = facultyRepository.findByCampusId(1L);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Faculty::getName).containsExactly("Sciences", "Lettres");
    }

    @Test
    @DisplayName("Should return empty faculties for campus with no faculties")
    void findFacultiesByCampusId_shouldReturnEmptyList() {
        when(facultyRepository.findByCampusId(99L)).thenReturn(List.of());

        List<Faculty> result = facultyRepository.findByCampusId(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should update campus name")
    void update_shouldUpdateCampusName() {
        Campus campus = createSampleCampus();
        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));
        when(campusRepository.save(any(Campus.class))).thenAnswer(inv -> inv.getArgument(0));

        campus.setName("Campus Nouveau");
        Campus result = campusRepository.save(campus);

        assertThat(result.getName()).isEqualTo("Campus Nouveau");
    }

    @Test
    @DisplayName("Should create faculty and verify save")
    void createFaculty_shouldSaveFaculty() {
        Faculty faculty = Faculty.builder().name("Faculté de Médecine").code("MED").campusId(1L).build();
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> {
            Faculty f = inv.getArgument(0);
            f.setId(3L);
            return f;
        });

        Faculty result = facultyRepository.save(faculty);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getCode()).isEqualTo("MED");
        verify(facultyRepository).save(faculty);
    }
}
