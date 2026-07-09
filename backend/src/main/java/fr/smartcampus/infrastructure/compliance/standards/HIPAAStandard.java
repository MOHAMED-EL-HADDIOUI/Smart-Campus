package fr.smartcampus.infrastructure.compliance.standards;

import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class HIPAAStandard {

    public String getStandardName() {
        return "HIPAA";
    }

    public String getDescription() {
        return "Health Insurance Portability and Accountability Act - Federal law protecting health information";
    }

    public String getVersion() {
        return "P.L. 104-191";
    }

    public ComplianceStandardCategory getCategory() {
        return ComplianceStandardCategory.HEALTHCARE;
    }

    public Map<String, Object> getRequirements() {
        Map<String, Object> requirements = new LinkedHashMap<>();
        requirements.put("privacy_rule", getPrivacyRuleRequirements());
        requirements.put("security_rule", getSecurityRuleRequirements());
        requirements.put("breach_notification", getBreachNotificationRequirements());
        requirements.put("enforcement", getEnforcementRequirements());
        return requirements;
    }

    private List<Map<String, String>> getPrivacyRuleRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("HIPAA-PR1", "Patient rights", "Patients have rights to access and amend their health information"));
        reqs.add(createRequirement("HIPAA-PR2", "Notice of privacy practices", "Organizations must provide notice of privacy practices"));
        reqs.add(createRequirement("HIPAA-PR3", "Minimum necessary standard", "Only minimum necessary PHI should be used/disclosed"));
        reqs.add(createRequirement("HIPAA-PR4", "Authorization requirements", "Written authorization required for most disclosures"));
        return reqs;
    }

    private List<Map<String, String>> getSecurityRuleRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("HIPAA-SR1", "Risk analysis", "Conduct regular risk analyses of ePHI"));
        reqs.add(createRequirement("HIPAA-SR2", "Access controls", "Implement technical policies for ePHI access"));
        reqs.add(createRequirement("HIPAA-SR3", "Audit controls", "Implement hardware, software, and procedural audit mechanisms"));
        reqs.add(createRequirement("HIPAA-SR4", "Transmission security", "Implement technical measures for ePHI transmission security"));
        reqs.add(createRequirement("HIPAA-SR5", "Encryption", "Encrypt ePHI where appropriate"));
        reqs.add(createRequirement("HIPAA-SR6", "Integrity controls", "Implement policies to protect ePHI from improper alteration"));
        return reqs;
    }

    private List<Map<String, String>> getBreachNotificationRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("HIPAA-BN1", "Individual notification", "Affected individuals must be notified within 60 days"));
        reqs.add(createRequirement("HIPAA-BN2", "HHS notification", "HHS must be notified for breaches affecting 500+ individuals"));
        reqs.add(createRequirement("HIPAA-BN3", "Media notification", "Prominent media outlets notified for breaches affecting 500+ state residents"));
        return reqs;
    }

    private List<Map<String, String>> getEnforcementRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("HIPAA-EN1", "Penalty structure", "Tiered penalty structure for violations"));
        reqs.add(createRequirement("HIPAA-EN2", "Compliance reviews", "OCR may conduct compliance reviews"));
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
