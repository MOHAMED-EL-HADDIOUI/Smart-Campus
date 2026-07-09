# ADR-002: Adopt Event-Driven Architecture

**Status:** Accepted  
**Date:** 2026-07-07  
**Deciders:** SmartCampus Architecture Team

## Context

SmartCampus requires real-time notifications for cross-cutting concerns (webhooks, audit logging, analytics, AI features) without tightly coupling subsystems.

## Decision

We adopt an **Event-Driven Architecture** for inter-service communication, using an in-process event bus with optional external message broker support.

### Event Types

| Category | Examples | Use Case |
|----------|----------|----------|
| Domain Events | `department.created`, `module.updated` | Business state changes |
| Integration Events | `export.completed`, `sync.finished` | Cross-service coordination |
| System Events | `user.login`, `token.expired` | Operational monitoring |

### Implementation

```java
// Event Publisher (Application Layer)
@Component
public class DepartmentEventHandler {

    @EventHandler
    public void onDepartmentCreated(DepartmentCreatedEvent event) {
        // Trigger webhook notifications
        // Update analytics
        // Sync external systems
    }
}
```

### Webhook Dispatch

Events are dispatched to registered webhook endpoints with:
- HMAC-SHA256 signature verification
- Exponential backoff retry (5 attempts)
- Dead letter queue for failed deliveries
- Event idempotency via unique event IDs

## Consequences

### Positive
- Loose coupling between subsystems
- Easy to add new consumers without modifying producers
- Natural fit for webhooks and real-time notifications
- Audit trail via event log

### Negative
- Eventual consistency requires careful handling
- Debugging is harder than synchronous calls
- Need to handle out-of-order events

## Alternatives Considered

| Approach | Pros | Cons |
|----------|------|------|
| Synchronous REST callbacks | Simple | Tight coupling, latency |
| Apache Kafka | Robust, scalable | Over-engineered for current scale |
| RabbitMQ | Flexible routing | Additional infrastructure |
| In-process event bus | Simple, no infra | No persistence, single-node only |

## References

- [Event Sourcing - Martin Fowler](https://martinfowler.com/eaaDev/EventSourcing.html)
- [SmartCampus Event Architecture](../../EVENT_ARCHITECTURE.md)
