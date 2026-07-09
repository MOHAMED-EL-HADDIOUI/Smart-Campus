# ADR-001: Use Clean Architecture

**Status:** Accepted  
**Date:** 2026-07-07  
**Deciders:** SmartCampus Architecture Team

## Context

SmartCampus needs a scalable, maintainable architecture for a complex academic management platform with multiple bounded contexts (departments, programs, modules, teachers, scheduling).

## Decision

We adopt **Clean Architecture** combined with **Domain-Driven Design (DDD)** principles.

### Layer Structure

```
┌─────────────────────────────────────────────────────┐
│                 PRESENTATION LAYER                   │
│            Controllers, DTOs, Request/Response       │
├─────────────────────────────────────────────────────┤
│                 APPLICATION LAYER                    │
│            Services, Use Cases, Business Logic       │
├─────────────────────────────────────────────────────┤
│                   DOMAIN LAYER                       │
│            Entities, Value Objects, Aggregates       │
├─────────────────────────────────────────────────────┤
│                INFRASTRUCTURE LAYER                  │
│         Repositories, Security, External Services    │
└─────────────────────────────────────────────────────┘
```

### Key Principles

1. **Dependency Rule**: Dependencies point inward toward the domain
2. **Separation of Concerns**: Each layer has distinct responsibilities
3. **Interface Segregation**: Clean contracts between layers
4. **Testability**: Domain and application layers are framework-independent

## Consequences

### Positive
- Domain logic is isolated from infrastructure concerns
- Easy to swap database, API framework, or external services
- High testability at every layer
- Clear boundaries for team ownership

### Negative
- More boilerplate code than a simple layered architecture
- Steeper learning curve for new developers
- Requires discipline to maintain layer boundaries

## Alternatives Considered

| Approach | Pros | Cons |
|----------|------|------|
| Simple MVC | Fast to start | Business logic bleeds into controllers |
| Hexagonal (Ports & Adapters) | Similar to Clean Architecture | Overlaps significantly, added naming overhead |
| Onion Architecture | Same principles | Unnecessary distinction |
| Microservices | Independent deployment | Premature for current scale |

## References

- [Clean Architecture - Robert C. Martin](https://www.oreilly.com/library/view/clean-architecture/9780134494166/)
- [Domain-Driven Design - Eric Evans](https://www.domainlanguage.com/ddd/)
- [SmartCampus Architecture Guide](../../ARCHITECTURE.md)
