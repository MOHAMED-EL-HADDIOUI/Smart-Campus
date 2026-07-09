-- Create federated_identities table for SSO
CREATE TABLE federated_identities (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    provider_id BIGINT NOT NULL,
    external_id VARCHAR(255) NOT NULL,
    attributes JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_federated_identity_provider FOREIGN KEY (provider_id) REFERENCES identity_providers(id),
    CONSTRAINT fk_federated_identity_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_provider_external_id UNIQUE (provider_id, external_id)
);

-- Create indexes
CREATE INDEX idx_federated_identities_user_id ON federated_identities(user_id);
CREATE INDEX idx_federated_identities_provider_id ON federated_identities(provider_id);
CREATE INDEX idx_federated_identities_deleted ON federated_identities(deleted);
