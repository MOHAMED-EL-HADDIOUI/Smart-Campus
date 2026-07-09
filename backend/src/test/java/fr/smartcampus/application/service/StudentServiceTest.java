package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.domain.entity.Student;
import fr.smartcampus.infrastructure.persistence.repository.FiliereRepository;
import fr.smartcampus.infrastructure.persistence.repository.StudentRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.StudentStatus;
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
@DisplayName("StudentService Tests")
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private FiliereRepository filiereRepository;

    @InjectMocks
    private StudentService studentService;

    private Student createSampleStudent() {
        return Student.builder()
                .id(1L)
                .studentCode("STU20260001")
                .firstName("Ahmed")
                .lastName("Benali")
                .email("ahmed@example.com")
                .status(StudentStatus.ACTIVE)
                .filiereId(1L)
                .gpa(14.5)
                .ectsCredits(60)
                .build();
    }

    @Test
    @DisplayName("Should create student and generate student code")
    void create_shouldReturnSavedStudent() {
        Student input = Student.builder()
                .firstName("Ahmed")
                .lastName("Benali")
                .email("ahmed@example.com")
                .build();

        Student saved = createSampleStudent();
        when(studentRepository.count()).thenReturn(0L);
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        Student result = studentService.create(input);

        assertThat(result).isNotNull();
        assertThat(result.getStudentCode()).startsWith("STU");
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    @DisplayName("Should return student by ID")
    void getById_shouldReturnStudent() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getFirstName()).isEqualTo("Ahmed");
        assertThat(result.getLastName()).isEqualTo("Benali");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when student not found by ID")
    void getById_shouldThrowResourceNotFoundException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should return paginated students")
    void getAll_shouldReturnPaginatedStudents() {
        Student s1 = createSampleStudent();
        Student s2 = Student.builder().id(2L).firstName("Sara").lastName("Mohamed").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> page = new PageImpl<>(List.of(s1, s2), pageable, 2);

        when(studentRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return students by filiere")
    void getByFiliere_shouldReturnStudentsForFiliere() {
        Student s1 = createSampleStudent();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> page = new PageImpl<>(List.of(s1), pageable, 1);

        when(studentRepository.findByFiliereId(1L, pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.getByFiliere(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFiliereId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should return students by status")
    void getByStatus_shouldReturnStudentsForStatus() {
        Student s1 = createSampleStudent();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> page = new PageImpl<>(List.of(s1), pageable, 1);

        when(studentRepository.findByStatus(StudentStatus.ACTIVE, pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.getByStatus(StudentStatus.ACTIVE, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    @DisplayName("Should search students by query")
    void search_shouldReturnMatchingStudents() {
        Student s1 = createSampleStudent();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> page = new PageImpl<>(List.of(s1), pageable, 1);

        when(studentRepository.searchByFirstNameOrLastNameOrEmail("Ahmed", pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.search("Ahmed", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("Ahmed");
    }

    @Test
    @DisplayName("Should update student fields")
    void update_shouldReturnUpdatedStudent() {
        Student existing = createSampleStudent();
        Student updated = Student.builder()
                .firstName("Ahmed Updated")
                .lastName("Benali Updated")
                .email("ahmed.updated@example.com")
                .filiereId(1L)
                .gpa(15.0)
                .ectsCredits(70)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(filiereRepository.findById(1L)).thenReturn(Optional.of(new Filiere()));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.update(1L, updated);

        assertThat(result.getFirstName()).isEqualTo("Ahmed Updated");
        assertThat(result.getLastName()).isEqualTo("Benali Updated");
        assertThat(result.getEmail()).isEqualTo("ahmed.updated@example.com");
        assertThat(result.getGpa()).isEqualTo(15.0);
        assertThat(result.getEctsCredits()).isEqualTo(70);
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    @DisplayName("Should update filiere when filiereId is provided")
    void update_shouldUpdateFiliereWhenProvided() {
        Student existing = createSampleStudent();
        Student updated = Student.builder()
                .firstName("Ahmed")
                .lastName("Benali")
                .email("ahmed@example.com")
                .filiereId(2L)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(filiereRepository.findById(2L)).thenReturn(Optional.of(new Filiere()));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.update(1L, updated);

        assertThat(result.getFiliereId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent student")
    void update_shouldThrowResourceNotFoundException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.update(99L, new Student()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should soft delete student")
    void delete_shouldSoftDeleteStudent() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        studentService.delete(1L);

        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("Should restore deleted student")
    void restore_shouldRestoreStudent() {
        Student student = createSampleStudent();
        student.softDelete();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        studentService.restore(1L);

        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when restoring non-existent student")
    void restore_shouldThrowResourceNotFoundException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.restore(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should transfer student to new filiere")
    void transfer_shouldTransferStudentAndSetStatus() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(filiereRepository.findById(2L)).thenReturn(Optional.of(new Filiere()));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.transfer(1L, 2L);

        assertThat(result.getFiliereId()).isEqualTo(2L);
        assertThat(result.getStatus()).isEqualTo(StudentStatus.TRANSFERRED);
        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when transferring to non-existent filiere")
    void transfer_shouldThrowResourceNotFoundExceptionForFiliere() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(filiereRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.transfer(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Filiere");
    }

    @Test
    @DisplayName("Should update student status")
    void updateStatus_shouldUpdateStatus() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.updateStatus(1L, StudentStatus.SUSPENDED);

        assertThat(result.getStatus()).isEqualTo(StudentStatus.SUSPENDED);
    }

    @Test
    @DisplayName("Should set graduation date when status is GRADUATED")
    void updateStatus_shouldSetGraduationDateWhenGraduated() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.updateStatus(1L, StudentStatus.GRADUATED);

        assertThat(result.getStatus()).isEqualTo(StudentStatus.GRADUATED);
        assertThat(result.getGraduationDate()).isNotNull();
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating status of non-existent student")
    void updateStatus_shouldThrowResourceNotFoundException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.updateStatus(99L, StudentStatus.ACTIVE))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should return student statistics")
    void getStudentStats_shouldReturnStatsMap() {
        when(studentRepository.count()).thenReturn(100L);
        when(studentRepository.countByStatus(StudentStatus.ACTIVE)).thenReturn(80L);
        when(studentRepository.countByStatus(StudentStatus.GRADUATED)).thenReturn(10L);
        when(studentRepository.countByStatus(StudentStatus.INACTIVE)).thenReturn(3L);
        when(studentRepository.countByStatus(StudentStatus.SUSPENDED)).thenReturn(2L);
        when(studentRepository.countByStatus(StudentStatus.TRANSFERRED)).thenReturn(3L);
        when(studentRepository.countByStatus(StudentStatus.DEFERRED)).thenReturn(2L);

        Filiere f1 = Filiere.builder().id(1L).titre("Informatique").build();
        Filiere f2 = Filiere.builder().id(2L).titre("Mathématiques").build();
        when(filiereRepository.findAll()).thenReturn(List.of(f1, f2));
        when(studentRepository.countByFiliereId(1L)).thenReturn(50L);
        when(studentRepository.countByFiliereId(2L)).thenReturn(30L);

        Object[] levelRow1 = new Object[]{"L3", 40L};
        Object[] levelRow2 = new Object[]{"M1", 25L};
        when(studentRepository.countActiveByLevel()).thenReturn(List.of(levelRow1, levelRow2));

        Map<String, Object> stats = studentService.getStudentStats();

        assertThat(stats).containsKey("totalStudents");
        assertThat(stats.get("totalStudents")).isEqualTo(100L);
        assertThat(stats.get("activeStudents")).isEqualTo(80L);
        assertThat(stats.get("graduatedStudents")).isEqualTo(10L);

        @SuppressWarnings("unchecked")
        Map<String, Long> byFiliere = (Map<String, Long>) stats.get("studentsByFiliere");
        assertThat(byFiliere).containsEntry("Informatique", 50L);
        assertThat(byFiliere).containsEntry("Mathématiques", 30L);

        @SuppressWarnings("unchecked")
        Map<String, Long> byLevel = (Map<String, Long>) stats.get("studentsByLevel");
        assertThat(byLevel).containsEntry("L3", 40L);
        assertThat(byLevel).containsEntry("M1", 25L);
    }
}
