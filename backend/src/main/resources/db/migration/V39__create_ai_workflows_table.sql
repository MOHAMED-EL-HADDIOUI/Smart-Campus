CREATE TABLE ai_workflows (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    steps TEXT NOT NULL,
    trigger_config TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    tenant_id BIGINT,
    created_by BIGINT,
    execution_count BIGINT DEFAULT 0,
    last_executed_at TIMESTAMP,
    config TEXT,
    result TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_ai_wf_tenant ON ai_workflows(tenant_id);
CREATE INDEX idx_ai_wf_status ON ai_workflows(status);
