# Compose Stability & Performance

## 1. Measure before optimizing

Start with a user-visible symptom: missed frame deadlines, slow screen entry, scroll jank, excess CPU, or memory growth. Recomposition counts are diagnostic clues, not the performance objective. Use release-like builds and appropriate profiling/benchmark tooling.

Define the workload before changing code: device tier, OS version, refresh rate, data volume, navigation path, warm/cold state, and network/cache conditions. Compare frame-time percentiles and jank rate, not just average FPS. A screen can have many cheap recompositions and remain smooth, or few expensive layout/draw passes and feel poor.

## 2. Stability and skipping

Compose uses parameter stability to decide whether a composable can be skipped when inputs have not meaningfully changed. Stable values are compared using equality semantics; unstable parameters have different skipping behavior depending on compiler/runtime mode.

Important version note: strong skipping is enabled by default starting with Kotlin 2.0.20 in current Compose guidance. Verify actual Kotlin and Compose compiler versions before applying assumptions.

A type is stable when Compose can rely on its observable behavior: equality is consistent, public properties do not change behind the runtime's back, and changes are observable through snapshot state or immutable values. Immutable types never change after construction. Stability inference is affected by property types, interfaces, collections, module boundaries, and compiler configuration. Standard Kotlin collection interfaces are treated conservatively because their implementations may be mutable.

Do not annotate everything stable. @Stable and @Immutable assert behavioral contracts. If the class mutates without observable snapshot state or violates immutability, the UI can become stale. An annotation is not a transformation that makes a class immutable. Prefer immutable UI models and persistent collections where the dependency and API trade-offs make sense.

## 3. Practical optimization sequence

1. Reproduce in a release build on representative hardware.
2. Capture a trace and identify whether the bottleneck is composition, layout, draw, main-thread work, or GPU.
3. Check expensive work and allocations in composable bodies.
4. Add stable keys and content types to lazy lists.
5. Defer rapidly changing state reads to layout/draw lambdas where appropriate.
6. Use derivedStateOf only when it reduces meaningful downstream updates.
7. Re-benchmark and compare frame-time distributions, not anecdotes.

Avoid premature remember calls around cheap calculations. remember itself has bookkeeping and keys; use it for expensive calculations or object identity that must be retained. Do not use derivedStateOf for every derived property: it is useful when input changes more often than the derived output, not as a generic memoization API.

## 4. Lazy list identity

```kotlin
LazyColumn {
    items(
        items = messages,
        key = { it.id },
        contentType = { it.kind },
    ) { message ->
        MessageRow(message)
    }
}
```

Stable keys preserve item identity across insertions and moves. contentType helps reuse compatible item compositions. Keys must be unique within the relevant lazy container. Keys should be stable across refreshes and process restoration when scroll position matters. Index keys are dangerous when items are inserted, removed, or reordered because remembered state can become associated with the wrong logical item.

For large lists, avoid expensive per-item transformations inside the item lambda. Precompute or expose immutable UI models where appropriate, but do not create a huge duplicated object graph without measuring memory cost.

## 5. Defer state reads

When a rapidly changing value affects only placement, reading it in a layout lambda can avoid invalidating composition unnecessarily:

```kotlin
Modifier.offset {
    IntOffset(x = 0, y = scrollOffsetPx())
}
```

This is not a blanket rule: choose the phase that naturally owns the state and validate with traces. A color change belongs to drawing; a size change belongs to measurement; structural UI changes belong to composition. Moving reads to a later phase can reduce upstream work, but may complicate code and should match the visual dependency.

## 6. Baseline Profiles and startup

Baseline Profiles precompile code paths important to startup and common user journeys. They complement, rather than replace, reducing startup work, avoiding main-thread I/O, and measuring app launch. Validate profile generation and benchmark on representative devices.

Startup includes process creation, class loading, dependency initialization, first Activity creation, composition/layout/draw, and first frame. Separate time to initial display from time to fully interactive. Defer noncritical initialization only when it does not create a later user-visible stall or race. Macrobenchmark startup modes and Baseline Profile generation should reflect real navigation journeys.

## 7. Image, allocation, and animation costs

Image decoding at the wrong size can cause large allocations and memory pressure. Request appropriately sized images, use a caching image loader, and avoid retaining Activity contexts in long-lived objects. Animation should avoid allocating objects every frame and should read changing state in the phase that needs it. Profile GPU overdraw and expensive clipping/shadows when the visual tree is complex.

## 8. Debugging checklist

- Is the issue reproducible in a release-like build?
- Is the main thread busy, blocked, or waiting for the GPU?
- Are list items missing stable keys?
- Are expensive formatters/sorts/allocations running during composition?
- Does a state read invalidate a large subtree unnecessarily?
- Is an unstable parameter preventing skipping, or is skipping irrelevant to the bottleneck?
- Did a recent library/compiler/runtime change alter generated code or behavior?
- Does a benchmark reproduce the user path consistently?

## 9. Interview questions with answer signals

1. **What does stability mean?** A contract the runtime/compiler can use to reason about whether parameters changed and whether a composable may be skipped.
2. **Why not annotate every model @Immutable?** Incorrect assertions can cause stale UI; verify transitive immutability.
3. **What are strong skipping implications?** Compiler/runtime version affects skipping behavior; inspect actual toolchain and do not rely on outdated rules.
4. **Why use keys in LazyColumn?** Preserve logical item identity across insertions/reordering and maintain remembered item state.
5. **When is derivedStateOf useful?** When high-frequency inputs produce a lower-frequency derived value that consumers need.
6. **How do you prove optimization?** Repeatable benchmark/trace with frame-time or startup metrics under controlled workload.

## 10. Senior/Staff scenario

A shared design-system component causes jank across multiple product surfaces. Establish a reproducible benchmark, inspect whether the issue is composition, measurement, draw, or image work, and determine whether the component API forces excessive state reads or unstable parameters. Coordinate a compatible fix, publish migration guidance, and add a performance regression test. Avoid demanding that every feature team add annotations to compensate for a flawed shared API.

## 11. Practice lab

Build a 2,000-item feed with images, selection state, and live counters. Capture baseline traces. Add stable keys/content types, remove per-item expensive transformations, defer placement-only reads, and compare results. Then deliberately add a false @Immutable annotation to understand why stability annotations are correctness contracts, not magic optimization switches.

## References
- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Compose stability](https://developer.android.com/develop/ui/compose/performance/stability)
- [Fix stability issues](https://developer.android.com/develop/ui/compose/performance/stability/fix)
- [Compose best practices](https://developer.android.com/develop/ui/compose/performance/bestpractices)

## 12. Senior interview answers: diagnose, don't cargo-cult

### “A composable recomposes thousands of times. Is that the bug?”

Not necessarily. Recomposition is expected when observed state changes; the cost depends on the work and the invalidated scope, and skipping may still occur for eligible children. I first correlate the count with frame-time traces and a reproducible interaction. I identify whether time is spent in composition, measurement, placement, drawing, main-thread work, or GPU execution. I only change state ownership, parameter stability, or read phase when the trace shows that it addresses the bottleneck.

### “What does @Stable promise?”

It is a contract to Compose, not a request to optimize a class. The type must expose changes in a way Compose can observe and maintain consistent equality semantics. Mutable state should be snapshot-observable; immutable public properties must not secretly change. @Immutable is stronger: all publicly observable state is immutable, including transitively reachable values. If I cannot uphold the contract, I do not annotate the type. A false promise can make UI stale rather than merely slower.

### “How does strong skipping change the advice?”

Strong skipping changes compiler-generated skipping behavior for restartable composables with unstable parameters and can memoize lambdas in more cases. It is enabled by default from Kotlin 2.0.20 with the Compose compiler plugin. This reduces the value of old blanket advice that every parameter must be stable to permit skipping. It does not make mutation safe, eliminate expensive composition, or replace measurement. I verify the Kotlin/compiler plugin combination and inspect compiler reports before drawing conclusions.

### “When would you use derivedStateOf?”

When one or more inputs change frequently but the derived value changes less frequently, and downstream work should only be invalidated when that derived value changes—for example, whether a scroll position is past a threshold. It adds its own tracking/management overhead, so I do not wrap every derived expression in it. For an inexpensive value used by one composable, a direct calculation is often clearer.

### “What does a good performance regression test prove?”

A Macrobenchmark should reproduce a meaningful user journey in a release-like app and collect stable metrics such as startup time or frame timing on controlled hardware. A benchmark is not a universal guarantee: device, OS, thermal state, compilation mode, data volume and network conditions matter. I keep benchmark setup deterministic, compare distributions across repeated runs, and use thresholds only after understanding noise and baseline variance. Unit tests can validate correctness but cannot prove frame performance.

## 13. Version and correctness guardrails

- Stability inference and skipping behavior depend on the Compose compiler/plugin and Kotlin version. Record both in performance investigations.
- Strong skipping does not mean every composable is skippable; non-restartable functions, parameter changes, state reads and compiler/runtime rules still matter.
- Stable keys must be unique among the items in the lazy layout and should represent logical identity, not position.
- `remember` is composition-scoped caching, not durable storage. It does not survive removal from composition or process death; use saveable state or a state holder when the requirement demands it.
- A performance claim should include the workload, device/build configuration, metric, sample count and before/after evidence.
