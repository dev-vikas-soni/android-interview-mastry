# Android Performance

Performance work starts with a real user problem and a measurement. Do not guess that a screen is slow because a composable runs often or because a function looks expensive. Measure the user journey, find the slow part, make one change, and measure again.

## Read these chapters

1. [Profiling and optimization](01-profiling-and-optimization.md) — symptom framing, profiler selection, traces, startup, rendering, memory, battery and optimization economics.
2. [Startup, memory and jank deep dive](02-startup-memory-and-jank.md) — cold/warm/hot startup, main-thread discipline, frame budgets, GC reachability, image/cache discipline and background scheduling.
3. [Frame pipeline, jank and benchmarking](03-frame-pipeline-and-benchmarking.md) — trace-based diagnosis, Compose-specific reasoning, Macrobenchmark design, and common measurement traps.
4. [Memory management, garbage collection and leak debugging](04-memory-management-and-leak-debugging.md) — heap areas, GC reachability, Activity/Fragment leaks, inner classes, bitmap sizing, allocation churn and heap-dump investigation.
5. [Performance investigation and startup](05-performance-investigation-and-startup.md) — repeatable investigation, Baseline Profiles, production metrics, and Senior/Staff interview answers.

## Topics covered

- App startup: cold, warm, and hot starts; initialization; Baseline Profiles.
- UI speed: frame time, jank, main-thread work, Compose and View rendering.
- Memory: allocations, leaks, images, heap analysis and garbage collection.
- CPU, battery, network, storage and background work.
- Tools: Perfetto, Android Studio profilers and Macrobenchmark.
- Production signals: Android vitals, crashes, ANRs and release comparisons.

## Useful resources

- [Android performance overview](https://developer.android.com/topic/performance)
- [App startup time](https://developer.android.com/topic/performance/vitals/launch-time)
- [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Perfetto](https://perfetto.dev/docs/)

**Validation note:** the chapters describe measurement workflows and illustrative exercises. No benchmark was run against this repository's Android application in this pass.
