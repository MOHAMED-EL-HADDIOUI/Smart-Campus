package fr.smartcampus.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.ComplianceAssessment;
import fr.smartcampus.domain.entity.ComplianceControl;
import fr.smartcampus.domain.entity.ComplianceStandard;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceAssessmentRepository;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceControlRepository;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceStandardRepository;
import fr.smartcampus.shared.enums.ControlStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class ComplianceReportService {

    private final ComplianceStandardRepository standardRepository;
    private final ComplianceAssessmentRepository assessmentRepository;
    private final ComplianceControlRepository controlRepository;
    private final ObjectMapper objectMapper;

    public Map<String, Object> generateGDPRReport(Long tenantId) {
        return generateStandardReport(tenantId, "GDPR");
    }

    public Map<String, Object> generateFERPAReport(Long tenantId) {
        return generateStandardReport(tenantId, "FERPA");
    }

    public Map<String, Object> generateSOC2Report(Long tenantId) {
        return generateStandardReport(tenantId, "SOC 2");
    }

    public Map<String, Object> generateISO27001Report(Long tenantId) {
        return generateStandardReport(tenantId, "ISO 27001");
    }

    public Map<String, Object> generateHIPAAReport(Long tenantId) {
        return generateStandardReport(tenantId, "HIPAA");
    }

    public Map<String, Object> generateNISTReport(Long tenantId) {
        return generateStandardReport(tenantId, "NIST CSF");
    }

    private Map<String, Object> generateStandardReport(Long tenantId, String standardName) {
        ComplianceStandard standard = standardRepository.findByName(standardName).orElse(null);
        if (standard == null) {
            return createEmptyReport(standardName, tenantId);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reportType", standardName + " Compliance Report");
        report.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        report.put("tenantId", tenantId);
        report.put("standard", Map.of(
                "id", standard.getId(),
                "name", standard.getName(),
                "version", standard.getStandardVersion(),
                "description", standard.getDescription()
        ));

        // Get latest assessment
        List<ComplianceAssessment> assessments = assessmentRepository
                .findByStandardIdAndTenantId(standard.getId(), tenantId);

        Optional<ComplianceAssessment> latestAssessment = assessments.stream()
                .max(Comparator.comparing(ComplianceAssessment::getAssessedAt));

        if (latestAssessment.isPresent()) {
            ComplianceAssessment assessment = latestAssessment.get();
            report.put("latestAssessment", Map.of(
                    "id", assessment.getId(),
                    "status", assessment.getStatus(),
                    "score", assessment.getScore(),
                    "completionPercentage", assessment.getCompletionPercentage(),
                    "assessedAt", assessment.getAssessedAt(),
                    "assessedBy", assessment.getAssessedBy()
            ));

            // Get controls for this assessment
            List<ComplianceControl> controls = controlRepository.findByAssessmentId(assessment.getId());
            report.put("controlStatistics", buildControlStatistics(controls));
            report.put("controls", controls.stream()
                    .map(this::controlToMap)
                    .toList());
        } else {
            report.put("latestAssessment", null);
            report.put("controlStatistics", Map.of("message", "No assessments found"));
            report.put("controls", Collections.emptyList());
        }

        // Historical assessments
        report.put("assessmentHistory", assessments.stream()
                .map(a -> Map.of(
                        "id", a.getId(),
                        "status", a.getStatus(),
                        "score", a.getScore(),
                        "assessedAt", a.getAssessedAt()
                ))
                .toList());

        // Recommendations
        report.put("recommendations", generateRecommendations(standardName, tenantId));

        return report;
    }

    private Map<String, Object> buildControlStatistics(List<ComplianceControl> controls) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", controls.size());
        stats.put("compliant", controls.stream().filter(c -> c.getStatus() == ControlStatus.COMPLIANT).count());
        stats.put("nonCompliant", controls.stream().filter(c -> c.getStatus() == ControlStatus.NON_COMPLIANT).count());
        stats.put("partial", controls.stream().filter(c -> c.getStatus() == ControlStatus.PARTIAL).count());
        stats.put("notAssessed", controls.stream().filter(c -> c.getStatus() == ControlStatus.NOT_ASSESSED).count());

        if (!controls.isEmpty()) {
            double complianceRate = (double) controls.stream()
                    .filter(c -> c.getStatus() == ControlStatus.COMPLIANT).count() / controls.size() * 100;
            stats.put("complianceRate", Math.round(complianceRate * 100.0) / 100.0);
        }

        return stats;
    }

    private Map<String, Object> controlToMap(ComplianceControl control) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("controlId", control.getControlId());
        map.put("description", control.getDescription());
        map.put("status", control.getStatus());
        map.put("evidence", control.getEvidence());
        map.put("controlOwner", control.getControlOwner());
        map.put("notes", control.getNotes());
        return map;
    }

    private Map<String, Object> createEmptyReport(String standardName, Long tenantId) {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reportType", standardName + " Compliance Report");
        report.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        report.put("tenantId", tenantId);
        report.put("error", "Standard '" + standardName + "' not found in the system");
        return report;
    }

    private List<String> generateRecommendations(String standardName, Long tenantId) {
        List<String> recommendations = new ArrayList<>();

        List<ComplianceControl> controls = controlRepository
                .findNonCompliantControls(tenantId);

        if (!controls.isEmpty()) {
            recommendations.add("Address " + controls.size() + " non-compliant controls immediately");
        }

        recommendations.addAll(switch (standardName) {
            case "GDPR" -> List.of(
                    "Review and update privacy notices annually",
                    "Conduct Data Protection Impact Assessments for new processing activities",
                    "Ensure all data processing agreements are current",
                    "Verify data subject rights processes are functioning"
            );
            case "FERPA" -> List.of(
                    "Review student record access policies",
                    "Update annual FERPA notification",
                    "Audit third-party data sharing agreements",
                    "Train staff on student privacy requirements"
            );
            case "SOC 2" -> List.of(
                    "Complete annual SOC 2 audit",
                    "Review access control policies",
                    "Test incident response procedures",
                    "Update business continuity plans"
            );
            case "ISO 27001" -> List.of(
                    "Conduct internal ISMS audit",
                    "Review risk assessment documentation",
                    "Update security awareness training",
                    "Verify corrective actions from previous audits"
            );
            case "HIPAA" -> List.of(
                    "Complete annual HIPAA risk assessment",
                    "Review Business Associate Agreements",
                    "Update breach notification procedures",
                    "Verify encryption standards for ePHI"
            );
            case "NIST CSF" -> List.of(
                    "Map current cybersecurity capabilities",
                    "Assess target cybersecurity profile",
                    "Develop cybersecurity improvement roadmap",
                    "Review threat intelligence sources"
            );
            default -> List.of("No specific recommendations available");
        });

        return recommendations;
    }

    public Map<String, Object> generateComprehensiveReport(Long tenantId) {
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reportType", "Comprehensive Compliance Report");
        report.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        report.put("tenantId", tenantId);

        List<Map<String, Object>> standardReports = new ArrayList<>();
        standardReports.add(generateGDPRReport(tenantId));
        standardReports.add(generateFERPAReport(tenantId));
        standardReports.add(generateSOC2Report(tenantId));
        standardReports.add(generateISO27001Report(tenantId));
        standardReports.add(generateHIPAAReport(tenantId));
        standardReports.add(generateNISTReport(tenantId));

        report.put("standardReports", standardReports);

        // Overall compliance score
        double totalScore = 0;
        int count = 0;
        for (Map<String, Object> stdReport : standardReports) {
            Object assessment = stdReport.get("latestAssessment");
            if (assessment instanceof Map) {
                Object score = ((Map<?, ?>) assessment).get("score");
                if (score instanceof Number) {
                    totalScore += ((Number) score).doubleValue();
                    count++;
                }
            }
        }
        report.put("overallScore", count > 0 ? totalScore / count : 0.0);

        return report;
    }
}
