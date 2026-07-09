CREATE TABLE streaming_topics (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    partitions INT DEFAULT 4,
    retention_hours INT DEFAULT 168,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE TABLE streaming_events (
    id BIGSERIAL PRIMARY KEY,
    topic VARCHAR(200) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,
    partition_num INT DEFAULT 0,
    offset_num BIGINT DEFAULT 0,
    processed BOOLEAN DEFAULT FALSE,
    processed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_event_topic FOREIGN KEY (topic) REFERENCES streaming_topics(name)
);

CREATE INDEX idx_streaming_events_topic ON streaming_events(topic);
CREATE INDEX idx_streaming_events_type ON streaming_events(event_type);
CREATE INDEX idx_streaming_events_processed ON streaming_events(processed);
CREATE INDEX idx_streaming_events_created ON streaming_events(created_at);

CREATE TABLE data_quality_checks (
    id BIGSERIAL PRIMARY KEY,
    table_name VARCHAR(200) NOT NULL,
    check_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    details JSONB,
    executed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_quality_checks_table ON data_quality_checks(table_name);
CREATE INDEX idx_quality_checks_status ON data_quality_checks(status);
CREATE INDEX idx_quality_checks_executed ON data_quality_checks(executed_at);
