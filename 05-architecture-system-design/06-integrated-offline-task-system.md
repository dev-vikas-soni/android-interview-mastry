# Architecture & System Design — Integrated Offline-Capable Task App

This case study is a worked interview design. It combines app boundaries, local persistence, sync, conflicts, account isolation, background scheduling, observability and incremental migration.

## 1. Clarify requirements before drawing components

Assume users can:
- Browse assigned tasks and task details offline after an initial sync.
- Create and edit tasks offline.
- Use the same account on multiple devices.
- Attach photos to tasks.
- Expect pending edits to survive process death and device restart.
- See whether a change is local-only, syncing, confirmed, conflicted or rejected.

Clarify before implementation: maximum offline duration, attachment size, collaboration/concurrent-edit frequency, whether task ordering matters, data retention after logout, encryption requirements, and which fields can be merged. Do not assume all fields are safely last-write-wins.

## 2. State the invariants

1. A user-visible "saved offline" acknowledgement means the local transaction committed.
2. A server-confirmed state is shown only after server acknowledgement or authoritative reconciliation.
3. Every mutation has a stable operation ID and account owner.
4. Retrying the same logical operation cannot create a duplicate server effect.
5. Per-task dependent operations preserve required order.
6. A stale server response cannot silently erase a newer local edit.
7. Account A's queued operation is never sent with account B's credentials.
8. A process restart can resume sync from durable state.
9. A conflict preserves the user's intent until an explicit resolution policy runs.

## 3. Component and dependency design

~~~text
:app
  -> :feature:tasks
       -> :core:domain
       -> :core:designsystem
  -> :core:data
       -> :core:domain
       -> :core:database
       -> :core:network
  -> :core:sync
       -> :core:data
       -> WorkManager integration

:core:domain
  - Task, TaskId, AccountId
  - task mutation policies
  - repository contracts
  - conflict/result types
~~~

The domain module owns business rules and should not depend on Room, Retrofit or Android framework types. Data implements repository contracts. The sync module owns durable dispatch and WorkManager integration. Feature modules render immutable state and send intents; they do not implement synchronization policy.

Avoid creating a separate module for every class. Split when the boundary gives independent ownership, controlled dependency direction, build isolation or a meaningful reuse contract.

## 4. Data model and durable operation log

A simplified conceptual model:

~~~text
Task(
  task_id, account_id, title, description,
  server_version, local_revision, updated_at
)

Outbox(
  operation_id, account_id, aggregate_id,
  aggregate_sequence, schema_version, payload,
  state, attempt_count, next_attempt_at,
  lease_until, last_error_category
)

SyncCursor(
  account_id, cursor, committed_at
)
~~~

The actual database should normalize/index according to query patterns and protect sensitive payloads according to the threat model. Do not store bearer tokens in the outbox. Operation payloads need a schema version because app upgrades can occur while work is pending.

When the user edits a task, update the local task and insert its outbox operation in one Room transaction. Only after commit should the UI show "saved offline." Work enqueue is a separate system and is not atomic with the database commit; therefore a startup/periodic reconciler must find pending outbox records and ensure eligible work is scheduled.

## 5. Read path

The UI observes the local database. Initial rendering does not wait for the network. Refresh fetches a page/delta from the server, validates account and version metadata, and applies entity changes plus the new sync cursor in one database transaction.

Never advance the cursor in a separate transaction before applying its page. A crash between cursor advancement and entity commit can skip server changes permanently. If entities commit but cursor does not, replay must be safe through idempotent upserts.

For paginated responses, absence from one page is not deletion. Use explicit tombstones or a server-defined delta protocol. Only a complete authoritative snapshot can justify scoped delete-missing behavior.

## 6. Write path and idempotency

~~~text
User intent
   |
   v
Room transaction:
  update local task
  insert outbox operation with stable ID
   |
   v
UI shows PendingSync
   |
   v
WorkManager schedules eligible dispatch
   |
   v
Dispatcher atomically claims bounded operations
   |
   v
Send operation ID + expected server version
   |
   +--> accepted: persist acknowledgement and new server version
   |
   +--> conflict: persist conflict state and preserve local intent
   |
   +--> transient: bounded retry with backoff/jitter
   |
   +--> permanent rejection: terminal state + user recovery
~~~

The server must enforce idempotency for the operation ID and define its scope/retention. If the server commits but the response is lost, the client retries the same ID and receives the same logical outcome. A client-generated UUID without server enforcement does not provide deduplication.

Use expected-version/ETag checks for concurrent edits. The server should return enough information for the client to reconcile the current canonical version. Define whether non-conflicting fields can merge and which fields require user resolution.

## 7. Ordering and concurrency

Ordering is generally required per aggregate, not globally. If operation 12 edits a task created by operation 11, operation 12 must not overtake it. Unrelated task operations may proceed concurrently within a bounded limit.

Use a lease/claim mechanism if multiple workers can dispatch. Do not hold a database transaction during network I/O. An expired lease makes the operation eligible again with the same operation ID. A poison operation should move to a terminal conflict/rejected state rather than retry forever and block all later work for that task.

Concurrency limits are not rate limits. If the server imposes a request rate, use explicit rate limiting and honor server retry hints.

## 8. Attachments

Do not load an entire photo into memory. Persist a stable attachment operation ID, content URI and durable URI permission where required. Stream bounded chunks, persist acknowledged offsets/session metadata, and resume after validating the server upload session. Define checksums, chunk ordering, finalization, cancellation and expired-session behavior.

If the app needs to retain the file beyond the URI grant lifetime, copy it into app-managed storage according to product retention policy. Treat attachment upload and task mutation as separate durable operations with an explicit dependency: the task may reference the attachment only after upload confirmation, or the backend must support a staged attachment token.

## 9. Account and security boundaries

Every task, cursor and outbox operation is scoped to an account. Before dispatch, verify the operation owner against the authenticated session. On logout, pause/cancel account work and apply the product's data-retention policy. Never silently send old-account work under a newly authenticated account.

Protect sensitive local data at rest according to the threat model, redact payloads and tokens from logs, and enforce authorization on the server. Client-side account partitioning is defense in depth, not a substitute for backend access control.

## 10. Failure walkthrough

| Failure | Recovery |
|---|---|
| Process dies after local transaction, before enqueue | Reconciler finds pending outbox row |
| Server commits, response lost | Retry same operation ID; server deduplicates |
| Process dies after response, before local ack | Retry/reconcile same operation ID |
| Two devices edit same version | Version conflict and explicit merge/resolution |
| User signs out before retry | Pause old account operation; never use new account token |
| App upgrades with pending old payload | Migrate or continue supporting operation schema version |
| One operation is permanently invalid | Mark terminal; unblock/rebase dependents by policy |
| Attachment session expires | Reconcile or start a new upload session without duplicate final asset |

## 11. Testing strategy

- **Domain tests:** allowed state transitions, field merge rules, version conflict policy.
- **Room tests:** local mutation plus outbox atomicity; cursor plus page atomicity; migration from every supported schema.
- **Dispatcher tests:** bounded claim, lease expiry, per-aggregate ordering, retry budget and cancellation.
- **API contract tests:** idempotency, expected-version behavior, duplicate requests and conflict payloads.
- **WorkManager tests:** constraints, unique work, process recreation and retry state.
- **End-to-end tests:** offline edit, force-stop/relaunch, second-device conflict, logout/account switch and attachment resume.

Use deterministic fakes to control completion order, but do not claim a fake proves server idempotency. That guarantee needs backend contract/integration tests.

## 12. Observability and rollout

Track sync queue depth/age, operation success and terminal failure rates, retry distribution, conflict rate, attachment resume success, cursor lag, duplicate suppression, and time from local save to server confirmation. Segment by app version, OS, network class and account cohort while minimizing personal data.

Roll out protocol changes compatibly. The server should tolerate supported older operation schema versions during the app upgrade window. Use staged rollout, feature flags where appropriate, dashboards and rollback criteria. Database migrations must preserve pending outbox records; destructive migration that drops queued user intent is unacceptable.

## 13. Staff-level interview answer

"I would start by defining what saved means and which operations are allowed offline. The local database is the read source for the UI, and a user mutation plus outbox record commits atomically. A durable dispatcher schedules bounded work, preserves per-task ordering, and sends stable operation IDs with expected server versions. Server idempotency handles ambiguous timeouts; version conflicts preserve local intent rather than silently overwriting it. The sync cursor commits atomically with the page it represents. Every row and operation is account-scoped, and account switching cannot change the credentials used for old work. I would verify process death, duplicate delivery, concurrent edits and schema upgrades with deterministic tests plus backend contract tests. In production I would measure queue age, sync lag, conflict rate and terminal failures, then roll out protocol changes compatibly."

## 14. Exercises and acceptance criteria

1. Implement the local task edit plus outbox insert in one transaction.
2. Simulate process death before scheduling and implement reconciliation.
3. Simulate server commit followed by lost response and prove idempotent retry.
4. Implement per-task ordering with bounded parallelism across tasks.
5. Add version conflict handling that preserves local intent.
6. Test account switch while work is pending.
7. Add a versioned operation payload and migration test.
8. Define metrics, rollout gates and rollback conditions.

A strong solution makes durable state and ownership explicit, handles ambiguous remote outcomes, prevents cross-account execution, survives app upgrades, and has tests for failure sequences—not just happy-path API responses.

**Validation status:** This is a design case study with illustrative data structures and flow diagrams, not a runnable app module. The architecture folder received static documentation review; no Android compilation, Room migration test, WorkManager integration test or backend contract test was executed.
