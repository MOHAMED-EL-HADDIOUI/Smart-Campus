CREATE TABLE integration_webhooks (
    id BIGSERIAL PRIMARY KEY,
    integration_id BIGINT NOT NULL,
    url VARCHAR(500) NOT NULL,
    secret VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_webhook_integration FOREIGN KEY (integration_id) REFERENCES integrations(id)
);

CREATE INDEX idx_webhooks_integration_id ON integration_webhooks(integration_id);
