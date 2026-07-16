# SmartCampus Enterprise v2.0 — Microservices Architecture

**Version**: 2.0  
**Date**: 2026-07-15  
**Status**: Design & Progressive Migration

---

## 1. Executive Summary

SmartCampus Enterprise v2.0 adopts a microservices architecture to enable independent scaling, deployment, and development of each domain. The migration follows the **Strangler Fig Pattern** — progressively extracting services from the monolith while maintaining backward compatibility.

---

## 2. Service Decomposition

### 2.1 Service Registry

| Service | Domain | Port | Database | Description |
|---------|--------|------|----------|-------------|
| `gateway-service` | — | 8080 | — | API Gateway, routing, auth |
| `config-service` | — | 8888 | — | Centralized configuration |
| `discovery-service` | — | 8761 | — | Service discovery (Eureka) |
| `identity-service` | Auth | 8081 | smartcampus_identity | Authentication, authorization, SSO |
| `student-service` | Student | 8082 | smartcampus_student | Enrollment, profiles, records |
| `academic-service` | Academic | 8083 | smartcampus_academic | Departments, programs, modules |
| `teacher-service` | Teacher | 8084 | smartcampus_teacher | Faculty management, assignments |
| `examination-service` | Exam | 8085 | smartcampus_examination | Exams, grading, transcripts |
| `timetable-service` | Schedule | 8086 | smartcampus_timetable | Scheduling, room booking |
| `notification-service` | Notification | 8087 | smartcampus_notification | Push, email, SMS, in-app |
| `analytics-service` | Analytics | 8088 | smartcampus_analytics | Dashboards, reports, KPIs |
| `ai-service` | AI | 8089 | smartcampus_ai | AI copilots, RAG, workflows |
| `file-service` | File | 8090 | smartcampus_file | Upload, storage, documents |

---

## 3. Architecture Diagram

```
                          ┌─────────────────────────────────────────────┐
                          │              EXTERNAL TRAFFIC               │
                          └─────────────────┬───────────────────────────┘
                                            │
                          ┌─────────────────▼───────────────────────────┐
                          │         SPRING CLOUD GATEWAY                │
                          │    (Rate Limiting, Auth, Routing)           │
                          └─────────────────┬───────────────────────────┘
                                            │
              ┌─────────────────────────────┼─────────────────────────────┐
              │                             │                             │
    ┌─────────▼─────────┐     ┌────────────▼────────────┐     ┌─────────▼─────────┐
    │  IDENTITY SERVICE │     │    ACADEMIC SERVICE      │     │  STUDENT SERVICE  │
    │  (JWT, OAuth2)    │     │  (Depts, Programs)       │     │  (Enrollment)     │
    └─────────┬─────────┘     └────────────┬────────────┘     └─────────┬─────────┘
              │                             │                             │
              │     ┌───────────────────────┼───────────────────────┐     │
              │     │                       │                       │     │
    ┌─────────▼─────▼──┐     ┌──────────────▼──────────┐     ┌─────▼─────▼────────┐
    │ TEACHER SERVICE  │     │  EXAMINATION SERVICE     │     │ TIMETABLE SERVICE  │
    │ (Faculty, Assign)│     │  (Exams, Grades)         │     │ (Scheduling)       │
    └─────────┬────────┘     └──────────────┬──────────┘     └─────────┬──────────┘
              │                             │                          │
              │     ┌───────────────────────┼──────────────────────┐   │
              │     │                       │                      │   │
    ┌─────────▼─────▼──┐     ┌──────────────▼──────────┐     ┌────▼────▼──────────┐
    │NOTIFICATION SVC  │     │   ANALYTICS SERVICE      │     │   AI SERVICE      │
    │ (Push, Email)    │     │  (Dashboards, KPIs)      │     │ (Copilots, RAG)   │
    └──────────────────┘     └──────────────────────────┘     └───────────────────┘
              │                             │                          │
              └─────────────────────────────┼──────────────────────────┘
                                            │
                          ┌─────────────────▼───────────────────────────┐
                          │           KAFKA / RABBITMQ                  │
                          │      (Event-Driven Communication)           │
                          └─────────────────────────────────────────────┘
```

---

## 4. Infrastructure Components

### 4.1 Spring Cloud Gateway

**Purpose**: Single entry point for all API traffic

**Features**:
- JWT authentication validation
- Rate limiting (per-tenant, per-user)
- Request routing to downstream services
- Circuit breaker integration
- Request/response logging
- CORS configuration
- API versioning

**Routes Configuration**:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: identity-service
          uri: lb://identity-service
          predicates:
            - Path=/api/v1/auth/**
        - id: student-service
          uri: lb://student-service
          predicates:
            - Path=/api/v1/students/**
        - id: academic-service
          uri: lb://academic-service
          predicates:
            - Path=/api/v1/departements/**,/api/v1/filieres/**,/api/v1/modules/**
        - id: teacher-service
          uri: lb://teacher-service
          predicates:
            - Path=/api/v1/enseignants/**
        - id: examination-service
          uri: lb://examination-service
          predicates:
            - Path=/api/v1/exams/**,/api/v1/grades/**
        - id: timetable-service
          uri: lb://timetable-service
          predicates:
            - Path=/api/v1/timetable/**
        - id: notification-service
          uri: lb://notification-service
          predicates:
            - Path=/api/v1/notifications/**
        - id: analytics-service
          uri: lb://analytics-service
          predicates:
            - Path=/api/v1/analytics/**,/api/v1/dashboard/**
        - id: ai-service
          uri: lb://ai-service
          predicates:
            - Path=/api/v1/ai/**
        - id: file-service
          uri: lb://file-service
          predicates:
            - Path=/api/v1/files/**
```

### 4.2 Service Discovery (Eureka)

**Purpose**: Dynamic service registration and discovery

**Configuration**:
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://discovery-service:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
```

### 4.3 Centralized Configuration (Spring Cloud Config)

**Purpose**: Externalized configuration management

**Features**:
- Git-backed configuration
- Dynamic refresh
- Encryption for sensitive values
- Profile-based configuration

---

## 5. Communication Patterns

### 5.1 Synchronous (REST/gRPC)

| From | To | Protocol | Purpose |
|------|----|----------|---------|
| Gateway | Any Service | REST | Client requests |
| Identity | Academic | REST | User validation |
| Student | Academic | REST | Program lookup |
| Teacher | Academic | REST | Department lookup |

### 5.2 Asynchronous (Kafka)

| Event | Producer | Consumers | Purpose |
|-------|----------|-----------|---------|
| `student.enrolled` | Student | Notification, Analytics, Timetable | New enrollment |
| `grade.published` | Examination | Student, Notification, Analytics | Grade available |
| `exam.scheduled` | Timetable | Student, Teacher, Notification | Exam scheduled |
| `attendance.recorded` | Timetable | Analytics, Notification | Attendance tracked |
| `user.registered` | Identity | Notification, Analytics | New user |
| `ai.workflow.completed` | AI | Notification, Analytics | AI task done |

### 5.3 Saga Pattern (Distributed Transactions)

**Enrollment Saga**:
1. `StudentService.createEnrollment()` → publishes `enrollment.started`
2. `AcademicService.reserveSeat()` → publishes `seat.reserved`
3. `TimetableService.createSchedule()` → publishes `schedule.created`
4. `NotificationService.sendWelcome()` → publishes `notification.sent`
5. `StudentService.completeEnrollment()` → publishes `enrollment.completed`

**Compensating Transactions**:
- If step 3 fails → `TimetableService.cancelSchedule()`
- If step 4 fails → `StudentService.cancelEnrollment()`
- If step 2 fails → `AcademicService.releaseSeat()`

---

## 6. Resilience Patterns

### 6.1 Circuit Breaker (Resilience4j)

```java
@CircuitBreaker(name = "teacher-service", fallbackMethod = "fallback")
@Retry(name = "teacher-service")
@TimeLimiter(name = "teacher-service")
public CompletableFuture<TeacherDTO> getTeacher(Long id) {
    return CompletableFuture.supplyAsync(() -> teacherService.getById(id));
}
```

**Configuration**:
```yaml
resilience4j:
  circuitbreaker:
    instances:
      teacher-service:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
        permittedNumberOfCallsInHalfOpenState: 3
  retry:
    instances:
      teacher-service:
        maxAttempts: 3
        waitDuration: 500ms
  timelimiter:
    instances:
      teacher-service:
        timeoutDuration: 3s
```

### 6.2 Bulkhead

```yaml
resilience4j:
  bulkhead:
    instances:
      ai-service:
        maxConcurrentCalls: 10
        maxWaitDuration: 500ms
```

### 6.3 Rate Limiter

```yaml
resilience4j:
  ratelimiter:
    instances:
      default:
        limitForPeriod: 100
        limitRefreshPeriod: 1s
        timeoutDuration: 0
```

---

## 7. Database Strategy

### 7.1 Database per Service

| Service | Database | Schema Strategy |
|---------|----------|-----------------|
| Identity | smartcampus_identity | Shared (user data) |
| Student | smartcampus_student | Isolated |
| Academic | smartcampus_academic | Isolated |
| Teacher | smartcampus_teacher | Isolated |
| Examination | smartcampus_examination | Isolated |
| Timetable | smartcampus_timetable | Isolated |
| Notification | smartcampus_notification | Isolated |
| Analytics | smartcampus_analytics | Read-optimized |
| AI | smartcampus_ai | Isolated |
| File | smartcampus_file | Object storage |

### 7.2 Data Consistency

- **Strong Consistency**: Within service boundaries
- **Eventual Consistency**: Across service boundaries via Kafka
- **CQRS**: Analytics service uses read-optimized projections

---

## 8. Deployment Architecture

### 8.1 Kubernetes Namespace

```
smartcampus-production/
├── gateway-service (3 replicas)
├── identity-service (3 replicas)
├── student-service (3 replicas)
├── academic-service (3 replicas)
├── teacher-service (3 replicas)
├── examination-service (3 replicas)
├── timetable-service (2 replicas)
├── notification-service (2 replicas)
├── analytics-service (2 replicas)
├── ai-service (3 replicas)
├── file-service (2 replicas)
├── kafka (3 brokers)
├── postgres-identity (primary + replica)
├── postgres-student (primary + replica)
├── postgres-academic (primary + replica)
├── postgres-examination (primary + replica)
├── redis-cluster (3 nodes)
└── monitoring (prometheus, grafana)
```

### 8.2 Resource Allocation

| Service | CPU Request | CPU Limit | Memory Request | Memory Limit |
|---------|-------------|-----------|----------------|--------------|
| Gateway | 500m | 1000m | 512Mi | 1Gi |
| Identity | 500m | 1000m | 512Mi | 1Gi |
| Student | 500m | 1000m | 512Mi | 1Gi |
| Academic | 500m | 1000m | 512Mi | 1Gi |
| Teacher | 500m | 1000m | 512Mi | 1Gi |
| Examination | 500m | 1000m | 512Mi | 1Gi |
| Timetable | 250m | 500m | 256Mi | 512Mi |
| Notification | 250m | 500m | 256Mi | 512Mi |
| Analytics | 500m | 1000m | 1Gi | 2Gi |
| AI | 1000m | 2000m | 1Gi | 2Gi |
| File | 250m | 500m | 256Mi | 512Mi |

---

## 9. Migration Strategy

### 9.1 Strangler Fig Pattern

**Phase 1** (Current): Extract Identity Service
**Phase 2**: Extract Academic Service
**Phase 3**: Extract Student Service
**Phase 4**: Extract Teacher Service
**Phase 5**: Extract Examination Service
**Phase 6**: Extract remaining services

### 9.2 Migration Steps

1. Define service boundary
2. Create new database schema
3. Implement service with API compatibility
4. Set up Kafka event producers/consumers
5. Deploy alongside monolith
6. Redirect traffic via gateway
7. Validate and monitor
8. Decommission monolith modules

---

## 10. Service Dependencies Graph

```
Gateway ──┬── Identity
          ├── Student ──┬── Academic
          │             └── Teacher
          ├── Academic ──┬── Teacher
          │             └── Student
          ├── Teacher ──┬── Academic
          │             └── Student
          ├── Examination ──┬── Student
          │                 └── Academic
          ├── Timetable ──┬── Academic
          │               ├── Teacher
          │               └── Student
          ├── Notification ── (async via Kafka)
          ├── Analytics ── (async via Kafka)
          ├── AI ──┬── Academic
          │        ├── Student
          │        └── Knowledge Base
          └── File ── (independent)
```

---

## 11. Monitoring & Observability

### 11.1 Distributed Tracing

- **Tool**: OpenTelemetry + Jaeger
- **Trace Propagation**: W3C Trace Context
- **Sampling**: 10% in production, 100% in staging

### 11.2 Service Metrics

| Metric | Description |
|--------|-------------|
| `http_requests_total` | Total HTTP requests per service |
| `http_request_duration_seconds` | Request latency |
| `circuit_breaker_state` | Circuit breaker state |
| `kafka_consumer_lag` | Kafka consumer lag |
| `database_connections_active` | Active DB connections |

### 11.3 Alerting Rules

| Alert | Condition | Severity |
|-------|-----------|----------|
| High Error Rate | > 5% for 5 min | Critical |
| High Latency | P99 > 2s for 5 min | Warning |
| Circuit Open | > 1 min | Critical |
| Kafka Lag | > 10000 | Warning |
| DB Connections | > 80% pool | Warning |

---

## 12. Security

### 12.1 Authentication Flow

```
1. Client → Gateway: POST /api/v1/auth/login
2. Gateway → Identity Service: Validate credentials
3. Identity Service → Gateway: JWT + Refresh Token
4. Gateway → Client: Tokens
5. Client → Gateway: GET /api/v1/students (Bearer JWT)
6. Gateway → Identity Service: Validate JWT
7. Gateway → Student Service: Forward request (with tenant context)
```

### 12.2 Service-to-Service Auth

- **Internal JWT**: Short-lived tokens for service communication
- **mTLS**: Mutual TLS between services (optional)
- **API Keys**: For external integrations

---

*Generated by architecture design on 2026-07-15*
