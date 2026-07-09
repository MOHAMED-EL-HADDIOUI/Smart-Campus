# SmartCampus Operations Guide

Comprehensive operations guide for SmartCampus Enterprise v2.0.

**Version:** 2.0  
**Last Updated:** July 2026  
**Audience:** Operations Engineers, SRE, DevOps

---

## Table of Contents

1. [Monitoring](#1-monitoring)
2. [Logging](#2-logging)
3. [Alerting](#3-alerting)
4. [Backup Procedures](#4-backup-procedures)
5. [Disaster Recovery](#5-disaster-recovery)
6. [Performance Tuning](#6-performance-tuning)

---

## 1. Monitoring

### 1.1 Monitoring Stack

| Component | Tool | Purpose | Port |
|-----------|------|---------|------|
| **Metrics Collection** | Prometheus | Scrape and store metrics | 9090 |
| **Visualization** | Grafana | Dashboards and alerts | 3001 |
| **Log Aggregation** | ELK Stack | Centralized logging | 5601 |
| **APM** | Jaeger | Distributed tracing | 16686 |
| **Health Checks** | Spring Actuator | Application health | 8080 |

### 1.2 Key Metrics

#### Application Metrics

| Metric | Type | Warning | Critical | Description |
|--------|------|---------|----------|-------------|
| `http_server_requests_seconds` | Histogram | p95 > 1s | p95 > 5s | Request latency |
| `http_server_requests_seconds_count` | Counter | > 1000/s | > 5000/s | Request rate |
| `http_server_requests_seconds_count{status="5xx"}` | Counter | > 1% | > 5% | Error rate |
| `jvm_memory_used_bytes` | Gauge | > 80% | > 90% | JVM heap usage |
| `jvm_gc_pause_seconds` | Summary | > 100ms | > 500ms | GC pause time |
| `hikaricp_connections_active` | Gauge | > 15 | > 18 | Active DB connections |

#### Database Metrics

| Metric | Type | Warning | Critical | Description |
|--------|------|---------|----------|-------------|
| `pg_stat_activity_count` | Gauge | > 80 | > 95 | Active connections |
| `pg_stat_database_blks_hit` | Gauge | < 95% | < 90% | Cache hit ratio |
| `pg_stat_database_xact_commit` | Counter | - | - | Transactions/sec |
| `pg_stat_database_deadlocks` | Counter | > 0 | > 10/min | Deadlocks |

#### Infrastructure Metrics

| Metric | Type | Warning | Critical | Description |
|--------|------|---------|----------|-------------|
| `node_cpu_seconds_total` | Counter | > 70% | > 90% | CPU usage |
| `node_memory_MemAvailable_bytes` | Gauge | < 20% | < 10% | Available memory |
| `node_filesystem_avail_bytes` | Gauge | < 20% | < 10% | Disk space |
| `node_network_receive_bytes_total` | Counter | > 80% | > 95% | Network bandwidth |

### 1.3 Prometheus Configuration

```yaml
# prometheus.yml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

scrape_configs:
  - job_name: 'smartcampus-backend'
    metrics_path: '/api/actuator/prometheus'
    static_configs:
      - targets: ['backend:8080']
        labels:
          environment: 'production'
          service: 'backend'

  - job_name: 'smartcampus-frontend'
    static_configs:
      - targets: ['frontend:80']
        labels:
          environment: 'production'
          service: 'frontend'

  - job_name: 'postgres-exporter'
    static_configs:
      - targets: ['postgres-exporter:9187']
        labels:
          environment: 'production'
          service: 'database'

  - job_name: 'redis-exporter'
    static_configs:
      - targets: ['redis-exporter:9121']
        labels:
          environment: 'production'
          service: 'cache'

  - job_name: 'nginx-exporter'
    static_configs:
      - targets: ['nginx-exporter:9113']
        labels:
          environment: 'production'
          service: 'nginx'

alerting:
  alertmanagers:
    - static_configs:
        - targets:
          - 'alertmanager:9093'

rule_files:
  - 'alert_rules.yml'
```

### 1.4 Grafana Dashboards

#### Backend Dashboard

Import dashboard ID: `12345` (SmartCampus Backend)

**Panels:**
- Request Rate (req/s)
- Response Time (p50, p95, p99)
- Error Rate (%)
- JVM Memory Usage
- GC Activity
- Active Threads
- Database Connections

#### Database Dashboard

Import dashboard ID: `12346` (SmartCampus Database)

**Panels:**
- Connection Pool Status
- Query Duration
- Cache Hit Ratio
- Transaction Rate
- Lock Contention
- Replication Lag

#### Infrastructure Dashboard

Import dashboard ID: `12347` (SmartCampus Infrastructure)

**Panels:**
- CPU Usage
- Memory Usage
- Disk I/O
- Network I/O
- Container Status
- Pod Restarts

### 1.5 Health Check Endpoints

| Endpoint | Description | Expected Response |
|----------|-------------|-------------------|
| `GET /api/actuator/health` | Application health | `{"status": "UP"}` |
| `GET /api/actuator/health/db` | Database health | `{"status": "UP"}` |
| `GET /api/actuator/health/redis` | Cache health | `{"status": "UP"}` |
| `GET /api/actuator/info` | Application info | Version, build info |
| `GET /api/actuator/metrics` | Metrics endpoint | All metrics |
| `GET /api/actuator/prometheus` | Prometheus metrics | Prometheus format |

---

## 2. Logging

### 2.1 Logging Architecture

```
┌──────────────┐    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  Application │───▶│   Log Shipper│───▶│   Log Store  │───▶│   Log UI     │
│  (Logs)      │    │  (Filebeat)  │    │ (Elasticsearch│   │  (Kibana)    │
│              │    │              │    │              │    │              │
└──────────────┘    └──────────────┘    └──────────────┘    └──────────────┘
```

### 2.2 Log Levels

| Level | Description | When to Use |
|-------|-------------|-------------|
| `ERROR` | System errors | Failures requiring immediate attention |
| `WARN` | Potential issues | Problems that don't stop execution |
| `INFO` | General information | Normal operations, important events |
| `DEBUG` | Debug information | Development troubleshooting |
| `TRACE` | Detailed trace | Extremely detailed debugging |

### 2.3 Log Configuration

#### Backend (logback-spring.xml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>/var/log/smartcampus/application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>/var/log/smartcampus/application.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
            <totalSizeCap>1GB</totalSizeCap>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <appender name="JSON" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <includeMdcKeyName>correlationId</includeMdcKeyName>
            <includeMdcKeyName>userId</includeMdcKeyName>
        </encoder>
    </appender>

    <logger name="fr.smartcampus" level="INFO" />
    <logger name="org.springframework.security" level="WARN" />
    <logger name="org.hibernate" level="WARN" />

    <root level="INFO">
        <appender-ref ref="CONSOLE" />
        <appender-ref ref="FILE" />
    </root>
</configuration>
```

### 2.4 Structured Logging

Use structured logging for better searchability:

```java
// Bad: Unstructured
log.info("User {} logged in from {}", username, ipAddress);

// Good: Structured
log.info("User login", 
    structuredArg("userId", userId),
    structuredArg("ipAddress", ipAddress),
    structuredArg("userAgent", userAgent));
```

### 2.5 Correlation IDs

Every request gets a unique correlation ID for tracing:

```java
@Component
public class CorrelationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) {
        String correlationId = request.getHeader("X-Correlation-ID");
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }
        
        MDC.put("correlationId", correlationId);
        response.setHeader("X-Correlation-ID", correlationId);
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}
```

### 2.6 Log Retention

| Log Type | Retention | Storage | Archive |
|----------|-----------|---------|---------|
| Application Logs | 30 days | Hot (SSD) | Cold (S3) |
| Access Logs | 90 days | Hot (SSD) | Cold (S3) |
| Audit Logs | 1 year | Hot (SSD) | Cold (S3) |
| Error Logs | 1 year | Hot (SSD) | Cold (S3) |

### 2.7 Log Analysis Queries

#### Find Errors

```sql
SELECT timestamp, level, message, stack_trace
FROM application_logs
WHERE level = 'ERROR'
AND timestamp > NOW() - INTERVAL '24 hours'
ORDER BY timestamp DESC;
```

#### Find Slow Requests

```sql
SELECT timestamp, correlation_id, duration_ms, endpoint
FROM access_logs
WHERE duration_ms > 1000
AND timestamp > NOW() - INTERVAL '1 hour'
ORDER BY duration_ms DESC;
```

#### Find Failed Logins

```sql
SELECT timestamp, username, ip_address, user_agent
FROM security_logs
WHERE event_type = 'LOGIN_FAILED'
AND timestamp > NOW() - INTERVAL '24 hours'
ORDER BY timestamp DESC;
```

---

## 3. Alerting

### 3.1 Alert Rules

#### Application Alerts

```yaml
# alert_rules.yml
groups:
  - name: application
    rules:
      - alert: HighErrorRate
        expr: rate(http_server_requests_seconds_count{status=~"5.."}[5m]) > 0.05
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "High error rate detected"
          description: "Error rate is {{ $value }}% (threshold: 5%)"

      - alert: HighLatency
        expr: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) > 2
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High latency detected"
          description: "p95 latency is {{ $value }}s (threshold: 2s)"

      - alert: LowCacheHitRate
        expr: rate(cache_gets_total{result="miss"}[5m]) / rate(cache_gets_total[5m]) > 0.3
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "Low cache hit rate"
          description: "Cache miss rate is {{ $value }}% (threshold: 30%)"
```

#### Database Alerts

```yaml
  - name: database
    rules:
      - alert: DatabaseDown
        expr: up{job="postgres-exporter"} == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Database is down"

      - alert: HighConnectionCount
        expr: pg_stat_activity_count > 80
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High database connection count"
          description: "Active connections: {{ $value }}"

      - alert: SlowQueries
        expr: pg_stat_activity_max_tx_duration{state="active"} > 300
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "Slow queries detected"
          description: "Query running for {{ $value }} seconds"

      - alert: Deadlocks
        expr: increase(pg_stat_database_deadlocks[5m]) > 0
        labels:
          severity: critical
        annotations:
          summary: "Database deadlock detected"
```

#### Infrastructure Alerts

```yaml
  - name: infrastructure
    rules:
      - alert: HighCPUUsage
        expr: 100 - (avg by(instance) (irate(node_cpu_seconds_total{mode="idle"}[5m])) * 100) > 80
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "High CPU usage"
          description: "CPU usage is {{ $value }}%"

      - alert: HighMemoryUsage
        expr: (1 - node_memory_MemAvailable_bytes / node_memory_MemTotal_bytes) * 100 > 85
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "High memory usage"
          description: "Memory usage is {{ $value }}%"

      - alert: DiskSpaceLow
        expr: (1 - node_filesystem_avail_bytes / node_filesystem_size_bytes) * 100 > 85
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "Disk space low"
          description: "Disk usage is {{ $value }}%"

      - alert: ContainerRestarting
        expr: increase(kube_pod_container_status_restarts_total[1h]) > 3
        labels:
          severity: warning
        annotations:
          summary: "Container is restarting frequently"
          description: "Pod {{ $labels.pod }} restarted {{ $value }} times"
```

### 3.2 Alertmanager Configuration

```yaml
# alertmanager.yml
global:
  smtp_smarthost: 'smtp.gmail.com:587'
  smtp_from: 'alerts@smartcampus.edu'
  smtp_auth_username: 'alerts@smartcampus.edu'
  smtp_auth_password: '<password>'

route:
  group_by: ['alertname', 'severity']
  group_wait: 10s
  group_interval: 10s
  repeat_interval: 1h
  receiver: 'web.hook'

receivers:
  - name: 'web.hook'
    email_configs:
      - to: 'ops-team@smartcampus.edu'
        send_resolved: true
    webhook_configs:
      - url: 'http://slack-webhook:9095/'
        send_resolved: true

inhibit_rules:
  - source_match:
      severity: 'critical'
    target_match:
      severity: 'warning'
    equal: ['alertname', 'instance']
```

### 3.3 Notification Channels

| Channel | Use Case | Configuration |
|---------|----------|---------------|
| Email | Non-urgent alerts | SMTP configuration |
| Slack | Real-time alerts | Webhook URL |
| PagerDuty | Critical alerts | API key |
| SMS | Emergency alerts | Twilio/SNS |

### 3.4 Escalation Policy

| Severity | Response Time | Escalation |
|----------|---------------|------------|
| **Critical** | 15 minutes | Immediate page to on-call |
| **Warning** | 1 hour | Email to team |
| **Info** | Next business day | Logged only |

---

## 4. Backup Procedures

### 4.1 Backup Strategy

| Backup Type | Frequency | Retention | Storage | Purpose |
|-------------|-----------|-----------|---------|---------|
| **Full Database** | Daily 2:00 AM | 30 days | S3 + Local | Complete restore |
| **Incremental** | Every 6 hours | 7 days | S3 | Point-in-time |
| **WAL Archives** | Continuous | 7 days | S3 | PITR |
| **Application Config** | Weekly | 90 days | S3 | Config restore |
| **User Data Export** | Weekly | 90 days | S3 | Data portability |

### 4.2 Automated Backup Script

Create `scripts/backup.sh`:

```bash
#!/bin/bash
set -euo pipefail

# Configuration
BACKUP_DIR="./backups"
S3_BUCKET="s3://smartcampus-backups"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/smartcampus_${TIMESTAMP}.sql.gz"
RETENTION_DAYS=30

# Create backup directory
mkdir -p "$BACKUP_DIR"

echo "[$(date)] Starting backup..."

# Full database backup
docker compose exec -T postgres pg_dump \
  -U postgres \
  --format=custom \
  --compress=9 \
  --verbose \
  smartcampus 2>/dev/null | gzip > "$BACKUP_FILE"

# Verify backup
if [ -f "$BACKUP_FILE" ] && [ -s "$BACKUP_FILE" ]; then
    echo "[$(date)] Backup successful: $BACKUP_FILE"
    echo "[$(date)] Size: $(du -h "$BACKUP_FILE" | cut -f1)"
    
    # Upload to S3
    aws s3 cp "$BACKUP_FILE" "$S3_BUCKET/daily/"
    echo "[$(date)] Uploaded to S3"
else
    echo "[$(date)] ERROR: Backup failed!"
    exit 1
fi

# Cleanup old local backups
find "$BACKUP_DIR" -name "smartcampus_*.sql.gz" -mtime +$RETENTION_DAYS -delete
echo "[$(date)] Cleanup complete"

# Cleanup old S3 backups
aws s3 ls "$S3_BUCKET/daily/" | while read -r line; do
    createDate=$(echo "$line" | awk '{print $1" "$2}')
    createDate=$(date -d "$createDate" +%s 2>/dev/null || true)
    if [ -n "$createDate" ]; then
        olderThan=$(date -d "-${RETENTION_DAYS} days" +%s)
        if [ "$createDate" -lt "$olderThan" ]; then
            fileName=$(echo "$line" | awk '{print $4}')
            aws s3 rm "$S3_BUCKET/daily/$fileName"
        fi
    fi
done

echo "[$(date)] Backup process complete"
```

### 4.3 Schedule Backups

#### Cron (Linux)

```bash
# Edit crontab
crontab -e

# Daily backup at 2:00 AM
0 2 * * * /opt/smartcampus/scripts/backup.sh >> /var/log/smartcampus-backup.log 2>&1

# Weekly config backup
0 3 * * 0 tar -czf /backups/config_$(date +%Y%m%d).tar.gz /opt/smartcampus/.env /opt/smartcampus/nginx/
```

#### Kubernetes CronJob

```yaml
# backup-cronjob.yaml
apiVersion: batch/v1
kind: CronJob
metadata:
  name: smartcampus-backup
  namespace: smartcampus
spec:
  schedule: "0 2 * * *"
  jobTemplate:
    spec:
      template:
        spec:
          containers:
          - name: backup
            image: your-registry/smartcampus-backup:latest
            env:
            - name: DB_HOST
              value: postgres
            - name: DB_NAME
              value: smartcampus
            - name: S3_BUCKET
              value: s3://smartcampus-backups
            volumeMounts:
            - name: backup-storage
              mountPath: /backups
          volumes:
          - name: backup-storage
            persistentVolumeClaim:
              claimName: backup-pvc
          restartPolicy: OnFailure
```

### 4.4 Restore Procedures

#### Full Restore

```bash
#!/bin/bash
set -euo pipefail

BACKUP_FILE="$1"

echo "[$(date)] Starting restore from $BACKUP_FILE..."

# Stop backend
docker compose stop backend

# Restore database
echo "[$(date)] Restoring database..."
gunzip -c "$BACKUP_FILE" | docker compose exec -T postgres psql -U postgres smartcampus

# Start backend
docker compose start backend

# Verify
echo "[$(date)] Verifying restoration..."
sleep 10
curl -f http://localhost:8080/api/actuator/health || exit 1

echo "[$(date)] Restore complete"
```

#### Point-in-Time Restore

```bash
# 1. Stop backend
docker compose stop backend

# 2. Restore base backup
gunzip -c backups/smartcampus_20240101_020000.sql.gz | \
  docker compose exec -T postgres psql -U postgres smartcampus

# 3. Apply WAL archives to target time
docker compose exec -T postgres pg_ctl stop
docker compose exec -T postgres pg_resetwal -f
# Apply WAL files up to target time

# 4. Start backend
docker compose start backend
```

### 4.5 Backup Verification

#### Automated Verification Script

```bash
#!/bin/bash
set -euo pipefail

BACKUP_FILE="$1"
TEST_DB="smartcampus_test_$(date +%s)"

echo "[$(date)] Verifying backup: $BACKUP_FILE"

# Create test database
docker compose exec -T postgres psql -U postgres -c "CREATE DATABASE $TEST_DB;"

# Restore to test database
gunzip -c "$BACKUP_FILE" | docker compose exec -T postgres psql -U postgres "$TEST_DB"

# Verify table counts
TABLES=$(docker compose exec -T postgres psql -U postgres "$TEST_DB" -t -c \
  "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';")

echo "[$(date)] Tables found: $TABLES"

# Cleanup test database
docker compose exec -T postgres psql -U postgres -c "DROP DATABASE $TEST_DB;"

if [ "$TABLES" -gt 10 ]; then
    echo "[$(date)] Backup verification PASSED"
    exit 0
else
    echo "[$(date)] Backup verification FAILED"
    exit 1
fi
```

---

## 5. Disaster Recovery

### 5.1 Recovery Objectives

| Metric | Target | Description |
|--------|--------|-------------|
| **RPO** (Recovery Point Objective) | 1 hour | Maximum data loss |
| **RTO** (Recovery Time Objective) | 4 hours | Maximum downtime |

### 5.2 DR Strategy

```
┌─────────────────────────────────────────────────────────────────┐
│                    Primary Region (us-east-1)                    │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │  Backend    │  │  PostgreSQL │  │  Redis      │            │
│  │  (Active)   │  │  (Primary)  │  │  (Primary)  │            │
│  └─────────────┘  └──────┬──────┘  └──────┬──────┘            │
│                          │                │                      │
│                    Async Replication  Redis Sentinel            │
│                          │                │                      │
└──────────────────────────┼────────────────┼─────────────────────┘
                           │                │
┌──────────────────────────┼────────────────┼─────────────────────┐
│                    DR Region (us-west-2)                        │
│  ┌─────────────┐  ┌──────┴──────┐  ┌──────┴──────┐            │
│  │  Backend    │  │  PostgreSQL │  │  Redis      │            │
│  │  (Standby)  │  │  (Replica)  │  │  (Replica)  │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└─────────────────────────────────────────────────────────────────┘
```

### 5.3 DR Runbook

#### Scenario 1: Database Failure

1. **Detect** - Database health check fails
2. **Assess** - Determine if failure is transient or persistent
3. **Recover**
   - If transient: Restart database service
   - If persistent: Promote read replica to primary
4. **Verify** - Run health checks, verify data integrity
5. **Notify** - Update stakeholders

#### Scenario 2: Complete Region Failure

1. **Detect** - All services in primary region unreachable
2. **Assess** - Confirm region-wide outage
3. **Activate DR**
   - Update DNS to point to DR region
   - Promote DR database to primary
   - Scale up DR backend instances
4. **Verify** - Run full health checks
5. **Communicate** - Update status page
6. **Monitor** - Watch for issues
7. **Failback** - When primary recovers, plan return

#### Scenario 3: Data Corruption

1. **Detect** - Identify corrupted data
2. **Isolate** - Stop writes to affected tables
3. **Recover**
   - Restore from latest clean backup
   - Apply WAL archives up to corruption point
4. **Verify** - Validate data integrity
5. **Resume** - Re-enable writes

### 5.4 DR Testing

#### Quarterly DR Drills

```bash
#!/bin/bash
set -euo pipefail

echo "[$(date)] Starting DR drill..."

# 1. Simulate primary failure
echo "[$(date)] Simulating primary failure..."
docker compose stop postgres

# 2. Promote DR replica
echo "[$(date)] Promoting DR replica..."
# Run DR promotion script

# 3. Verify DR is operational
echo "[$(date)] Verifying DR..."
curl -f https://dr-campus.yourdomain.com/api/actuator/health

# 4. Run smoke tests
echo "[$(date)] Running smoke tests..."
# Run automated test suite

# 5. Failback to primary
echo "[$(date)] Failing back to primary..."
# Run failback script

# 6. Verify primary is operational
echo "[$(date)] Verifying primary..."
curl -f https://campus.yourdomain.com/api/actuator/health

echo "[$(date)] DR drill complete"
```

### 5.5 DR Checklist

- [ ] DR region configured and tested
- [ ] Database replication verified
- [ ] DNS failover configured
- [ ] Backup restoration tested
- [ ] DR runbook documented
- [ ] DR drill scheduled quarterly
- [ ] DR metrics monitored

---

## 6. Performance Tuning

### 6.1 JVM Tuning

#### Heap Settings

```bash
# Production settings
JAVA_OPTS="-Xms1024m -Xmx2048m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# Container-aware settings
JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
```

#### GC Tuning

```bash
# G1GC (default for Java 21)
JAVA_OPTS="-XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:G1HeapRegionSize=16m"

# ZGC (low latency)
JAVA_OPTS="-XX:+UseZGC -XX:+ZGenerational"
```

### 6.2 Database Tuning

#### PostgreSQL Configuration

```sql
-- Memory
ALTER SYSTEM SET shared_buffers = '1GB';
ALTER SYSTEM SET effective_cache_size = '3GB';
ALTER SYSTEM SET work_mem = '16MB';
ALTER SYSTEM SET maintenance_work_mem = '256MB';

-- Connections
ALTER SYSTEM SET max_connections = '100';

-- Write Ahead Log
ALTER SYSTEM SET wal_buffers = '64MB';
ALTER SYSTEM SET checkpoint_completion_target = 0.9;

-- Query Planner
ALTER SYSTEM SET random_page_cost = 1.1;
ALTER SYSTEM SET effective_io_concurrency = 200;

-- Statistics
ALTER SYSTEM SET track_activities = on;
ALTER SYSTEM SET track_counts = on;
ALTER SYSTEM SET track_io_timing = on;

-- Reload
SELECT pg_reload_conf();
```

#### Connection Pool (HikariCP)

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 300000
      max-lifetime: 1200000
      connection-timeout: 30000
      leak-detection-threshold: 60000
```

### 6.3 Cache Tuning

#### Caffeine Configuration

```java
@Bean
public CacheManager cacheManager() {
    CaffeineCacheManager cacheManager = new CaffeineCacheManager();
    cacheManager.setCaffeine(Caffeine.newBuilder()
        .maximumSize(100)
        .expireAfterWrite(30, TimeUnit.MINUTES)
        .recordStats());
    return cacheManager;
}
```

#### Redis Configuration

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      timeout: 2000ms
      lettuce:
        pool:
          max-active: 16
          max-idle: 8
          min-idle: 4
          max-wait: 2000ms
```

### 6.4 Nginx Tuning

```nginx
worker_processes auto;
worker_rlimit_nofile 65535;

events {
    worker_connections 4096;
    multi_accept on;
    use epoll;
}

http {
    # Connection pooling
    keepalive_timeout 65;
    keepalive_requests 1000;

    # Compression
    gzip on;
    gzip_vary on;
    gzip_proxied any;
    gzip_comp_level 6;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml;

    # Caching
    proxy_cache_path /tmp/nginx levels=1:2 keys_zone=static_cache:10m max_size=1g inactive=60m;

    # Rate limiting
    limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;
    limit_req_zone $binary_remote_addr zone=auth:10m rate=5r/m;

    # Buffering
    proxy_buffering on;
    proxy_buffer_size 4k;
    proxy_buffers 8 4k;
}
```

### 6.5 Application Tuning

#### Batch Operations

```java
@Service
public class BulkService {
    
    @Transactional
    public void bulkInsert(List<Entity> entities) {
        int batchSize = 50;
        for (int i = 0; i < entities.size(); i++) {
            entityManager.persist(entities.get(i));
            if (i % batchSize == 0) {
                entityManager.flush();
                entityManager.clear();
            }
        }
    }
}
```

#### N+1 Query Prevention

```java
@EntityGraph(attributePaths = {"filiere", "accreditation"})
@Query("SELECT m FROM Module m WHERE m.deleted = false")
List<Module> findAllWithRelations();
```

#### Pagination

```java
@Transactional(readOnly = true)
public PaginatedResponse<Entity> getAll(Pageable pageable) {
    Page<Entity> page = repository.findAll(pageable);
    return new PaginatedResponse<>(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages()
    );
}
```

### 6.6 Performance Benchmarks

| Metric | Target | Current | Status |
|--------|--------|---------|--------|
| API Response Time (p95) | < 500ms | 350ms | ✅ |
| API Response Time (p99) | < 1s | 800ms | ✅ |
| Database Query Time | < 100ms | 45ms | ✅ |
| Cache Hit Rate | > 90% | 95% | ✅ |
| Concurrent Users | > 1000 | 1500 | ✅ |
| Throughput | > 500 req/s | 750 req/s | ✅ |

### 6.7 Performance Monitoring

```bash
# Check JVM metrics
curl http://localhost:8080/api/actuator/metrics/jvm.memory.used

# Check database metrics
curl http://localhost:8080/api/actuator/metrics/hikaricp.connections.active

# Check cache metrics
curl http://localhost:8080/api/actuator/metrics/cache.gets

# Check HTTP metrics
curl http://localhost:8080/api/actuator/metrics/http.server.requests
```

---

## Appendix A: Quick Reference

### Service Status

| Command | Description |
|---------|-------------|
| `docker compose ps` | Check service status |
| `docker compose logs -f` | View logs |
| `docker compose restart` | Restart services |
| `curl http://localhost:8080/api/actuator/health` | Health check |

### Monitoring Endpoints

| Endpoint | Description |
|----------|-------------|
| `/api/actuator/health` | Health status |
| `/api/actuator/metrics` | All metrics |
| `/api/actuator/prometheus` | Prometheus format |
| `/api/actuator/caches` | Cache info |
| `/api/actuator/loggers` | Log levels |

### Backup Commands

| Command | Description |
|---------|-------------|
| `./scripts/backup.sh` | Run backup |
| `./scripts/restore.sh <file>` | Restore backup |
| `./scripts/verify.sh <file>` | Verify backup |

---

*SmartCampus Operations Guide v2.0 — Internal Use Only*
