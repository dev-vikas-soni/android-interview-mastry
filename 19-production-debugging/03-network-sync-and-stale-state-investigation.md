# Network, Sync & Stale-State Production Debugging

Many mobile production bugs are not crashes. Users see stale content, duplicate actions, endless loading, missing uploads, or data from the wrong account. Debug these as state and ownership problems across client, network, server, and persistence boundaries.

## 1. Start with the user-visible invariant

Examples:
- A saved item eventually appears on every signed-in device.
- A payment-like write is not duplicated by retry.
- A newer search query cannot be overwritten by an older response.
- Account A data is never displayed or uploaded under account B.
- A queued operation eventually reaches success or a visible terminal failure.

Write the invariant before looking at code. It tells you which evidence matters.

## 2. Trace one operation end to end

Use a stable operation/request ID. Follow:
1. User action and UI event.
2. Local state/database write.
3. Queue/enqueue decision.
4. Worker or coroutine start.
5. Request construction and account identity.
6. Network response or timeout.
7. Retry/backoff decision.
8. Server acknowledgement.
9. Local reconciliation.
10. UI state update.

Log metadata, not secrets or payloads. A correlation ID lets teams connect events without exposing user data.

## 3. Retry storms and duplicate writes

Check whether the UI, repository, HTTP client, and worker each retry independently. Multiple retry layers can multiply attempts. Use one clear retry owner for each operation and distinguish transient failures from permanent validation/auth errors.

For writes, use a stable idempotency key accepted by the server. A client timeout does not prove the server failed to process the request. Retrying without idempotency can create duplicates.

Use bounded exponential backoff with jitter where appropriate. Respect server rate limits and Retry-After. Stop retrying when the account is logged out or authorization is permanently invalid.

## 4. Stale response overwrites new state

For search or filters, attach a generation/query identity to each request. Cancel obsolete work when safe and verify that only the current generation can publish. Cancellation is cooperative; a callback or non-cancellable API may still complete, so guard the state update too.

Test by controlling response order: start request A, start request B, complete B, then complete A. The UI must still show B.

## 5. Offline sync and conflict handling

Clarify whether the server or local device wins, whether edits can merge, and how users see conflicts. A durable outbox stores pending operations with stable IDs and status. A worker sends them when constraints permit. Server acknowledgement and local state update should be recoverable if the process dies between them.

Test:
- Process death after local write.
- Server success followed by client timeout.
- Duplicate worker execution.
- Network loss during upload.
- Account switch with queued operations.
- Schema migration while operations are pending.
- Two devices editing the same record.

## 6. Cache and account isolation

Cache keys must include every dimension that changes the data, including account/tenant and relevant query parameters. Clear or partition caches on logout/account switch. Avoid global singleton caches keyed only by resource ID when the same ID can exist in different accounts.

## 7. Production debugging workflow

1. Identify affected users/cohort and exact invariant violation.
2. Pick a single operation ID and reconstruct its timeline.
3. Compare client, server, and local database evidence.
4. Check retries, cancellation, duplicate collectors, and cache keys.
5. Mitigate unsafe writes or account leakage immediately.
6. Repair/reconcile affected data if possible.
7. Add a deterministic failure-injection test.
8. Monitor completion, duplicate, stale-state, and sync-lag metrics.

## 8. Interview scenario

**Users report that an uploaded item appears twice after poor network connectivity.**

Ask whether the server processed the first request before the client timed out. Inspect operation IDs, retry layers, and server deduplication. Add an idempotency key and reconcile local state by operation ID. Test server-success/client-timeout and repeated worker execution.

## 9. Practice lab

Build a fake API that can delay, drop, duplicate, and reorder responses. Implement a repository with local persistence and retry. Verify latest-query-wins, idempotent writes, account isolation, and recovery after process restart.

## References
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Android offline-first guidance](https://developer.android.com/topic/architecture/data-layer/offline-first)
- [Kotlin Flow](https://kotlinlang.org/docs/flow.html)

## Senior-level sync follow-ups

### “The server committed but the client timed out. What is the correct retry?”
Retry with the same server-enforced idempotency key or query operation status; do not create a new operation identity. Reconcile the server result into local state. A timeout is an unknown outcome, not a failed commit.

### “How do you prove account isolation?”
Persist account identity with every queued operation and cache namespace. Switch accounts between enqueue and execution in tests, then verify credentials and data scope remain bound to the original account or the operation is safely paused/cancelled. Never substitute the currently active account silently.
