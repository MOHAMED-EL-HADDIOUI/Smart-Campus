-- V71: Create AI Copilot tables
-- EPIC 4: AI Copilot MVP

-- Conversations table
CREATE TABLE IF NOT EXISTS ai_conversations (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    user_id BIGINT NOT NULL,
    copilot_type VARCHAR(50) NOT NULL,
    title VARCHAR(200),
    status VARCHAR(20) DEFAULT 'active',
    is_pinned BOOLEAN DEFAULT false,
    is_archived BOOLEAN DEFAULT false,
    message_count INTEGER DEFAULT 0,
    total_tokens INTEGER DEFAULT 0,
    total_cost DECIMAL(10,6) DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    last_message_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT false
);

CREATE INDEX idx_ai_conv_org ON ai_conversations(organization_id);
CREATE INDEX idx_ai_conv_user ON ai_conversations(user_id);
CREATE INDEX idx_ai_conv_type ON ai_conversations(copilot_type);
CREATE INDEX idx_ai_conv_status ON ai_conversations(status);

-- Messages table
CREATE TABLE IF NOT EXISTS ai_messages (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL REFERENCES ai_conversations(id) ON DELETE CASCADE,
    organization_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    token_count INTEGER DEFAULT 0,
    model VARCHAR(100),
    provider VARCHAR(50),
    latency_ms INTEGER,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_msg_conv ON ai_messages(conversation_id);
CREATE INDEX idx_ai_msg_org ON ai_messages(organization_id);

-- Citations table
CREATE TABLE IF NOT EXISTS ai_citations (
    id BIGSERIAL PRIMARY KEY,
    message_id BIGINT NOT NULL REFERENCES ai_messages(id) ON DELETE CASCADE,
    chunk_id BIGINT REFERENCES rag_chunks(id),
    document_id BIGINT REFERENCES rag_documents(id),
    content TEXT NOT NULL,
    score DOUBLE PRECISION,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_citations_msg ON ai_citations(message_id);

-- Prompt templates table (AI Copilot model)
CREATE TABLE IF NOT EXISTS ai_copilot_templates (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    copilot_type VARCHAR(50) NOT NULL,
    system_prompt TEXT NOT NULL,
    user_prompt_template TEXT,
    variables JSONB DEFAULT '{}',
    is_default BOOLEAN DEFAULT false,
    version INTEGER NOT NULL DEFAULT 1,
    version_col BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT false
);

CREATE INDEX idx_ai_copilot_templates_org ON ai_copilot_templates(organization_id);
CREATE INDEX idx_ai_copilot_templates_type ON ai_copilot_templates(copilot_type);

-- Token usage tracking
CREATE TABLE IF NOT EXISTS ai_token_usage (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    user_id BIGINT,
    conversation_id BIGINT,
    model VARCHAR(100) NOT NULL,
    provider VARCHAR(50) NOT NULL,
    input_tokens INTEGER DEFAULT 0,
    output_tokens INTEGER DEFAULT 0,
    total_tokens INTEGER DEFAULT 0,
    cost DECIMAL(10,6) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_tokens_org ON ai_token_usage(organization_id);
CREATE INDEX idx_ai_tokens_created ON ai_token_usage(created_at);

-- Feedback table
CREATE TABLE IF NOT EXISTS ai_feedback (
    id BIGSERIAL PRIMARY KEY,
    message_id BIGINT NOT NULL REFERENCES ai_messages(id) ON DELETE CASCADE,
    organization_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating INTEGER,
    comment TEXT,
    citation_rating INTEGER,
    is_hallucination BOOLEAN DEFAULT false,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_feedback_msg ON ai_feedback(message_id);
CREATE INDEX idx_ai_feedback_org ON ai_feedback(organization_id);

-- Rate limiting table
CREATE TABLE IF NOT EXISTS ai_rate_limits (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    user_id BIGINT,
    model VARCHAR(100),
    requests_count INTEGER DEFAULT 0,
    tokens_count INTEGER DEFAULT 0,
    window_start TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    window_duration_minutes INTEGER DEFAULT 60,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(organization_id, user_id, model, window_start)
);

CREATE INDEX idx_ai_rate_org ON ai_rate_limits(organization_id);
CREATE INDEX idx_ai_rate_window ON ai_rate_limits(window_start);

-- Insert default prompt templates
INSERT INTO ai_copilot_templates (name, description, copilot_type, system_prompt, user_prompt_template, is_default) VALUES
('Student Copilot Default', 'Default student assistant prompt', 'student',
'You are a helpful academic assistant for university students. Answer questions accurately based on the provided context. Always cite your sources when available. Be supportive and educational in your responses.',
'Answer the following question using the provided context:\n\nContext:\n{context}\n\nQuestion: {question}',
true),
('Professor Copilot Default', 'Default professor assistant prompt', 'professor',
'You are an academic assistant for university professors. Help with course preparation, lesson planning, and academic tasks. Use institutional knowledge when available. Be professional and thorough.',
'Help with the following academic task using the provided context:\n\nContext:\n{context}\n\nTask: {question}',
true),
('Registrar Copilot Default', 'Default registrar assistant prompt', 'registrar',
'You are a university registrar assistant. Help with policy lookup, enrollment guidance, and administrative queries. Be accurate and reference official policies when available.',
'Answer the following administrative question using the provided context:\n\nContext:\n{context}\n\nQuestion: {question}',
true),
('Administrator Copilot Default', 'Default administrator assistant prompt', 'administrator',
'You are a university administrator assistant. Help interpret dashboards, KPIs, and operational data. Provide clear, actionable insights.',
'Analyze the following data and provide insights:\n\nData:\n{context}\n\nQuestion: {question}',
true);
