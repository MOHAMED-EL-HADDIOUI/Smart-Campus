CREATE TABLE cloud_deployments (
    id BIGSERIAL PRIMARY KEY,
    service_name VARCHAR(200) NOT NULL,
    provider VARCHAR(20) NOT NULL,
    service_version VARCHAR(50) NOT NULL,
    deployment_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    region_id BIGINT,
    config JSONB,
    deployed_by VARCHAR(100),
    deployed_at TIMESTAMP,
    rolled_back_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_deployment_region FOREIGN KEY (region_id) REFERENCES cloud_regions(id)
);

CREATE INDEX idx_cloud_deployments_service ON cloud_deployments(service_name);
CREATE INDEX idx_cloud_deployments_provider ON cloud_deployments(provider);
CREATE INDEX idx_cloud_deployments_status ON cloud_deployments(status);
CREATE INDEX idx_cloud_deployments_region ON cloud_deployments(region_id);
CREATE INDEX idx_cloud_deployments_deployed_at ON cloud_deployments(deployed_at);

CREATE TABLE cloud_backup_records (
    id BIGSERIAL PRIMARY KEY,
    service_name VARCHAR(200) NOT NULL,
    provider VARCHAR(20) NOT NULL,
    strategy VARCHAR(20) NOT NULL,
    backup_id VARCHAR(100) NOT NULL,
    region_id BIGINT,
    size_bytes BIGINT,
    checksum VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_backup_region FOREIGN KEY (region_id) REFERENCES cloud_regions(id)
);

CREATE INDEX idx_cloud_backup_service ON cloud_backup_records(service_name);
CREATE INDEX idx_cloud_backup_provider ON cloud_backup_records(provider);
CREATE INDEX idx_cloud_backup_status ON cloud_backup_records(status);
CREATE INDEX idx_cloud_backup_completed_at ON cloud_backup_records(completed_at);
