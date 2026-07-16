-- Create compliance_standards table
CREATE TABLE compliance_standards (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    version VARCHAR(20),
    category VARCHAR(30),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    requirements JSONB,
    tenant_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version_col BIGINT DEFAULT 0
);

-- Create indexes
CREATE INDEX idx_compliance_standards_name ON compliance_standards(name);
CREATE INDEX idx_compliance_standards_category ON compliance_standards(category);
CREATE INDEX idx_compliance_standards_status ON compliance_standards(status);
CREATE INDEX idx_compliance_standards_deleted ON compliance_standards(deleted);
CREATE INDEX idx_compliance_standards_tenant ON compliance_standards(tenant_id);

-- Seed default compliance standards
INSERT INTO compliance_standards (name, description, version, category, status, requirements) VALUES
('GDPR', 'General Data Protection Regulation - EU regulation on data protection and privacy', '2016/679', 'PRIVACY', 'ACTIVE', '{"art_5": "Lawfulness, fairness and transparency", "art_6": "Consent", "art_7": "Conditions for consent", "art_25": "Data protection by design", "art_33": "Breach notification"}'),
('FERPA', 'Family Educational Rights and Privacy Act - Federal law protecting student education records', '20 U.S.C. 1232g', 'EDUCATION', 'ACTIVE', '{"sr1": "Record access", "sr2": "Record accuracy", "sr3": "Record confidentiality", "pr1": "Consent requirement"}'),
('HIPAA', 'Health Insurance Portability and Accountability Act - Federal law protecting health information', 'P.L. 104-191', 'HEALTHCARE', 'ACTIVE', '{"privacy_rule": "Patient rights", "security_rule": "Risk analysis", "breach_notification": "Individual notification"}'),
('SOC 2', 'Service Organization Control 2 - Framework for managing customer data based on five trust principles', '2017', 'SECURITY', 'ACTIVE', '{"security": "Logical access controls", "availability": "System uptime", "confidentiality": "Data disposal"}'),
('ISO 27001', 'ISO/IEC 27001 - Information security management systems requirements', '2022', 'SECURITY', 'ACTIVE', '{"clause_4": "Understanding organization", "clause_5": "Leadership commitment", "clause_6": "Risk assessment"}'),
('NIST CSF', 'NIST Cybersecurity Framework - Framework for improving critical infrastructure cybersecurity', '2.0', 'GENERAL', 'ACTIVE', '{"govern": "Organizational context", "identify": "Asset management", "protect": "Identity management", "detect": "Continuous monitoring", "respond": "Incident management", "recover": "Incident recovery"}');
