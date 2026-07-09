package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.TenantService;
import fr.smartcampus.domain.entity.Campus;
import fr.smartcampus.domain.entity.Faculty;
import fr.smartcampus.domain.entity.Tenant;
import fr.smartcampus.infrastructure.persistence.repository.CampusRepository;
import fr.smartcampus.infrastructure.persistence.repository.FacultyRepository;
import fr.smartcampus.infrastructure.persistence.repository.TenantRepository;
import fr.smartcampus.shared.exception.BadRequestException;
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
@DisplayName("TenantService Tests")
class TenantServiceTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private FacultyRepository facultyRepository;

    @InjectMocks
    private TenantService tenantService;

    private Tenant createSampleTenant() {
        return Tenant.builder()
                .id(1L)
                .name("Université Mohammed V")
                .code("UM5")
                .domain("um5.smartcampus.fr")
                .logoUrl("https://example.com/logo.png")
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("Should create tenant successfully")
    void create_shouldReturnSavedTenant() {
        Tenant tenant = Tenant.builder().name("Test University").code("TU1").build();
        when(tenantRepository.findByCode("TU1")).thenReturn(Optional.empty());
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(inv -> {
            Tenant t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        Tenant result = tenantService.create(tenant);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("TU1");
        verify(tenantRepository).save(any(Tenant.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when creating tenant with duplicate code")
    void create_shouldThrowBadRequestWhenCodeExists() {
        Tenant existing = createSampleTenant();
        Tenant newTenant = Tenant.builder().name("Duplicate").code("UM5").build();
        when(tenantRepository.findByCode("UM5")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> tenantService.create(newTenant))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("existe déjà");
    }

    @Test
    @DisplayName("Should get tenant by ID")
    void getById_shouldReturnTenant() {
        Tenant tenant = createSampleTenant();
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(tenant));

        Tenant result = tenantService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Université Mohammed V");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when tenant not found by ID")
    void getById_shouldThrowResourceNotFoundException() {
        when(tenantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tenantService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tenant");
    }

    @Test
    @DisplayName("Should get tenant by code")
    void getByCode_shouldReturnTenant() {
        Tenant tenant = createSampleTenant();
        when(tenantRepository.findByCode("UM5")).thenReturn(Optional.of(tenant));

        Tenant result = tenantService.getByCode("UM5");

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("UM5");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when tenant not found by code")
    void getByCode_shouldThrowResourceNotFoundException() {
        when(tenantRepository.findByCode("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tenantService.getByCode("INVALID"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tenant");
    }

    @Test
    @DisplayName("Should get tenant by domain")
    void getByDomain_shouldReturnTenant() {
        Tenant tenant = createSampleTenant();
        when(tenantRepository.findByDomain("um5.smartcampus.fr")).thenReturn(Optional.of(tenant));

        Tenant result = tenantService.getByDomain("um5.smartcampus.fr");

        assertThat(result).isNotNull();
        assertThat(result.getDomain()).isEqualTo("um5.smartcampus.fr");
    }

    @Test
    @DisplayName("Should return paginated tenants")
    void getAll_shouldReturnPaginatedTenants() {
        Tenant t1 = createSampleTenant();
        Tenant t2 = Tenant.builder().id(2L).name("Université Hassan II").code("UH2").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Tenant> page = new PageImpl<>(List.of(t1, t2), pageable, 2);

        when(tenantRepository.findAll(pageable)).thenReturn(page);

        Page<Tenant> result = tenantService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should update tenant fields")
    void update_shouldReturnUpdatedTenant() {
        Tenant existing = createSampleTenant();
        Tenant updated = Tenant.builder()
                .name("Université Mohammed V Updated")
                .domain("um5v2.smartcampus.fr")
                .logoUrl("https://example.com/new-logo.png")
                .isActive(false)
                .build();

        when(tenantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(inv -> inv.getArgument(0));

        Tenant result = tenantService.update(1L, updated);

        assertThat(result.getName()).isEqualTo("Université Mohammed V Updated");
        assertThat(result.getDomain()).isEqualTo("um5v2.smartcampus.fr");
        assertThat(result.isActive()).isFalse();
        verify(tenantRepository).save(any(Tenant.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent tenant")
    void update_shouldThrowResourceNotFoundException() {
        when(tenantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tenantService.update(99L, new Tenant()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Tenant");
    }

    @Test
    @DisplayName("Should soft delete tenant")
    void delete_shouldSoftDeleteTenant() {
        Tenant tenant = createSampleTenant();
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(tenant));
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(inv -> inv.getArgument(0));

        tenantService.delete(1L);

        verify(tenantRepository).save(tenant);
    }

    @Test
    @DisplayName("Should get campuses by tenant")
    void getCampusesByTenant_shouldReturnCampuses() {
        Tenant tenant = createSampleTenant();
        Campus c1 = Campus.builder().id(1L).name("Campus Principal").tenantId(1L).build();
        Campus c2 = Campus.builder().id(2L).name("Campus Annexe").tenantId(1L).build();

        when(tenantRepository.findById(1L)).thenReturn(Optional.of(tenant));
        when(campusRepository.findByTenantId(1L)).thenReturn(List.of(c1, c2));

        List<Campus> result = tenantService.getCampusesByTenant(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Campus Principal");
    }

    @Test
    @DisplayName("Should create campus for tenant")
    void createCampus_shouldReturnSavedCampus() {
        Tenant tenant = createSampleTenant();
        Campus campus = Campus.builder().name("New Campus").tenantId(1L).build();

        when(tenantRepository.findById(1L)).thenReturn(Optional.of(tenant));
        when(campusRepository.save(any(Campus.class))).thenAnswer(inv -> {
            Campus c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        Campus result = tenantService.createCampus(campus);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("New Campus");
        verify(campusRepository).save(any(Campus.class));
    }

    @Test
    @DisplayName("Should get faculties by campus")
    void getFacultiesByCampus_shouldReturnFaculties() {
        Campus campus = Campus.builder().id(1L).name("Campus Principal").build();
        Faculty f1 = Faculty.builder().id(1L).name("Faculté des Sciences").campusId(1L).build();

        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));
        when(facultyRepository.findByCampusId(1L)).thenReturn(List.of(f1));

        List<Faculty> result = tenantService.getFacultiesByCampus(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Faculté des Sciences");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when getting faculties for non-existent campus")
    void getFacultiesByCampus_shouldThrowResourceNotFoundException() {
        when(campusRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tenantService.getFacultiesByCampus(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Campus");
    }

    @Test
    @DisplayName("Should create faculty for campus")
    void createFaculty_shouldReturnSavedFaculty() {
        Campus campus = Campus.builder().id(1L).name("Campus Principal").build();
        Faculty faculty = Faculty.builder().name("New Faculty").campusId(1L).build();

        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> {
            Faculty f = inv.getArgument(0);
            f.setId(1L);
            return f;
        });

        Faculty result = tenantService.createFaculty(faculty);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("New Faculty");
        verify(facultyRepository).save(any(Faculty.class));
    }
}
