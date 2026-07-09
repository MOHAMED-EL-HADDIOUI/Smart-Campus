-- Create secrets_metadata table for tracking secret rotations
CREATE TABLE secrets_metadata (
    id BIGSERIAL PRIMARY KEY,
    secret_name VARCHAR(255) NOT NULL UNIQUE,
    provider VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_rotated_at TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_secrets_metadata_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Create index
CREATE INDEX idx_secrets_metadata_name ON secrets_metadata(secret_name);
CREATE INDEX idx_secrets_metadata_deleted ON secrets_metadata(deleted);
