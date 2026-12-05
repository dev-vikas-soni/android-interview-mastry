# Compose Stability & Performance

## 1. Measure before optimizing

Start with a user-visible symptom: missed frame deadlines, slow screen entry, scroll jank, excess CPU, or memory growth. Recomposition counts are diagnostic clues, not the performance objective. Use release-like builds and appropriate profiling/benchmark tooling.

## 2. Stability and skipping

Compose uses parameter stability to decide whether a composable can be skipped when inputs have not meaningfully changed. Stable values are compared using equality semantics; unstable parameters have different skipping behavior depending on compiler/runtime mode.

Important version note: strong skipping is enabled by default starting with Kotlin 2.0.20 in current Compose guidance. Verify actual Kotlin and Compose compiler versions before applying assumptions.

Do not annotate everything stable. @Stable and @Immutable assert behavioral contracts. If the class mutates without observable snapshot state or violates immutability, the UI can become stale.

## 3. Practical optimization sequence

1. Reproduce in a release build on representative hardware.
2. Capture a trace and identify whether the bottleneck is composition, layout, draw, main-thread work, or GPU.
3. Check expensive work and allocations in composable bodies.
4. Add stable keys and content types to lazy lists.
5. Defer rapidly changing state reads to layout/draw lambdas where appropriate.
6. Use derivedStateOf only when it reduces meaningful downstream updates.
7. Re-benchmark and compare frame-time distributions, not anecdotes.

## 4. Lazy list identity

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

Stable keys preserve item identity across insertions and moves. contentType helps reuse compatible item compositions. Keys must be unique within the relevant lazy container.

## 5. Defer state reads

When a rapidly changing value affects only placement, reading it in a layout lambda can avoid invalidating composition unnecessarily:

~~~kotlin
Modifier.offset {
    IntOffset(x = 0, y = scrollOffsetPx())
}
~~~

This is not a blanket rule: choose the phase that naturally owns the state and validate with traces.

## 6. Baseline Profiles and startup

Baseline Profiles precompile code paths important to startup and common user journeys. They complement, rather than replace, reducing startup work, avoiding main-thread I/O, and measuring app launch. Validate profile generation and benchmark on representative devices.

## References
- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Compose stability](https://developer.android.com/develop/ui/compose/performance/stability)
- [Fix stability issues](https://developer.android.com/develop/ui/compose/performance/stability/fix)
- [Compose best practices](https://developer.android.com/develop/ui/compose/performance/bestpractices)
