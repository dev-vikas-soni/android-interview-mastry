# Mobile System Design Cases

## 1. A repeatable interview method

Do not start drawing boxes immediately. First clarify product behavior and constraints, then establish quality attributes, define APIs/data, draw components and flows, analyze failure modes, and close with trade-offs and evolution.

1. **Clarify scope:** primary user journeys, platforms, scale, offline behavior, latency, privacy, retention.
2. **Prioritize quality attributes:** availability, consistency, freshness, startup, battery, cost, security.
3. **Define domain model:** entities, ownership, invariants, identifiers, versioning.
4. **Define boundaries:** UI, state holder, domain policy, repository, local store, remote service.
5. **Walk through flows:** read, write, retry, cancellation, process death, account change.
6. **Address operations:** metrics, logs, rollout, migration, incident response.
7. **State trade-offs:** what is intentionally simplified and what would trigger evolution.

A strong senior answer identifies bottlenecks and failure modes. A Staff answer also addresses team ownership, migration, compatibility, and organizational operating model.

## 2. Case: offline-capable activity feed

### Requirements to clarify
- Is the feed chronological or ranked?
- How stale can content be?
- Can users create content offline?
- Are edits/deletes supported?
- Is pagination cursor-based?
- How are deleted or moderated items represented?

### Proposed design
The UI observes a local database. Repository refreshes pages from the backend and transactionally upserts records plus pagination metadata. Stable server IDs preserve item identity. A durable cursor avoids skipping/duplicating records across refresh. Offline writes use an outbox with idempotency keys.

### Failure analysis
A timeout after server acceptance is ambiguous: retry the same operation ID. A cursor must advance only after a page is committed. Deleted content needs tombstones or authoritative refresh semantics. Account changes must isolate cache and queued operations. Avoid unbounded prefetch that drains battery/data.

### Metrics
Feed first-content latency, cache hit rate, refresh success, sync lag, duplicate operation rate, page load latency, crash-free sessions, and battery/network cost.

## 3. Case: messaging

Clarify delivery guarantees, ordering scope, group size, attachment support, offline send, read receipts, and multi-device behavior. Use local message persistence, optimistic pending states, stable client message IDs, server acknowledgement, and idempotent send. WebSocket/push is a delivery optimization; persisted server history and cursor-based reconciliation repair missed events.

Ordering should be scoped (typically conversation sequence), not inferred from client timestamps. Distinguish sent, accepted, delivered, and read. Push notifications are hints and can be delayed or duplicated. Reconnect with backoff and reconcile from last durable cursor. Attachments need resumable upload and content validation.

Discuss encryption and key management if end-to-end encryption is in scope; do not casually add cryptography to an otherwise ordinary messaging design without requirements and specialist review.

## 4. Case: media upload

Use a durable upload record with content URI, metadata, checksum, upload session ID, and progress. Stream file data rather than loading the full file into memory. Use resumable multipart/chunk upload, stable idempotency keys, bounded concurrency, and retry with jitter. Persist enough state to resume after process death.

Handle URI permission expiry, file mutation, low storage, account switching, server session expiry, and duplicate completion callbacks. Validate content type/size on client for UX but enforce security on server. Define cancellation: does it delete local staging, abort remote session, or simply stop current transfer?

## 5. Case: feature flag/config delivery

Define safe defaults, cache TTL, targeting, rollout percentage, kill switch, and behavior when config is unavailable. Fetch config asynchronously and persist validated snapshots. Never let remote config bypass authorization or ship arbitrary executable behavior. Version schemas and tolerate unknown fields. Add audit trail and rollback.

A kill switch must be available before the risky code path is invoked; consider cached flag freshness and what happens when the flag service is down. Measure exposure and outcome, not just fetch success.

## 6. Case: shared KMP domain SDK

Define supported targets, shared behavior, native API ergonomics, threading, cancellation, error mapping, persistence, and version compatibility. Keep a narrow public facade; use platform adapters for lifecycle and native APIs. Test common logic plus actual Swift/Android consumers. Include artifact packaging and release compatibility in the design rather than treating publishing as an afterthought.

## 7. Cross-cutting concerns

### Reliability
Set timeouts, bounded retries, idempotency, circuit breaking where appropriate, and explicit offline behavior. Retry only transient failures; do not retry validation or authorization errors indefinitely.

### Security
Threat-model data at rest/in transit, authentication, authorization, deep links, logs, backups, and account switching. Keep secrets out of logs and route arguments.

### Performance
Budget startup, memory, network, battery, and frame time. Prefer streaming and pagination for large data. Profile on representative low/mid-tier devices.

### Evolution
Use schema migrations, API versioning, staged rollout, feature flags, backwards-compatible changes, and rollback plans. Include old app versions and queued offline work in compatibility analysis.

## 8. Interview scoring rubric

| Dimension | Strong evidence |
|---|---|
| Product thinking | Clarifies user-visible semantics and scope |
| Architecture | Clear ownership and dependency direction |
| Distributed systems | Idempotency, ordering, consistency, reconciliation |
| Mobile expertise | Process death, lifecycle, battery, storage, permissions |
| Quality | Failure matrix, tests, observability |
| Trade-offs | Explains why a simpler option is enough |
| Staff scope | Migration, team boundaries, governance, measurable outcomes |

## 9. Practice prompts

1. Design a feed that works for 72 hours offline.
2. Design upload of multi-gigabyte media over unstable networks.
3. Design messaging with multi-device reconciliation.
4. Design a feature flag system with emergency kill switch.
5. Design a KMP SDK consumed by Android and Swift clients.
6. Migrate a monolithic app to feature modules without freezing delivery.

For every prompt, draw read/write sequence diagrams, list three failure cases, define metrics, and state the first scaling bottleneck.

## 10. Worked Staff answer: design an offline-first upload system

**Clarify the contract.** I ask whether upload must survive process death, whether users can cancel, maximum file size, supported URI sources, account switching, resumability, duplicate semantics, and whether completion must be exact or eventually consistent.

**Model the operation.** Persist an upload record before scheduling: operation ID, account/tenant ID, content URI and permission state, file metadata/checksum, remote session ID, byte progress, retry state and terminal status. Keep large bytes out of WorkManager input. The UI observes the database; it does not own the upload lifetime.

**Execute safely.** A worker claims a bounded amount of work, obtains credentials for the recorded account, creates or resumes a server upload session, streams chunks, and checkpoints acknowledged offsets. Each remote side effect carries a stable idempotency key. A timeout after server acceptance is ambiguous, so retry with the same identity and reconcile status rather than create a new upload.

**Handle failures.** Network loss pauses/retries with backoff; permanent authorization failure stops and surfaces a sign-in/account issue; expired sessions are recreated according to backend semantics; URI permission loss is actionable; logout prevents credentials from crossing accounts. Cancellation is best-effort remote abort plus a durable local state transition, not a promise that already-uploaded bytes vanished.

**Observe and roll out.** Measure enqueue-to-start delay, upload throughput, retry/duplicate rate, resume success, terminal failure, battery/network cost and user cancellation. Roll out behind a flag, compare cohorts, and retain a kill switch that prevents new work without corrupting existing resumable records.

**Trade-offs.** I prefer a database-backed outbox plus WorkManager over a custom always-on service because the work is deferrable and must survive process death. If product requirements later demand immediate continuous transfer with visible progress, I revisit foreground-service eligibility and current platform restrictions.

## 11. System-design precision checklist

- State ordering scope explicitly: global order is rarely necessary; conversation or entity sequence is often sufficient.
- A client timestamp is not a trusted ordering authority across devices with skewed clocks.
- Idempotency only works when the receiver stores/enforces the operation key for an appropriate retention period.
- Retry policy must distinguish transient, permanent and ambiguous outcomes. A timeout is often ambiguous, not proof that the server did nothing.
- Offline conflict resolution is a product policy (last-write-wins, field merge, server authority, user resolution), not a generic database feature.
- Capacity estimates should expose assumptions and units. Distinguish peak from average, request count from bytes, and logical events from physical retries.
