# Android Rendering, Storage & Threading

## 1. Main thread and responsiveness

The main thread processes input and coordinates UI traversal. Long blocking work can delay input, layout, drawing, and lifecycle callbacks. A background thread is not automatically safe: synchronize shared state, bound concurrency, and marshal UI updates to the correct thread.

An ANR is not simply "the app is slow"; it is a system-detected failure to respond within a relevant deadline, such as input dispatch or service/broadcast execution. Diagnose the blocked main-thread stack and the dependency it is waiting on. Common causes include disk/network access, lock contention, binder calls, expensive initialization, and synchronous waits on worker tasks. Moving code to a background thread may hide the symptom while creating races or unbounded queues.

Never use Thread.sleep, runBlocking, Future.get, or CountDownLatch.await on the UI thread for ordinary application flow. Prefer asynchronous APIs and structured concurrency. If a library exposes only blocking APIs, isolate them behind a main-safe repository boundary and bound concurrency.

## 2. View rendering pipeline

At a high level, invalidation and traversal lead to measure, layout, and draw work. Custom Views should avoid expensive allocations and computation in frequently called drawing/layout methods. Reuse objects where safe and profile before micro-optimizing.

For the View system, understand measure specs (exactly, at-most, unspecified), parent-child measurement, layout bounds, invalidation, display lists, and hardware-accelerated drawing. A requestLayout can trigger a broader measure/layout pass; invalidate requests drawing. Calling either repeatedly from hot paths can amplify work. Custom views should cache derived geometry when inputs have not changed and release large resources when no longer needed.

Frame rendering is budgeted by the display refresh cadence; missed deadlines cause jank. Use FrameMetrics, Macrobenchmark, Perfetto/System Trace, and JankStats to identify whether time is spent on the main thread, RenderThread, GPU, binder, or scheduling. Avoid diagnosing from average FPS alone: frame-time distributions and slow-frame percentiles expose user-visible stalls.

## 3. Storage choices

| Storage | Suitable data | Considerations |
|---|---|---|
| DataStore/preferences | Small settings and preferences | Typed schema, asynchronous access |
| Room/SQLite | Structured relational data | Transactions, indexes, migrations |
| Files | Large blobs/documents | Scoped storage, lifecycle, cleanup |
| Cache directory | Recomputable temporary data | OS may evict; never sole copy of user data |
| Keystore-backed encryption | Key material / cryptographic operations | Key lifecycle and backup semantics |

Choose storage based on query needs, durability, size, consistency, and sensitivity. Avoid using preferences as a database.

Room is a relational abstraction over SQLite. Use transactions to preserve multi-table invariants, indexes based on measured query patterns, and migrations that are tested from supported historical schema versions. A transaction provides atomicity for database operations, not for a database write plus an HTTP request; use an outbox/sync state machine when those two systems must converge.

DataStore is appropriate for small preference/configuration state and exposes asynchronous reads/updates. Avoid blocking reads during app startup. Files are appropriate for large payloads; write to a temporary file and atomically rename where supported to avoid exposing partially written content. Cache data must always be reconstructable.

## 4. Threading and binder boundaries

Binder calls can cross process boundaries and may block or fail. Avoid synchronous binder/network/disk work on Main. Be aware that callbacks can arrive on different threads depending on API contract. Document and test thread expectations at boundaries.

Binder has transaction-size limits and parceling costs; do not pass large bitmaps or object graphs through intents/binder. Prefer content URIs, files, or database identifiers. Binder can throw RemoteException when the remote process disappears. Treat callbacks and remote results as untrusted asynchronous inputs; validate lifecycle ownership and avoid holding locks while making IPC calls.

## 5. Locking and shared state

Prefer confinement or immutable messages over shared mutable state. If multiple threads must access shared state, define the invariant protected by each lock and keep critical sections short. Never call arbitrary callbacks or blocking IO while holding a lock. Be alert to lock-order inversions, priority inversion, and deadlocks caused by synchronously waiting for work that needs the current thread.

For coroutine code, a Mutex is a suspending mutual-exclusion primitive, not a thread lock. Do not hold a Mutex across slow network calls unless serialization of the entire operation is a deliberate domain requirement. Often the correct design is to atomically claim an operation, release the lock, perform IO, and then commit a result.

## 6. Interview scenario

**A screen freezes only on first launch after install.** Trace startup and first-frame work, inspect dependency initialization, class loading, disk access, database creation/migration, binder calls, and network dependency. Move noncritical work after first display and measure cold start on representative hardware.

A good investigation compares cold and warm startup, captures a system trace, identifies the longest main-thread slices, and correlates them with app initialization. Avoid speculative fixes such as moving every initializer to IO; some initialization is CPU-bound, some requires main thread, and concurrency can increase contention. Lazy initialization is useful only when it does not move a first-use stall onto a critical interaction.

## 7. Debugging workflow

1. Reproduce on a representative low/mid-tier device and production-like build.
2. Capture a Perfetto trace or Android Studio system trace around the stall.
3. Inspect main-thread stack, runnable/blocked state, binder waits, locks, GC, and RenderThread/GPU work.
4. Correlate the trace with app spans and screen state.
5. Form one hypothesis, change one cause, and remeasure the same scenario.
6. Add a regression benchmark or telemetry guardrail.

Use StrictMode in debug builds to surface accidental disk/network access on Main. StrictMode is a diagnostic aid, not proof that all latency sources are eliminated.

## 8. Senior/Staff scenario

A feed experiences jank on low-end devices after a new persistence layer ships. Build a cross-layer investigation plan: compare frame metrics and traces, inspect Room query plans/indexes, measure image decode and allocation churn, evaluate lock contention, and correlate regressions by device/OS/app version. Decide rollback thresholds and communicate impact. A Staff-level answer adds a repeatable benchmark, performance budget, ownership for regressions, and a rollout/kill-switch strategy.

## 9. Practice lab

Create a deliberately slow custom View and a Compose screen that performs synchronous database access. Capture traces, identify the exact critical path, and fix it. Add a Room migration with an index and compare query plans. Then introduce lock contention between a worker and main thread and diagnose the resulting stall without adding arbitrary sleeps.

## References
- [Android performance overview](https://developer.android.com/topic/performance)
- [Slow rendering](https://developer.android.com/topic/performance/vitals/render)
- [Room persistence library](https://developer.android.com/training/data-storage/room)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
