package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.GradeService;
import fr.smartcampus.domain.entity.Grade;
import fr.smartcampus.infrastructure.persistence.repository.GradeRepository;
import fr.smartcampus.shared.dto.response.GPAResponse;
import fr.smartcampus.shared.exception.BadRequestException;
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
@DisplayName("GradeService Tests")
class GradeServiceTest {

    @Mock
    private GradeRepository gradeRepository;

    @InjectMocks
    private GradeService gradeService;

    private Grade createSampleGrade() {
        return Grade.builder()
                .id(1L)
                .studentId(10L)
                .elementDeModuleId(20L)
                .activitePedagogiqueId(30L)
                .semester(1)
                .continuousAssessment(14.0)
                .assignment(16.0)
                .project(12.0)
                .practicalWork(15.0)
                .finalExam(13.0)
                .ectsCredits(6)
                .status("PENDING")
                .build();
    }

    @Test
    @DisplayName("Should add grade and calculate overall and letter grade")
    void addGrade_shouldCalculateOverallAndLetterGrade() {
        Grade input = Grade.builder()
                .studentId(10L)
                .elementDeModuleId(20L)
                .semester(1)
                .continuousAssessment(14.0)
                .assignment(16.0)
                .project(12.0)
                .practicalWork(15.0)
                .finalExam(13.0)
                .ectsCredits(6)
                .build();

        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> {
            Grade g = inv.getArgument(0);
            g.setId(1L);
            return g;
        });

        Grade result = gradeService.addGrade(input);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(result.getOverallGrade()).isNotNull();
        assertThat(result.getGradeLetter()).isNotNull();
        verify(gradeRepository).save(any(Grade.class));
    }

    @Test
    @DisplayName("Should calculate overall grade correctly with weighted components")
    void addGrade_shouldCalculateCorrectWeightedOverall() {
        Grade input = Grade.builder()
                .studentId(10L)
                .elementDeModuleId(20L)
                .semester(1)
                .continuousAssessment(20.0)
                .assignment(20.0)
                .project(20.0)
                .practicalWork(20.0)
                .finalExam(20.0)
                .ectsCredits(6)
                .build();

        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> {
            Grade g = inv.getArgument(0);
            g.setId(1L);
            return g;
        });

        Grade result = gradeService.addGrade(input);

        // 0.2*20 + 0.2*20 + 0.2*20 + 0.1*20 + 0.3*20 = 20.0
        assertThat(result.getOverallGrade()).isEqualTo(20.0);
    }

    @Test
    @DisplayName("Should handle null grade components gracefully in calculation")
    void calculateOverallGrade_shouldHandleNullComponents() {
        Grade grade = Grade.builder()
                .continuousAssessment(null)
                .assignment(null)
                .project(null)
                .practicalWork(null)
                .finalExam(null)
                .build();

        Double result = gradeService.calculateOverallGrade(grade);

        assertThat(result).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Should get grade by ID")
    void getById_shouldReturnGrade() {
        Grade grade = createSampleGrade();
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));

        Grade result = gradeService.getById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStudentId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when grade not found")
    void getById_shouldThrowResourceNotFoundException() {
        when(gradeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gradeService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Grade");
    }

    @Test
    @DisplayName("Should get grades by student ID")
    void getByStudent_shouldReturnGradesForStudent() {
        Grade g1 = createSampleGrade();
        Grade g2 = Grade.builder().id(2L).studentId(10L).semester(2).build();
        when(gradeRepository.findByStudentId(10L)).thenReturn(List.of(g1, g2));

        List<Grade> result = gradeService.getByStudent(10L);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(g -> g.getStudentId().equals(10L));
    }

    @Test
    @DisplayName("Should validate grade")
    void validateGrade_shouldSetStatusToValidated() {
        Grade grade = createSampleGrade();
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        Grade result = gradeService.validateGrade(1L, 5L);

        assertThat(result.getStatus()).isEqualTo("VALIDATED");
        assertThat(result.getValidatedBy()).isEqualTo(5L);
        assertThat(result.getValidatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should throw BadRequestException when validating already validated grade")
    void validateGrade_shouldThrowWhenAlreadyValidated() {
        Grade grade = createSampleGrade();
        grade.setStatus("VALIDATED");
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));

        assertThatThrownBy(() -> gradeService.validateGrade(1L, 5L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already validated");
    }

    @Test
    @DisplayName("Should appeal validated grade")
    void appealGrade_shouldSetStatusToAppealed() {
        Grade grade = createSampleGrade();
        grade.setStatus("VALIDATED");
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        Grade result = gradeService.appealGrade(1L, "Grade should be higher");

        assertThat(result.getStatus()).isEqualTo("APPEALED");
        assertThat(result.getComments()).isEqualTo("Grade should be higher");
    }

    @Test
    @DisplayName("Should appeal final grade")
    void appealGrade_shouldAllowAppealingFinalGrade() {
        Grade grade = createSampleGrade();
        grade.setStatus("FINAL");
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        Grade result = gradeService.appealGrade(1L, "Reconsider final grade");

        assertThat(result.getStatus()).isEqualTo("APPEALED");
    }

    @Test
    @DisplayName("Should throw BadRequestException when appealing non-validated/non-final grade")
    void appealGrade_shouldThrowWhenInvalidStatus() {
        Grade grade = createSampleGrade();
        grade.setStatus("PENDING");
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));

        assertThatThrownBy(() -> gradeService.appealGrade(1L, "Some comment"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("can be appealed");
    }

    @Test
    @DisplayName("Should calculate letter grade correctly")
    void calculateLetterGrade_shouldReturnCorrectLetters() {
        assertThat(gradeService.calculateLetterGrade(18.0)).isEqualTo("A");
        assertThat(gradeService.calculateLetterGrade(15.0)).isEqualTo("B");
        assertThat(gradeService.calculateLetterGrade(13.0)).isEqualTo("C");
        assertThat(gradeService.calculateLetterGrade(11.0)).isEqualTo("D");
        assertThat(gradeService.calculateLetterGrade(9.0)).isEqualTo("E");
        assertThat(gradeService.calculateLetterGrade(6.0)).isEqualTo("F");
        assertThat(gradeService.calculateLetterGrade(null)).isEqualTo("F");
    }

    @Test
    @DisplayName("Should get student GPA")
    void getStudentGPA_shouldReturnGPAResponse() {
        when(gradeRepository.calculateStudentGPA(10L)).thenReturn(14.5);
        when(gradeRepository.calculateStudentECTS(10L)).thenReturn(120);
        when(gradeRepository.findByStudentId(10L)).thenReturn(List.of(createSampleGrade(), createSampleGrade()));

        GPAResponse result = gradeService.getStudentGPA(10L);

        assertThat(result.getStudentId()).isEqualTo(10L);
        assertThat(result.getGpa()).isEqualTo(14.5);
        assertThat(result.getTotalECTS()).isEqualTo(120);
        assertThat(result.getTotalGrades()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should handle null GPA in getStudentGPA")
    void getStudentGPA_shouldHandleNullGPA() {
        when(gradeRepository.calculateStudentGPA(10L)).thenReturn(null);
        when(gradeRepository.calculateStudentECTS(10L)).thenReturn(null);
        when(gradeRepository.findByStudentId(10L)).thenReturn(List.of());

        GPAResponse result = gradeService.getStudentGPA(10L);

        assertThat(result.getGpa()).isEqualTo(0.0);
        assertThat(result.getTotalECTS()).isEqualTo(0);
        assertThat(result.getTotalGrades()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should finalize grade")
    void finalizeGrade_shouldSetStatusToFinal() {
        Grade grade = createSampleGrade();
        grade.setStatus("VALIDATED");
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        Grade result = gradeService.finalizeGrade(1L);

        assertThat(result.getStatus()).isEqualTo("FINAL");
    }

    @Test
    @DisplayName("Should update grade and recalculate overall")
    void updateGrade_shouldRecalculateOverall() {
        Grade existing = createSampleGrade();
        Grade updated = Grade.builder()
                .studentId(10L)
                .elementDeModuleId(20L)
                .semester(1)
                .continuousAssessment(18.0)
                .assignment(18.0)
                .project(18.0)
                .practicalWork(18.0)
                .finalExam(18.0)
                .ectsCredits(6)
                .comments("Updated")
                .build();

        when(gradeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        Grade result = gradeService.updateGrade(1L, updated);

        assertThat(result.getContinuousAssessment()).isEqualTo(18.0);
        assertThat(result.getComments()).isEqualTo("Updated");
        assertThat(result.getOverallGrade()).isEqualTo(18.0);
    }

    @Test
    @DisplayName("Should delete grade via soft delete")
    void delete_shouldSoftDeleteGrade() {
        Grade grade = createSampleGrade();
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(gradeRepository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        gradeService.delete(1L);

        assertThat(grade.isDeleted()).isTrue();
        verify(gradeRepository).save(grade);
    }

    @Test
    @DisplayName("Should get grades by student and semester")
    void getByStudentAndSemester_shouldReturnFilteredGrades() {
        Grade g1 = Grade.builder().id(1L).studentId(10L).semester(1).build();
        when(gradeRepository.findByStudentIdAndSemester(10L, 1)).thenReturn(List.of(g1));

        List<Grade> result = gradeService.getByStudentAndSemester(10L, 1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSemester()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should get grades by element de module")
    void getByElementDeModule_shouldReturnGradesForModule() {
        Grade g1 = Grade.builder().id(1L).elementDeModuleId(20L).build();
        when(gradeRepository.findByElementDeModuleId(20L)).thenReturn(List.of(g1));

        List<Grade> result = gradeService.getByElementDeModule(20L);

        assertThat(result).hasSize(1);
    }
}
