package fr.smartcampus.infrastructure.compliance.standards;

import fr.smartcampus.shared.enums.ComplianceStandardCategory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class FERPAStandard {

    public String getStandardName() {
        return "FERPA";
    }

    public String getDescription() {
        return "Family Educational Rights and Privacy Act - Federal law protecting student education records";
    }

    public String getVersion() {
        return "20 U.S.C. 1232g";
    }

    public ComplianceStandardCategory getCategory() {
        return ComplianceStandardCategory.EDUCATION;
    }

    public Map<String, Object> getRequirements() {
        Map<String, Object> requirements = new LinkedHashMap<>();
        requirements.put("student_records", getStudentRecordsRequirements());
        requirements.put("parent_rights", getParentRights());
        requirements.put("disclosure", getDisclosureRequirements());
        requirements.put("directory_information", getDirectoryInformation());
        return requirements;
    }

    private List<Map<String, String>> getStudentRecordsRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("FERPA-SR1", "Record access", "Parents/eligible students must have access to education records"));
        reqs.add(createRequirement("FERPA-SR2", "Record accuracy", "Parents/eligible students may request amendment of inaccurate records"));
        reqs.add(createRequirement("FERPA-SR3", "Record confidentiality", "Education records must be kept confidential"));
        reqs.add(createRequirement("FERPA-SR4", "Record retention", "Records must be maintained for specified periods"));
        return reqs;
    }

    private List<Map<String, String>> getParentRights() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("FERPA-PR1", "Consent requirement", "Written consent needed before disclosing personally identifiable information"));
        reqs.add(createRequirement("FERPA-PR2", "Right to inspect", "Parents have right to inspect and review education records"));
        reqs.add(createRequirement("FERPA-PR3", "Right to amend", "Parents can request correction of inaccurate records"));
        return reqs;
    }

    private List<Map<String, String>> getDisclosureRequirements() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("FERPA-DISC1", "Legitimate educational interest", "Disclosure permitted for legitimate educational purposes"));
        reqs.add(createRequirement("FERPA-DISC2", "School officials", "Disclosure to school officials with legitimate interest"));
        reqs.add(createRequirement("FERPA-DISC3", "Financial aid", "Disclosure for financial aid purposes"));
        reqs.add(createRequirement("FERPA-DISC4", "Health safety", "Disclosure in emergency situations"));
        return reqs;
    }

    private List<Map<String, String>> getDirectoryInformation() {
        List<Map<String, String>> reqs = new ArrayList<>();
        reqs.add(createRequirement("FERPA-DIR1", "Directory info policy", "Institutions must define directory information in annual notification"));
        reqs.add(createRequirement("FERPA-DIR2", "Opt-out right", "Parents/eligible students may opt out of directory information disclosure"));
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
