CREATE TABLE error_budget_records (
    id BIGSERIAL PRIMARY KEY,
    slo_id BIGINT NOT NULL,
    consumed_budget DOUBLE PRECISION NOT NULL,
    remaining_budget DOUBLE PRECISION NOT NULL,
    burn_rate DOUBLE PRECISION,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "window" VARCHAR(20) NOT NULL,
    CONSTRAINT fk_budget_slo FOREIGN KEY (slo_id) REFERENCES service_level_objectives(id)
);

CREATE INDEX idx_budget_slo_id ON error_budget_records(slo_id);
CREATE INDEX idx_budget_recorded_at ON error_budget_records(recorded_at);

CREATE TABLE alert_rules (
    id BIGSERIAL PRIMARY KEY,
    slo_id BIGINT NOT NULL,
    threshold DOUBLE PRECISION NOT NULL,
    alert_type VARCHAR(20) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    last_triggered TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_alert_slo FOREIGN KEY (slo_id) REFERENCES service_level_objectives(id)
);

CREATE INDEX idx_alert_slo_id ON alert_rules(slo_id);
CREATE INDEX idx_alert_enabled ON alert_rules(enabled);
