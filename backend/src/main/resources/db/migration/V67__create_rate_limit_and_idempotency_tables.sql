-- Rate limiting table for distributed rate limiting
CREATE TABLE rate_limit_requests (
    id BIGSERIAL PRIMARY KEY,
    client_key VARCHAR(255) NOT NULL,
    window_start BIGINT NOT NULL,
    request_count INT NOT NULL DEFAULT 0,
    created_at BIGINT NOT NULL,
    expires_at BIGINT NOT NULL
);

CREATE INDEX idx_rate_limit_key_window ON rate_limit_requests (client_key, window_start);

-- Idempotency keys table for POST endpoint idempotency
CREATE TABLE idempotency_keys (
    id BIGSERIAL PRIMARY KEY,
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    request_method VARCHAR(10) NOT NULL,
    request_uri VARCHAR(500) NOT NULL,
    response_status INT,
    response_body TEXT,
    response_headers TEXT,
    created_at BIGINT NOT NULL,
    expires_at BIGINT NOT NULL
);

CREATE UNIQUE INDEX idx_idempotency_key ON idempotency_keys (idempotency_key);
