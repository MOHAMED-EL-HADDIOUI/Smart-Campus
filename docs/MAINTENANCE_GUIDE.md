# SmartCampus Maintenance Guide

Comprehensive maintenance procedures for SmartCampus Enterprise v2.0.

**Version:** 2.0  
**Last Updated:** July 2026  
**Audience:** Operations Engineers, DevOps, Database Administrators

---

## Table of Contents

1. [Updates](#1-updates)
2. [Patches](#2-patches)
3. [Database Migrations](#3-database-migrations)
4. [Cache Management](#4-cache-management)
5. [Log Rotation](#5-log-rotation)

---

## 1. Updates

### 1.1 Update Strategy

| Update Type | Frequency | Downtime | Approval |
|-------------|-----------|----------|----------|
| **Major Version** | Quarterly | Required | Architecture Review |
| **Minor Version** | Monthly | Rolling | Tech Lead |
| **Patch Version** | As needed | Rolling | Code Review |
| **Security Patch** | Immediate | Rolling | Security Team |

### 1.2 Pre-Update Checklist

- [ ] Review release notes
- [ ] Check breaking changes
- [ ] Backup database
- [ ] Backup configuration
- [ ] Test in staging environment
- [ ] Schedule maintenance window
- [ ] Notify stakeholders

### 1.3 Backend Update Procedure

#### Step 1: Backup

```bash
# Database backup
./scripts/backup.sh

# Configuration backup
tar -czf config_backup_$(date +%Y%m%d).tar.gz .env nginx/ docker-compose*.yml
```

#### Step 2: Pull Latest Code

```bash
# Fetch latest changes
git fetch origin

# Review changes
git log --oneline HEAD..origin/main

# Merge changes
git merge origin/main
```

#### Step 3: Build

```bash
# Clean build
./mvnw clean package

# Run tests
./mvnw test

# Verify build
java -jar target/smartcampus-backend-*.jar --version
```

#### Step 4: Deploy

```bash
# Docker deployment
docker compose -f docker-compose.prod.yml up -d --build backend

# Kubernetes deployment
kubectl rollout restart deployment/smartcampus-backend -n smartcampus
```

#### Step 5: Verify

```bash
# Health check
curl http://localhost:8080/api/actuator/health

# Smoke test
curl http://localhost:8080/api/departments

# Check logs
docker compose logs --tail 50 backend
```

### 1.4 Frontend Update Procedure

#### Step 1: Build

```bash
cd frontend

# Install dependencies
npm install

# Run tests
npm test

# Build for production
npm run build
```

#### Step 2: Deploy

```bash
# Docker deployment
docker compose -f docker-compose.prod.yml up -d --build frontend

# Kubernetes deployment
kubectl rollout restart deployment/smartcampus-frontend -n smartcampus
```

#### Step 3: Verify

```bash
# Check frontend
curl -I http://localhost:3000

# Check static assets
curl -I http://localhost:3000/assets/index.js
```

### 1.5 Database Update Procedure

#### Step 1: Review Migrations

```bash
# Check pending migrations
./mvnw flyway:info

# Review migration files
ls -la backend/src/main/resources/db/migration/
```

#### Step 2: Backup

```bash
# Full database backup
./scripts/backup.sh
```

#### Step 3: Apply Migrations

```bash
# Apply migrations
./mvnw flyway:migrate

# Verify migrations
./mvnw flyway:info
```

#### Step 4: Verify

```bash
# Check database
docker compose exec postgres psql -U postgres smartcampus -c "\dt"

# Check for errors
docker compose logs --tail 50 backend | grep -i error
```

### 1.6 Rollback Procedure

#### Application Rollback

```bash
# Docker rollback
docker compose -f docker-compose.prod.yml down
docker compose -f docker-compose.prod.yml up -d backend=<previous-tag>

# Kubernetes rollback
kubectl rollout undo deployment/smartcampus-backend -n smartcampus
```

#### Database Rollback

```bash
# Restore from backup
./scripts/restore.sh backups/smartcampus_YYYYMMDD_HHMMSS.sql.gz

# Or manually rollback migration
./mvnw flyway:undo
```

---

## 2. Patches

### 2.1 Patch Types

| Type | Description | Risk | Testing |
|------|-------------|------|---------|
| **Security Patch** | Vulnerability fix | Low | Automated |
| **Bug Patch** | Bug fix | Medium | Manual |
| **Dependency Patch** | Library update | Low | Automated |
| **Configuration Patch** | Config change | Low | Manual |

### 2.2 Security Patch Procedure

#### Immediate Response

```bash
# 1. Assess vulnerability
# Check CVE details and affected components

# 2. Update dependency
# Backend: Update pom.xml
# Frontend: Update package.json

# 3. Build and test
./mvnw clean package test
cd frontend && npm test

# 4. Deploy
docker compose -f docker-compose.prod.yml up -d --build

# 5. Verify
curl http://localhost:8080/api/actuator/health
```

### 2.3 Dependency Updates

#### Automated Updates (Dependabot)

```yaml
# .github/dependabot.yml
version: 2
updates:
  - package-ecosystem: "maven"
    directory: "/backend"
    schedule:
      interval: "weekly"
    open-pull-requests-limit: 10

  - package-ecosystem: "npm"
    directory: "/frontend"
    schedule:
      interval: "weekly"
    open-pull-requests-limit: 10
```

#### Manual Update Process

```bash
# Backend: Check for updates
./mvnw versions:display-dependency-updates

# Update specific dependency
./mvnw versions:update-property -Dproperty=spring-boot.version -DnewVersion=3.3.4

# Frontend: Check for updates
npm outdated

# Update specific package
npm update @mui/material

# Update all packages
npm update
```

### 2.4 Hotfix Procedure

#### Critical Hotfix

```bash
# 1. Create hotfix branch
git checkout -b hotfix/critical-fix main

# 2. Make changes
# ...

# 3. Test
./mvnw test

# 4. Commit
git commit -m "hotfix: fix critical security vulnerability"

# 5. Merge to main
git checkout main
git merge hotfix/critical-fix

# 6. Deploy
docker compose -f docker-compose.prod.yml up -d --build

# 7. Clean up
git branch -d hotfix/critical-fix
```

---

## 3. Database Migrations

### 3.1 Flyway Overview

SmartCampus uses Flyway for database migrations:

| Feature | Description |
|---------|-------------|
| **Versioned Migrations** | Sequential, one-time migrations |
| **Repeatable Migrations** | Re-runnable (views, functions) |
| **Callbacks** | Pre/post migration actions |
| **Validation** | Checksum verification |
| **Undo Migrations** | Rollback support |

### 3.2 Migration Naming Convention

```
V1__create_departement_table.sql
V2__add_filiere_table.sql
V3__add_indexes.sql
R__create_view_active_modules.sql
```

| Prefix | Type | Description |
|--------|------|-------------|
| `V` | Versioned | One-time migration |
| `R` | Repeatable | Re-runnable migration |
| `U` | Undo | Rollback migration |

### 3.3 Creating Migrations

#### Step 1: Create Migration File

```bash
# Generate timestamp
TIMESTAMP=$(date +%Y%m%d%H%M%S)

# Create migration file
touch backend/src/main/resources/db/migration/V${TIMESTAMP}__add_new_feature.sql
```

#### Step 2: Write Migration

```sql
-- V20240707120000__add_new_feature.sql

-- Add new column
ALTER TABLE departement ADD COLUMN code VARCHAR(20);

-- Update existing data
UPDATE departement SET code = 'DEPT_' || id WHERE code IS NULL;

-- Add constraint
ALTER TABLE departement ALTER COLUMN code SET NOT NULL;

-- Add index
CREATE INDEX idx_departement_code ON departement(code);
```

### 3.4 Migration Best Practices

#### DO

```sql
-- Use explicit column types
ALTER TABLE users ADD COLUMN phone VARCHAR(20);

-- Add indexes for performance
CREATE INDEX idx_users_email ON users(email);

-- Use transactions for complex migrations
BEGIN;
-- Migration steps
COMMIT;

-- Add default values for existing data
ALTER TABLE users ADD COLUMN status VARCHAR(20) DEFAULT 'ACTIVE';
UPDATE users SET status = 'ACTIVE' WHERE status IS NULL;
ALTER TABLE users ALTER COLUMN status SET NOT NULL;
```

#### DON'T

```sql
-- Don't use SELECT * in migrations
-- Don't modify production data without backup
-- Don't drop columns without checking dependencies
-- Don't rename columns (add new, migrate data, drop old)
-- Don't use application-specific functions
```

### 3.5 Migration Validation

```bash
# Check migration status
./mvnw flyway:info

# Validate migrations
./mvnw flyway:validate

# Check for differences
./mvnw flyway:diff
```

### 3.6 Migration Rollback

#### Manual Rollback

```sql
-- Reverse a migration manually
ALTER TABLE departement DROP COLUMN code;

-- Or restore from backup
./scripts/restore.sh backups/smartcampus_YYYYMMDD_HHMMSS.sql.gz
```

#### Using Flyway Undo

```bash
# Undo last migration
./mvnw flyway:undo

# Undo to specific version
./mvnw flyway:undo -target=2
```

### 3.7 Zero-Downtime Migrations

#### Strategy

1. **Expand** - Add new columns/tables
2. **Migrate** - Copy data to new structure
3. **Contract** - Remove old columns/tables

#### Example

```sql
-- Step 1: Expand (add new column)
ALTER TABLE users ADD COLUMN email_normalized VARCHAR(255);

-- Step 2: Migrate (copy data)
UPDATE users SET email_normalized = LOWER(email);

-- Step 3: Add constraint
ALTER TABLE users ALTER COLUMN email_normalized SET NOT NULL;

-- Step 4: Contract (remove old column) - in next release
-- ALTER TABLE users DROP COLUMN email;
```

---

## 4. Cache Management

### 4.1 Cache Architecture

```
┌─────────────────────────────────────────────────┐
│                  Application                     │
│  ┌───────────────────────────────────────────┐  │
│  │            Cache Manager                   │  │
│  │  ┌─────────────┐  ┌────────────────────┐ │  │
│  │  │  L1 Cache    │  │  L2 Cache          │ │  │
│  │  │  (Caffeine)  │  │  (Redis)           │ │  │
│  │  │  JVM-local   │  │  Shared across     │ │  │
│  │  │  ~1ms access │  │  instances ~5ms    │ │  │
│  │  └─────────────┘  └────────────────────┘ │  │
│  └───────────────────────────────────────────┘  │
└─────────────────────────────────────────────────┘
```

### 4.2 Cache Configuration

#### Caffeine (L1 Cache)

```java
@Configuration
@EnableCaching
public class CachingConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(100)
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .recordStats());
        return cacheManager;
    }
}
```

#### Redis (L2 Cache)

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
```

### 4.3 Cache Operations

#### View Cache Statistics

```bash
# Check cache metrics
curl http://localhost:8080/api/actuator/metrics/cache.gets

# Check cache size
curl http://localhost:8080/api/actuator/metrics/cache.size
```

#### Manual Cache Eviction

```java
@Service
public class CacheService {

    @Autowired
    private CacheManager cacheManager;

    public void evictAll() {
        cacheManager.getCacheNames().forEach(name -> {
            cacheManager.getCache(name).clear();
        });
    }

    public void evict(String cacheName) {
        cacheManager.getCache(cacheName).clear();
    }

    public void evict(String cacheName, Object key) {
        cacheManager.getCache(cacheName).evict(key);
    }
}
```

#### Cache Refresh

```bash
# Refresh specific cache
curl -X POST http://localhost:8080/api/admin/cache/refresh/departments

# Refresh all caches
curl -X POST http://localhost:8080/api/admin/cache/refresh/all
```

### 4.4 Cache Monitoring

| Metric | Warning | Critical | Description |
|--------|---------|----------|-------------|
| `cache_gets_total` | - | - | Total cache gets |
| `cache_hits_total` | < 90% | < 80% | Cache hit ratio |
| `cache_size` | > 80 | > 95 | Cache utilization |
| `cache_evictions_total` | > 100/min | > 1000/min | Eviction rate |

### 4.5 Cache Troubleshooting

#### High Miss Rate

```bash
# Check cache configuration
curl http://localhost:8080/api/actuator/caches

# Check cache metrics
curl http://localhost:8080/api/actuator/metrics/cache.gets

# Clear cache and monitor
curl -X POST http://localhost:8080/api/admin/cache/refresh/all
```

#### Memory Issues

```bash
# Check JVM memory
curl http://localhost:8080/api/actuator/metrics/jvm.memory.used

# Check cache size
curl http://localhost:8080/api/actuator/metrics/cache.size

# Reduce cache size if needed
# Edit CachingConfig.java
```

### 4.6 Cache Best Practices

1. **Set appropriate TTL** - Balance freshness vs performance
2. **Use `@CacheEvict`** - Invalidate on writes
3. **Monitor hit rates** - Ensure cache is effective
4. **Size appropriately** - Don't cache everything
5. **Use cache keys wisely** - Ensure uniqueness
6. **Handle cache failures** - Graceful degradation

---

## 5. Log Rotation

### 5.1 Log Rotation Strategy

| Log Type | Retention | Rotation | Archive |
|----------|-----------|----------|---------|
| Application Logs | 30 days | Daily | S3 |
| Access Logs | 90 days | Daily | S3 |
| Audit Logs | 1 year | Weekly | S3 |
| Error Logs | 1 year | Daily | S3 |
| System Logs | 30 days | Daily | Local |

### 5.2 Docker Log Rotation

#### Configuration

```yaml
# docker-compose.prod.yml
services:
  backend:
    logging:
      driver: "json-file"
      options:
        max-size: "20m"
        max-file: "5"

  frontend:
    logging:
      driver: "json-file"
      options:
        max-size: "5m"
        max-file: "3"

  postgres:
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"
```

#### Manual Rotation

```bash
# Check log sizes
docker system df -v

# Clean old logs
docker system prune -a

# View specific container logs
docker logs --tail 100 smartcampus-backend
```

### 5.3 Application Log Rotation

#### Logback Configuration

```xml
<!-- logback-spring.xml -->
<configuration>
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
</configuration>
```

### 5.4 System Log Rotation

#### Logrotate Configuration

```bash
# /etc/logrotate.d/smartcampus
/var/log/smartcampus/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 0640 root adm
    sharedscripts
    postrotate
        /usr/sbin/logrotate /etc/logrotate.d/smartcampus > /dev/null 2>&1 || true
    endscript
}
```

### 5.5 Log Cleanup Scripts

#### Automated Cleanup

```bash
#!/bin/bash
# scripts/cleanup_logs.sh

LOG_DIR="/var/log/smartcampus"
RETENTION_DAYS=30

# Delete old log files
find "$LOG_DIR" -name "*.log" -mtime +$RETENTION_DAYS -delete
find "$LOG_DIR" -name "*.log.gz" -mtime +$RETENTION_DAYS -delete

# Archive old logs
find "$LOG_DIR" -name "*.log" -mtime +7 -exec gzip {} \;

# Clean Docker logs
docker system prune -f

echo "[$(date)] Log cleanup complete"
```

#### Schedule Cleanup

```bash
# Add to crontab
crontab -e

# Daily cleanup at 3:00 AM
0 3 * * * /opt/smartcampus/scripts/cleanup_logs.sh >> /var/log/smartcampus-cleanup.log 2>&1
```

### 5.6 Log Analysis

#### Find Errors

```bash
# Search for errors in last 24 hours
docker compose logs --since 24h backend | grep -i error

# Search for specific error
docker compose logs backend | grep "NullPointerException"

# Count errors by type
docker compose logs backend | grep -o "Exception: [^ ]*" | sort | uniq -c | sort -rn
```

#### Performance Analysis

```bash
# Find slow requests
docker compose logs backend | grep "Completed in" | awk '{print $NF}' | sort -n | tail

# Find high traffic endpoints
docker compose logs backend | grep "GET\|POST" | awk '{print $7}' | sort | uniq -c | sort -rn | head
```

### 5.7 Log Monitoring

#### ELK Stack

```yaml
# docker-compose.elk.yml
version: '3.8'
services:
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.10.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    ports:
      - "9200:9200"

  logstash:
    image: docker.elastic.co/logstash/logstash:8.10.0
    volumes:
      - ./logstash.conf:/usr/share/logstash/pipeline/logstash.conf
    ports:
      - "5044:5044"

  kibana:
    image: docker.elastic.co/kibana/kibana:8.10.0
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch
```

#### Logstash Configuration

```ruby
# logstash.conf
input {
  file {
    path => "/var/log/smartcampus/application.log"
    start_position => "beginning"
  }
}

filter {
  grok {
    match => { "message" => "%{TIMESTAMP_ISO8601:timestamp} \[%{DATA:thread}\] %{LOGLEVEL:level} %{DATA:logger} - %{GREEDYDATA:message}" }
  }
  date {
    match => [ "timestamp", "yyyy-MM-dd HH:mm:ss.SSS" ]
  }
}

output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "smartcampus-%{+YYYY.MM.dd}"
  }
}
```

---

## Appendix A: Maintenance Schedule

| Task | Frequency | Duration | Owner |
|------|-----------|----------|-------|
| Application Update | Monthly | 2 hours | DevOps |
| Security Patch | As needed | 1 hour | Security |
| Database Migration | Monthly | 1 hour | DBA |
| Cache Cleanup | Weekly | 30 min | DevOps |
| Log Rotation | Daily | Automated | System |
| Backup Verification | Weekly | 1 hour | DBA |
| Security Audit | Quarterly | 4 hours | Security |
| Performance Review | Monthly | 2 hours | DevOps |
| Dependency Update | Weekly | 1 hour | DevOps |

---

## Appendix B: Quick Reference Commands

### Service Management

| Command | Description |
|---------|-------------|
| `docker compose ps` | Check service status |
| `docker compose logs -f` | View logs |
| `docker compose restart` | Restart services |
| `docker compose up -d --build` | Rebuild and start |

### Database Management

| Command | Description |
|---------|-------------|
| `./mvnw flyway:info` | Check migration status |
| `./mvnw flyway:migrate` | Apply migrations |
| `./mvnw flyway:validate` | Validate migrations |

### Cache Management

| Command | Description |
|---------|-------------|
| `curl http://localhost:8080/api/actuator/caches` | View caches |
| `curl -X POST http://localhost:8080/api/admin/cache/refresh/all` | Clear all caches |

### Log Management

| Command | Description |
|---------|-------------|
| `docker compose logs --tail 100 backend` | View recent logs |
| `docker compose logs --since 24h backend` | View last 24h logs |
| `docker system prune` | Clean Docker resources |

---

*SmartCampus Maintenance Guide v2.0 — Internal Use Only*
