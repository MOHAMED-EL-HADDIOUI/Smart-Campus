CREATE TABLE service_level_indicators (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    query TEXT NOT NULL,
    source VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE TABLE service_level_objectives (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    target DOUBLE PRECISION NOT NULL,
    "window" VARCHAR(20) NOT NULL,
    indicator_type VARCHAR(50) NOT NULL,
    error_budget DOUBLE PRECISION DEFAULT 100.0,
    sli_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_slo_sli FOREIGN KEY (sli_id) REFERENCES service_level_indicators(id)
);

CREATE INDEX idx_slo_sli_id ON service_level_objectives(sli_id);
CREATE INDEX idx_slo_error_budget ON service_level_objectives(error_budget);
CREATE INDEX idx_sli_source ON service_level_indicators(source);
