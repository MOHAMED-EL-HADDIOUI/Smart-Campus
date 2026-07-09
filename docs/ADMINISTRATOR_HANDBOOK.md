# SmartCampus Administrator Handbook

Comprehensive guide for system administrators managing SmartCampus Enterprise v2.0.

**Version:** 2.0  
**Last Updated:** July 2026  
**Audience:** System Administrators, IT Operations

---

## Table of Contents

1. [System Administration](#1-system-administration)
2. [User Management](#2-user-management)
3. [Configuration](#3-configuration)
4. [Backup and Restore](#4-backup-and-restore)
5. [Monitoring](#5-monitoring)
6. [Troubleshooting](#6-troubleshooting)

---

## 1. System Administration

### 1.1 System Requirements

#### Minimum Requirements

| Component | CPU | RAM | Storage | Network |
|-----------|-----|-----|---------|---------|
| Backend | 2 cores | 1 GB | 10 GB | 100 Mbps |
| Frontend | 1 core | 256 MB | 1 GB | 100 Mbps |
| PostgreSQL | 2 cores | 2 GB | 50 GB SSD | 100 Mbps |
| Nginx | 1 core | 256 MB | 1 GB | 100 Mbps |
| **Total** | **6 cores** | **3.5 GB** | **62 GB** | **100 Mbps** |

#### Recommended Requirements

| Component | CPU | RAM | Storage | Network |
|-----------|-----|-----|---------|---------|
| Backend | 4 cores | 2 GB | 20 GB | 1 Gbps |
| Frontend | 2 cores | 512 MB | 2 GB | 1 Gbps |
| PostgreSQL | 4 cores | 4 GB | 100 GB SSD | 1 Gbps |
| Redis | 2 cores | 1 GB | 10 GB | 1 Gbps |
| Nginx | 2 cores | 512 MB | 2 GB | 1 Gbps |
| **Total** | **14 cores** | **8 GB** | **134 GB** | **1 Gbps** |

### 1.2 Service Management

#### Starting Services

```bash
# Start all services
docker compose up -d

# Start specific service
docker compose up -d backend

# Start with build
docker compose up -d --build
```

#### Stopping Services

```bash
# Stop all services
docker compose down

# Stop specific service
docker compose stop backend

# Stop and remove containers
docker compose down --remove-orphans
```

#### Restarting Services

```bash
# Restart all services
docker compose restart

# Restart specific service
docker compose restart backend

# Restart with no cache
docker compose build --no-cache && docker compose up -d
```

### 1.3 Health Checks

#### Check Service Status

```bash
# Check all services
docker compose ps

# Check specific service
docker compose ps backend

# Check health endpoint
curl http://localhost:8080/api/actuator/health
```

#### Expected Health Response

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP"
    },
    "ping": {
      "status": "UP"
    }
  }
}
```

### 1.4 Log Management

#### Viewing Logs

```bash
# All services
docker compose logs -f

# Specific service
docker compose logs -f backend

# Last 100 lines
docker compose logs --tail 100 backend

# Since specific time
docker compose logs --since 2h backend
```

#### Log Levels

| Logger | Level | Purpose |
|--------|-------|---------|
| `root` | INFO | Default logging level |
| `fr.smartcampus` | INFO | Application logging |
| `org.springframework.security` | WARN | Security events |
| `org.springframework.web` | WARN | Web requests |
| `org.hibernate` | WARN | SQL queries |

#### Changing Log Levels (Runtime)

```bash
# Set log level via Actuator
curl -X POST http://localhost:8080/api/actuator/loggers/fr.smartcampus \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "DEBUG"}'
```

### 1.5 Disk Space Management

```bash
# Check disk usage
df -h

# Check Docker disk usage
docker system df

# Clean unused images
docker image prune -a

# Clean unused volumes
docker volume prune

# Clean build cache
docker builder prune
```

---

## 2. User Management

### 2.1 User Roles

| Role | Description | Permissions |
|------|-------------|-------------|
| `ADMIN` | System administrator | Full access to all resources |
| `HEAD_OF_DEPARTMENT` | Department head | Manage department resources |
| `COORDINATOR` | Module coordinator | Manage assigned modules |
| `TEACHER` | Faculty member | View assignments, activities |
| `READ_ONLY` | Observer | View-only access |

### 2.2 Creating Users

#### Via API

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "email": "user@university.edu",
    "password": "securePassword123",
    "role": "TEACHER"
  }'
```

#### Via Database

```sql
-- Create user with BCrypt password
INSERT INTO users (username, email, password, role, created_at, updated_at, deleted)
VALUES ('newuser', 'user@university.edu', '$2a$10$hashedPassword', 'TEACHER', NOW(), NOW(), FALSE);
```

### 2.3 Managing User Roles

#### Promoting a User

```sql
-- Update user role
UPDATE users SET role = 'COORDINATOR', updated_at = NOW()
WHERE username = 'teacher1';
```

#### Disabling a User

```sql
-- Soft delete (disable) user
UPDATE users SET deleted = TRUE, updated_at = NOW()
WHERE username = 'inactiveuser';
```

### 2.4 Password Management

#### Reset User Password (Admin)

```bash
# Generate new password hash
python3 -c "import bcrypt; print(bcrypt.hashpw(b'newpassword', bcrypt.gensalt()).decode())"

# Update in database
UPDATE users SET password = '$2a$10$hashedPassword', updated_at = NOW()
WHERE username = 'targetuser';
```

#### Password Policies

| Policy | Current | Recommended |
|--------|---------|-------------|
| Minimum Length | 6 characters | 8+ characters |
| Complexity | None | Uppercase, lowercase, numbers, special |
| History | None | Prevent reuse of last 5 passwords |
| Lockout | None | Lock after 5 failed attempts |

### 2.5 Audit Trail

#### View Audit Logs

```sql
-- Recent audit logs
SELECT * FROM audit_log
ORDER BY timestamp DESC
LIMIT 100;

-- Audit logs for specific user
SELECT * FROM audit_log
WHERE performed_by = 'admin'
ORDER BY timestamp DESC;

-- Audit logs for specific entity
SELECT * FROM audit_log
WHERE entity_name = 'Departement'
AND entity_id = 1
ORDER BY timestamp DESC;
```

#### Audit Log Fields

| Field | Description |
|-------|-------------|
| `action` | CREATE, UPDATE, DELETE |
| `entity_name` | Entity class name |
| `entity_id` | Entity primary key |
| `old_values` | JSON of previous state |
| `new_values` | JSON of new state |
| `performed_by` | Username from JWT |
| `ip_address` | Client IP (X-Forwarded-For aware) |
| `timestamp` | Auto-generated |

---

## 3. Configuration

### 3.1 Environment Variables

#### Core Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/smartcampus` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Database password |
| `JWT_SECRET` | (generated) | JWT signing key |
| `JWT_EXPIRATION` | `900000` | Access token lifetime (ms) |
| `JWT_REFRESH_EXPIRATION` | `604800000` | Refresh token lifetime (ms) |

#### Mail Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `MAIL_HOST` | `smtp.gmail.com` | SMTP server |
| `MAIL_PORT` | `587` | SMTP port |
| `MAIL_USERNAME` | - | SMTP username |
| `MAIL_PASSWORD` | - | SMTP password |

### 3.2 Application Configuration

#### Backend (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/smartcampus
    username: postgres
    password: postgres
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 300000
      max-lifetime: 1200000

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

  flyway:
    enabled: true
    locations: classpath:db/migration

server:
  port: 8080

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when_authorized
```

#### Frontend (vite.config.ts)

```typescript
export default defineConfig({
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
```

### 3.3 Nginx Configuration

#### Rate Limiting

```nginx
# API rate limiting
limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;

# Auth rate limiting (stricter)
limit_req_zone $binary_remote_addr zone=auth:10m rate=5r/m;
```

#### SSL Configuration

```nginx
ssl_protocols TLSv1.2 TLSv1.3;
ssl_ciphers HIGH:!aNULL:!MD5;
ssl_prefer_server_ciphers on;
ssl_session_cache shared:SSL:10m;
ssl_session_timeout 10m;
```

### 3.4 Database Configuration

#### Connection Pool (HikariCP)

| Setting | Default | Recommended |
|---------|---------|-------------|
| `maximum-pool-size` | 10 | 20 |
| `minimum-idle` | 5 | 5 |
| `idle-timeout` | 300000 (5min) | 300000 (5min) |
| `max-lifetime` | 1800000 (30min) | 1200000 (20min) |
| `connection-timeout` | 30000 (30s) | 30000 (30s) |

#### PostgreSQL Tuning

```sql
-- Recommended settings for production
ALTER SYSTEM SET shared_buffers = '1GB';
ALTER SYSTEM SET effective_cache_size = '3GB';
ALTER SYSTEM SET work_mem = '16MB';
ALTER SYSTEM SET maintenance_work_mem = '256MB';
ALTER SYSTEM SET max_connections = '100';

-- Reload configuration
SELECT pg_reload_conf();
```

---

## 4. Backup and Restore

### 4.1 Backup Strategy

#### Backup Schedule

| Type | Frequency | Retention | Purpose |
|------|-----------|-----------|---------|
| Full Database | Daily at 2:00 AM | 30 days | Complete database backup |
| Incremental | Every 6 hours | 7 days | Changes since last backup |
| WAL Archives | Continuous | 7 days | Point-in-time recovery |
| Application Config | Weekly | 90 days | Configuration backup |
| User Data Export | Weekly | 90 days | Academic data export |

### 4.2 Automated Backup Script

Create `scripts/backup.sh`:

```bash
#!/bin/bash
set -e

BACKUP_DIR="./backups"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/smartcampus_${TIMESTAMP}.sql.gz"

mkdir -p "$BACKUP_DIR"

echo "[$(date)] Starting backup..."

# Full database backup
docker compose exec -T postgres pg_dump \
  -U postgres \
  --format=custom \
  --compress=9 \
  smartcampus > "$BACKUP_FILE"

# Verify backup
if [ -f "$BACKUP_FILE" ] && [ -s "$BACKUP_FILE" ]; then
    echo "[$(date)] Backup successful: $BACKUP_FILE"
    echo "[$(date)] Size: $(du -h "$BACKUP_FILE" | cut -f1)"
else
    echo "[$(date)] ERROR: Backup failed!"
    exit 1
fi

# Cleanup old backups (keep last 30)
cd "$BACKUP_DIR"
ls -t smartcampus_*.sql.gz | tail -n +31 | xargs -r rm
echo "[$(date)] Cleanup complete. Kept last 30 backups."
```

### 4.3 Schedule Backups with Cron

```bash
# Edit crontab
crontab -e

# Add daily backup at 2:00 AM
0 2 * * * /path/to/smartcampus/scripts/backup.sh >> /var/log/smartcampus-backup.log 2>&1

# Add weekly config backup
0 3 * * 0 tar -czf /backups/config_$(date +%Y%m%d).tar.gz /path/to/smartcampus/.env /path/to/smartcampus/nginx/
```

### 4.4 Restore from Backup

#### Full Restore

```bash
# Stop backend service
docker compose stop backend

# Restore database
gunzip -c backups/smartcampus_20240101_020000.sql.gz | \
  docker compose exec -T postgres psql -U postgres smartcampus

# Restart backend
docker compose start backend

# Verify restoration
curl http://localhost:8080/api/actuator/health
```

#### Point-in-Time Recovery

```bash
# Restore to specific timestamp
pg_restore -U postgres -d smartcampus \
  --target-time="2024-01-01 12:00:00" \
  backups/smartcampus_20240101_020000.sql.gz
```

### 4.5 Backup Verification

```bash
# Test backup integrity
pg_restore --list backups/smartcampus_20240101_020000.sql.gz

# Verify record counts
docker compose exec -T postgres psql -U postgres smartcampus -c \
  "SELECT COUNT(*) FROM departement;"
```

---

## 5. Monitoring

### 5.1 Monitoring Stack

| Tool | Purpose | Port |
|------|---------|------|
| Spring Actuator | Health & metrics | 8080 |
| Prometheus | Metrics collection | 9090 |
| Grafana | Dashboards | 3001 |
| pgAdmin | Database monitoring | 5050 |

### 5.2 Key Metrics to Monitor

#### Application Metrics

| Metric | Warning | Critical | Description |
|--------|---------|----------|-------------|
| `jvm_memory_used_bytes` | > 80% | > 90% | JVM heap usage |
| `http_server_requests_seconds` | > 1s | > 5s | Request latency |
| `http_server_requests_seconds_count` | > 1000/s | > 5000/s | Request rate |
| `hikaricp_connections_active` | > 15 | > 18 | DB connections |

#### Database Metrics

| Metric | Warning | Critical | Description |
|--------|---------|----------|-------------|
| `pg_stat_activity_count` | > 80 | > 95 | Active connections |
| `pg_stat_database_blks_hit` | < 90% | < 80% | Cache hit ratio |
| `pg_stat_database_xact_commit` | - | - | Transaction rate |

#### System Metrics

| Metric | Warning | Critical | Description |
|--------|---------|----------|-------------|
| CPU Usage | > 70% | > 90% | System CPU |
| Memory Usage | > 80% | > 90% | System RAM |
| Disk Usage | > 80% | > 90% | Disk space |
| Network I/O | > 80% | > 95% | Bandwidth |

### 5.3 Prometheus Configuration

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

  - job_name: 'postgres'
    static_configs:
      - targets: ['postgres-exporter:9187']

  - job_name: 'nginx'
    static_configs:
      - targets: ['nginx-exporter:9113']
```

### 5.4 Grafana Dashboards

#### Backend Dashboard

```json
{
  "panels": [
    {
      "title": "Request Rate",
      "type": "graph",
      "targets": [{
        "expr": "rate(http_server_requests_seconds_count[5m])"
      }]
    },
    {
      "title": "Response Time",
      "type": "graph",
      "targets": [{
        "expr": "histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))"
      }]
    },
    {
      "title": "Error Rate",
      "type": "graph",
      "targets": [{
        "expr": "rate(http_server_requests_seconds_count{status=~'5..'}[5m])"
      }]
    }
  ]
}
```

### 5.5 Alert Rules

```yaml
# alert_rules.yml
groups:
  - name: smartcampus
    rules:
      - alert: HighErrorRate
        expr: rate(http_server_requests_seconds_count{status=~'5..'}[5m]) > 0.05
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "High error rate detected"

      - alert: HighLatency
        expr: histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) > 2
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "High latency detected"

      - alert: DatabaseDown
        expr: up{job="postgres"} == 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "Database is down"
```

---

## 6. Troubleshooting

### 6.1 Common Issues

#### Issue: Application Won't Start

**Symptoms:**
- `docker compose ps` shows backend as "Exit 1"
- Logs show connection refused

**Diagnosis:**
```bash
# Check logs
docker compose logs backend | tail -50

# Check database connectivity
docker compose exec postgres pg_isready -U postgres

# Check port availability
netstat -tlnp | grep 5432
```

**Solutions:**
1. Ensure PostgreSQL is running: `docker compose up -d postgres`
2. Check database credentials in `.env`
3. Verify database exists: `docker compose exec postgres psql -U postgres -l`
4. Check for port conflicts

#### Issue: Slow API Responses

**Symptoms:**
- Requests take > 2 seconds
- High CPU/memory usage

**Diagnosis:**
```bash
# Check active queries
docker compose exec postgres psql -U postgres smartcampus -c \
  "SELECT pid, now() - pg_stat_activity.query_start AS duration, query, state
   FROM pg_stat_activity
   WHERE state != 'idle'
   ORDER BY duration DESC;"

# Check connection pool
curl http://localhost:8080/api/actuator/metrics/hikaricp.connections.active
```

**Solutions:**
1. Optimize slow queries with indexes
2. Increase connection pool size
3. Add database indexes for frequent queries
4. Enable query caching

#### Issue: High Memory Usage

**Symptoms:**
- JVM heap usage > 80%
- OOM errors in logs

**Diagnosis:**
```bash
# Check JVM memory
curl http://localhost:8080/api/actuator/metrics/jvm.memory.used

# Take heap dump
jmap -dump:live,format=b,file=heap.dump <pid>
```

**Solutions:**
1. Increase JVM heap: `JAVA_OPTS="-Xms512m -Xmx2048m"`
2. Check for memory leaks
3. Optimize batch operations
4. Review cache configuration

#### Issue: Database Connection Errors

**Symptoms:**
- `Cannot acquire connection from pool`
- `Connection timed out`

**Diagnosis:**
```bash
# Check database status
docker compose exec postgres pg_isready -U postgres

# Check connection count
docker compose exec postgres psql -U postgres -c \
  "SELECT count(*) FROM pg_stat_activity;"

# Check for locks
docker compose exec postgres psql -U postgres -c \
  "SELECT * FROM pg_locks WHERE NOT granted;"
```

**Solutions:**
1. Restart database: `docker compose restart postgres`
2. Kill long-running queries
3. Increase `max_connections`
4. Optimize connection pool settings

#### Issue: Cache Not Working

**Symptoms:**
- Stale data being returned
- Cache hit ratio is 0

**Diagnosis:**
```bash
# Check cache metrics
curl http://localhost:8080/api/actuator/metrics/cache.gets

# Check cache configuration
curl http://localhost:8080/api/actuator/caches
```

**Solutions:**
1. Verify `@Cacheable` annotations
2. Check cache eviction rules
3. Restart application to clear cache
4. Review Caffeine configuration

### 6.2 Log Analysis

#### Finding Errors

```bash
# Search for errors
docker compose logs backend | grep -i error

# Search for exceptions
docker compose logs backend | grep -i exception

# Search for specific user
docker compose logs backend | grep "username=admin"
```

#### Performance Analysis

```bash
# Find slow requests
docker compose logs backend | grep "Completed in" | awk '{print $NF}' | sort -n | tail

# Find high traffic endpoints
docker compose logs backend | grep "GET\|POST" | awk '{print $7}' | sort | uniq -c | sort -rn | head
```

### 6.3 Recovery Procedures

#### Database Recovery

```bash
# 1. Stop backend
docker compose stop backend

# 2. Restore from backup
gunzip -c backups/smartcampus_latest.sql.gz | \
  docker compose exec -T postgres psql -U postgres smartcampus

# 3. Start backend
docker compose start backend

# 4. Verify
curl http://localhost:8080/api/actuator/health
```

#### Full System Recovery

```bash
# 1. Stop all services
docker compose down

# 2. Pull latest images
docker compose pull

# 3. Restore database
gunzip -c backups/smartcampus_latest.sql.gz | \
  docker compose exec -T postgres psql -U postgres smartcampus

# 4. Start all services
docker compose up -d

# 5. Verify all services
docker compose ps
curl http://localhost:8080/api/actuator/health
```

### 6.4 Contact Support

When escalating issues, provide:

1. **Error message** (full stack trace if available)
2. **Steps to reproduce**
3. **Expected vs actual behavior**
4. **Environment details** (OS, Docker version, Java version)
5. **Relevant logs** (last 100 lines)
6. **Configuration** (sanitized `.env` file)

---

## Appendix A: Quick Reference

### Service Commands

| Command | Description |
|---------|-------------|
| `docker compose up -d` | Start all services |
| `docker compose down` | Stop all services |
| `docker compose restart` | Restart all services |
| `docker compose ps` | Check service status |
| `docker compose logs -f` | View logs |
| `docker compose exec backend bash` | Shell into backend |

### Database Commands

| Command | Description |
|---------|-------------|
| `psql -U postgres` | Connect to database |
| `\dt` | List tables |
| `\d tablename` | Describe table |
| `\l` | List databases |
| `\q` | Quit psql |

### Health Checks

| Endpoint | Description |
|----------|-------------|
| `GET /api/actuator/health` | Application health |
| `GET /api/actuator/info` | Application info |
| `GET /api/actuator/metrics` | Application metrics |
| `GET /api/actuator/caches` | Cache information |

---

*SmartCampus Administrator Handbook v2.0 — Internal Use Only*
