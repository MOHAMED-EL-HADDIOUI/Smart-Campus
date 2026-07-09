-- Create compliance_controls table
CREATE TABLE compliance_controls (
    id BIGSERIAL PRIMARY KEY,
    standard_id BIGINT NOT NULL,
    control_id VARCHAR(50) NOT NULL,
    description TEXT,
    status VARCHAR(20) DEFAULT 'NOT_ASSESSED',
    evidence JSONB,
    tenant_id BIGINT,
    assessment_id BIGINT,
    control_owner VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_control_standard FOREIGN KEY (standard_id) REFERENCES compliance_standards(id),
    CONSTRAINT fk_control_assessment FOREIGN KEY (assessment_id) REFERENCES compliance_assessments(id)
);

-- Create indexes
CREATE INDEX idx_compliance_controls_standard ON compliance_controls(standard_id);
CREATE INDEX idx_compliance_controls_control_id ON compliance_controls(control_id);
CREATE INDEX idx_compliance_controls_tenant ON compliance_controls(tenant_id);
CREATE INDEX idx_compliance_controls_assessment ON compliance_controls(assessment_id);
CREATE INDEX idx_compliance_controls_status ON compliance_controls(status);
CREATE INDEX idx_compliance_controls_deleted ON compliance_controls(deleted);

-- Create unique constraint for control_id within standard
CREATE UNIQUE INDEX idx_compliance_controls_standard_control ON compliance_controls(standard_id, control_id) WHERE deleted = false;
