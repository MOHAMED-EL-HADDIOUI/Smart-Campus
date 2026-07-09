-- Token blacklist table for revoked access tokens
CREATE TABLE token_blacklist (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(512) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_token_blacklist_token ON token_blacklist (token);
CREATE INDEX idx_token_blacklist_expires ON token_blacklist (expires_at);
