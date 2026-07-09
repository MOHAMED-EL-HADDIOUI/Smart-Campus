package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.DocumentGenerationService;
import fr.smartcampus.domain.entity.*;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.enums.AttendanceStatus;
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

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DocumentGenerationService Tests")
class DocumentGenerationServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private AttendanceRecordRepository attendanceRecordRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private AffectationEnseignementRepository affectationEnseignementRepository;

    @Mock
    private DepartementRepository departementRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private DocumentGenerationService documentGenerationService;

    private Student createSampleStudent() {
        return Student.builder()
                .id(1L)
                .studentCode("STU20260001")
                .firstName("Ahmed")
                .lastName("Ben Ali")
                .email("ahmed@example.com")
                .status(fr.smartcampus.shared.enums.StudentStatus.ACTIVE)
                .filiereId(10L)
                .enrollmentDate(LocalDate.of(2024, 9, 15))
                .currentLevel("L3")
                .gpa(14.5)
                .ectsCredits(120)
                .build();
    }

    @Test
    @DisplayName("Should generate enrollment certificate PDF")
    void generateEnrollmentCertificate_shouldReturnPdfBytes() throws IOException {
        Student student = createSampleStudent();
        Filiere filiere = Filiere.builder().id(10L).titre("Informatique").build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(filiereRepository.findById(10L)).thenReturn(Optional.of(filiere));

        byte[] pdf = documentGenerationService.generateEnrollmentCertificate(1L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should generate enrollment certificate with null filiere")
    void generateEnrollmentCertificate_shouldHandleNullFiliere() throws IOException {
        Student student = createSampleStudent();
        student.setFiliereId(999L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(filiereRepository.findById(999L)).thenReturn(Optional.empty());

        byte[] pdf = documentGenerationService.generateEnrollmentCertificate(1L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when generating certificate for non-existent student")
    void generateEnrollmentCertificate_shouldThrowWhenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentGenerationService.generateEnrollmentCertificate(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should generate transcript PDF with grades")
    void generateTranscript_shouldReturnPdfBytes() throws IOException {
        Student student = createSampleStudent();
        Grade grade = Grade.builder()
                .id(1L)
                .studentId(1L)
                .elementDeModuleId(20L)
                .semester(1)
                .continuousAssessment(14.0)
                .assignment(16.0)
                .project(12.0)
                .practicalWork(15.0)
                .finalExam(13.0)
                .overallGrade(13.8)
                .ectsCredits(6)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(gradeRepository.findByStudentId(1L)).thenReturn(List.of(grade));

        byte[] pdf = documentGenerationService.generateTranscript(1L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should generate transcript PDF without grades")
    void generateTranscript_shouldHandleEmptyGrades() throws IOException {
        Student student = createSampleStudent();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(gradeRepository.findByStudentId(1L)).thenReturn(List.of());

        byte[] pdf = documentGenerationService.generateTranscript(1L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when generating transcript for non-existent student")
    void generateTranscript_shouldThrowWhenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentGenerationService.generateTranscript(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should generate attendance report PDF")
    void generateAttendanceReport_shouldReturnPdfBytes() throws IOException {
        Student student = createSampleStudent();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(attendanceRecordRepository.countByStudentId(1L)).thenReturn(20L);
        when(attendanceRecordRepository.countByStudentIdAndStatus(1L, AttendanceStatus.PRESENT)).thenReturn(15L);
        when(attendanceRecordRepository.countByStudentIdAndStatus(1L, AttendanceStatus.ABSENT)).thenReturn(2L);
        when(attendanceRecordRepository.countByStudentIdAndStatus(1L, AttendanceStatus.LATE)).thenReturn(2L);
        when(attendanceRecordRepository.countByStudentIdAndStatus(1L, AttendanceStatus.EXCUSED)).thenReturn(1L);

        byte[] pdf = documentGenerationService.generateAttendanceReport(1L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when generating attendance report for non-existent student")
    void generateAttendanceReport_shouldThrowWhenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentGenerationService.generateAttendanceReport(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should generate teacher workload report")
    void generateTeacherWorkloadReport_shouldReturnPdfBytes() throws IOException {
        Enseignant enseignant = Enseignant.builder()
                .id(3L)
                .nom("Ben Ahmed")
                .prenom("Mohamed")
                .email("mohamed@example.com")
                .build();

        AffectationEnseignement aff = AffectationEnseignement.builder()
                .id(1L)
                .dateDebut(LocalDate.of(2026, 1, 1))
                .dateFin(LocalDate.of(2026, 6, 30))
                .build();

        when(enseignantRepository.findById(3L)).thenReturn(Optional.of(enseignant));
        when(affectationEnseignementRepository.findByEnseignantId(3L, PageRequest.of(0, Integer.MAX_VALUE)))
                .thenReturn(new PageImpl<>(List.of(aff)));

        byte[] pdf = documentGenerationService.generateTeacherWorkloadReport(3L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when generating teacher report for non-existent teacher")
    void generateTeacherWorkloadReport_shouldThrowWhenTeacherNotFound() {
        when(enseignantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentGenerationService.generateTeacherWorkloadReport(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Enseignant");
    }

    @Test
    @DisplayName("Should generate department report")
    void generateDepartmentReport_shouldReturnPdfBytes() throws IOException {
        Departement departement = Departement.builder()
                .id(1L)
                .nom("Informatique")
                .build();

        Filiere f1 = Filiere.builder().id(1L).titre("GL").build();
        Filiere f2 = Filiere.builder().id(2L).titre("IA").build();

        when(departementRepository.findById(1L)).thenReturn(Optional.of(departement));
        when(filiereRepository.findByDepartementId(1L)).thenReturn(List.of(f1, f2));

        byte[] pdf = documentGenerationService.generateDepartmentReport(1L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should generate department report with no filieres")
    void generateDepartmentReport_shouldHandleEmptyFilieres() throws IOException {
        Departement departement = Departement.builder()
                .id(1L)
                .nom("Mathematiques")
                .build();

        when(departementRepository.findById(1L)).thenReturn(Optional.of(departement));
        when(filiereRepository.findByDepartementId(1L)).thenReturn(List.of());

        byte[] pdf = documentGenerationService.generateDepartmentReport(1L);

        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when generating department report for non-existent department")
    void generateDepartmentReport_shouldThrowWhenDepartmentNotFound() {
        when(departementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentGenerationService.generateDepartmentReport(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Departement");
    }
}
