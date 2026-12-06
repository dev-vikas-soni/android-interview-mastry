# Memory Leaks & Memory Growth — Production Debugging

High memory use is not automatically a leak. Android apps use memory for managed objects, native allocations, graphics, code, stacks, and caches. The job is to find what grows, who retains it, and whether growth stops at a safe limit.

## 1. Define the symptom

Clarify whether the issue is:
- A steady increase after each navigation cycle.
- A sudden allocation spike during image/video work.
- A cache that grows without a limit.
- Native/graphics memory growth with a stable Java heap.
- Frequent garbage collection and jank.
- Low-memory process kills on a device cohort.

Capture app version, device memory class, OS, journey, and time-to-growth.

## 2. Reproduce a repeatable journey

Use the same steps: open screen, load content, navigate away, repeat. Record memory at consistent checkpoints. Compare after idle/collection where appropriate, but do not rely on forcing garbage collection as a production fix.

A healthy cache may retain memory and later evict it. A leak retains objects that should no longer be reachable from a live owner. The retaining path is the key evidence.

## 3. Common Android retaining paths

- Singleton holds Activity, Fragment, View, or binding.
- Listener/observer remains registered after its owner is destroyed.
- Coroutine launched in an application/global scope captures a screen.
- Adapter, callback, or lambda keeps an old View tree alive.
- WebView/media player/native resource is not released.
- Unbounded image/data cache has no byte budget.
- Static collection stores request/response objects indefinitely.
- Fragment binding remains set after onDestroyView.

## 4. Heap-dump workflow

1. Capture a baseline after a clean launch.
2. Perform the repeatable journey several times.
3. Capture another heap dump.
4. Compare instance counts and retained sizes.
5. Find a growing object type.
6. Inspect GC roots and retaining path.
7. Identify which owner should release the reference.
8. Fix the owner/cleanup rule and repeat the same journey.

LeakCanary can detect common retained Android objects during development. Android Studio Memory Profiler and heap dumps help inspect allocations and retained paths. Native/graphics memory needs separate tools and traces.

## 5. Allocation churn versus retained memory

Allocation profiling answers “what keeps creating objects?” Heap analysis answers “what is still reachable and why?” A screen can allocate heavily but release objects promptly. Another screen can allocate little but retain one Activity forever.

Use both views. For image-heavy screens, inspect decode size, bitmap reuse, cache budget, and native graphics allocations. Decode near the displayed size rather than loading full-resolution images for thumbnails.

## 6. Lifecycle and coroutine ownership

Tie screen work to ViewModel or lifecycle scopes as appropriate. Remove listeners in the matching lifecycle callback. In Fragments, clear View binding in onDestroyView because the Fragment can outlive its View.

Do not store Activity context in a process-wide singleton. Use application context only for operations that genuinely need process-level context, and avoid using it as a shortcut for lifecycle ownership.

## 7. Cache policy

Every cache needs:
- A clear owner and lifetime.
- Maximum size (preferably bytes for image/data caches).
- Eviction policy.
- Invalidation rules.
- Behavior under memory pressure.
- Metrics for hit rate, size, and eviction.

An LRU cache with an arbitrary entry count may still consume too much memory if item sizes vary widely.

## 8. Production mitigation

If memory growth causes user impact, reduce cache limits or disable a costly path with a safe feature flag, stop retaining large payloads, or roll back the regression. Verify that mitigation does not create repeated network downloads or a worse performance problem.

## 9. Interview scenario

**Memory grows after users visit a profile screen several times, but heap size falls after idle.**

Do not jump to a leak conclusion. Compare retained Activity/View counts, allocation churn, cache size, and native memory. Identify whether the heap returns to a stable baseline and whether process kills or jank correlate with the growth.

## 10. Practice lab

Create a Fragment with a listener and a ViewModel coroutine. Deliberately retain the binding and listener after onDestroyView. Detect the retained View with LeakCanary, inspect the heap path, then fix cleanup and prove repeated navigation does not accumulate old views.

## References
- [Android memory management](https://developer.android.com/topic/performance/memory)
- [Android Studio Memory Profiler](https://developer.android.com/studio/profile/memory-profiler)
- [LeakCanary](https://square.github.io/leakcanary/)

## Senior-level memory follow-ups

### “Why can PSS grow while the Java heap looks stable?”
Native allocations, graphics buffers, code mappings, stacks and shared pages contribute to process memory. Inspect native/graphics allocations and process-level metrics in addition to the managed heap. A Java heap dump cannot explain every memory-growth incident.

### “How do you distinguish cache growth from a leak?”
Measure cache size and eviction behavior, compare retained object paths after repeated journeys, and test whether memory plateaus at the designed bound. A cache can be intentional but still be a bug if its budget is unbounded or inappropriate for low-memory devices.
