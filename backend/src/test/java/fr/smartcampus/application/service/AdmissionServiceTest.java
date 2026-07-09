package fr.smartcampus.application.service;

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
                .candidateLastName("Mohamed")
                .candidateEmail("sara@example.com")
                .candidatePhone("+212600000000")
                .status("SUBMITTED")
                .appliedFiliereId(1L)
                .nationality("Moroccan")
                .build();
    }

    @Test
    @DisplayName("Should submit application and generate application number")
    void submitApplication_shouldReturnSavedApplication() {
        AdmissionApplication input = AdmissionApplication.builder()
                .candidateFirstName("Sara")
                .candidateLastName("Mohamed")
                .candidateEmail("sara@example.com")
                .build();

        AdmissionApplication saved = createSampleApplication();
        when(admissionApplicationRepository.count()).thenReturn(0L);
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenReturn(saved);

        AdmissionApplication result = admissionService.submitApplication(input);

        assertThat(result).isNotNull();
        assertThat(result.getApplicationNumber()).startsWith("ADM");
        assertThat(result.getStatus()).isEqualTo("SUBMITTED");
        verify(admissionApplicationRepository).save(any(AdmissionApplication.class));
    }

    @Test
    @DisplayName("Should return application by ID")
    void getById_shouldReturnApplication() {
        AdmissionApplication app = createSampleApplication();
        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));

        AdmissionApplication result = admissionService.getById(1L);

        assertThat(result).isNotNull();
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
    @DisplayName("Should return paginated applications")
    void getAll_shouldReturnPaginatedApplications() {
        AdmissionApplication a1 = createSampleApplication();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AdmissionApplication> page = new PageImpl<>(List.of(a1), pageable, 1);

        when(admissionApplicationRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<AdmissionApplication> result = admissionService.getAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should return applications by status")
    void getByStatus_shouldReturnApplicationsForStatus() {
        AdmissionApplication a1 = createSampleApplication();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AdmissionApplication> page = new PageImpl<>(List.of(a1), pageable, 1);

        when(admissionApplicationRepository.findByStatus("SUBMITTED", pageable)).thenReturn(page);

        PaginatedResponse<AdmissionApplication> result = admissionService.getByStatus("SUBMITTED", pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Should review application with ACCEPTED decision")
    void reviewApplication_shouldAcceptApplication() {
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
    void reviewApplication_shouldRejectApplication() {
        AdmissionApplication app = createSampleApplication();
        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        AdmissionApplication result = admissionService.reviewApplication(1L, "REJECTED", "Does not meet criteria");

        assertThat(result.getStatus()).isEqualTo("REJECTED");
        assertThat(result.getDecision()).isEqualTo("REJECTED");
    }

    @Test
    @DisplayName("Should review application with WAITLISTED decision")
    void reviewApplication_shouldWaitlistApplication() {
        AdmissionApplication app = createSampleApplication();
        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));
        when(admissionApplicationRepository.save(any(AdmissionApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        AdmissionApplication result = admissionService.reviewApplication(1L, "WAITLISTED", "On waiting list");

        assertThat(result.getStatus()).isEqualTo("WAITLISTED");
    }

    @Test
    @DisplayName("Should enroll student from accepted application")
    void enrollStudent_shouldCreateStudentAndMarkEnrolled() {
        AdmissionApplication app = createSampleApplication();
        app.setStatus("ACCEPTED");

        Student createdStudent = Student.builder()
                .id(1L)
                .firstName("Sara")
                .lastName("Mohamed")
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
        verify(studentService).create(any(Student.class));
        verify(admissionApplicationRepository).save(any(AdmissionApplication.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when enrolling non-accepted application")
    void enrollStudent_shouldThrowBadRequestExceptionWhenNotAccepted() {
        AdmissionApplication app = createSampleApplication();
        app.setStatus("SUBMITTED");

        when(admissionApplicationRepository.findById(1L)).thenReturn(Optional.of(app));

        assertThatThrownBy(() -> admissionService.enrollStudent(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Only accepted applications can be enrolled");
    }

    @Test
    @DisplayName("Should return admission statistics")
    void getAdmissionStats_shouldReturnStatsMap() {
        when(admissionApplicationRepository.count()).thenReturn(50L);

        Object[] submittedRow = new Object[]{"SUBMITTED", 20L};
        Object[] acceptedRow = new Object[]{"ACCEPTED", 15L};
        Object[] rejectedRow = new Object[]{"REJECTED", 10L};
        Object[] enrolledRow = new Object[]{"ENROLLED", 5L};
        when(admissionApplicationRepository.countByStatusGrouped())
                .thenReturn(List.of(submittedRow, acceptedRow, rejectedRow, enrolledRow));

        Map<String, Object> stats = admissionService.getAdmissionStats();

        assertThat(stats.get("totalApplications")).isEqualTo(50L);

        @SuppressWarnings("unchecked")
        Map<String, Long> byStatus = (Map<String, Long>) stats.get("applicationsByStatus");
        assertThat(byStatus).containsEntry("SUBMITTED", 20L);
        assertThat(byStatus).containsEntry("ACCEPTED", 15L);
        assertThat(byStatus).containsEntry("REJECTED", 10L);
        assertThat(byStatus).containsEntry("ENROLLED", 5L);
    }
}
