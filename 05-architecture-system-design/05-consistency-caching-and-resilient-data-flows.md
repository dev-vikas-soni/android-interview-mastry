# Consistency, Caching, and Resilient Data Flows

Mobile apps keep several copies of information: a server database, local database, in-memory cache, and sometimes a queue of pending writes. The hard problem is deciding which copy is trusted, how copies become consistent, and what the user sees while they disagree.

## 1. Define the data contract first

For every important entity, ask:
- Who can change it: this device, another device, an administrator, or an automated process?
- Is the server authoritative, or can the client create records offline?
- Can the same record be edited on two devices?
- How stale can a read be?
- Does a mutation need immediate confirmation or can it remain pending?
- What must survive process death, device restart, sign-out, and reinstall?

A product catalogue can tolerate stale reads. A payment status must never be guessed from a local optimistic update.

## 2. Choose one read source for the UI

For a typical feed, make the local database the source observed by the UI. The repository refreshes that database from the network. This avoids a screen that switches between unrelated cache and network states.

The refresh must be transactional. If a response represents a complete snapshot, upsert the new rows and remove missing rows in one transaction. If it represents one page, deletion must be scoped to that page. Never apply snapshot deletion rules to a paginated response.

## 3. Give the cache a freshness policy

| Policy | Behavior | Good fit |
|---|---|---|
| Cache-first | Show cache, refresh in background | Feeds and catalogues |
| Network-first | Try network, fall back to cache | Freshness-sensitive reads |
| Stale-while-revalidate | Show cache immediately, then refresh | Most read-heavy screens |
| Cache-only | Never make a network request | Offline or privacy-sensitive views |

Store freshness metadata such as server revision, ETag, sync cursor, or update time. A device timestamp alone does not prove ordering because clocks can be wrong. HTTP caching and domain synchronization are also different concerns: HTTP controls response reuse, while domain sync controls entities and pending writes.

## 4. Model mutations as explicit states

A boolean called isSynced is often too weak. A useful persisted state model is:

- PENDING: saved locally and waiting to send.
- IN_FLIGHT: a request is being attempted.
- CONFIRMED: the server accepted the operation.
- RETRYABLE_FAILURE: a temporary failure occurred.
- CONFLICT: server state changed and needs a policy or user decision.
- REJECTED: permanent validation or authorization failure.

Persist the operation before scheduling work. Give it a stable operation ID and send that ID as an idempotency key. The server must enforce idempotency; a client UUID alone cannot prevent duplicate effects.

## 5. Resolve concurrent edits deliberately

If a user edits a profile offline and then edits it on the web, silently overwriting the web edit can destroy data.

Common policies:
1. Last-write-wins: simple, but needs a trusted ordering rule and can discard edits.
2. Field-level merge: useful when fields are independent, unsafe when fields have invariants.
3. Version check: send the version the client edited; reject stale updates as conflicts.
4. Domain-specific merge: useful when business meaning is known.
5. User resolution: appropriate when neither change can safely win automatically.

Timestamps alone do not solve conflicts. Clock skew, delayed delivery, and multiple writers make that unsafe.

## 6. Retry without causing a retry storm

Use bounded exponential backoff with jitter. Retry only errors that may be temporary. Respect server retry hints where supported. Do not retry authentication failures forever.

A robust worker should:
- Load a bounded batch of pending operations.
- Preserve per-entity ordering when operations depend on one another.
- Reuse a stable idempotency key for each logical operation.
- Stop or pause on permanent rejection or conflict.
- Persist attempt count and next eligible time.
- Avoid holding a database transaction while waiting for the network.
- Re-check account identity before sending.

A single global worker can cause head-of-line blocking. Per-account or per-aggregate scheduling may help, but adds coordination cost.

## 7. Keep account boundaries hard

Partition local rows and queued mutations by account or tenant. On sign-out, decide whether private cached data is deleted, retained encrypted for a short period, or preserved for a supported account-switch flow.

Never send account A's pending operation with account B's token. Bind the account ID to the outbox record and validate it immediately before the request.

## 8. Test observable invariants

- Cached data remains visible while refresh is delayed.
- Failed refresh does not erase the last good snapshot.
- Process restart does not lose a pending mutation.
- Repeating an operation does not create a duplicate server effect.
- A stale version produces the documented conflict state.
- Sign-out prevents old-account work running under a new account.
- Partial pagination does not delete records from other pages.
- An old response cannot overwrite a newer server revision.

Use fake APIs for deterministic unit tests, Room tests for transactions, and WorkManager tests for scheduling. Backend contract tests are needed for idempotency and conflict behavior; client fakes cannot prove server guarantees.

## 9. Interview scenario

**Interviewer:** A user edits an order offline, taps Save twice, force-stops the app, then opens it on another device. How do you prevent data loss and duplicate updates?

**Strong answer:**

"I would clarify whether the order can be edited concurrently and which system is authoritative. On this device I would save the edit and an outbox operation in one Room transaction. The UI would show that the change is pending rather than pretending the server confirmed it. The operation would have a stable ID, and the backend would enforce that ID as an idempotency key. WorkManager would retry with bounded backoff. I would include the order version in the request so a concurrent edit becomes an explicit conflict rather than a silent overwrite. I would test process death, duplicate taps, repeated delivery, account switching, and conflict resolution."

Follow-ups:
- What if the server commits but the response is lost?
- What if two pending edits depend on each other?
- What if the user signs out before sync completes?
- When is optimistic UI unsafe?
- How would you observe sync age and conflict rate?

## 10. Design review checklist

Is the authoritative owner clear? Are required state transitions persisted? Are duplicate delivery and out-of-order responses safe? Is conflict behavior explicit? Are retries bounded and observable? Are account boundaries enforced? Can tests reproduce the important failure sequences?

A strong design is not the one with the most layers. It is the one whose data behavior remains understandable when the network, process, or another device behaves unexpectedly.

## Senior-level consistency and caching answers

### “Is cache invalidation just a TTL?”
No. TTL is one freshness policy. Correctness also depends on source of truth, mutation semantics, versioning, account isolation, invalidation events, stale-while-revalidate behavior and conflict resolution. I define acceptable staleness per data type and measure it.

### “What does offline-first mean?”
The local source of truth drives reads and UI state; remote synchronization updates that local model. It does not mean every operation can be completed offline. I classify commands as locally accepted, queued, rejected or requiring connectivity, and communicate pending/confirmed status accurately.

### “How do you resolve concurrent edits?”
Choose a domain-specific policy: server authority, version-based optimistic concurrency, field merge, CRDT where its assumptions fit, or explicit user resolution. Last-write-wins using client wall clocks can lose updates under clock skew. I persist operation identity and server versions so retries and reconciliation are deterministic.
## 11. Snapshot replacement versus incremental sync

A full snapshot and a page/delta response have different deletion semantics. For a complete authoritative snapshot, replace/upsert and delete-missing can happen transactionally within the defined scope. For incremental sync, absence from one page does not mean deletion. Use tombstones/change records or a server-issued cursor that defines the delta window.

Persist the cursor in the same transaction as the data it represents. If the app commits the cursor before committing the corresponding entities, a crash can permanently skip data. If it commits entities but not the cursor, replay must be safe through idempotent upserts.

## 12. Prevent stale responses from winning

Two refreshes can complete out of order. Use server versions/ETags where available; a local request generation can prevent an older in-flight response from overwriting a newer user intent, but it is not a substitute for server version ordering across devices. Define whether refresh is latest-request-wins, highest-server-version-wins, or merge-by-entity-version.

Test the race by controlling completion order. Include pagination responses, not just a single refresh, because an older page can arrive after a newer deletion or update.

## 13. Cache key and invalidation design

A cache key should include every dimension that changes the representation: account/tenant, locale, query/filter, sort order, page/cursor, feature entitlement and relevant API version. Omitting account identity can become a privacy vulnerability, not merely a stale-data bug.

Define invalidation triggers: mutation acknowledgement, account switch, permission change, schema migration, server push, TTL expiry, or explicit refresh. Bound memory/disk usage and avoid caching authorization failures or user-specific errors as shared data.

## 14. Consistency test matrix

| Scenario | Required invariant |
|---|---|
| Cursor and page transaction crash | No changes are permanently skipped |
| Old response arrives after new response | Stale data cannot overwrite newer authoritative state |
| Partial page omits existing row | Unrelated rows are not deleted |
| Account changes during retry | Old operation never uses new account identity |
| Duplicate acknowledgement arrives | State transition remains idempotent |
| Cache entry is reused across locale/tenant | Representation and ownership remain correct |
| Server returns conflict | Local intent is preserved or resolved by explicit policy |
| Disk is full during local save | UI does not claim durable success |
