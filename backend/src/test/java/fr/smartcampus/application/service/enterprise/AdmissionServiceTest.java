package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.AdmissionService;
import fr.smartcampus.application.service.StudentService;
import fr.smartcampus.domain.entity.AdmissionApplication;
import fr.smartcampus.domain.entity.Student;
import fr.smartcampus.infrastructure.persistence.repository.AdmissionApplicationRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.StudentStatus;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdmissionService Tests")
class AdmissionServiceTest {

    @Mock
    private AdmissionApplicationRepository admissionApplicationRepository;

    @Mock
    private StudentService studentService;

    @InjectMocks
    private AdmissionService admissionService;

    private AdmissionApplication createSampleApplication() {
        return AdmissionApplication.builder()
                .id(1L)
                .applicationNumber("ADM2026001")
                .candidateFirstName("Sara")
                .candidateLastName("Trabelsi")
                .candidateEmail("sara@example.com")
                .candidatePhone("+21698765432")
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .nationality("Tunisian")
                .appliedFiliereId(10L)
                .status("SUBMITTED")
                .build();
    }

    @Test
    @DisplayName("Should submit application and auto-generate application number")
    void submitApplication_shouldReturnSavedApplication() {
        AdmissionApplication input = AdmissionApplication.builder()
                .candidateFirstName("Sara")
                .candidateLastName("Trabelsi")
                .candidateEmail("sara@example.com")
                .build();

        when(admissionApplicationRepository.count()).thenReturn(5L);
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenAnswer(inv -> {
            AdmissionApplication app = inv.getArgument(0);
            app.setId(6L);
            return app;
        });

        AdmissionApplication result = admissionService.submitApplication(input);

        assertThat(result).isNotNull();
        assertThat(result.getApplicationNumber()).startsWith("ADM2026");
        assertThat(result.getStatus()).isEqualTo("SUBMITTED");
        assertThat(result.getSubmittedAt()).isNotNull();
        verify(admissionApplicationRepository).save(any(AdmissionApplication.class));
    }

    @Test
    @DisplayName("Should get admission application by ID")
    void getById_shouldReturnApplication() {
        AdmissionApplication app = createSampleApplication();
        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));

        AdmissionApplication result = admissionService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCandidateFirstName()).isEqualTo("Sara");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when application not found")
    void getById_shouldThrowResourceNotFoundException() {
        when(admissionApplicationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> admissionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("AdmissionApplication");
    }

    @Test
    @DisplayName("Should get all applications with pagination")
    void getAll_shouldReturnPaginatedApplications() {
        Pageable pageable = PageRequest.of(0, 10);
        AdmissionApplication app = createSampleApplication();
        Page<AdmissionApplication> page = new PageImpl<>(List.of(app), pageable, 1);

        when(admissionApplicationRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<AdmissionApplication> result = admissionService.getAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should get applications by status with pagination")
    void getByStatus_shouldReturnFilteredApplications() {
        Pageable pageable = PageRequest.of(0, 10);
        AdmissionApplication app = createSampleApplication();
        Page<AdmissionApplication> page = new PageImpl<>(List.of(app), pageable, 1);

        when(admissionApplicationRepository.findByStatus("SUBMITTED", pageable)).thenReturn(page);

        PaginatedResponse<AdmissionApplication> result = admissionService.getByStatus("SUBMITTED", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getStatus()).isEqualTo("SUBMITTED");
    }

    @Test
    @DisplayName("Should review application with ACCEPTED decision")
    void reviewApplication_shouldAccept() {
        AdmissionApplication app = createSampleApplication();
        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        AdmissionApplication result = admissionService.reviewApplication(1L, "ACCEPTED", "Excellent profile");

        assertThat(result.getStatus()).isEqualTo("ACCEPTED");
        assertThat(result.getDecision()).isEqualTo("ACCEPTED");
        assertThat(result.getDecisionNotes()).isEqualTo("Excellent profile");
        assertThat(result.getReviewedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should review application with REJECTED decision")
    void reviewApplication_shouldReject() {
        AdmissionApplication app = createSampleApplication();
        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        AdmissionApplication result = admissionService.reviewApplication(1L, "REJECTED", "Incomplete file");

        assertThat(result.getStatus()).isEqualTo("REJECTED");
        assertThat(result.getDecision()).isEqualTo("REJECTED");
    }

    @Test
    @DisplayName("Should review application with WAITLISTED decision")
    void reviewApplication_shouldWaitlist() {
        AdmissionApplication app = createSampleApplication();
        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        AdmissionApplication result = admissionService.reviewApplication(1L, "WAITLISTED", "On waiting list");

        assertThat(result.getStatus()).isEqualTo("WAITLISTED");
    }

    @Test
    @DisplayName("Should enroll accepted application into a student")
    void enrollStudent_shouldCreateStudentFromApplication() {
        AdmissionApplication app = AdmissionApplication.builder()
                .id(1L)
                .candidateFirstName("Sara")
                .candidateLastName("Trabelsi")
                .candidateEmail("sara@example.com")
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .nationality("Tunisian")
                .candidatePhone("+21698765432")
                .appliedFiliereId(10L)
                .status("ACCEPTED")
                .build();

        Student createdStudent = Student.builder()
                .id(1L)
                .firstName("Sara")
                .lastName("Trabelsi")
                .email("sara@example.com")
                .status(StudentStatus.ACTIVE)
                .build();

        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));
        when(studentService.create(any(Student.class))).thenReturn(createdStudent);
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = admissionService.enrollStudent(1L);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("Sara");
        assertThat(result.getStatus()).isEqualTo(StudentStatus.ACTIVE);
        assertThat(app.getStatus()).isEqualTo("ENROLLED");
        verify(studentService).create(any(Student.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when enrolling non-accepted application")
    void enrollStudent_shouldThrowWhenNotAccepted() {
        AdmissionApplication app = AdmissionApplication.builder()
                .id(1L)
                .status("SUBMITTED")
                .build();

        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));

        assertThatThrownBy(() -> admissionService.enrollStudent(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Only accepted applications can be enrolled");
    }

    @Test
    @DisplayName("Should return admission statistics")
    void getAdmissionStats_shouldReturnStatsMap() {
        when(admissionApplicationRepository.count()).thenReturn(50L);

        Object[] row1 = {"SUBMITTED", 20L};
        Object[] row2 = {"ACCEPTED", 15L};
        Object[] row3 = {"REJECTED", 10L};
        Object[] row4 = {"WAITLISTED", 5L};
        when(admissionApplicationRepository.countByStatusGrouped())
                .thenReturn(List.of(row1, row2, row3, row4));

        Map<String, Object> stats = admissionService.getAdmissionStats();

        assertThat(stats.get("totalApplications")).isEqualTo(50L);

        @SuppressWarnings("unchecked")
        Map<String, Long> byStatus = (Map<String, Long>) stats.get("applicationsByStatus");
        assertThat(byStatus).containsEntry("SUBMITTED", 20L);
        assertThat(byStatus).containsEntry("ACCEPTED", 15L);
        assertThat(byStatus).containsEntry("REJECTED", 10L);
        assertThat(byStatus).containsEntry("WAITLISTED", 5L);
    }
}
