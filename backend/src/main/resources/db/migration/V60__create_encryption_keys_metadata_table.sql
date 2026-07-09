-- Create encryption_keys_metadata table for key rotation tracking
CREATE TABLE encryption_keys_metadata (
    id BIGSERIAL PRIMARY KEY,
    key_id VARCHAR(100) NOT NULL UNIQUE,
    algorithm VARCHAR(50) NOT NULL DEFAULT 'AES/GCM/NoPadding',
    key_size INT NOT NULL DEFAULT 256,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    rotated_at TIMESTAMP,
    expires_at TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_encryption_keys_created_by FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Create indexes
CREATE INDEX idx_encryption_keys_status ON encryption_keys_metadata(status);
CREATE INDEX idx_encryption_keys_key_id ON encryption_keys_metadata(key_id);
CREATE INDEX idx_encryption_keys_deleted ON encryption_keys_metadata(deleted);

-- Seed default encryption key metadata
INSERT INTO encryption_keys_metadata (key_id, algorithm, key_size, status)
VALUES ('default-key', 'AES/GCM/NoPadding', 256, 'ACTIVE');
