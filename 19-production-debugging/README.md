# Android Production Debugging Practice

Use these exercises as 20–30 minute interview questions. Start by understanding how many users are affected. Look at evidence before choosing a fix. Explain how you will reduce the impact, find the cause, and check that the problem is gone.

## Deep-dive playbooks

1. [ANR and main-thread investigation](01-anr-and-main-thread-investigation.md) — read traces, identify lock/binder/I/O/CPU stalls, mitigate and prevent regressions.
2. [Memory leaks and growth](02-memory-leaks-and-growth-investigation.md) — heap dumps, retaining paths, allocation churn, native memory, caches and lifecycle ownership.
3. [Network, sync and stale state](03-network-sync-and-stale-state-investigation.md) — retries, idempotency, response ordering, offline recovery and account isolation.

## Fast interview drills

### 1. Slow scrolling in Compose

Reproduce the issue in a release-like build on a representative mid-range or low-end phone. Use Macrobenchmark and a system trace. Find out whether the UI thread, GPU, image loading, layout, memory allocation, or disk work is causing the delay.

A high recomposition count does not prove that recomposition is the cause. Fix the part that the trace shows is slow. Measure again on the same device.

### 2. Too many requests or retries

Group requests by operation ID, app version, API, and retry count. Check whether more than one layer is retrying, whether a screen starts the same request more than once, or whether too many requests run at the same time.

Use one clear retry owner, bounded backoff, jitter where appropriate, and stable idempotency keys for writes. Check request volume, server load, user wait time, and duplicate writes after the fix.

### 3. Old results appear after account or search changes

Follow the request from start to result display. Check cancellation, cache keys, and whether an older request can update the screen after a newer request finishes. Make sure cached data is separated by account.

Cancel obsolete work where possible and guard state updates with request identity. Test by making an older request finish after a newer one.

## Incident answer template

1. **Impact:** Which users, app versions, and regions are affected?
2. **Evidence:** Which dashboards, traces, logs, or test steps show the problem?
3. **Hypotheses:** What are the likely explanations, and what would disprove each?
4. **Mitigation:** What safe, reversible step reduces impact now?
5. **Root cause:** What evidence shows what actually happened?
6. **Prevention:** What code, test, alert, or process should change?
7. **Verification:** Which measures show the issue is fixed?
8. **Learning:** What should the team change to avoid a repeat?

Do not call a guess a root cause. Say what evidence you still need.
## Integrated practice
- [Duplicate uploads and stale UI walkthrough](04-cross-layer-incident-walkthrough.md) — trace one operation across UI, database, worker, network, server, and cache.
