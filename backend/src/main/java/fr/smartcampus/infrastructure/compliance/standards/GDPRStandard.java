package fr.smartcampus.infrastructure.compliance.standards;

import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class GDPRStandard {

    public String getStandardName() {
        return "GDPR";
    }

    public String getDescription() {
        return "General Data Protection Regulation - EU regulation on data protection and privacy";
    }

    public String getVersion() {
        return "2016/679";
    }

    public ComplianceStandardCategory getCategory() {
        return ComplianceStandardCategory.PRIVACY;
    }

    public Map<String, Object> getRequirements() {
        Map<String, Object> requirements = new LinkedHashMap<>();
        requirements.put("data_protection", getDataProtectionRequirements());
        requirements.put("data_subject_rights", getDataSubjectRights());
        requirements.put("data_processing", getDataProcessingRequirements());
        requirements.put("security", getSecurityRequirements());
        requirements.put("accountability", getAccountabilityRequirements());
        return requirements;
    }

    private List<Map<String, String>> getDataProtectionRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("GDPR-ART5", "Lawfulness, fairness and transparency", "Personal data must be processed lawfully, fairly, and transparently"));
        reqs.add(createRequirement("GDPR-ART6", "Consent", "Valid consent must be obtained before processing personal data"));
        reqs.add(createRequirement("GDPR-ART7", "Conditions for consent", "Consent must be freely given, specific, informed, and unambiguous"));
        reqs.add(createRequirement("GDPR-ART8", "Child consent", "Parental consent required for children under 16"));
        return reqs;
    }

    private List<Map<String, String>> getDataSubjectRights() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("GDPR-DSR1", "Right to be informed", "Data subjects must be informed about data collection and use"));
        reqs.add(createRequirement("GDPR-DSR2", "Right of access", "Data subjects can request access to their personal data"));
        reqs.add(createRequirement("GDPR-DSR3", "Right to rectification", "Data subjects can request correction of inaccurate data"));
        reqs.add(createRequirement("GDPR-DSR4", "Right to erasure", "Data subjects can request deletion of their data"));
        reqs.add(createRequirement("GDPR-DSR5", "Right to data portability", "Data subjects can receive their data in machine-readable format"));
        return reqs;
    }

    private List<Map<String, String>> getDataProcessingRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("GDPR-PROC1", "Purpose limitation", "Data collected for specified, explicit, and legitimate purposes only"));
        reqs.add(createRequirement("GDPR-PROC2", "Data minimization", "Only necessary personal data should be collected"));
        reqs.add(createRequirement("GDPR-PROC3", "Storage limitation", "Data should not be kept longer than necessary"));
        return reqs;
    }

    private List<Map<String, String>> getSecurityRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("GDPR-SEC1", "Integrity and confidentiality", "Appropriate technical and organizational measures must be implemented"));
        reqs.add(createRequirement("GDPR-SEC2", "Data breach notification", "Breaches must be reported within 72 hours to supervisory authority"));
        reqs.add(createRequirement("GDPR-SEC3", "Data Protection Impact Assessment", "Required for high-risk processing activities"));
        return reqs;
    }

    private List<Map<String, String>> getAccountabilityRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("GDPR-ACCT1", "Data Protection Officer", "DPO appointment required for public authorities and large-scale processing"));
        reqs.add(createRequirement("GDPR-ACCT2", "Records of processing", "Organizations must maintain records of processing activities"));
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
