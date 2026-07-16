-- V73: Create Production Operations tables
-- EPIC 9: Production Operations Platform

-- Incidents table
CREATE TABLE IF NOT EXISTS ops_incidents (
    id BIGSERIAL PRIMARY KEY,
    incident_number VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    severity VARCHAR(20) NOT NULL DEFAULT 'medium',
    status VARCHAR(20) NOT NULL DEFAULT 'open',
    source VARCHAR(100),
    service VARCHAR(100),
    environment VARCHAR(20) DEFAULT 'production',
    impact_description TEXT,
    root_cause TEXT,
    resolution TEXT,
    detected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    acknowledged_at TIMESTAMP,
    mitigated_at TIMESTAMP,
    resolved_at TIMESTAMP,
    sla_breach_at TIMESTAMP,
    assigned_to BIGINT,
    responders BIGINT[],
    postmortem_id BIGINT,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_incidents_status ON ops_incidents(status);
CREATE INDEX idx_ops_incidents_severity ON ops_incidents(severity);
CREATE INDEX idx_ops_incidents_service ON ops_incidents(service);
CREATE INDEX idx_ops_incidents_detected ON ops_incidents(detected_at);

-- Incident timeline
CREATE TABLE IF NOT EXISTS ops_incident_timeline (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES ops_incidents(id) ON DELETE CASCADE,
    event_type VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    actor_id BIGINT,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_timeline_incident ON ops_incident_timeline(incident_id);

-- Alert rules
CREATE TABLE IF NOT EXISTS ops_alert_rules (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    service VARCHAR(100),
    metric VARCHAR(200) NOT NULL,
    condition VARCHAR(50) NOT NULL,
    threshold DOUBLE PRECISION NOT NULL,
    duration_seconds INTEGER DEFAULT 0,
    severity VARCHAR(20) NOT NULL DEFAULT 'warning',
    enabled BOOLEAN DEFAULT true,
    notification_channels TEXT[] DEFAULT ARRAY['email'],
    escalation_policy_id BIGINT,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_alerts_service ON ops_alert_rules(service);
CREATE INDEX idx_ops_alerts_enabled ON ops_alert_rules(enabled);

-- Alert history
CREATE TABLE IF NOT EXISTS ops_alert_history (
    id BIGSERIAL PRIMARY KEY,
    rule_id BIGINT NOT NULL REFERENCES ops_alert_rules(id),
    status VARCHAR(20) NOT NULL,
    triggered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,
    value DOUBLE PRECISION,
    message TEXT,
    incident_id BIGINT REFERENCES ops_incidents(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_alert_history_rule ON ops_alert_history(rule_id);
CREATE INDEX idx_ops_alert_history_triggered ON ops_alert_history(triggered_at);

-- Backup records
CREATE TABLE IF NOT EXISTS ops_backups (
    id BIGSERIAL PRIMARY KEY,
    backup_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    size_bytes BIGINT,
    storage_path VARCHAR(1000),
    checksum VARCHAR(100),
    retention_days INTEGER DEFAULT 30,
    is_verified BOOLEAN DEFAULT false,
    verified_at TIMESTAMP,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_backups_type ON ops_backups(backup_type);
CREATE INDEX idx_ops_backups_status ON ops_backups(status);

-- Background jobs
CREATE TABLE IF NOT EXISTS ops_background_jobs (
    id BIGSERIAL PRIMARY KEY,
    job_type VARCHAR(100) NOT NULL,
    job_name VARCHAR(200) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    priority INTEGER DEFAULT 0,
    payload JSONB DEFAULT '{}',
    result JSONB,
    error_message TEXT,
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,
    scheduled_at TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    worker_id VARCHAR(100),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_jobs_status ON ops_background_jobs(status);
CREATE INDEX idx_ops_jobs_type ON ops_background_jobs(job_type);
CREATE INDEX idx_ops_jobs_scheduled ON ops_background_jobs(scheduled_at);

-- Operational metrics (time series)
CREATE TABLE IF NOT EXISTS ops_metrics (
    id BIGSERIAL PRIMARY KEY,
    metric_name VARCHAR(200) NOT NULL,
    metric_value DOUBLE PRECISION NOT NULL,
    labels JSONB DEFAULT '{}',
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_metrics_name ON ops_metrics(metric_name);
CREATE INDEX idx_ops_metrics_recorded ON ops_metrics(recorded_at);

-- Capacity forecasts
CREATE TABLE IF NOT EXISTS ops_capacity_forecasts (
    id BIGSERIAL PRIMARY KEY,
    resource_type VARCHAR(100) NOT NULL,
    current_value DOUBLE PRECISION NOT NULL,
    predicted_value DOUBLE PRECISION NOT NULL,
    prediction_date DATE NOT NULL,
    confidence_level DOUBLE PRECISION DEFAULT 0.9,
    recommendation TEXT,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_capacity_type ON ops_capacity_forecasts(resource_type);
CREATE INDEX idx_ops_capacity_date ON ops_capacity_forecasts(prediction_date);

-- Runbooks
CREATE TABLE IF NOT EXISTS ops_runbooks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    slug VARCHAR(200) NOT NULL UNIQUE,
    description TEXT,
    severity VARCHAR(20),
    service VARCHAR(100),
    steps JSONB NOT NULL DEFAULT '[]',
    prerequisites TEXT,
    verification_steps TEXT,
    rollback_steps TEXT,
    last_tested_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ops_runbooks_slug ON ops_runbooks(slug);
CREATE INDEX idx_ops_runbooks_service ON ops_runbooks(service);

-- Postmortems
CREATE TABLE IF NOT EXISTS ops_postmortems (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT REFERENCES ops_incidents(id),
    title VARCHAR(500) NOT NULL,
    summary TEXT NOT NULL,
    root_cause TEXT NOT NULL,
    impact_summary TEXT,
    timeline JSONB DEFAULT '[]',
    action_items JSONB DEFAULT '[]',
    status VARCHAR(20) DEFAULT 'draft',
    author_id BIGINT,
    reviewed_by BIGINT,
    published_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- System status page
CREATE TABLE IF NOT EXISTS ops_status_components (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) DEFAULT 'operational',
    group_name VARCHAR(100) DEFAULT 'Core Services',
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default status components
INSERT INTO ops_status_components (name, description, status, group_name, sort_order) VALUES
('API', 'REST API service', 'operational', 'Core Services', 1),
('Web Application', 'Customer portal', 'operational', 'Core Services', 2),
('Mobile Backend', 'Mobile API services', 'operational', 'Core Services', 3),
('AI Services', 'AI copilot and RAG', 'operational', 'Intelligence', 4),
('Database', 'PostgreSQL database', 'operational', 'Infrastructure', 5),
('Cache', 'Redis cache', 'operational', 'Infrastructure', 6),
('Search', 'Search services', 'operational', 'Infrastructure', 7),
('File Storage', 'Document storage', 'operational', 'Infrastructure', 8),
('Email Service', 'Email delivery', 'operational', 'External', 9),
('Payment Processing', 'Stripe integration', 'operational', 'External', 10);
