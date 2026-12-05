# Startup, Memory & Jank Deep Dive

## 1. Startup metrics

Distinguish cold start (process creation), warm start (existing process with Activity recreation), and hot start (existing Activity/task brought forward). Define the user-visible milestone: time to initial display, fully drawn, or ready for interaction. Avoid comparing unlike startup classes.

## 2. Main-thread discipline

The main thread should coordinate UI work, not wait on disk, network, expensive initialization, lock contention, or large synchronous parsing. Moving work to a background dispatcher helps only when the operation is actually blocking and the result is integrated without creating another bottleneck.

## 3. Memory diagnosis

A leak is an object retained beyond its intended lifetime. A high heap is not automatically a leak. Inspect dominator paths and retaining references. Common sources include static references to Activity/View, listeners not removed, long-lived coroutine scopes capturing UI, unbounded caches, and large decoded images.

## 4. Jank diagnosis

Frame deadlines depend on refresh rate. A trace can show main-thread work, RenderThread, GPU, binder, or scheduling delays. Look at the full pipeline rather than assuming every dropped frame is caused by Compose recomposition.

## 5. Optimization checklist

- Establish baseline on representative devices and release builds.
- Use Macrobenchmark for user journeys and startup.
- Use system traces/Perfetto for scheduling and frame pipeline.
- Use heap dumps for retention and allocation profiling for churn.
- Bound image dimensions and cache size.
- Remove unnecessary polling and wakeups.
- Re-measure after every targeted change.

## References
- [App startup time](https://developer.android.com/topic/performance/vitals/launch-time)
- [Android performance overview](https://developer.android.com/topic/performance)
- [Perfetto](https://perfetto.dev/docs/)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
