# Mobile System Design — Capacity, Failure & Rollout

A system design answer is incomplete if it only draws boxes. A senior engineer should estimate scale, identify bottlenecks, explain failure behavior, and plan a safe rollout. Exact numbers are less important than clear assumptions and a defensible method.

## 1. Start with requirements and workload

Clarify:
- Core user journeys and latency expectations.
- Read/write ratio.
- Online/offline behavior.
- Data freshness and consistency needs.
- Payload size and media characteristics.
- Geographic distribution.
- Privacy, retention and regulatory constraints.
- Availability target and acceptable degradation.

Separate functional requirements from quality attributes. “Chat” is a feature; message ordering, delivery semantics, offline send, and history retention are system requirements.

## 2. Estimate scale with explicit assumptions

Suppose a service has 2 million daily active users. Assume each user performs 40 API actions per day:

- Daily requests = 2,000,000 × 40 = 80,000,000.
- Average requests/second = 80,000,000 / 86,400 ≈ 926.
- If peak traffic is 5× average, peak ≈ 4,630 requests/second.

This is only a first estimate. Adjust for bursty launches, retries, fan-out, background sync, and geographic peaks. Do not present the peak multiplier as a universal fact; state it as an assumption to validate with telemetry.

For storage, estimate writes per user, average record size, indexes, replication, and retention. For media, estimate upload/download volume separately from metadata API traffic.

## 3. Model end-to-end latency

Break a user action into:
- Client scheduling and serialization.
- DNS/TLS/connection setup where applicable.
- Network transit.
- Gateway/authentication.
- Service processing.
- Database/cache.
- Response transfer and client parsing.
- UI state publication/rendering.

Use percentiles, especially p95/p99, not only averages. A fast average can hide a poor tail that users experience as intermittent hangs.

## 4. Define failure behavior per dependency

For each dependency, ask:
- What if it is slow?
- What if it is unavailable?
- What if it returns malformed data?
- What if it partially succeeds?
- What if the client times out after the server commits?
- Can the operation be retried safely?
- What should the user see?

Use bounded timeouts, retry only transient failures, apply backoff/jitter, respect rate limits, and use idempotency keys for writes. Avoid retrying at every layer.

## 5. Consistency and offline behavior

Choose consistency per operation. A profile read may tolerate cached data. A money movement or inventory reservation may require authoritative server confirmation. Do not use “eventual consistency” as a vague answer; state which fields can be stale, for how long, and how conflicts are resolved.

For offline-first behavior, define:
- Local source of truth for the UI.
- Durable outbox for pending writes.
- Operation identity and idempotency.
- Conflict policy.
- Retry and expiry rules.
- Account isolation.
- Reconciliation after process death.

## 6. Capacity and backpressure

Mobile clients can create load through fan-out, reconnect storms, polling, and retries. Use:
- Pagination and bounded page sizes.
- Request coalescing and caching.
- Rate limits and quotas.
- Bounded worker concurrency.
- Server-side queue limits.
- Backpressure or explicit rejection.
- Jittered reconnect schedules.
- Push/event delivery where appropriate.

Do not let every client retry at the same fixed interval after an outage. That creates a synchronized recovery spike.

## 7. Degraded modes

Design graceful degradation:
- Serve cached read-only data if safe.
- Disable non-critical personalization.
- Queue writes when they are durable and safe.
- Show stale-data indicators where freshness matters.
- Avoid pretending a write succeeded before server acknowledgement.
- Provide a retry action for terminal failures.

Define which features are essential and which can be temporarily disabled.

## 8. Observability and SLOs

For each critical journey, define:
- Success rate.
- Latency percentiles.
- Error rate by category.
- Queue depth and age.
- Sync completion lag.
- Duplicate/idempotency conflicts.
- Crash/ANR impact.
- Client version/device/region dimensions.

An SLO should represent user experience, not merely server uptime. Example: “99% of eligible offline mutations synchronize within 15 minutes after connectivity returns” is more meaningful than “worker ran successfully.”

## 9. Safe rollout

Use staged rollout and guardrails:
1. Internal/dev validation.
2. Small production cohort.
3. Monitor client and backend metrics.
4. Expand only if guardrails remain healthy.
5. Pause or roll back on regression.
6. Keep server compatibility for old app versions during adoption.
7. Remove temporary compatibility only after upgrade coverage is understood.

Feature flags need safe defaults and ownership. A remote flag system itself can fail; define local fallback behavior.

## 10. Worked design: photo upload

Requirements: upload large photos, survive app process death, resume after network interruption, and avoid duplicate assets.

Design:
- Client creates a durable upload record with stable upload ID.
- File stays in app storage or a content URI with permission.
- WorkManager schedules constrained upload work.
- Server creates an upload session and returns a session ID/part policy.
- Client uploads chunks with checksums and retryable part identity.
- Server validates and finalizes idempotently.
- Client reconciles the final asset ID into local database.
- UI reads upload state from local storage.

Failure cases:
- Process dies after part upload but before local acknowledgement.
- Server finalizes but response is lost.
- User logs out while upload is queued.
- File is deleted or permission revoked.
- Device runs out of storage.
- Server session expires.
- Two workers start the same upload.

The design needs a lease/unique work policy, idempotent server finalization, durable progress, and explicit account ownership.

## 11. Worked design: chat delivery

Define message states such as pending, accepted, delivered, read, and failed. Client-generated IDs allow deduplication. Server sequence numbers or conversation ordering rules define canonical order. Reconnect uses a cursor to fetch missed events. Push notifications are hints to refresh, not the only source of truth.

Specify behavior for offline send, duplicate sends, out-of-order events, multi-device read state, blocked users, attachment upload, and history pagination.

## 12. Interview answer template

1. Clarify user journeys and non-functional requirements.
2. Estimate traffic/storage and state assumptions.
3. Draw client, edge, service, data and event boundaries.
4. Define APIs and data ownership.
5. Explain consistency and offline behavior.
6. Walk through one success path and three failure paths.
7. Estimate bottlenecks and scale strategy.
8. Define metrics, SLOs, rollout and rollback.
9. Discuss security/privacy and cost.
10. State trade-offs and what you would validate first.

## 13. Interviewer follow-ups

- What happens when traffic is ten times your estimate?
- Which operation is safe to retry and why?
- What is the worst p99 path?
- How do you avoid reconnect storms?
- How do you recover if the server commits but the client times out?
- What data can be stale, and how does the user know?
- How do old app versions coexist with a new API?
- What is the first metric you would alert on?

## Practice exercise

Design a mobile feed for 5 million daily active users. State read/write assumptions, calculate average and peak request rates, define pagination and cache strategy, describe offline behavior, and walk through backend outage plus app process death. Then change the assumptions and explain which component becomes the bottleneck first.

## Senior-level capacity and failure answers

### “How do you estimate peak load?”
Start with active users, actions per user, request fan-out, payload size and peak-to-average ratio. Separate read/write mix, retries and background refresh. Show units and assumptions, then sensitivity-test the largest uncertain inputs.

### “How do you prevent retry amplification?”
Assign a retry owner, cap attempts and total deadline, add jitter, respect server backoff/rate limits, and make writes idempotent. A timeout is ambiguous; reconcile operation status before creating a new side effect.

### “What is your first degradation strategy?”
Protect the critical user journey and data integrity. Disable optional expensive work, serve safe cached reads, reduce fan-out and bound queues. Never silently drop durable user writes or claim unacknowledged operations succeeded.
