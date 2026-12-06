# Android Profiling & Optimization

## 1. Begin with a user-visible symptom

Examples: cold-start p95 increased, scroll jank appears on mid-tier devices, ANRs cluster on one OS cohort, memory grows after repeated navigation, or sync drains battery. Define the metric, workload, app version, device/API cohort, and time window before opening a profiler.

Avoid optimizing a proxy metric without proving it affects users. Recomposition count, method count, heap size, and build duration are diagnostic measurements; they need context and a product outcome.

## 2. Profile systematically

```mermaid
flowchart TD
 A[Define symptom and SLO] --> B[Reproduce representative journey]
 B --> C[Capture trace/profile]
 C --> D[Identify dominant cost]
 D --> E[Form one falsifiable hypothesis]
 E --> F[Change one cause]
 F --> G[Repeat benchmark]
 G --> H{User metric improved?}
 H -->|Yes| I[Stage rollout and monitor]
 H -->|No| J[Revert or revise hypothesis]
```

Use release/profileable builds and representative hardware. Debug builds, emulators, and thermal throttling can distort results. Repeat runs and compare distributions, not a single best run.

## 3. Tool selection

| Question | Tool class |
|---|---|
| Which thread or process is busy? | Perfetto/system trace |
| Why is startup slow? | Macrobenchmark, startup tracing |
| Which allocation/retainer causes growth? | Memory profiler, heap dump |
| Is main thread blocked? | ANR traces, system trace |
| Is rendering CPU/GPU bound? | Frame timeline, GPU/render profiling |
| Is a code path hot? | CPU sampling/instrumentation |
| Does a user journey regress? | Macrobenchmark and production telemetry |

Know the distinction between allocation churn and retained memory. A heap dump explains reachability; allocation profiling explains object creation. A trace explains scheduling and pipeline behavior.

## 4. Startup

Separate cold, warm, and hot starts. Measure time to initial display and time to fully drawn/interactive. Inspect process initialization, class loading, dependency graph construction, disk/network on main, synchronous parsing, first composition/layout/draw, and SDK initialization. Defer work only if it is not needed for first interaction and does not create a later stall.

Baseline Profiles optimize frequently executed code paths; they do not fix synchronous network calls, excessive initialization, or expensive first-frame layout. Validate generated profiles against representative journeys.

## 5. Rendering and Compose

Understand composition, measure/layout, draw, RenderThread, and GPU. A dropped frame may originate from main-thread work, lock contention, binder, image decode, scheduling, or GPU overdraw. Inspect traces before attributing all jank to recomposition.

Use stable lazy keys, avoid expensive transformations in hot composable paths, size images appropriately, and defer state reads to the latest phase that owns the visual change. Benchmark after each change.

## 6. Memory

Investigate retaining paths: Activity/View captured by singleton, unremoved listeners, long-lived coroutine scopes, unbounded caches, bitmap allocations, native buffers, and duplicated data models. Check whether memory stabilizes after repeated navigation and garbage collection. High heap alone is not proof of a leak.

Bound caches by bytes/count and lifecycle; avoid caching Activity contexts. Profile native allocations as well as Java/Kotlin heap when media, graphics, or JNI/native libraries are involved.

## 7. Battery and background work

Look for polling, frequent wakeups, unnecessary location/sensor usage, retry storms, and network transfers without constraints. Batch work where product semantics permit. Use WorkManager for deferrable persistent work and direct foreground execution only for user-visible ongoing tasks with correct notification behavior.

## 8. Optimization economics

Estimate user impact, engineering cost, regression risk, and expected gain. Prefer changes that remove whole categories of work (e.g. duplicate network requests) over micro-optimizations with uncertain effect. Keep before/after traces and a rollback path for risky changes.

## 9. Interview questions and answer signals

- **How do you investigate jank?** Reproduce, trace entire frame pipeline, isolate dominant cost, change one cause, benchmark.
- **High heap means leak?** No; inspect retaining paths and whether memory stabilizes.
- **Why release build?** Debug instrumentation and optimization differences distort timings.
- **What does Baseline Profile solve?** Compilation of hot paths, not poor architecture or blocking I/O.
- **How balance battery and freshness?** Product-defined freshness SLA, batching, constraints, backoff, and measured wakeups.

## 10. Staff scenario

A performance regression affects 12% of sessions on low-memory devices after a release. Segment by version/device/OS, compare traces and telemetry, identify whether regression is memory pressure, CPU, or scheduling, then mitigate with staged rollback/flag if needed. Establish a performance budget and release gate for the affected journey.

## 11. Practice lab

Profile cold startup, a 1,000-row feed, image-heavy scrolling, and repeated navigation. Capture startup trace, frame timeline, allocations, and heap dumps. Write a short report with baseline, hypothesis, intervention, measured outcome, and regressions checked.

## References
- [Android performance overview](https://developer.android.com/topic/performance)
- [Perfetto](https://perfetto.dev/docs/)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Android vitals](https://developer.android.com/topic/performance/vitals)

## Senior-level performance investigation answers

### “What is your first step when an app feels slow?”
Turn the symptom into a reproducible user journey and measurable metric. Capture a trace on a representative device/build, identify whether time is spent in main-thread work, scheduling, binder, I/O, layout, rendering, GC or network, then change one bottleneck and measure again. I do not optimize based only on code review intuition.

### “Why is a benchmark on a developer phone weak evidence?”
Hardware, thermal state, OS, compilation mode, background load and data shape affect results. I use repeatable workloads, controlled devices where possible, multiple iterations and distributions. I record build/device configuration and avoid claiming improvements smaller than measurement noise.

### “What is the difference between latency and throughput?”
Latency is time for an individual operation or journey; throughput is completed work per unit time. Optimizing one can hurt the other through batching, queueing or concurrency. I choose the metric that matches the user/system objective and monitor tail latency, not only averages.
