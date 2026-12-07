# Cross-Layer Incident Walkthrough — Duplicate Uploads and Stale UI

## Symptom
Users report that a photo upload appears twice on one device, while another device sometimes shows the older caption. There is no crash spike. Treat this as a consistency and observability incident spanning UI, local persistence, worker scheduling, network, backend, and cache.

## Establish the invariant
One user action creates one logical upload. Retries and process restarts must not create duplicate server assets. A newer confirmed caption must not be replaced by an older response. Account A's pending upload must never execute under account B.

## Trace evidence
Use operation ID, asset ID, account scope (non-sensitive opaque identifier), app version, attempt number, local revision, server version, and timestamps. Follow the event from user action through local transaction, work enqueue, worker claim, request, server commit, response, local acknowledgement, and UI observation. Never log raw image bytes, tokens, or personal metadata.

## Competing hypotheses
- UI click listener fires twice.
- Database transaction inserts two operations.
- Worker enqueue duplicates and server lacks idempotency.
- Server commits once but client retries with a new ID.
- Response is lost and local acknowledgement never commits.
- An older fetch overwrites a newer local revision.
- Cache key omits account or representation dimension.

For each hypothesis, identify a falsifying observation. Do not patch the first plausible layer without evidence.

## Mitigation
If duplicate writes are ongoing, disable automatic retry only if a safe status-query/reconciliation path exists. Preserve pending operation IDs. Add server-side deduplication or reconcile existing duplicates before retrying. Prevent stale UI overwrite using server/local versions and explicit conflict policy.

## Permanent fixes
- Atomic local asset/outbox transaction.
- Stable idempotency identity across retries.
- Server deduplication and status lookup.
- Atomic acknowledgement and version reconciliation.
- Cache key includes account, asset, variant, and representation version.
- Tests for response loss after commit and out-of-order fetch completion.
- Metrics for queue age, attempt count, duplicate suppression, stale overwrite, and terminal failures.

## Interview answer
"I'd trace one logical operation end to end using a stable ID, separate duplicate UI intent from duplicate transport delivery, and inspect whether retries preserve identity. I'd reconcile server state before mitigation that could lose user intent, then add tests for commit-with-lost-response and stale-response ordering."

## Exercise
Build a timeline with facts and hypotheses, then design one deterministic test per suspected failure point.

**Validation:** debugging exercise; no live telemetry or incident data was accessed.