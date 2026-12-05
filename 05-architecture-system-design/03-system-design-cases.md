# Mobile System Design Interview Cases

## Case 1: Design a resilient feed

Clarify freshness, pagination, ranking, personalization, offline behavior, and expected scale. Propose a local cache with cursor-based pagination, deduplication by stable item ID, explicit refresh semantics, and bounded prefetch. Discuss stale-while-revalidate, cache eviction, feed invalidation, and analytics. Measure time-to-first-content, scroll jank, request failure, and stale-data rate.

## Case 2: Design a multi-device notes app

Clarify concurrent editing, offline duration, attachments, encryption, and collaboration. Define local database, operation log/outbox, server versions, idempotent sync, conflict policy, and tombstones for deletes. Discuss account isolation, schema evolution, sync observability, and recovery from partial uploads.

## Case 3: Design payments on mobile

Treat server as authority for payment state. The client should submit an idempotent intent, show explicit pending/confirmed/failed states, and reconcile after timeouts rather than assuming timeout means failure. Never infer final payment status from local UI state. Cover authentication, risk checks, auditability, duplicate prevention, and support diagnostics without exposing sensitive data.

## Case 4: Design feature rollout for a new architecture

Avoid a flag-day rewrite. Define compatibility seams, migration cohorts, dual-read/dual-write risks, parity metrics, rollback boundaries, and removal criteria for legacy code. Prefer a strangler migration that moves one capability at a time with ownership and measurable exit criteria.

## Whiteboard checklist

- Requirements and non-functional constraints.
- Component and dependency diagram.
- API contracts and data model.
- Persistence, cache, consistency, and synchronization.
- Failure modes, retry, timeout, and idempotency.
- Security and privacy.
- Observability and SLOs.
- Migration, rollout, rollback, and cost.
