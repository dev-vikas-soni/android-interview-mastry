# Android Profiling & Optimization

## 1. Start with a measurable symptom

Examples: cold-start p95 increased, scroll frame time regressed, ANRs increased on a device cohort, memory grows after repeated navigation, or background sync drains battery.

Define device/API cohorts, app version, scenario, and metric before profiling.

## 2. Find the bottleneck

| Symptom | Likely areas to inspect |
|---|---|
| Slow startup | Application initialization, dependency graph, disk/network on Main, class loading, dex/profile |
| Scroll jank | Main-thread work, layout/measure, image decode, allocations, GPU overdraw |
| ANR | Main-thread blocking, lock contention, binder calls, slow I/O |
| Memory growth | Retained Activity/View, caches, large bitmaps, unbounded collections, listeners |
| Battery drain | Excess wakeups, polling, location/sensors, background retries, network |
| Slow API journey | DNS/TLS, request fan-out, payload size, server latency, serialization |

## 3. Profiling workflow

~~~mermaid
flowchart TD
    A[Define user-visible metric] --> B[Reproduce on representative build/device]
    B --> C[Capture trace or profile]
    C --> D[Identify dominant cost]
    D --> E[Form one testable hypothesis]
    E --> F[Implement targeted change]
    F --> G[Benchmark same scenario]
    G --> H{Improvement without regression?}
    H -->|Yes| I[Ship gradually and monitor]
    H -->|No| J[Revert or revise hypothesis]
~~~

Use release or profileable builds for performance measurements. Debug instrumentation can distort timings.

## 4. Startup

Separate cold, warm, and hot start. Reduce synchronous work before first frame, defer noncritical initialization, avoid network dependencies for initial rendering, and measure time to initial display and fully drawn. Baseline Profiles help optimize frequently executed code paths but do not compensate for poor startup architecture.

## 5. Rendering and Compose

Understand composition, layout, and draw phases. Defer frequently changing state reads to the latest phase that can handle them. Use stable lazy-list keys, avoid heavy computation in composables, and inspect traces before applying stability annotations.

## 6. Memory

Look for retained references, listener cleanup, cache bounds, image sizes, and allocation churn. Heap dumps answer retention questions; allocation profiling helps identify churn. A high heap after use is not automatically a leak—check whether objects remain reachable and whether memory stabilizes.

## 7. Interview answer

**The app is janky on low-end devices but smooth on flagship phones.** Segment telemetry by device class, reproduce on representative hardware, capture system traces, identify CPU/GPU/memory pressure, and prioritize the critical journey. Optimize the measured bottleneck and validate with Macrobenchmark plus staged production monitoring.

## References
- [Android performance overview](https://developer.android.com/topic/performance)
- [App startup](https://developer.android.com/topic/performance/vitals/launch-time)
- [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Perfetto documentation](https://perfetto.dev/docs/)
