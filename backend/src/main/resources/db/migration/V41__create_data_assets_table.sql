CREATE TABLE data_assets (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL,
    schema_json TEXT,
    owner VARCHAR(100),
    tags VARCHAR(500),
    classification VARCHAR(20) DEFAULT 'INTERNAL',
    source_system VARCHAR(100),
    row_count BIGINT DEFAULT 0,
    last_refreshed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_data_assets_type ON data_assets(type);
CREATE INDEX idx_data_assets_classification ON data_assets(classification);
CREATE INDEX idx_data_assets_owner ON data_assets(owner);
CREATE INDEX idx_data_assets_name ON data_assets(name);
