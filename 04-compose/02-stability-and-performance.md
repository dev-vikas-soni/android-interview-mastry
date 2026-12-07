# Compose Stability and Performance Engineering

## 1. Measure a user-visible problem

Start with a symptom: missed frame deadlines, slow startup, input latency, scroll jank, memory growth, or battery. Define device tier, OS, refresh rate, release/debug build, navigation path, dataset, cache state, and network conditions. Compare frame-time distributions and jank rate, not only average FPS.

At 60 Hz the nominal frame interval is about 16.7 ms; at 120 Hz it is about 8.3 ms. The app does not own the entire interval: scheduling and platform work consume part of the budget.

## 2. Stability is not a magic annotation

Stability is a contract about equality and observable mutation. Immutable values never change; stable values expose changes observably; unstable values do not provide those guarantees. Kotlin read-only collection interfaces are conservatively treated because their backing implementation can still be mutable.

@Stable and @Immutable do not transform objects. Incorrect annotations can allow stale UI. Prefer immutable UI models. Use stability configuration or persistent collections only when the API contract is genuinely true and the trade-off is measured.

Strong skipping is enabled by default with Kotlin 2.0.20+ Compose compiler plugin setups, but behavior is toolchain-sensitive. With strong skipping, restartable composables can be skippable with unstable parameters; stable parameters are compared by equality and unstable parameters by instance identity. Verify the exact Kotlin/Compose compiler/runtime versions and inspect compiler reports.

## 3. Lazy layout identity and reuse

~~~kotlin
LazyColumn {
    items(
        items = messages,
        key = { it.id },
        contentType = { it.kind },
    ) { message ->
        MessageRow(message)
    }
}
~~~

Imports: androidx.compose.foundation.lazy.LazyColumn and androidx.compose.foundation.lazy.items. The Message model must provide a stable unique id and a content kind. Keys preserve logical item identity through insertion, deletion, and reorder; contentType helps reuse compatible item compositions. Index keys are incorrect when items can move and row-local remembered state matters.

## 4. Defer reads to the phase that needs them

If a changing value affects placement only, read it in a placement lambda rather than at a high composable scope:

~~~kotlin
Modifier.offset {
    IntOffset(x = 0, y = scrollOffsetPx())
}
~~~

The state read now occurs in the layout phase. For a color-only value, a draw lambda may be more appropriate. This is not a universal optimization: choose the phase that owns the dependency and validate with traces.

## 5. remember and derivedStateOf

remember is for retaining identity or avoiding genuinely expensive repeated calculation. It has bookkeeping and key semantics; wrapping every expression is not an optimization.

derivedStateOf helps when input changes more frequently than the derived output. Example: scroll position changes every pixel, but a Boolean “past first item” changes only at a boundary. It is not a generic memoization primitive and can add overhead.

## 6. Diagnose by phase

| Evidence | Investigate |
|---|---|
| Main thread CPU during composition | expensive composable work, broad invalidation, allocations |
| Repeated/expensive measure | intrinsic measurement, nested layouts, subcomposition |
| Draw/GPU bottleneck | overdraw, clipping, shadows, blur, large layers |
| GC spikes | per-frame/per-item allocation, image sizing, object churn |
| Slow first frame | class loading, initialization, blocking I/O, startup profile |
| Scroll stalls around images | decode size, cache misses, main-thread image work |

Layout Inspector recomposition counts are clues. Compiler stability reports explain inferred contracts. Perfetto/system traces and Macrobenchmark establish whether a user-visible frame or journey improved.

## 7. Baseline Profiles and startup

Baseline Profiles precompile code paths important to startup and common journeys. They complement reducing main-thread work; they do not fix blocking I/O or expensive algorithms. Separate time to initial display from time to fully interactive. Ensure the release pipeline generates, packages, and exercises the profile.

## 8. Interview questions

**Can an unstable parameter still be skipped?** Under strong skipping, restartable composables can be skippable with unstable parameters; comparison behavior differs. Verify compiler version and generated reports rather than repeating old rules.

**Should I add remember to every calculation?** No. It adds bookkeeping. Use it for identity retention or expensive work whose inputs are stable and whose reuse matters.

**How do you prove a performance improvement?** Same release build type, device, journey, dataset, and thermal conditions; capture trace and benchmark before/after; compare percentiles and jank, then retain a regression test.

## Practice

Create a mixed-content feed with images and local row state. Benchmark scroll, capture Perfetto, and classify the bottleneck before changing code. Test stable keys independently from contentType. Compare frame-time distributions and memory, not only recomposition counts.

## References

- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Stability](https://developer.android.com/develop/ui/compose/performance/stability)
- [Fix stability issues](https://developer.android.com/develop/ui/compose/performance/stability/fix)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
