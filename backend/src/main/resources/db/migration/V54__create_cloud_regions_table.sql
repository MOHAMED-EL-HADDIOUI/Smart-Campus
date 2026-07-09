CREATE TABLE cloud_regions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    provider VARCHAR(20) NOT NULL,
    endpoint VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    is_primary BOOLEAN DEFAULT FALSE,
    location VARCHAR(100),
    avg_latency_ms DOUBLE PRECISION,
    capacity_percentage DOUBLE PRECISION DEFAULT 0.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE UNIQUE INDEX idx_cloud_regions_name ON cloud_regions(name) WHERE deleted = false;
CREATE INDEX idx_cloud_regions_provider ON cloud_regions(provider);
CREATE INDEX idx_cloud_regions_status ON cloud_regions(status);
CREATE INDEX idx_cloud_regions_is_primary ON cloud_regions(is_primary) WHERE is_primary = true;
