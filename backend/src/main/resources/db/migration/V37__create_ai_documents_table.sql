CREATE TABLE ai_documents (
    id BIGSERIAL PRIMARY KEY,
    knowledge_base_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    embedding TEXT,
    metadata TEXT,
    source VARCHAR(200),
    source_type VARCHAR(50),
    chunk_index INTEGER DEFAULT 0,
    total_chunks INTEGER DEFAULT 1,
    token_count INTEGER DEFAULT 0,
    is_indexed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_doc_kb FOREIGN KEY (knowledge_base_id) REFERENCES ai_knowledge_bases(id)
);

CREATE INDEX idx_ai_docs_kb ON ai_documents(knowledge_base_id);
CREATE INDEX idx_ai_docs_indexed ON ai_documents(is_indexed);
CREATE INDEX idx_ai_docs_source ON ai_documents(source_type);
