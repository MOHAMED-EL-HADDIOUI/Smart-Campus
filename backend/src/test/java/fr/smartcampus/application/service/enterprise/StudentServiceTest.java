package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.StudentService;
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
                .lastName("Ben Ali")
                .email("ahmed@example.com")
                .status(StudentStatus.ACTIVE)
                .filiereId(10L)
                .gpa(14.5)
                .ectsCredits(60)
                .currentLevel("L3")
                .build();
    }

    @Test
    @DisplayName("Should create student and auto-generate student code")
    void create_shouldReturnSavedStudent() {
        Student input = Student.builder()
                .firstName("Ahmed")
                .lastName("Ben Ali")
                .email("ahmed@example.com")
                .build();

        Student saved = createSampleStudent();

        when(studentRepository.count()).thenReturn(0L);
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        Student result = studentService.create(input);

        assertThat(result).isNotNull();
        assertThat(result.getStudentCode()).isEqualTo("STU20260001");
        assertThat(result.getFirstName()).isEqualTo("Ahmed");
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    @DisplayName("Should generate sequential student codes")
    void create_shouldGenerateSequentialCode() {
        Student input = Student.builder()
                .firstName("Sara")
                .lastName("Trabelsi")
                .email("sara@example.com")
                .build();

        when(studentRepository.count()).thenReturn(42L);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(43L);
            return s;
        });

        Student result = studentService.create(input);

        assertThat(result.getStudentCode()).startsWith("STU2026");
        assertThat(result.getStudentCode()).hasSize(11);
    }

    @Test
    @DisplayName("Should get student by ID")
    void getById_shouldReturnStudent() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Ahmed");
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
    @DisplayName("Should get all students with pagination")
    void getAll_shouldReturnPaginatedStudents() {
        Pageable pageable = PageRequest.of(0, 10);
        Student s1 = createSampleStudent();
        Student s2 = Student.builder().id(2L).firstName("Sara").lastName("Trabelsi").build();
        Page<Student> page = new PageImpl<>(List.of(s1, s2), pageable, 2);

        when(studentRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getPage()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(10);
    }

    @Test
    @DisplayName("Should search students by name or email")
    void search_shouldReturnMatchingStudents() {
        Pageable pageable = PageRequest.of(0, 10);
        Student student = createSampleStudent();
        Page<Student> page = new PageImpl<>(List.of(student), pageable, 1);

        when(studentRepository.searchByFirstNameOrLastNameOrEmail("Ahmed", pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.search("Ahmed", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("Ahmed");
    }

    @Test
    @DisplayName("Should update student details")
    void update_shouldReturnUpdatedStudent() {
        Student existing = createSampleStudent();
        Student updated = Student.builder()
                .firstName("Ahmed Updated")
                .lastName("Ben Ali")
                .email("ahmed.updated@example.com")
                .filiereId(20L)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(filiereRepository.findById(20L)).thenReturn(Optional.of(Filiere.builder().id(20L).titre("Informatique").build()));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.update(1L, updated);

        assertThat(result.getFirstName()).isEqualTo("Ahmed Updated");
        assertThat(result.getEmail()).isEqualTo("ahmed.updated@example.com");
        assertThat(result.getFiliereId()).isEqualTo(20L);
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    @DisplayName("Should update student without changing filiere when filiereId is null")
    void update_shouldKeepExistingFiliereWhenNull() {
        Student existing = createSampleStudent();
        Student updated = Student.builder()
                .firstName("Ahmed")
                .lastName("Ben Ali")
                .filiereId(null)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.update(1L, updated);

        assertThat(result.getFiliereId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating with non-existent filiere")
    void update_shouldThrowWhenFiliereNotFound() {
        Student existing = createSampleStudent();
        Student updated = Student.builder()
                .firstName("Ahmed")
                .filiereId(999L)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(filiereRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.update(1L, updated))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Filiere");
    }

    @Test
    @DisplayName("Should soft-delete student")
    void delete_shouldSoftDeleteStudent() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        studentService.delete(1L);

        assertThat(student.isDeleted()).isTrue();
        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent student")
    void delete_shouldThrowResourceNotFoundException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student");
    }

    @Test
    @DisplayName("Should transfer student to new filiere")
    void transfer_shouldUpdateFiliereAndStatus() {
        Student student = createSampleStudent();
        Filiere newFiliere = Filiere.builder().id(20L).titre("Mathematiques").build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(filiereRepository.findById(20L)).thenReturn(Optional.of(newFiliere));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.transfer(1L, 20L);

        assertThat(result.getFiliereId()).isEqualTo(20L);
        assertThat(result.getStatus()).isEqualTo(StudentStatus.TRANSFERRED);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when transferring to non-existent filiere")
    void transfer_shouldThrowWhenTargetFiliereNotFound() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(filiereRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.transfer(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Filiere");
    }

    @Test
    @DisplayName("Should update student status")
    void updateStatus_shouldChangeStatus() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.updateStatus(1L, StudentStatus.SUSPENDED);

        assertThat(result.getStatus()).isEqualTo(StudentStatus.SUSPENDED);
    }

    @Test
    @DisplayName("Should set graduation date when status changed to GRADUATED")
    void updateStatus_shouldSetGraduationDateWhenGraduated() {
        Student student = createSampleStudent();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = studentService.updateStatus(1L, StudentStatus.GRADUATED);

        assertThat(result.getStatus()).isEqualTo(StudentStatus.GRADUATED);
        assertThat(result.getGraduationDate()).isNotNull();
    }

    @Test
    @DisplayName("Should return student statistics")
    void getStudentStats_shouldReturnMapWithAllStats() {
        when(studentRepository.count()).thenReturn(100L);
        when(studentRepository.countByStatus(StudentStatus.ACTIVE)).thenReturn(80L);
        when(studentRepository.countByStatus(StudentStatus.GRADUATED)).thenReturn(10L);
        when(studentRepository.countByStatus(StudentStatus.INACTIVE)).thenReturn(5L);
        when(studentRepository.countByStatus(StudentStatus.SUSPENDED)).thenReturn(3L);
        when(studentRepository.countByStatus(StudentStatus.TRANSFERRED)).thenReturn(1L);
        when(studentRepository.countByStatus(StudentStatus.DEFERRED)).thenReturn(1L);

        Filiere f1 = Filiere.builder().id(1L).titre("Informatique").build();
        Filiere f2 = Filiere.builder().id(2L).titre("Mathematiques").build();
        when(filiereRepository.findAll()).thenReturn(List.of(f1, f2));
        when(studentRepository.countByFiliereId(1L)).thenReturn(50L);
        when(studentRepository.countByFiliereId(2L)).thenReturn(30L);

        Object[] row1 = {"L1", 30L};
        Object[] row2 = {"L2", 25L};
        Object[] row3 = {"L3", 20L};
        when(studentRepository.countActiveByLevel()).thenReturn(List.of(row1, row2, row3));

        Map<String, Object> stats = studentService.getStudentStats();

        assertThat(stats).containsKey("totalStudents");
        assertThat(stats.get("totalStudents")).isEqualTo(100L);
        assertThat(stats.get("activeStudents")).isEqualTo(80L);
        assertThat(stats.get("graduatedStudents")).isEqualTo(10L);
        assertThat(stats).containsKey("studentsByFiliere");
        assertThat(stats).containsKey("studentsByLevel");

        @SuppressWarnings("unchecked")
        Map<String, Long> byFiliere = (Map<String, Long>) stats.get("studentsByFiliere");
        assertThat(byFiliere).containsEntry("Informatique", 50L);
        assertThat(byFiliere).containsEntry("Mathematiques", 30L);
    }

    @Test
    @DisplayName("Should get students by filiere with pagination")
    void getByFiliere_shouldReturnPaginatedStudents() {
        Pageable pageable = PageRequest.of(0, 10);
        Student student = createSampleStudent();
        Page<Student> page = new PageImpl<>(List.of(student), pageable, 1);

        when(studentRepository.findByFiliereId(10L, pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.getByFiliere(10L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should get students by status with pagination")
    void getByStatus_shouldReturnPaginatedStudents() {
        Pageable pageable = PageRequest.of(0, 10);
        Student student = createSampleStudent();
        Page<Student> page = new PageImpl<>(List.of(student), pageable, 1);

        when(studentRepository.findByStatus(StudentStatus.ACTIVE, pageable)).thenReturn(page);

        PaginatedResponse<Student> result = studentService.getByStatus(StudentStatus.ACTIVE, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getStatus()).isEqualTo(StudentStatus.ACTIVE);
    }
}
