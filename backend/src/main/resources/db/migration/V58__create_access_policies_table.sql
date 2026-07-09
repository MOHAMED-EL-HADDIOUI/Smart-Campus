-- Create access_policies table for ABAC
CREATE TABLE access_policies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(500),
    conditions JSONB NOT NULL,
    effect VARCHAR(10) NOT NULL DEFAULT 'ALLOW',
    priority INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

-- Create indexes
CREATE INDEX idx_access_policies_priority ON access_policies(priority DESC);
CREATE INDEX idx_access_policies_effect ON access_policies(effect);
CREATE INDEX idx_access_policies_deleted ON access_policies(deleted);
