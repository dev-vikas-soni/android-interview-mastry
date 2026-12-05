# Architecture & System Design

## Coverage plan

- Requirements discovery: functional/non-functional requirements, scale, constraints, SLOs.
- Layering, dependency direction, unidirectional data flow, state ownership, and boundaries.
- Repository/data-source responsibilities and single source of truth.
- Offline-first architecture, caching, synchronization, conflict resolution, and idempotency.
- Modularization, feature ownership, API contracts, and migration strategy.
- Resilience: retries, timeouts, backoff, circuit breaking, partial failure, and degraded modes.
- Observability, rollout, rollback, and operational ownership.

## System-design answer framework

1. Clarify users, use cases, constraints, and success metrics.
2. Define scale and reliability assumptions explicitly.
3. Draw major components and data/control flows.
4. Identify persistence, consistency, caching, and failure semantics.
5. Discuss security, privacy, observability, and operational cost.
6. Compare alternatives and propose an incremental migration/rollout plan.

## Starting resources

- [Android guide to app architecture](https://developer.android.com/topic/architecture)
- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations)

Detailed case studies will be added in subsequent iterations.
