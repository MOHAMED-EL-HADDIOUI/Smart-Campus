CREATE TABLE plugin_versions (
    id BIGSERIAL PRIMARY KEY,
    plugin_id BIGINT NOT NULL,
    version VARCHAR(50) NOT NULL,
    changelog TEXT,
    download_url VARCHAR(500),
    published_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version_row BIGINT DEFAULT 0,
    CONSTRAINT fk_plugin_version_plugin FOREIGN KEY (plugin_id) REFERENCES plugins(id),
    CONSTRAINT uk_plugin_version UNIQUE (plugin_id, version)
);

CREATE INDEX idx_plugin_versions_plugin_id ON plugin_versions(plugin_id);
CREATE INDEX idx_plugin_versions_published_at ON plugin_versions(published_at DESC);
