package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.OrganizationMember;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationMemberRepository;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMemberRepository memberRepository;

    @InjectMocks
    private OrganizationService organizationService;

    @Test
    void create_shouldReturnSavedOrganization() {
        // Arrange
        Organization org = Organization.builder()
                .name("Test University")
                .slug("test-university")
                .build();
        Organization saved = Organization.builder()
                .id(1L)
                .name("Test University")
                .slug("test-university")
                .build();

        when(organizationRepository.existsBySlug("test-university")).thenReturn(false);
        when(organizationRepository.save(any(Organization.class))).thenReturn(saved);
        when(memberRepository.save(any(OrganizationMember.class))).thenReturn(new OrganizationMember());

        // Act
        Organization result = organizationService.create(org, 1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test University");
        verify(organizationRepository).save(org);
        verify(memberRepository).save(any(OrganizationMember.class));
    }

    @Test
    void create_shouldThrowWhenSlugExists() {
        // Arrange
        Organization org = Organization.builder()
                .name("Test University")
                .slug("existing-slug")
                .build();

        when(organizationRepository.existsBySlug("existing-slug")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> organizationService.create(org, 1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("slug already exists");
    }

    @Test
    void getById_shouldReturnOrganizationWhenFound() {
        // Arrange
        Organization org = Organization.builder()
                .id(1L)
                .name("Test University")
                .build();

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(org));

        // Act
        Organization result = organizationService.getById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test University");
    }

    @Test
    void getById_shouldThrowWhenNotFound() {
        when(organizationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> organizationService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Organization");
    }

    @Test
    void getBySlug_shouldReturnOrganizationWhenFound() {
        Organization org = Organization.builder()
                .id(1L)
                .slug("test-university")
                .build();

        when(organizationRepository.findBySlug("test-university")).thenReturn(Optional.of(org));

        Organization result = organizationService.getBySlug("test-university");

        assertThat(result).isNotNull();
        assertThat(result.getSlug()).isEqualTo("test-university");
    }

    @Test
    void generateSlug_shouldReturnUniqueSlug() {
        when(organizationRepository.existsBySlug("test-university")).thenReturn(true);
        when(organizationRepository.existsBySlug("test-university-1")).thenReturn(false);

        String slug = organizationService.generateSlug("Test University");

        assertThat(slug).isEqualTo("test-university-1");
    }

    @Test
    void deactivate_shouldSetIsActiveFalse() {
        Organization org = Organization.builder()
                .id(1L)
                .isActive(true)
                .build();

        when(organizationRepository.findById(1L)).thenReturn(Optional.of(org));
        when(organizationRepository.save(any(Organization.class))).thenReturn(org);

        organizationService.deactivate(1L);

        assertThat(org.isActive()).isFalse();
        verify(organizationRepository).save(org);
    }
}
