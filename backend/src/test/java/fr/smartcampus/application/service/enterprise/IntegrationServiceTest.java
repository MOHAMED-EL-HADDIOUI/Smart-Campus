package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.IntegrationService;
import fr.smartcampus.domain.entity.Integration;
import fr.smartcampus.domain.entity.IntegrationLog;
import fr.smartcampus.infrastructure.integrations.Microsoft365Integration;
import fr.smartcampus.infrastructure.integrations.GoogleWorkspaceIntegration;
import fr.smartcampus.infrastructure.integrations.LDAPIntegration;
import fr.smartcampus.infrastructure.integrations.MoodleIntegration;
import fr.smartcampus.infrastructure.integrations.StripeIntegration;
import fr.smartcampus.infrastructure.persistence.repository.IntegrationLogRepository;
import fr.smartcampus.infrastructure.persistence.repository.IntegrationRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.IntegrationStatus;
import fr.smartcampus.shared.enums.IntegrationType;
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
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("IntegrationService Tests")
class IntegrationServiceTest {

    @Mock
    private IntegrationRepository integrationRepository;

    @Mock
    private IntegrationLogRepository integrationLogRepository;

    @Mock
    private Microsoft365Integration microsoft365Integration;

    @Mock
    private GoogleWorkspaceIntegration googleWorkspaceIntegration;

    @Mock
    private MoodleIntegration moodleIntegration;

    @Mock
    private LDAPIntegration ldapIntegration;

    @Mock
    private StripeIntegration stripeIntegration;

    @InjectMocks
    private IntegrationService integrationService;

    private Integration createSampleIntegration() {
        return Integration.builder()
                .id(1L)
                .name("Moodle LMS")
                .type(IntegrationType.MOODLE)
                .status(IntegrationStatus.ACTIVE)
                .config("{\"url\": \"https://moodle.example.com\"}")
                .syncFrequency(3600L)
                .build();
    }

    @Test
    @DisplayName("Should create integration successfully")
    void create_shouldReturnSavedIntegration() {
        Integration integration = Integration.builder().name("Google Workspace").type(IntegrationType.GOOGLE_WORKSPACE).build();
        when(integrationRepository.existsByName("Google Workspace")).thenReturn(false);
        when(integrationRepository.save(any(Integration.class))).thenAnswer(inv -> {
            Integration i = inv.getArgument(0);
            i.setId(1L);
            return i;
        });

        Integration result = integrationService.create(integration);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(IntegrationStatus.PENDING);
        verify(integrationRepository).save(any(Integration.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when creating integration with duplicate name")
    void create_shouldThrowBadRequestWhenNameExists() {
        Integration existing = createSampleIntegration();
        Integration newIntegration = Integration.builder().name("Moodle LMS").type(IntegrationType.MOODLE).build();
        when(integrationRepository.existsByName("Moodle LMS")).thenReturn(true);

        assertThatThrownBy(() -> integrationService.create(newIntegration))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    @DisplayName("Should get integration by ID")
    void getById_shouldReturnIntegration() {
        Integration integration = createSampleIntegration();
        when(integrationRepository.findById(1L)).thenReturn(Optional.of(integration));

        Integration result = integrationService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Moodle LMS");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when integration not found")
    void getById_shouldThrowResourceNotFoundException() {
        when(integrationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> integrationService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Integration");
    }

    @Test
    @DisplayName("Should get integration by name")
    void getByName_shouldReturnIntegration() {
        Integration integration = createSampleIntegration();
        when(integrationRepository.findByName("Moodle LMS")).thenReturn(Optional.of(integration));

        Integration result = integrationService.getByName("Moodle LMS");

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(IntegrationType.MOODLE);
    }

    @Test
    @DisplayName("Should return paginated integrations")
    void getAll_shouldReturnPaginatedIntegrations() {
        Integration i1 = createSampleIntegration();
        Integration i2 = Integration.builder().id(2L).name("Stripe").type(IntegrationType.STRIPE).status(IntegrationStatus.ACTIVE).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Integration> page = new PageImpl<>(List.of(i1, i2), pageable, 2);

        when(integrationRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Integration> result = integrationService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should update integration fields")
    void update_shouldReturnUpdatedIntegration() {
        Integration existing = createSampleIntegration();
        Integration updated = Integration.builder()
                .name("Moodle LMS v2")
                .status(IntegrationStatus.ACTIVE)
                .config("{\"url\": \"https://moodle-v2.example.com\"}")
                .syncFrequency(7200L)
                .build();

        when(integrationRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(integrationRepository.existsByName("Moodle LMS v2")).thenReturn(false);
        when(integrationRepository.save(any(Integration.class))).thenAnswer(inv -> inv.getArgument(0));

        Integration result = integrationService.update(1L, updated);

        assertThat(result.getName()).isEqualTo("Moodle LMS v2");
        assertThat(result.getSyncFrequency()).isEqualTo(7200L);
        verify(integrationRepository).save(any(Integration.class));
    }

    @Test
    @DisplayName("Should soft delete integration")
    void delete_shouldSoftDeleteIntegration() {
        Integration integration = createSampleIntegration();
        when(integrationRepository.findById(1L)).thenReturn(Optional.of(integration));
        when(integrationRepository.save(any(Integration.class))).thenAnswer(inv -> inv.getArgument(0));

        integrationService.delete(1L);

        verify(integrationRepository).save(integration);
    }

    @Test
    @DisplayName("Should return integration statistics")
    void getIntegrationStats_shouldReturnStatsMap() {
        when(integrationRepository.count()).thenReturn(25L);
        when(integrationRepository.countByStatus(IntegrationStatus.ACTIVE)).thenReturn(15L);
        when(integrationRepository.countByStatus(IntegrationStatus.INACTIVE)).thenReturn(3L);
        when(integrationRepository.countByStatus(IntegrationStatus.ERROR)).thenReturn(2L);
        when(integrationRepository.countByStatus(IntegrationStatus.PENDING)).thenReturn(5L);

        Map<String, Object> stats = integrationService.getIntegrationStats();

        assertThat(stats).containsKey("totalIntegrations");
        assertThat(stats.get("totalIntegrations")).isEqualTo(25L);
        assertThat(stats.get("activeIntegrations")).isEqualTo(15L);
        assertThat(stats.get("errorIntegrations")).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should return integration logs")
    void getIntegrationLogs_shouldReturnPaginatedLogs() {
        IntegrationLog log = IntegrationLog.builder()
                .id(1L)
                .integrationId(1L)
                .status("SUCCESS")
                .message("Sync completed")
                .build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<IntegrationLog> page = new PageImpl<>(List.of(log), pageable, 1);

        when(integrationRepository.findById(1L)).thenReturn(Optional.of(createSampleIntegration()));
        when(integrationLogRepository.findByIntegrationIdOrderByTimestampDesc(1L, pageable)).thenReturn(page);

        PaginatedResponse<IntegrationLog> result = integrationService.getIntegrationLogs(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getStatus()).isEqualTo("SUCCESS");
    }
}
