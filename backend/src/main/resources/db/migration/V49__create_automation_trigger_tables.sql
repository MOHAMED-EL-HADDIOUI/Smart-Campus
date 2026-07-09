CREATE TABLE automation_triggers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type VARCHAR(20) NOT NULL,
    config TEXT,
    workflow_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_trigger_workflow FOREIGN KEY (workflow_id) REFERENCES workflows(id)
);

CREATE INDEX idx_trigger_type ON automation_triggers(type);
CREATE INDEX idx_trigger_workflow ON automation_triggers(workflow_id);
