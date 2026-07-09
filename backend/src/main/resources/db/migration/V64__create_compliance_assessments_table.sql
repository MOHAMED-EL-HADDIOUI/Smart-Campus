-- Create compliance_assessments table
CREATE TABLE compliance_assessments (
    id BIGSERIAL PRIMARY KEY,
    standard_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    score NUMERIC(5,2),
    assessed_at TIMESTAMP,
    assessed_by VARCHAR(100),
    findings JSONB,
    recommendations TEXT,
    completion_percentage NUMERIC(5,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_assessment_standard FOREIGN KEY (standard_id) REFERENCES compliance_standards(id)
);

-- Create indexes
CREATE INDEX idx_compliance_assessments_standard ON compliance_assessments(standard_id);
CREATE INDEX idx_compliance_assessments_tenant ON compliance_assessments(tenant_id);
CREATE INDEX idx_compliance_assessments_status ON compliance_assessments(status);
CREATE INDEX idx_compliance_assessments_assessed_at ON compliance_assessments(assessed_at);
CREATE INDEX idx_compliance_assessments_deleted ON compliance_assessments(deleted);
