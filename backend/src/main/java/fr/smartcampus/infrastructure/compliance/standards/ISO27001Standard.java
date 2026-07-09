package fr.smartcampus.infrastructure.compliance.standards;

import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ISO27001Standard {

    public String getStandardName() {
        return "ISO 27001";
    }

    public String getDescription() {
        return "ISO/IEC 27001 - Information security management systems requirements";
    }

    public String getVersion() {
        return "2022";
    }

    public ComplianceStandardCategory getCategory() {
        return ComplianceStandardCategory.SECURITY;
    }

    public Map<String, Object> getRequirements() {
        Map<String, Object> requirements = new LinkedHashMap<>();
        requirements.put("context", getClause4Requirements());
        requirements.put("leadership", getClause5Requirements());
        requirements.put("planning", getClause6Requirements());
        requirements.put("support", getClause7Requirements());
        requirements.put("operation", getClause8Requirements());
        requirements.put("performance_evaluation", getClause9Requirements());
        requirements.put("improvement", getClause10Requirements());
        return requirements;
    }

    private List<Map<String, String>> getClause4Requirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("ISO27-C4.1", "Understanding organization", "Determine external and internal issues relevant to information security"));
        reqs.add(createRequirement("ISO27-C4.2", "Interested parties", "Determine interested parties and their requirements"));
        reqs.add(createRequirement("ISO27-C4.3", "ISMS scope", "Determine scope of ISMS considering interested parties and interfaces"));
        return reqs;
    }

    private List<Map<String, String>> getClause5Requirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("ISO27-C5.1", "Leadership commitment", "Top management must demonstrate leadership and commitment to ISMS"));
        reqs.add(createRequirement("ISO27-C5.2", "Information security policy", "Establish information security policy"));
        reqs.add(createRequirement("ISO27-C5.3", "Organizational roles", "Assign information security responsibilities"));
        return reqs;
    }

    private List<Map<String, String>> getClause6Requirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("ISO27-C6.1", "Risk assessment", "Plan and implement actions to address information security risks"));
        reqs.add(createRequirement("ISO27-C6.2", "Risk treatment", "Select and implement risk treatment options"));
        return reqs;
    }

    private List<Map<String, String>> getClause7Requirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("ISO27-C7.1", "Resources", "Determine and provide resources needed for ISMS"));
        reqs.add(createRequirement("ISO27-C7.2", "Competence", "Determine necessary competence of persons doing work under control"));
        reqs.add(createRequirement("ISO27-C7.3", "Awareness", "Persons doing work under control must be aware of information security policy"));
        return reqs;
    }

    private List<Map<String, String>> getClause8Requirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("ISO27-C8.1", "Operational planning", "Plan, implement, and control processes needed to meet requirements"));
        reqs.add(createRequirement("ISO27-C8.2", "Information security risk assessment", "Perform information security risk assessments at planned intervals"));
        return reqs;
    }

    private List<Map<String, String>> getClause9Requirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("ISO27-C9.1", "Monitoring and measurement", "Determine what needs to be monitored and measured"));
        reqs.add(createRequirement("ISO27-C9.2", "Internal audit", "Conduct internal audits at planned intervals"));
        reqs.add(createRequirement("ISO27-C9.3", "Management review", "Top management must review ISMS at planned intervals"));
        return reqs;
    }

    private List<Map<String, String>> getClause10Requirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("ISO27-C10.1", "Nonconformity", "React to nonconformity and take action to control and correct it"));
        reqs.add(createRequirement("ISO27-C10.2", "Continual improvement", "Continually improve the suitability, adequacy, and effectiveness of ISMS"));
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
