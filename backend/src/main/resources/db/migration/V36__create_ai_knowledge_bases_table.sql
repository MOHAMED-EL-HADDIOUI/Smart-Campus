CREATE TABLE ai_knowledge_bases (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    embedding_model VARCHAR(100) NOT NULL DEFAULT 'text-embedding-3-small',
    chunk_size INTEGER DEFAULT 1000,
    chunk_overlap INTEGER DEFAULT 200,
    tenant_id BIGINT,
    created_by BIGINT,
    is_active BOOLEAN DEFAULT TRUE,
    document_count BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_ai_kb_tenant ON ai_knowledge_bases(tenant_id);
CREATE INDEX idx_ai_kb_active ON ai_knowledge_bases(is_active);
