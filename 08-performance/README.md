# Android Performance & Observability

## Coverage plan

- Startup: cold/warm/hot definitions, app initialization, baseline profiles.
- Rendering: frame deadlines, jank, main thread, Compose phases, View rendering.
- Memory: allocation rate, leaks, heap analysis, bitmap/image pressure, GC.
- CPU, battery, network, storage, and background work.
- Profiling: Perfetto/system traces, Android Studio profilers, Macrobenchmark.
- Production: Android vitals, crash/ANR, cohort analysis, regression budgets.

## Performance method

Measure a user journey, identify the limiting resource, form a hypothesis, change one variable, and benchmark again on representative hardware. Do not optimize from recomposition counts, debug-build timings, or synthetic microbenchmarks alone.

## Starting resources
- [Android performance overview](https://developer.android.com/topic/performance)
- [App startup time](https://developer.android.com/topic/performance/vitals/launch-time)
- [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Perfetto](https://perfetto.dev/docs/)
