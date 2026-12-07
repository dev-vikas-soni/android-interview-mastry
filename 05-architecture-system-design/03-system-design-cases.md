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
## 9. Capacity estimation and API contracts

A senior mobile system-design answer should quantify order of magnitude rather than invent false precision. State assumptions, calculate, then identify the bottleneck that would change the design.

For example, if a feed page contains 30 items averaging 2 KB of JSON metadata, the payload is roughly 60 KB before protocol/compression overhead. If each item also triggers a 300 KB image request, image transfer dominates metadata by orders of magnitude. This suggests image resizing/CDN variants, caching and bounded prefetch matter more than shaving a few JSON fields. Replace assumptions with measured production distributions.

For each API, define stable resource/operation identifiers, pagination cursor semantics, version/ETag behavior, idempotency-key scope and retention, typed error categories, retry hints, account ownership, payload limits and partial-response behavior. Omitting idempotency and version semantics leaves the client unable to recover safely from ambiguous timeouts and concurrent edits.

## 10. Case: large media upload

Clarify maximum file size, background/foreground expectations, resumability, encryption, retention, metered-network policy and cancellation. Avoid loading the entire file into memory. Persist an upload operation ID, source URI and granted URI permission where applicable; stream bounded chunks; persist acknowledged offsets/session tokens; and resume only after validating the remote session.

Use a stable idempotency/session identity so a lost response does not create duplicate media. The server must define chunk numbering, checksum validation, finalization semantics and expired-session behavior. WorkManager may schedule deferrable uploads; a qualifying user-visible ongoing transfer may require a foreground execution path under current platform rules. Explain the UX if the OS delays background work.

## 11. Case: account and session architecture

Clarify whether multiple accounts can be active, whether data is tenant-scoped, and what happens to offline work on logout. Keep authentication/session state separate from domain entities. Every cached row and queued operation should carry account ownership. On account switch, cancel or pause old-account work, never send it using the new account's credentials, and apply the agreed retention/deletion policy.

Refresh-token rotation requires serialized refresh or a single-flight mechanism so concurrent unauthorized responses do not race and invalidate each other's tokens. A failed refresh should transition the session to reauthentication, not cause an infinite retry loop. Do not log tokens or authorization headers.

## 12. Case: architecture migration without a rewrite

Start by defining the desired dependency rule and one vertical slice. Add adapters around legacy APIs, migrate one feature behind a stable contract, and measure the result. Keep old and new paths observable during rollout where safe. Define a rollback switch and data compatibility strategy before changing persistence schemas. Migrate by business capability and team ownership, not by moving every file into newly named layers.

A useful migration scorecard includes build graph/cycle count, affected modules per change, build time, duplicate business rules, test isolation, incident rate and lead time. Do not claim architecture improved solely because the package tree looks cleaner.

## 13. System design scoring rubric

A strong answer earns evidence in these areas:
- Requirements and explicit non-goals.
- Domain invariants and ownership.
- API/data model, identity, versioning and pagination.
- Read/write flows including offline and process death.
- Concurrency, idempotency and conflict behavior.
- Security/privacy and account isolation.
- Capacity/performance/battery considerations.
- Observability, rollout, migration and rollback.
- Trade-offs and triggers for future evolution.
