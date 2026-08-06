package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Grade;
import fr.smartcampus.infrastructure.persistence.repository.GradeRepository;
import fr.smartcampus.shared.constants.GradeConstants;
import fr.smartcampus.shared.dto.response.GPAResponse;
import fr.smartcampus.shared.dto.response.TranscriptResponse;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import fr.smartcampus.shared.mapper.GradeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class GradeService {

    private final GradeRepository gradeRepository;
    private final GradeMapper gradeMapper;

    @CacheEvict(value = "grades", allEntries = true)
    public Grade addGrade(Grade grade) {
        log.info("Adding grade for student {} in element {}", grade.getStudentId(), grade.getElementDeModuleId());
        grade.setOverallGrade(calculateOverallGrade(grade));
        grade.setGradeLetter(calculateLetterGrade(grade.getOverallGrade()));
        grade.setStatus(GradeConstants.STATUS_PENDING);
        Grade saved = gradeRepository.save(grade);
        log.info("Grade created with id {}", saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "grades", key = "#id")
    public Grade getById(Long id) {
        return gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", id));
    }

    @Transactional(readOnly = true)
    public List<Grade> getAll() {
        return gradeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Grade> getByStudent(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Grade> getByStudentAndSemester(Long studentId, Integer semester) {
        return gradeRepository.findByStudentIdAndSemester(studentId, semester);
    }

    @Transactional(readOnly = true)
    public List<Grade> getByElementDeModule(Long elementDeModuleId) {
        return gradeRepository.findByElementDeModuleId(elementDeModuleId);
    }

    @CacheEvict(value = "grades", allEntries = true)
    public Grade updateGrade(Long id, Grade updated) {
        log.info("Updating grade with id {}", id);
        Grade grade = getById(id);
        grade.setStudentId(updated.getStudentId());
        grade.setElementDeModuleId(updated.getElementDeModuleId());
        grade.setActivitePedagogiqueId(updated.getActivitePedagogiqueId());
        grade.setSemester(updated.getSemester());
        grade.setContinuousAssessment(updated.getContinuousAssessment());
        grade.setAssignment(updated.getAssignment());
        grade.setProject(updated.getProject());
        grade.setPracticalWork(updated.getPracticalWork());
        grade.setFinalExam(updated.getFinalExam());
        grade.setEctsCredits(updated.getEctsCredits());
        grade.setComments(updated.getComments());
        grade.setOverallGrade(calculateOverallGrade(grade));
        grade.setGradeLetter(calculateLetterGrade(grade.getOverallGrade()));
        return gradeRepository.save(grade);
    }

    @CacheEvict(value = "grades", allEntries = true)
    public Grade validateGrade(Long id, Long validatedBy) {
        log.info("Validating grade with id {} by user {}", id, validatedBy);
        Grade grade = getById(id);
        if (GradeConstants.STATUS_VALIDATED.equals(grade.getStatus())) {
            throw new BadRequestException("Grade is already validated");
        }
        grade.setStatus(GradeConstants.STATUS_VALIDATED);
        grade.setValidatedBy(validatedBy);
        grade.setValidatedAt(java.time.Instant.now());
        return gradeRepository.save(grade);
    }

    @CacheEvict(value = "grades", allEntries = true)
    public Grade appealGrade(Long id, String comments) {
        log.info("Appealing grade with id {}", id);
        Grade grade = getById(id);
        if (!GradeConstants.STATUS_VALIDATED.equals(grade.getStatus()) && !GradeConstants.STATUS_FINAL.equals(grade.getStatus())) {
            throw new BadRequestException("Only validated or final grades can be appealed");
        }
        grade.setStatus(GradeConstants.STATUS_APPEALED);
        grade.setComments(comments);
        return gradeRepository.save(grade);
    }

    @CacheEvict(value = "grades", allEntries = true)
    public Grade finalizeGrade(Long id) {
        log.info("Finalizing grade with id {}", id);
        Grade grade = getById(id);
        grade.setStatus(GradeConstants.STATUS_FINAL);
        return gradeRepository.save(grade);
    }

    public Double calculateOverallGrade(Grade grade) {
        double ca = grade.getContinuousAssessment() != null ? grade.getContinuousAssessment() : 0.0;
        double assignment = grade.getAssignment() != null ? grade.getAssignment() : 0.0;
        double project = grade.getProject() != null ? grade.getProject() : 0.0;
        double practical = grade.getPracticalWork() != null ? grade.getPracticalWork() : 0.0;
        double finalExam = grade.getFinalExam() != null ? grade.getFinalExam() : 0.0;

        return Math.round((
                GradeConstants.WEIGHT_CONTINUOUS_ASSESSMENT * ca +
                GradeConstants.WEIGHT_ASSIGNMENT * assignment +
                GradeConstants.WEIGHT_PROJECT * project +
                GradeConstants.WEIGHT_PRACTICAL * practical +
                GradeConstants.WEIGHT_FINAL_EXAM * finalExam) * 100.0) / 100.0;
    }

    public String calculateLetterGrade(Double overallGrade) {
        if (overallGrade == null) return GradeConstants.LETTER_F;
        if (overallGrade >= GradeConstants.THRESHOLD_A) return GradeConstants.LETTER_A;
        if (overallGrade >= GradeConstants.THRESHOLD_B) return GradeConstants.LETTER_B;
        if (overallGrade >= GradeConstants.THRESHOLD_C) return GradeConstants.LETTER_C;
        if (overallGrade >= GradeConstants.THRESHOLD_D) return GradeConstants.LETTER_D;
        if (overallGrade >= GradeConstants.THRESHOLD_E) return GradeConstants.LETTER_E;
        return GradeConstants.LETTER_F;
    }

    @Transactional(readOnly = true)
    public TranscriptResponse getStudentTranscript(Long studentId) {
        log.info("Generating transcript for student {}", studentId);
        List<Grade> allGrades = gradeRepository.findByStudentId(studentId);
        if (allGrades.isEmpty()) {
            throw new ResourceNotFoundException("Grades for student", studentId);
        }

        Map<Integer, List<Grade>> bySemester = allGrades.stream()
                .collect(Collectors.groupingBy(Grade::getSemester, LinkedHashMap::new, Collectors.toList()));

        Double totalWeightedGPA = 0.0;
        Integer totalCredits = 0;
        List<TranscriptResponse.SemesterGrades> semesters = new ArrayList<>();

        for (Map.Entry<Integer, List<Grade>> entry : bySemester.entrySet()) {
            Integer semester = entry.getKey();
            List<Grade> semesterGrades = entry.getValue();

            Double semesterGPA = gradeRepository.calculateStudentGPABySemester(studentId, semester);
            Integer semesterECTS = gradeRepository.calculateStudentECTSBySemester(studentId, semester);

            if (semesterGPA == null) semesterGPA = 0.0;
            if (semesterECTS == null) semesterECTS = 0;

            semesters.add(TranscriptResponse.SemesterGrades.builder()
                    .semester(semester)
                    .semesterGPA(semesterGPA)
                    .semesterECTS(semesterECTS)
                    .grades(semesterGrades.stream().map(gradeMapper::toResponse).toList())
                    .build());

            totalCredits += semesterECTS;
        }

        Double cumulativeGPA = gradeRepository.calculateStudentGPA(studentId);
        if (cumulativeGPA == null) cumulativeGPA = 0.0;

        return TranscriptResponse.builder()
                .studentId(studentId)
                .cumulativeGPA(cumulativeGPA)
                .totalECTS(totalCredits)
                .semesters(semesters)
                .build();
    }

    @Transactional(readOnly = true)
    public GPAResponse getStudentGPA(Long studentId) {
        log.info("Getting GPA for student {}", studentId);
        Double gpa = gradeRepository.calculateStudentGPA(studentId);
        Integer totalECTS = gradeRepository.calculateStudentECTS(studentId);
        List<Grade> grades = gradeRepository.findByStudentId(studentId);

        return GPAResponse.builder()
                .studentId(studentId)
                .gpa(gpa != null ? gpa : 0.0)
                .totalECTS(totalECTS != null ? totalECTS : 0)
                .totalGrades(grades.size())
                .build();
    }

    @Transactional(readOnly = true)
    public Integer getStudentECTS(Long studentId) {
        Integer ects = gradeRepository.calculateStudentECTS(studentId);
        return ects != null ? ects : 0;
    }

    @CacheEvict(value = "grades", allEntries = true)
    public void delete(Long id) {
        log.info("Deleting grade with id {}", id);
        Grade grade = getById(id);
        grade.softDelete();
        gradeRepository.save(grade);
    }
}
