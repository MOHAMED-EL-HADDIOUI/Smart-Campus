-- V75: Create Marketplace tables
-- EPIC 7: Marketplace & Developer Platform

-- Plugin catalog
CREATE TABLE IF NOT EXISTS mkt_plugins (
    id BIGSERIAL PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    short_description VARCHAR(500),
    developer_id BIGINT,
    category VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL DEFAULT 'plugin',
    version VARCHAR(50) NOT NULL,
    min_platform_version VARCHAR(50),
    max_platform_version VARCHAR(50),
    manifest JSONB NOT NULL DEFAULT '{}',
    permissions JSONB DEFAULT '[]',
    pricing_model VARCHAR(20) DEFAULT 'free',
    price_monthly DECIMAL(10,2),
    price_yearly DECIMAL(10,2),
    icon_url VARCHAR(500),
    screenshots JSONB DEFAULT '[]',
    documentation_url VARCHAR(500),
    source_url VARCHAR(500),
    license_type VARCHAR(50) DEFAULT 'proprietary',
    status VARCHAR(20) DEFAULT 'draft',
    is_featured BOOLEAN DEFAULT false,
    is_verified BOOLEAN DEFAULT false,
    install_count INTEGER DEFAULT 0,
    rating_avg DECIMAL(3,2) DEFAULT 0,
    rating_count INTEGER DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT false
);

CREATE INDEX idx_mkt_plugins_slug ON mkt_plugins(slug);
CREATE INDEX idx_mkt_plugins_category ON mkt_plugins(category);
CREATE INDEX idx_mkt_plugins_status ON mkt_plugins(status);
CREATE INDEX idx_mkt_plugins_developer ON mkt_plugins(developer_id);

-- Plugin versions
CREATE TABLE IF NOT EXISTS mkt_plugin_versions (
    id BIGSERIAL PRIMARY KEY,
    plugin_id BIGINT NOT NULL REFERENCES mkt_plugins(id),
    version VARCHAR(50) NOT NULL,
    changelog TEXT,
    manifest JSONB NOT NULL DEFAULT '{}',
    download_url VARCHAR(1000),
    file_size BIGINT,
    checksum VARCHAR(100),
    min_platform_version VARCHAR(50),
    max_platform_version VARCHAR(50),
    is_latest BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(plugin_id, version)
);

CREATE INDEX idx_mkt_versions_plugin ON mkt_plugin_versions(plugin_id);

-- Plugin installations
CREATE TABLE IF NOT EXISTS mkt_installations (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    plugin_id BIGINT NOT NULL REFERENCES mkt_plugins(id),
    version_id BIGINT REFERENCES mkt_plugin_versions(id),
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    installed_at TIMESTAMP,
    updated_at TIMESTAMP,
    uninstalled_at TIMESTAMP,
    config JSONB DEFAULT '{}',
    license_key VARCHAR(100),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(organization_id, plugin_id)
);

CREATE INDEX idx_mkt_install_org ON mkt_installations(organization_id);
CREATE INDEX idx_mkt_install_plugin ON mkt_installations(plugin_id);
CREATE INDEX idx_mkt_install_status ON mkt_installations(status);

-- Plugin reviews
CREATE TABLE IF NOT EXISTS mkt_reviews (
    id BIGSERIAL PRIMARY KEY,
    plugin_id BIGINT NOT NULL REFERENCES mkt_plugins(id),
    organization_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    title VARCHAR(200),
    content TEXT,
    version_reviewed VARCHAR(50),
    is_verified_purchase BOOLEAN DEFAULT false,
    helpful_count INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(plugin_id, organization_id)
);

CREATE INDEX idx_mkt_reviews_plugin ON mkt_reviews(plugin_id);
CREATE INDEX idx_mkt_reviews_rating ON mkt_reviews(rating);

-- Plugin purchases
CREATE TABLE IF NOT EXISTS mkt_purchases (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    plugin_id BIGINT NOT NULL REFERENCES mkt_plugins(id),
    purchase_type VARCHAR(20) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    invoice_id BIGINT,
    stripe_payment_id VARCHAR(100),
    license_key VARCHAR(100),
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_mkt_purchases_org ON mkt_purchases(organization_id);
CREATE INDEX idx_mkt_purchases_plugin ON mkt_purchases(plugin_id);
CREATE INDEX idx_mkt_purchases_status ON mkt_purchases(status);

-- Developer accounts
CREATE TABLE IF NOT EXISTS mkt_developers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    organization_id BIGINT,
    display_name VARCHAR(200) NOT NULL,
    email VARCHAR(200) NOT NULL,
    bio TEXT,
    website VARCHAR(500),
    avatar_url VARCHAR(500),
    is_verified BOOLEAN DEFAULT false,
    is_organization BOOLEAN DEFAULT false,
    total_earnings DECIMAL(10,2) DEFAULT 0,
    total_installs INTEGER DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_mkt_developers_user ON mkt_developers(user_id);

-- Plugin categories
CREATE TABLE IF NOT EXISTS mkt_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icon VARCHAR(100),
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default categories
INSERT INTO mkt_categories (name, slug, description, icon, sort_order) VALUES
('Analytics', 'analytics', 'Data analysis and reporting tools', 'chart-bar', 1),
('Communication', 'communication', 'Email, messaging, and notification tools', 'chat', 2),
('Content', 'content', 'Document and content management', 'file-text', 3),
('Integration', 'integration', 'Third-party service integrations', 'link', 4),
('Productivity', 'productivity', 'Workflow and productivity tools', 'zap', 5),
('Security', 'security', 'Security and compliance tools', 'shield', 6),
('Theme', 'theme', 'UI themes and customization', 'palette', 7),
('AI', 'ai', 'AI and machine learning extensions', 'cpu', 8),
('Other', 'other', 'Other categories', 'grid', 9);

-- Plugin analytics
CREATE TABLE IF NOT EXISTS mkt_plugin_analytics (
    id BIGSERIAL PRIMARY KEY,
    plugin_id BIGINT NOT NULL REFERENCES mkt_plugins(id),
    metric_type VARCHAR(50) NOT NULL,
    metric_value BIGINT NOT NULL DEFAULT 0,
    recorded_date DATE NOT NULL,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(plugin_id, metric_type, recorded_date)
);

CREATE INDEX idx_mkt_analytics_plugin ON mkt_plugin_analytics(plugin_id);
CREATE INDEX idx_mkt_analytics_date ON mkt_plugin_analytics(recorded_date);
