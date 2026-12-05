# Startup, Memory & Jank Deep Dive

## 1. Startup definitions and measurement

- **Cold start:** process must be created.
- **Warm start:** process exists but Activity needs recreation.
- **Hot start:** existing Activity/task is brought forward.

Measure time to initial display separately from fully drawn and ready-to-interact. The first frame can appear while data or critical controls are still unavailable. Define the product milestone and use the same startup class across comparisons.

Startup work includes process creation, Application initialization, class loading, dependency graph construction, Activity creation, first composition/layout/draw, and synchronous SDK work. Use startup tracing and Macrobenchmark to identify which stage dominates. Do not defer work blindly if it blocks the first meaningful interaction later.

## 2. Main-thread discipline

The main thread coordinates input and UI. Disk/network I/O, large parsing, blocking locks, binder calls with unpredictable latency, and expensive object graph construction can cause missed frames or ANRs. Dispatching work to Default is not automatically correct: CPU-heavy work competes for cores, and unbounded parallelism can worsen responsiveness.

Use IO for blocking I/O, Default for CPU-bound work, and Main for UI state publication. Inject dispatchers for tests. Keep cancellation cooperative and avoid swallowing CancellationException.

## 3. Frame pipeline and jank

At 60 Hz the nominal frame interval is about 16.7 ms; at 90 Hz about 11.1 ms; at 120 Hz about 8.3 ms. These are budgets for the pipeline, not guaranteed CPU time. Input, main thread, RenderThread, GPU, and system scheduling all contribute.

A trace can reveal:
- Main-thread long tasks or lock waits.
- RenderThread bottlenecks.
- GPU saturation/overdraw.
- Binder or scheduling delays.
- Image decoding and allocation spikes.
- Thermal throttling and frequency scaling.

Avoid using average FPS as the sole metric. Track frame-time percentiles, missed deadlines, and jank rate on representative devices.

## 4. Memory model and leak diagnosis

A leak is an object retained beyond its intended lifetime. Find the GC root and retaining path rather than guessing from heap size. Common sources include static/singleton references to Activity, listeners not removed, coroutine jobs that outlive screens, unbounded caches, bitmap/native buffers, and callbacks retaining owners.

Use heap dumps for retained-object analysis and allocation profiling for churn. Repeat navigation/open-close cycles and observe whether retained instances accumulate. Account for native memory and graphics allocations that may not appear as ordinary Kotlin object graphs.

## 5. Image and cache discipline

Decode images near their display size, use an image-loading library with bounded memory/disk caches, and avoid keeping decoded bitmaps in screen state. Cache policy should consider memory class, content volatility, and offline requirements. A cache must have eviction and invalidation semantics, not merely a map.

## 6. Battery and background scheduling

Excessive wakeups, polling, location updates, retries, and foreground services drain battery. Use constraints and batching for deferrable work. A foreground service is for ongoing user-visible work, not a way to bypass background restrictions. Respect platform quotas and cancellation.

## 7. Optimization checklist

- Establish baseline on release/profileable builds and representative devices.
- Use Macrobenchmark for startup and user journeys.
- Use Perfetto/system traces for scheduling and frame pipeline.
- Use heap dumps for retention and allocation profiling for churn.
- Bound image dimensions, caches, queues, and concurrency.
- Remove unnecessary polling and wakeups.
- Re-measure and monitor staged rollout.

## 8. Interview questions

- **What is fully drawn vs initial display?** First visible frame versus app's defined fully drawn milestone; measure both when they represent different UX.
- **Why does moving work to a background dispatcher not always help?** CPU contention, excessive parallelism, and synchronization can still block responsiveness.
- **How distinguish leak from high memory?** Retaining paths and repeated lifecycle cycles.
- **Why can 120 Hz expose issues hidden at 60 Hz?** Frame interval is shorter, leaving less time for the full pipeline.
- **When use a foreground service?** Ongoing user-noticeable work that meets platform policy, not arbitrary deferred tasks.

## 9. Practice lab

Create a reproducible startup benchmark and scroll benchmark on at least one low/mid-tier device. Add a deliberately leaked Activity listener, identify the retaining path, fix disposal, and compare heap after repeated navigation. Add a bounded image cache and measure memory plus scroll smoothness.

## References
- [App startup time](https://developer.android.com/topic/performance/vitals/launch-time)
- [Android performance overview](https://developer.android.com/topic/performance)
- [Perfetto](https://perfetto.dev/docs/)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
