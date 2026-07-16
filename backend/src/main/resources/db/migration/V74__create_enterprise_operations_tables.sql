-- V74: Create Enterprise Operations tables
-- EPIC 10: Enterprise Operations Platform

-- Feature flags
CREATE TABLE IF NOT EXISTS ent_feature_flags (
    id BIGSERIAL PRIMARY KEY,
    key VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    is_enabled BOOLEAN DEFAULT false,
    flag_type VARCHAR(20) DEFAULT 'global',
    tenant_id BIGINT,
    user_id BIGINT,
    percentage_rollout INTEGER DEFAULT 100,
    scheduled_activation TIMESTAMP,
    scheduled_expiration TIMESTAMP,
    dependencies JSONB DEFAULT '[]',
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ent_flags_key ON ent_feature_flags(key);
CREATE INDEX idx_ent_flags_tenant ON ent_feature_flags(tenant_id);

-- Feature flag audit log
CREATE TABLE IF NOT EXISTS ent_feature_flag_audit (
    id BIGSERIAL PRIMARY KEY,
    flag_id BIGINT NOT NULL REFERENCES ent_feature_flags(id),
    action VARCHAR(50) NOT NULL,
    old_value JSONB,
    new_value JSONB,
    performed_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Licenses
CREATE TABLE IF NOT EXISTS ent_licenses (
    id BIGSERIAL PRIMARY KEY,
    license_key VARCHAR(100) NOT NULL UNIQUE,
    organization_id BIGINT REFERENCES organizations(id),
    license_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'active',
    features JSONB DEFAULT '{}',
    limits JSONB DEFAULT '{}',
    valid_from TIMESTAMP NOT NULL,
    valid_until TIMESTAMP,
    max_seats INTEGER,
    used_seats INTEGER DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ent_licenses_org ON ent_licenses(organization_id);
CREATE INDEX idx_ent_licenses_key ON ent_licenses(license_key);
CREATE INDEX idx_ent_licenses_status ON ent_licenses(status);

-- License types
CREATE TABLE IF NOT EXISTS ent_license_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    features JSONB DEFAULT '{}',
    limits JSONB DEFAULT '{}',
    max_seats INTEGER,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tenant configuration
CREATE TABLE IF NOT EXISTS ent_tenant_config (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    config_key VARCHAR(200) NOT NULL,
    config_value JSONB NOT NULL,
    version INTEGER DEFAULT 1,
    is_sensitive BOOLEAN DEFAULT false,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(organization_id, config_key)
);

CREATE INDEX idx_ent_config_org ON ent_tenant_config(organization_id);

-- Configuration history
CREATE TABLE IF NOT EXISTS ent_config_history (
    id BIGSERIAL PRIMARY KEY,
    config_id BIGINT NOT NULL REFERENCES ent_tenant_config(id),
    old_value JSONB,
    new_value JSONB,
    version INTEGER NOT NULL,
    change_reason TEXT,
    performed_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tenant quotas
CREATE TABLE IF NOT EXISTS ent_tenant_quotas (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    quota_type VARCHAR(100) NOT NULL,
    quota_limit BIGINT NOT NULL,
    quota_used BIGINT DEFAULT 0,
    enforcement VARCHAR(20) DEFAULT 'hard',
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(organization_id, quota_type)
);

CREATE INDEX idx_ent_quotas_org ON ent_tenant_quotas(organization_id);

-- Quota types
INSERT INTO ent_tenant_config (organization_id, config_key, config_value) VALUES
(1, 'quotas.users.max', '{"value": 100}'),
(1, 'quotas.storage.bytes', '{"value": 10737418240}'),
(1, 'quotas.api.calls.per_day', '{"value": 100000}'),
(1, 'quotas.ai.tokens.per_month', '{"value": 1000000}'),
(1, 'quotas.documents.max', '{"value": 10000}');

-- Policies
CREATE TABLE IF NOT EXISTS ent_policies (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT REFERENCES organizations(id),
    policy_type VARCHAR(100) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    rules JSONB NOT NULL DEFAULT '{}',
    is_enabled BOOLEAN DEFAULT true,
    priority INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ent_policies_org ON ent_policies(organization_id);
CREATE INDEX idx_ent_policies_type ON ent_policies(policy_type);

-- Policy types
INSERT INTO ent_policies (policy_type, name, rules, is_enabled) VALUES
('password', 'Default Password Policy', '{"min_length": 8, "require_uppercase": true, "require_lowercase": true, "require_digit": true, "require_special": true, "max_age_days": 90}', true),
('mfa', 'Default MFA Policy', '{"require_for_admin": true, "require_for_all": false, "allowed_methods": ["totp", "sms"]}', true),
('retention', 'Default Retention Policy', {"audit_logs_days": 365, "backups_days": 90, "deleted_entities_days": 30}', true),
('upload', 'Default Upload Policy', '{"max_file_size_mb": 50, "allowed_types": ["pdf", "docx", "pptx", "xlsx", "csv", "txt", "png", "jpg"]}', true);

-- Audit trail (immutable)
CREATE TABLE IF NOT EXISTS ent_audit_trail (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT,
    user_id BIGINT,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100),
    old_values JSONB,
    new_values JSONB,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ent_audit_org ON ent_audit_trail(organization_id);
CREATE INDEX idx_ent_audit_created ON ent_audit_trail(created_at);
CREATE INDEX idx_ent_audit_action ON ent_audit_trail(action);

-- Maintenance mode
CREATE TABLE IF NOT EXISTS ent_maintenance_mode (
    id BIGSERIAL PRIMARY KEY,
    is_enabled BOOLEAN DEFAULT false,
    message TEXT,
    allowed_roles TEXT[] DEFAULT ARRAY['admin'],
    scheduled_start TIMESTAMP,
    scheduled_end TIMESTAMP,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
