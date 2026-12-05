# Production Debugging and Incident Drills

Use these as 20–30 minute interview exercises. Establish impact, preserve evidence, form competing hypotheses, isolate the layer, mitigate safely, and verify recovery. Do not jump from one symptom to a favorite fix.

## 01 — ANR spike after release

**Signal:** Android vitals shows input-dispatch ANRs concentrated on one version/device cohort.

**Triage:** confirm rollout correlation and impact; compare stack clusters/traces; inspect main-thread blocked time, lock contention, binder calls, synchronous I/O, startup work, and expensive frame work. Check safe feature-flag mitigation.

**Hypotheses:** main thread waits on disk/network or monitor; initialization moved into startup/first-frame path; synchronous callback performs expensive parsing/database/Compose work; thread-pool starvation blocks progress indirectly.

**Fix and verify:** disable/defer risky path if safe; move blocking work behind main-safe boundary; bound concurrency; never hold locks across suspension. Add trace sections and regression tests. Verify ANR rate by version/device, startup/frame metrics, and feature success.

## 02 — Compose scrolling jank

Reproduce with release-like build on representative mid/low-tier hardware. Capture Macrobenchmark/frame timing and system trace. Separate UI-thread work, RenderThread/GPU pressure, image decode, layout/measure, allocations, and I/O. Recomposition count is a clue, not proof of cost.

Investigate unstable parameters, broad state reads, expensive derived values, missing lazy-list keys, oversized images, and synchronous work in composition. Fix only the measured bottleneck: cache expensive transformations with correct keys, decode to display size, narrow state reads, preserve stable item identity. Do not add @Stable/@Immutable unless the contract is true.

Verify frame-time distribution and memory on the same device/build; average FPS alone can hide tail jank.

## 03 — Memory growth and process death

Distinguish managed heap, native allocations, graphics/bitmap memory, and OS cache. Capture heap dumps/allocation traces; compare retained paths after repeated navigation. Inspect Activity/View/context references, long-lived coroutine scopes, listeners, image caches, and unbounded collections. Decide whether retention is a leak or a bounded cache.

Fix owner lifecycle, unregister callbacks, cancel jobs, cap caches, downsample images, and keep UI objects out of repositories/singletons. Repeat identical navigation workload; compare retained heap/PSS and constrained-device behavior.

## 04 — Duplicate requests and retry storm

Correlate request IDs, app versions, endpoint, retry count, timeout distribution, and connectivity. Look for retries at multiple layers, unbounded fan-out, collectors re-subscribing, and requests launched by recomposition.

Use one owner per operation, in-flight deduplication where valid, exponential backoff with jitter, retry budgets, deadline propagation, and explicit retry classification. Mutations need idempotency keys. Request initiation belongs in lifecycle/use-case ownership, not composable bodies.

Verify request amplification, retry distribution, backend saturation, user latency, and duplicate mutation rate.

## 05 — Stale UI after account/query changes

Trace request generation, cancellation, cache key, and publication. Check dependencies that ignore cancellation, old work writing shared state, cache partitioning by account/tenant, and logout cleanup.

Use generation/version checks at publication, cancellation-aware dependencies, account-scoped cache keys, and tests with deliberately reordered completions.

## Incident response template

1. Impact: users, versions, geography, severity, start time, trend.
2. Evidence: dashboards, traces, logs, stack clusters, reproduction.
3. Hypotheses: ranked, falsifiable, evidence-linked.
4. Mitigation: reversible action, owner, expected side effects.
5. Root cause: mechanism, not merely a line of code.
6. Corrective actions: prevention, detection, recovery, owner, due date.
7. Verification: metrics back to baseline and recurrence guard.
8. Learning: blameless timeline and system/process changes.

## Scoring (15 points)

Impact/evidence 0–3; hypothesis quality/isolation 0–3; safe mitigation 0–2; mechanism-level root cause 0–3; verification/prevention 0–2; communication/ownership 0–2.

Never claim root cause from correlation alone. State what evidence would falsify your leading hypothesis.
