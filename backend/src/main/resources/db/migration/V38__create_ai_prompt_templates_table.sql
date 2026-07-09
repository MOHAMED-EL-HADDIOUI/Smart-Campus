CREATE TABLE ai_prompt_templates (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    template TEXT NOT NULL,
    variables TEXT,
    version VARCHAR(20) DEFAULT '1.0',
    is_public BOOLEAN DEFAULT FALSE,
    tenant_id BIGINT,
    created_by BIGINT,
    category VARCHAR(50),
    usage_count BIGINT DEFAULT 0,
    avg_rating NUMERIC(3,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version_col BIGINT DEFAULT 0,
    CONSTRAINT fk_prompt_template_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

CREATE INDEX idx_ai_prompts_tenant ON ai_prompt_templates(tenant_id);
CREATE INDEX idx_ai_prompts_public ON ai_prompt_templates(is_public);
CREATE INDEX idx_ai_prompts_category ON ai_prompt_templates(category);
