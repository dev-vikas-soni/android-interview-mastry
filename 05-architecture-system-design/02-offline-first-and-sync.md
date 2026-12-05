# Offline-First Architecture & Synchronization

## 1. Define offline behavior per use case

Offline-first is not a binary checkbox. For each operation, define what can be read offline, whether writes can be accepted offline, the local source of truth, freshness tolerance, conflict behavior, and how the user learns that a write is pending or failed.

## 2. Read path

A common pattern is local-first observation and network refresh:

~~~mermaid
flowchart TD
    A[Screen subscribes] --> B[Repository observes local DB]
    B --> C[Render cached state]
    A --> D[Refresh policy]
    D --> E[Fetch remote changes]
    E --> F[Validate and map]
    F --> G[Database transaction]
    G --> B
~~~

The database transaction should preserve invariants across related records. UI observes committed state, not a partially updated graph.

## 3. Write path options

- **Online-only write:** send to server, then persist confirmed response. Simple, but unavailable offline.
- **Queued/lazy write:** persist locally as pending, then synchronize later. Better UX for critical offline writes, but requires conflict and retry policy.
- **Outbox pattern:** atomically persist domain change and outbound operation record; a worker sends the operation and marks it complete. Helps avoid losing intent between local commit and network dispatch.

## 4. Conflict resolution

Possible strategies include server-wins/client-wins for low-risk fields, version/ETag-based optimistic concurrency, field-level merge, domain-specific merge where mathematically valid, or user-mediated resolution for high-value conflicting edits.

Last-write-wins is easy but can silently discard user intent when clocks differ or concurrent updates matter. Use server versions/sequence numbers rather than trusting device wall clocks as a global ordering mechanism.

## 5. Reliability concerns

- Stable operation IDs and idempotency keys.
- Exponential backoff with jitter for transient failures.
- Dead-letter/terminal failure state and user-visible recovery.
- Account switching and tenant isolation.
- Schema migration while queued work exists.
- Authentication expiry and revoked permissions.
- Partial synchronization and pagination checkpoints.
- Clock skew and duplicate/out-of-order notifications.

## 6. Staff-level system design prompt

**Design an offline-capable task application for multiple devices.**

Clarify collaboration, conflict policy, attachment size, expected offline duration, data sensitivity, and consistency requirements. Define local persistence, mutation outbox, sync cursor, server versioning, idempotency, conflict resolution, background scheduling, and UI pending/synced states. Explain how you will measure sync lag, failure rate, conflict frequency, and data-loss incidents.

## References
- [Build an offline-first app](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Android data layer](https://developer.android.com/topic/architecture/data-layer)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
