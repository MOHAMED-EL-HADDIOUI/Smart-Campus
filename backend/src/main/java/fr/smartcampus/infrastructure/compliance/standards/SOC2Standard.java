package fr.smartcampus.infrastructure.compliance.standards;

import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SOC2Standard {

    public String getStandardName() {
        return "SOC 2";
    }

    public String getDescription() {
        return "Service Organization Control 2 - Framework for managing customer data based on five trust principles";
    }

    public String getVersion() {
        return "2017";
    }

    public ComplianceStandardCategory getCategory() {
        return ComplianceStandardCategory.SECURITY;
    }

    public Map<String, Object> getRequirements() {
        Map<String, Object> requirements = new LinkedHashMap<>();
        requirements.put("security", getSecurityPrincipleRequirements());
        requirements.put("availability", getAvailabilityPrincipleRequirements());
        requirements.put("processing_integrity", getProcessingIntegrityRequirements());
        requirements.put("confidentiality", getConfidentialityRequirements());
        requirements.put("privacy", getPrivacyPrincipleRequirements());
        return requirements;
    }

    private List<Map<String, String>> getSecurityPrincipleRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("SOC2-SEC1", "Logical access controls", "Implement controls to restrict logical access to systems"));
        reqs.add(createRequirement("SOC2-SEC2", "System operations", "Procedures for detecting and mitigating security incidents"));
        reqs.add(createRequirement("SOC2-SEC3", "Change management", "Formal change management procedures for infrastructure and software"));
        reqs.add(createRequirement("SOC2-SEC4", "Risk mitigation", "Identify and manage risks to achieve system objectives"));
        return reqs;
    }

    private List<Map<String, String>> getAvailabilityPrincipleRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("SOC2-AVL1", "System uptime", "Maintain system availability commitments"));
        reqs.add(createRequirement("SOC2-AVL2", "Recovery procedures", "Implement disaster recovery and business continuity plans"));
        reqs.add(createRequirement("SOC2-AVL3", "Backup management", "Regular backups and testing of backup restoration"));
        return reqs;
    }

    private List<Map<String, String>> getProcessingIntegrityRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("SOC2-PI1", "Data processing validation", "Ensure system processing is complete, valid, and accurate"));
        reqs.add(createRequirement("SOC2-PI2", "Error handling", "Implement procedures for error detection and correction"));
        reqs.add(createRequirement("SOC2-PI3", "Quality assurance", "Implement QA procedures for system processing"));
        return reqs;
    }

    private List<Map<String, String>> getConfidentialityRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("SOC2-CON1", "Confidential data identification", "Identify confidential information processed by the system"));
        reqs.add(createRequirement("SOC2-CON2", "Data disposal", "Implement secure disposal of confidential data"));
        reqs.add(createRequirement("SOC2-CON3", "Access restrictions", "Restrict access to confidential information to authorized personnel"));
        return reqs;
    }

    private List<Map<String, String>> getPrivacyPrincipleRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("SOC2-PRI1", "Notice and consent", "Provide notice and obtain consent for personal information collection"));
        reqs.add(createRequirement("SOC2-PRI2", "Choice and consent", "Individuals can choose how their information is used"));
        reqs.add(createRequirement("SOC2-PRI3", "Collection limitation", "Collect only information necessary for specified purposes"));
        reqs.add(createRequirement("SOC2-PRI4", "Data retention", "Retain personal information only as long as necessary"));
        return reqs;
    }

    private Map<String, String> createRequirement(String id, String name, String description) {
        Map<String, String> req = new LinkedHashMap<>();
        req.put("id", id);
        req.put("name", name);
        req.put("description", description);
        return req;
    }
}
