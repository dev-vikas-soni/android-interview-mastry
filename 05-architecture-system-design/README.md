# Architecture & System Design

## Topic map
- [Data flow and architecture boundaries](01-data-flow-and-boundaries.md)
- [Offline-first and synchronization](02-offline-first-and-sync.md)
- [Mobile system design cases](03-system-design-cases.md)

## Coverage plan
- Requirements discovery, functional/non-functional requirements, scale, constraints, and SLOs.
- Layering, dependency direction, unidirectional data flow, state ownership, and boundaries.
- Repository/data-source responsibilities and source-of-truth policy.
- Offline-first architecture, caching, synchronization, conflict resolution, and idempotency.
- Modularization, feature ownership, API contracts, and migration strategy.
- Resilience, observability, rollout, rollback, and operational ownership.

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
