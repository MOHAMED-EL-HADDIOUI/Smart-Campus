-- Additional composite indexes for automation platform performance
CREATE INDEX idx_workflow_execution_status_created ON workflow_executions(status, created_at DESC);
CREATE INDEX idx_workflow_status_name ON workflows(status, name);
CREATE INDEX idx_rule_enabled_priority ON business_rules(enabled, priority DESC);
