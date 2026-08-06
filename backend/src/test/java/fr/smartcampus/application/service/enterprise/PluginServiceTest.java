package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.PluginService;
import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.infrastructure.persistence.repository.PluginRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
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
@DisplayName("PluginService Tests")
class PluginServiceTest {

    @Mock
    private PluginRepository pluginRepository;

    @InjectMocks
    private PluginService pluginService;

    private Plugin createSamplePlugin() {
        return Plugin.builder()
                .id(1L)
                .name("Attendance Tracker")
                .versionNumber("1.0.0")
                .description("Tracks student attendance automatically")
                .author("SmartCampus Team")
                .type(PluginType.EXTENSION)
                .status(PluginStatus.ACTIVE)
                .installCount(100L)
                .rating(4.5)
                .build();
    }

    @Test
    @DisplayName("Should create plugin successfully")
    void create_shouldReturnSavedPlugin() {
        Plugin plugin = Plugin.builder().name("New Plugin").versionNumber("1.0.0").type(PluginType.EXTENSION).build();
        when(pluginRepository.existsByName("New Plugin")).thenReturn(false);
        when(pluginRepository.save(any(Plugin.class))).thenAnswer(inv -> {
            Plugin p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        Plugin result = pluginService.create(plugin);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(PluginStatus.PENDING);
        assertThat(result.getInstallCount()).isEqualTo(0L);
        assertThat(result.getRating()).isEqualTo(0.0);
        verify(pluginRepository).save(any(Plugin.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when creating plugin with duplicate name")
    void create_shouldThrowBadRequestWhenNameExists() {
        Plugin existing = createSamplePlugin();
        Plugin newPlugin = Plugin.builder().name("Attendance Tracker").versionNumber("2.0.0").type(PluginType.EXTENSION).build();
        when(pluginRepository.existsByName("Attendance Tracker")).thenReturn(true);

        assertThatThrownBy(() -> pluginService.create(newPlugin))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("existe déjà");
    }

    @Test
    @DisplayName("Should get plugin by ID")
    void getById_shouldReturnPlugin() {
        Plugin plugin = createSamplePlugin();
        when(pluginRepository.findById(1L)).thenReturn(Optional.of(plugin));

        Plugin result = pluginService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Attendance Tracker");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when plugin not found")
    void getById_shouldThrowResourceNotFoundException() {
        when(pluginRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pluginService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Plugin not found with id");
    }

    @Test
    @DisplayName("Should get plugin by name")
    void getByName_shouldReturnPlugin() {
        Plugin plugin = createSamplePlugin();
        when(pluginRepository.findByName("Attendance Tracker")).thenReturn(Optional.of(plugin));

        Plugin result = pluginService.getByName("Attendance Tracker");

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Attendance Tracker");
    }

    @Test
    @DisplayName("Should return paginated plugins")
    void getAll_shouldReturnPaginatedPlugins() {
        Plugin p1 = createSamplePlugin();
        Plugin p2 = Plugin.builder().id(2L).name("Grade Analyzer").versionNumber("1.0.0").type(PluginType.WIDGET).status(PluginStatus.ACTIVE).installCount(50L).rating(4.0).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Plugin> page = new PageImpl<>(List.of(p1, p2), pageable, 2);

        when(pluginRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Plugin> result = pluginService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should update plugin fields")
    void update_shouldReturnUpdatedPlugin() {
        Plugin existing = createSamplePlugin();
        Plugin updated = Plugin.builder()
                .name("Attendance Tracker Pro")
                .versionNumber("2.0.0")
                .description("Enhanced attendance tracking")
                .author("SmartCampus Team")
                .type(PluginType.EXTENSION)
                .build();

        when(pluginRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(pluginRepository.existsByName("Attendance Tracker Pro")).thenReturn(false);
        when(pluginRepository.save(any(Plugin.class))).thenAnswer(inv -> inv.getArgument(0));

        Plugin result = pluginService.update(1L, updated);

        assertThat(result.getName()).isEqualTo("Attendance Tracker Pro");
        assertThat(result.getVersionNumber()).isEqualTo("2.0.0");
        verify(pluginRepository).save(any(Plugin.class));
    }

    @Test
    @DisplayName("Should update plugin status")
    void updateStatus_shouldUpdateStatus() {
        Plugin plugin = createSamplePlugin();
        when(pluginRepository.findById(1L)).thenReturn(Optional.of(plugin));
        when(pluginRepository.save(any(Plugin.class))).thenAnswer(inv -> inv.getArgument(0));

        Plugin result = pluginService.updateStatus(1L, PluginStatus.REJECTED);

        assertThat(result.getStatus()).isEqualTo(PluginStatus.REJECTED);
    }

    @Test
    @DisplayName("Should update plugin rating")
    void updateRating_shouldUpdateRating() {
        Plugin plugin = createSamplePlugin();
        when(pluginRepository.findById(1L)).thenReturn(Optional.of(plugin));
        when(pluginRepository.save(any(Plugin.class))).thenAnswer(inv -> inv.getArgument(0));

        Plugin result = pluginService.updateRating(1L, 4.8);

        assertThat(result.getRating()).isEqualTo(4.8);
    }

    @Test
    @DisplayName("Should increment install count")
    void incrementInstallCount_shouldIncrementByOne() {
        Plugin plugin = createSamplePlugin();
        plugin.setInstallCount(100L);
        when(pluginRepository.findById(1L)).thenReturn(Optional.of(plugin));
        when(pluginRepository.save(any(Plugin.class))).thenAnswer(inv -> inv.getArgument(0));

        Plugin result = pluginService.incrementInstallCount(1L);

        assertThat(result.getInstallCount()).isEqualTo(101L);
    }

    @Test
    @DisplayName("Should soft delete plugin")
    void delete_shouldSoftDeletePlugin() {
        Plugin plugin = createSamplePlugin();
        when(pluginRepository.findById(1L)).thenReturn(Optional.of(plugin));
        when(pluginRepository.save(any(Plugin.class))).thenAnswer(inv -> inv.getArgument(0));

        pluginService.delete(1L);

        verify(pluginRepository).save(plugin);
    }

    @Test
    @DisplayName("Should return plugin statistics")
    void getPluginStats_shouldReturnStatsMap() {
        when(pluginRepository.count()).thenReturn(50L);
        when(pluginRepository.countByStatus(PluginStatus.ACTIVE)).thenReturn(30L);
        when(pluginRepository.countByStatus(PluginStatus.INACTIVE)).thenReturn(5L);
        when(pluginRepository.countByStatus(PluginStatus.PENDING)).thenReturn(10L);
        when(pluginRepository.countByStatus(PluginStatus.REJECTED)).thenReturn(5L);
        when(pluginRepository.countByType(PluginType.EXTENSION)).thenReturn(20L);
        when(pluginRepository.countByType(PluginType.THEME)).thenReturn(10L);
        when(pluginRepository.countByType(PluginType.WORKFLOW)).thenReturn(10L);
        when(pluginRepository.countByType(PluginType.WIDGET)).thenReturn(5L);
        when(pluginRepository.countByType(PluginType.INTEGRATION)).thenReturn(5L);

        Map<String, Object> stats = pluginService.getPluginStats();

        assertThat(stats).containsKey("totalPlugins");
        assertThat(stats.get("totalPlugins")).isEqualTo(50L);
        assertThat(stats.get("activePlugins")).isEqualTo(30L);
        assertThat(stats.get("extensionPlugins")).isEqualTo(20L);
    }
}
