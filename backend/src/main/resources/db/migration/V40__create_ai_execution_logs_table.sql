CREATE TABLE ai_execution_logs (
    id BIGSERIAL PRIMARY KEY,
    execution_type VARCHAR(30) NOT NULL,
    entity_id BIGINT,
    entity_type VARCHAR(50),
    input TEXT,
    output TEXT,
    provider VARCHAR(50),
    model VARCHAR(100),
    tokens_used INTEGER,
    cost NUMERIC(10,6),
    latency_ms BIGINT,
    success BOOLEAN DEFAULT TRUE,
    error_message TEXT,
    tenant_id BIGINT,
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_ai_logs_type ON ai_execution_logs(execution_type);
CREATE INDEX idx_ai_logs_entity ON ai_execution_logs(entity_id, entity_type);
CREATE INDEX idx_ai_logs_tenant ON ai_execution_logs(tenant_id);
CREATE INDEX idx_ai_logs_created ON ai_execution_logs(created_at);
CREATE INDEX idx_ai_logs_provider ON ai_execution_logs(provider);
