# Android Rendering, Storage & Threading

## 1. Main thread and responsiveness

The main thread processes input, lifecycle callbacks, and UI traversal. Blocking disk/network I/O, large parsing, lock contention, synchronous binder calls, and expensive object construction can delay input and drawing. A background thread is not automatically safe: shared state still needs synchronization, concurrency must be bounded, and UI state must be published safely.

An ANR is a system-detected failure to respond within a relevant deadline, such as input dispatch or service/broadcast execution. Diagnose the blocked main-thread stack and what it waits for. Do not infer root cause from the ANR label alone.

Avoid Thread.sleep, runBlocking, Future.get, and CountDownLatch.await on the UI thread in ordinary application flow. Isolate blocking legacy APIs behind main-safe boundaries and bounded dispatchers. Inject dispatchers so tests can control execution.

## 2. View rendering pipeline

The View system traverses measure, layout, and draw. Measure specs communicate EXACTLY, AT_MOST, or UNSPECIFIED constraints. Parents measure children; layout assigns bounds; drawing records/render operations. requestLayout can trigger a broader measure/layout traversal, while invalidate requests drawing. Repeated invalidation/layout from hot paths can amplify work.

Custom Views should avoid expensive allocations and parsing in onMeasure/onDraw. Cache derived geometry when inputs are unchanged, but invalidate that cache correctly when size, density, font, or content changes. Understand hardware acceleration, display lists, clipping, overdraw, and RenderThread/GPU responsibilities.

## 3. Compose and View interop

Compose has composition, layout, and draw phases; Android still has a frame pipeline and main-thread scheduling beneath it. ComposeView/AndroidView interoperability introduces lifecycle, measurement, and ownership concerns. Ensure embedded Views are not recreated unnecessarily and that listeners/resources are disposed. Avoid assuming every UI issue is a recomposition problem.

## 4. Storage choices

| Storage | Suitable data | Key concerns |
|---|---|---|
| DataStore | Small preferences/settings | Async API, schema/migration |
| Room/SQLite | Structured relational data | Transactions, indexes, migrations |
| Files | Large blobs/documents | URI permissions, atomic writes, cleanup |
| Cache | Recomputable data | Eviction and invalidation |
| Saved state | Small UI reconstruction inputs | Size and lifecycle limits |

Use transactions for related database updates. Design migrations from supported historical versions and test data preservation. Avoid blocking database calls on main. For files, consider partial writes, atomic rename, storage pressure, and scoped-storage URI permissions.

## 5. Threading and synchronization

Choose execution context by workload: Main for UI, IO for blocking I/O, Default for CPU-bound work. Coroutines do not eliminate data races. Mutable shared state requires confinement, synchronization, atomic structures, or immutable message passing. Avoid global locks around slow operations and avoid launching unbounded work per event.

Binder calls cross process boundaries and may block or fail independently of local code. Treat IPC as a remote boundary: validate inputs, handle process death, and avoid synchronous calls on UI.

## 6. Interview questions and answer signals

- **requestLayout vs invalidate?** Layout/measurement traversal vs redraw request.
- **Why can background work still cause ANR?** Main may wait on locks/binder/futures, or excessive CPU contention can starve it.
- **How choose storage?** Data shape, durability, query needs, size, transaction/migration requirements.
- **Are coroutines thread-safe?** No; structured concurrency manages lifetime, not shared mutable state.
- **How diagnose rendering?** Trace measure/layout/draw, main thread, RenderThread, GPU, and scheduling.

## 7. Practice lab

Create a custom View with measured text and dynamic geometry. Profile scrolling, identify allocations in onDraw, and fix cache invalidation. Add Room migration tests and a concurrent repository test that proves shared state remains consistent.

## References
- [Android threading](https://developer.android.com/topic/performance/threads)
- [View rendering](https://developer.android.com/topic/performance/rendering)
- [Room migrations](https://developer.android.com/training/data-storage/room/migrating-db-versions)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)

## Senior-level rendering and threading answers

### “Why does work on the main thread cause jank?”
The main thread coordinates input, lifecycle callbacks and much of UI traversal. Long synchronous work delays frame production and input handling. I use traces to distinguish application code, layout/measure/draw, lock contention, binder waits and GC rather than assuming every slow frame is caused by recomposition or drawing.

### “Does moving code to Dispatchers.IO make it safe?”
No. A dispatcher selects execution resources; it does not make shared mutable state thread-safe or make a blocking API cancellable. I define ownership/synchronization separately, use IO for blocking I/O, Default for CPU work, and inject dispatchers for tests. I also avoid unnecessary context switches for APIs that already manage their own execution.

### “What is the difference between internal storage and scoped external storage?”
Internal app-specific storage is private to the app sandbox by default and is removed on uninstall. App-specific external storage may be on shared/removable storage and has different availability/backup characteristics. Shared media/documents should use the platform's scoped access mechanisms such as MediaStore or Storage Access Framework. I choose based on user ownership, backup, privacy and retention requirements.
