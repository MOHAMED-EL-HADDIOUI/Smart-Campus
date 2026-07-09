CREATE TABLE plugin_installations (
    id BIGSERIAL PRIMARY KEY,
    plugin_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    installed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    enabled BOOLEAN DEFAULT TRUE,
    config TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version_row BIGINT DEFAULT 0,
    CONSTRAINT fk_plugin_installation_plugin FOREIGN KEY (plugin_id) REFERENCES plugins(id),
    CONSTRAINT fk_plugin_installation_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT uk_plugin_tenant_installation UNIQUE (plugin_id, tenant_id)
);

CREATE INDEX idx_plugin_installations_plugin_id ON plugin_installations(plugin_id);
CREATE INDEX idx_plugin_installations_tenant_id ON plugin_installations(tenant_id);
CREATE INDEX idx_plugin_installations_enabled ON plugin_installations(enabled);
