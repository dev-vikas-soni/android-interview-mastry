# Offline-First Architecture & Synchronization

## In simple terms

Offline-first means the app can still show useful data, and sometimes accept changes, when the network is not available. A common design saves data on the phone first and sends changes to the server later. The hard part is handling retries and cases where the phone and server both change the same data.


## 1. Define offline behavior per use case

Offline-first is not a binary checkbox. For each operation, define what can be read offline, whether writes can be accepted offline, the local source of truth, freshness tolerance, conflict behavior, and how the user learns that a write is pending or failed.

Separate read availability from write acceptance. A screen may display cached content while requiring connectivity for a destructive action. Another feature may accept offline edits and synchronize later. Product requirements should define what "saved" means to the user: stored locally, acknowledged by server, or visible on all devices.

## 2. Read path

A common pattern is local-first observation and network refresh:

```mermaid
flowchart TD
    A[Screen subscribes] --> B[Repository observes local DB]
    B --> C[Render cached state]
    A --> D[Refresh policy]
    D --> E[Fetch remote changes]
    E --> F[Validate and map]
    F --> G[Database transaction]
    G --> B
```

The database transaction should preserve invariants across related records. UI observes committed state, not a partially updated graph. Define cache freshness using server version, ETag, timestamp, or sync cursor where possible; device wall-clock time alone is unreliable. Pagination and incremental sync need durable checkpoints so process death does not lose progress.

## 3. Write path options

- **Online-only write:** send to server, then persist confirmed response. Simple, but unavailable offline.
- **Queued/lazy write:** persist locally as pending, then synchronize later. Better UX for critical offline writes, but requires conflict and retry policy.
- **Outbox pattern:** atomically persist domain change and outbound operation record; a worker sends the operation and marks it complete. Helps avoid losing intent between local commit and network dispatch.

The outbox transaction should write both the local domain mutation and an operation record in one database transaction. A worker claims pending operations, sends them with a stable operation ID, and records acknowledgement. If the process dies after server success but before local acknowledgement, the same operation ID is retried and the server deduplicates it. Avoid claiming exactly-once delivery; practical systems use at-least-once attempts plus idempotent processing.

## 4. Conflict resolution

Possible strategies include server-wins/client-wins for low-risk fields, version/ETag-based optimistic concurrency, field-level merge, domain-specific merge where mathematically valid, or user-mediated resolution for high-value conflicting edits.

Last-write-wins is easy but can silently discard user intent when clocks differ or concurrent updates matter. Use server versions/sequence numbers rather than trusting device wall clocks as a global ordering mechanism. For collaborative ordered data, consider operation-based or CRDT-inspired approaches only when the domain justifies their complexity; they are not a universal sync solution.

A conflict policy must specify what happens to the local pending edit, whether the user is notified, whether automatic merge is deterministic, and how the resolution is audited. Never silently overwrite high-value user content without a product-approved policy.

## 5. Sync protocol design

A robust sync contract usually needs:
- Stable client operation IDs and idempotency keys.
- Server-issued entity versions or ETags for optimistic concurrency.
- A durable cursor/change token for incremental downloads.
- Pagination semantics that remain correct while data changes.
- Tombstones or deletion markers so offline clients learn about deletes.
- Explicit account/tenant identity on queued operations.
- Schema/version handling for operations created by older app releases.

Define ordering guarantees. Does the server accept operations out of order? Can one operation depend on another? If so, persist dependency metadata and process in a safe order. Avoid using one global queue if unrelated entities can progress independently.

## 6. Reliability concerns

- Stable operation IDs and idempotency keys.
- Exponential backoff with jitter for transient failures.
- Dead-letter/terminal failure state and user-visible recovery.
- Account switching and tenant isolation.
- Schema migration while queued work exists.
- Authentication expiry and revoked permissions.
- Partial synchronization and pagination checkpoints.
- Clock skew and duplicate/out-of-order notifications.

Classify errors: network unavailable and selected 5xx may retry; validation errors require user correction; authorization failures require reauthentication or operation rejection; conflicts require merge/rebase; expired credentials should trigger a bounded refresh flow. Prevent retry storms with backoff, jitter, server Retry-After support, and per-account concurrency limits.

## 7. Security and privacy

Queued operations may contain sensitive data. Apply at-rest protection appropriate to the threat model, avoid logging payloads/tokens, and clear or isolate account-scoped data on logout. A worker must verify the current account matches the operation owner before sending. Handle revocation and data-retention requirements explicitly. Do not treat local encryption as a substitute for authorization on the server.

## 8. Observability and operations

Measure sync lag, pending queue age/depth, retry count, conflict rate, terminal failure rate, bytes transferred, and reconciliation outcomes. Segment by app version, OS, network type, and account cohort without collecting unnecessary personal data. Alert on sustained queue growth or data-loss indicators, not every transient offline retry. Provide support tooling to inspect operation IDs and states safely.

## 9. Staff-level system design prompt

**Design an offline-capable task application for multiple devices.**

Clarify collaboration, conflict policy, attachment size, expected offline duration, data sensitivity, and consistency requirements. Define local persistence, mutation outbox, sync cursor, server versioning, idempotency, conflict resolution, background scheduling, and UI pending/synced states. Explain how you will measure sync lag, failure rate, conflict frequency, and data-loss incidents.

## 10. Follow-up questions and answer signals

- **Can you guarantee exactly-once sync?** Not across unreliable networks and process crashes in the general case; use at-least-once delivery with idempotent server handling.
- **What if the app upgrades with queued old operations?** Version operation schemas, migrate or support old payloads, and define terminal handling for incompatible operations.
- **What if the user logs out?** Bind queued work to account identity; pause/reject it and isolate/delete data according to product policy.
- **What if a deletion happens on another device?** Propagate tombstones/change markers until clients have advanced beyond the deletion version.
- **How do you avoid duplicate uploads?** Stable upload/session IDs, server idempotency, resumable offsets, and reconciliation after ambiguous timeouts.

## 11. Practice lab

Implement a Room-backed outbox and WorkManager dispatcher. Simulate offline edits from two devices, conflicting updates, duplicate delivery, server acknowledgement followed by client crash, account switching, and app schema upgrade. Write invariant tests proving no acknowledged operation is applied twice and no local edit disappears silently.

## References
- [Build an offline-first app](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Android data layer](https://developer.android.com/topic/architecture/data-layer)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
## 12. A concrete outbox record and dispatcher contract

A durable outbox record needs enough information to resume safely after process death and app upgrade. A representative schema:

~~~kotlin
data class OutboxOperation(
    val operationId: String,
    val accountId: String,
    val aggregateId: String,
    val sequence: Long,
    val schemaVersion: Int,
    val payload: ByteArray,
    val state: OutboxState,
    val attemptCount: Int,
    val nextAttemptAtEpochMillis: Long,
)
~~~

This is not a universal schema: payload encryption, retention, indexing, format and migration policy depend on the threat model and product. Never persist an access token inside the operation. Resolve credentials at execution time only after verifying the operation's account owner.

A dispatcher should claim a bounded batch transactionally, but must not hold the database transaction open during network I/O. If multiple workers can run, use a lease/claim token with expiry or an equivalent atomic claim protocol. After a crash, an expired claim becomes eligible again with the same operation ID. Server idempotency handles the ambiguous case where the server committed but the client did not record acknowledgement.

## 13. Ordering, dependencies and poison operations

Ordering is usually per aggregate, not global. CreateOrder must precede UpdateOrderAddress, while an unrelated profile update can proceed independently. Persist dependency or sequence metadata and prevent later operations from bypassing an unresolved predecessor when the domain requires ordering.

A permanently invalid operation must not retry forever and block its aggregate. Move it to a terminal rejected/conflict state, preserve enough diagnostic metadata for support, and provide a user recovery path. Define whether later dependent operations are cancelled, held, or rebased.

## 14. Sync protocol review checklist

Test these sequences, not just individual API calls:
1. Local transaction commits, process dies before work is enqueued.
2. Worker sends request, server commits, response is lost.
3. Worker receives response, process dies before local acknowledgement.
4. Two devices edit the same version concurrently.
5. User signs out and another account signs in before retry.
6. App upgrades while old-schema operations remain pending.
7. A deletion arrives before an older page response.
8. A poison operation blocks later work for the same aggregate.

The first case is why durable outbox scanning/re-enqueue is needed: database commit and WorkManager enqueue are not one atomic transaction. On startup or scheduled maintenance, reconcile pending outbox records with scheduled work rather than assuming enqueue always succeeded.
