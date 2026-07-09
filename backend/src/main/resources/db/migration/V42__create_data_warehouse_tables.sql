CREATE TABLE etl_jobs (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(200) NOT NULL,
    source_table VARCHAR(200) NOT NULL,
    target_table VARCHAR(200) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    cron_expression VARCHAR(50),
    last_run_at TIMESTAMP,
    last_run_status VARCHAR(20),
    total_runs BIGINT DEFAULT 0,
    successful_runs BIGINT DEFAULT 0,
    failed_runs BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_etl_jobs_name ON etl_jobs(job_name);
CREATE INDEX idx_etl_jobs_status ON etl_jobs(status);

CREATE TABLE etl_job_runs (
    id BIGSERIAL PRIMARY KEY,
    job_id BIGINT NOT NULL,
    pipeline VARCHAR(200) NOT NULL,
    status VARCHAR(20) NOT NULL,
    started_at TIMESTAMP NOT NULL,
    completed_at TIMESTAMP,
    stages JSONB,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_etl_run_job FOREIGN KEY (job_id) REFERENCES etl_jobs(id)
);

CREATE INDEX idx_etl_job_runs_job ON etl_job_runs(job_id);
CREATE INDEX idx_etl_job_runs_status ON etl_job_runs(status);
CREATE INDEX idx_etl_job_runs_started ON etl_job_runs(started_at);
