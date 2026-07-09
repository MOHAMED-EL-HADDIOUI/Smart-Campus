package fr.smartcampus.infrastructure.compliance.standards;

import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class NISTStandard {

    public String getStandardName() {
        return "NIST CSF";
    }

    public String getDescription() {
        return "NIST Cybersecurity Framework - Framework for improving critical infrastructure cybersecurity";
    }

    public String getVersion() {
        return "2.0";
    }

    public ComplianceStandardCategory getCategory() {
        return ComplianceStandardCategory.GENERAL;
    }

    public Map<String, Object> getRequirements() {
        Map<String, Object> requirements = new LinkedHashMap<>();
        requirements.put("govern", getGovernRequirements());
        requirements.put("identify", getIdentifyRequirements());
        requirements.put("protect", getProtectRequirements());
        requirements.put("detect", getDetectRequirements());
        requirements.put("respond", getRespondRequirements());
        requirements.put("recover", getRecoverRequirements());
        return requirements;
    }

    private List<Map<String, String>> getGovernRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("NIST-GV1", "Organizational context", "Context of the organization for cybersecurity risk management"));
        reqs.add(createRequirement("NIST-GV2", "Risk management strategy", "Establish cybersecurity risk management strategy"));
        reqs.add(createRequirement("NIST-GV3", "Roles and responsibilities", "Define roles, responsibilities, and authorities for cybersecurity"));
        return reqs;
    }

    private List<Map<String, String>> getIdentifyRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("NIST-ID1", "Asset management", "Identify and manage assets (data, systems, facilities)"));
        reqs.add(createRequirement("NIST-ID2", "Risk assessment", "Identify, analyze, and evaluate cybersecurity risks"));
        reqs.add(createRequirement("NIST-ID3", "Improvement", "Identify improvements from cybersecurity activities"));
        return reqs;
    }

    private List<Map<String, String>> getProtectRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("NIST-PR1", "Identity management", "Manage identities and access control for authorized users"));
        reqs.add(createRequirement("NIST-PR2", "Awareness and training", "Personnel are provided cybersecurity awareness training"));
        reqs.add(createRequirement("NIST-PR3", "Data security", "Data is managed consistent with the organization's risk strategy"));
        reqs.add(createRequirement("NIST-PR4", "Platform security", "The security of platforms is managed"));
        reqs.add(createRequirement("NIST-PR5", "Technology infrastructure resilience", "Technology infrastructure is protected"));
        return reqs;
    }

    private List<Map<String, String>> getDetectRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("NIST-DE1", "Continuous monitoring", "Assets are monitored to find cybersecurity events"));
        reqs.add(createRequirement("NIST-DE2", "Adverse event analysis", "Analyze cybersecurity events to understand impact"));
        return reqs;
    }

    private List<Map<String, String>> getRespondRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("NIST-RS1", "Incident management", "Response plans are executed during or after cybersecurity incidents"));
        reqs.add(createRequirement("NIST-RS2", "Incident analysis", "Incidents are investigated to understand root causes"));
        reqs.add(createRequirement("NIST-RS3", "Incident response reporting", "Incidents are reported to appropriate stakeholders"));
        return reqs;
    }

    private List<Map<String, String>> getRecoverRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("NIST-RC1", "Incident recovery plan execution", "Recovery plans are executed to restore assets"));
        reqs.add(createRequirement("NIST-RC2", "Incident recovery communication", "Recovery activities are coordinated with internal and external parties"));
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
