-- V70: Create RAG Platform tables
-- EPIC 5: Enterprise RAG Platform

-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Documents table
CREATE TABLE IF NOT EXISTS rag_documents (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    collection_id BIGINT,
    name VARCHAR(500) NOT NULL,
    original_name VARCHAR(500) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_path VARCHAR(1000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    version INTEGER DEFAULT 1,
    language VARCHAR(10),
    metadata JSONB DEFAULT '{}',
    tags TEXT[] DEFAULT ARRAY[]::TEXT[],
    chunk_count INTEGER DEFAULT 0,
    embedding_count INTEGER DEFAULT 0,
    uploaded_by BIGINT,
    processed_at TIMESTAMP,
    expires_at TIMESTAMP,
    deleted_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT false,
    version_lock BIGINT DEFAULT 0
);

CREATE INDEX idx_rag_docs_org ON rag_documents(organization_id);
CREATE INDEX idx_rag_docs_collection ON rag_documents(collection_id);
CREATE INDEX idx_rag_docs_status ON rag_documents(status);
CREATE INDEX idx_rag_docs_tags ON rag_documents USING GIN(tags);
CREATE INDEX idx_rag_docs_metadata ON rag_documents USING GIN(metadata);

-- Collections table
CREATE TABLE IF NOT EXISTS rag_collections (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    name VARCHAR(200) NOT NULL,
    description TEXT,
    parent_id BIGINT REFERENCES rag_collections(id),
    visibility VARCHAR(20) DEFAULT 'private',
    document_count INTEGER DEFAULT 0,
    total_size BIGINT DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT false
);

CREATE INDEX idx_rag_collections_org ON rag_collections(organization_id);
CREATE INDEX idx_rag_collections_parent ON rag_collections(parent_id);

-- Document chunks table
CREATE TABLE IF NOT EXISTS rag_chunks (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES rag_documents(id),
    organization_id BIGINT NOT NULL,
    chunk_index INTEGER NOT NULL,
    content TEXT NOT NULL,
    content_hash VARCHAR(64) NOT NULL,
    token_count INTEGER,
    metadata JSONB DEFAULT '{}',
    embedding_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(document_id, chunk_index)
);

CREATE INDEX idx_rag_chunks_doc ON rag_chunks(document_id);
CREATE INDEX idx_rag_chunks_org ON rag_chunks(organization_id);
CREATE INDEX idx_rag_chunks_hash ON rag_chunks(content_hash);

-- Embeddings table (pgvector)
CREATE TABLE IF NOT EXISTS rag_embeddings (
    id BIGSERIAL PRIMARY KEY,
    chunk_id BIGINT NOT NULL REFERENCES rag_chunks(id) ON DELETE CASCADE,
    organization_id BIGINT NOT NULL,
    model VARCHAR(100) NOT NULL,
    model_version VARCHAR(50),
    dimensions INTEGER NOT NULL,
    embedding vector(1536),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(chunk_id, model)
);

CREATE INDEX idx_rag_embeddings_org ON rag_embeddings(organization_id);
CREATE INDEX idx_rag_embeddings_chunk ON rag_embeddings(chunk_id);

-- Vector index for similarity search
CREATE INDEX IF NOT EXISTS idx_rag_embeddings_vector 
    ON rag_embeddings USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);

-- Search queries log
CREATE TABLE IF NOT EXISTS rag_search_logs (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    user_id BIGINT,
    query TEXT NOT NULL,
    query_embedding vector(1536),
    results_count INTEGER,
    latency_ms INTEGER,
    filters JSONB,
    results JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rag_search_logs_org ON rag_search_logs(organization_id);
CREATE INDEX idx_rag_search_logs_created ON rag_search_logs(created_at);

-- Processing jobs table
CREATE TABLE IF NOT EXISTS rag_processing_jobs (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    document_id BIGINT REFERENCES rag_documents(id),
    job_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    progress INTEGER DEFAULT 0,
    error_message TEXT,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rag_jobs_org ON rag_processing_jobs(organization_id);
CREATE INDEX idx_rag_jobs_status ON rag_processing_jobs(status);
CREATE INDEX idx_rag_jobs_document ON rag_processing_jobs(document_id);

-- Evaluation datasets
CREATE TABLE IF NOT EXISTS rag_evaluation_datasets (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    question_count INTEGER DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rag_eval_datasets_org ON rag_evaluation_datasets(organization_id);

-- Evaluation questions
CREATE TABLE IF NOT EXISTS rag_evaluation_questions (
    id BIGSERIAL PRIMARY KEY,
    dataset_id BIGINT NOT NULL REFERENCES rag_evaluation_datasets(id),
    question TEXT NOT NULL,
    expected_answer TEXT,
    expected_sources TEXT[],
    difficulty VARCHAR(20) DEFAULT 'medium',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rag_eval_questions_dataset ON rag_evaluation_questions(dataset_id);

-- Evaluation results
CREATE TABLE IF NOT EXISTS rag_evaluation_results (
    id BIGSERIAL PRIMARY KEY,
    dataset_id BIGINT NOT NULL REFERENCES rag_evaluation_datasets(id),
    question_id BIGINT NOT NULL REFERENCES rag_evaluation_questions(id),
    run_id VARCHAR(100) NOT NULL,
    model VARCHAR(100),
    answer TEXT,
    sources JSONB,
    metrics JSONB,
    latency_ms INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_rag_eval_results_dataset ON rag_evaluation_results(dataset_id);
CREATE INDEX idx_rag_eval_results_run ON rag_evaluation_results(run_id);

-- Document permissions
CREATE TABLE IF NOT EXISTS rag_document_permissions (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES rag_documents(id) ON DELETE CASCADE,
    user_id BIGINT,
    group_id VARCHAR(100),
    permission VARCHAR(20) NOT NULL,
    granted_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(document_id, user_id, permission)
);

CREATE INDEX idx_rag_doc_perms_doc ON rag_document_permissions(document_id);
CREATE INDEX idx_rag_doc_perms_user ON rag_document_permissions(user_id);

-- Collection permissions
CREATE TABLE IF NOT EXISTS rag_collection_permissions (
    id BIGSERIAL PRIMARY KEY,
    collection_id BIGINT NOT NULL REFERENCES rag_collections(id) ON DELETE CASCADE,
    user_id BIGINT,
    group_id VARCHAR(100),
    permission VARCHAR(20) NOT NULL,
    granted_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(collection_id, user_id, permission)
);

CREATE INDEX idx_rag_col_perms_col ON rag_collection_permissions(collection_id);
