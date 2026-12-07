# Compose Performance Profiling and Production Engineering

## Define the user-visible metric

Choose the symptom first: startup, time to interactive, scroll jank, animation smoothness, input latency, memory growth, or battery. Define journey, device tier, OS, refresh rate, build variant, data volume, and cache/network state.

Use frame-time distributions and jank rate, not only average FPS. At 60 Hz the nominal frame budget is about 16.7 ms; at 120 Hz it is about 8.3 ms. Scheduling and platform overhead mean the app cannot spend the entire budget in one phase.

## Find the critical path

Capture a Perfetto/system trace while reproducing the issue. Inspect main thread, RenderThread, GPU, binder, disk/network, image decode, GC, and scheduling. Compose tracing can expose composable sections when configured. Layout Inspector recomposition counts and compiler reports are diagnostic aids, not proof of frame improvement.

Classify the bottleneck:
- composition/Kotlin CPU;
- measure or placement;
- draw/graphics effects;
- image decode or allocation/GC;
- main-thread blocking or lock contention;
- RenderThread/GPU fill, overdraw, or texture pressure;
- startup/class loading/initialization.

## Benchmark correctly

Use Macrobenchmark for user journeys and Microbenchmark for isolated hot code. Run release builds on representative physical devices, warm up consistently, repeat enough iterations, and compare percentiles. Control thermal state and background load. Do not compare debug output from one device with release output from another.

Baseline Profiles can improve startup and runtime execution for common journeys, but they do not fix algorithmic inefficiency, blocking I/O, or expensive drawing. Verify profile generation and installation in the release pipeline.

## Optimization decision tree

1. Main thread blocked? Remove blocking I/O, lock contention, and expensive initialization.
2. Composition CPU dominant? Inspect expensive work in composables, state read scope, stability reports, and unnecessary subtree invalidation.
3. Measure/layout dominant? Inspect intrinsic measurement, nested layouts, subcomposition, and repeated measurement.
4. Draw/GPU dominant? Inspect overdraw, clipping, shadows, blur, large layers, and offscreen compositing.
5. Image work dominant? Request correctly sized images, cache, and avoid decoding on the critical thread.
6. Allocation/GC dominant? Inspect per-frame/per-item allocations and object churn.
7. Startup dominant? Separate initial display from fully interactive; profile initialization and Baseline Profile coverage.

Change one cause at a time and preserve before/after traces and benchmark configuration.

## Production guardrails

For high-value flows, keep Macrobenchmark scenarios and startup profile generation in CI or scheduled performance jobs. Set budgets based on device tiers and observed variance. Track regressions by app version and device class. A performance change should include reproducible evidence, not “recompositions went down.”

## Staff-level scenario

A shared component causes jank across six product teams. Establish a representative benchmark, collect traces from affected device tiers, identify whether the issue is composition, measurement, draw, or GPU, and publish a component-level contract. Add a regression benchmark and ownership model. Communicate user impact and rollout/rollback strategy.

## References

- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Perfetto](https://perfetto.dev/docs/)
- [Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/overview)
