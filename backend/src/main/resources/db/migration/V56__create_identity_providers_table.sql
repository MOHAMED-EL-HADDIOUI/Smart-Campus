-- Create identity_providers table for Enterprise IAM
CREATE TABLE identity_providers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type VARCHAR(20) NOT NULL,
    config JSONB,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

-- Create index for status filtering
CREATE INDEX idx_identity_providers_status ON identity_providers(status);
CREATE INDEX idx_identity_providers_type ON identity_providers(type);
CREATE INDEX idx_identity_providers_deleted ON identity_providers(deleted);
