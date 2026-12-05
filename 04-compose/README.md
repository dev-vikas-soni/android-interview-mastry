# Jetpack Compose

## Coverage plan

- Declarative UI model and composition lifecycle.
- State ownership, hoisting, snapshots, derived state, and saveable state.
- Recomposition, stability, skipping, keys, and strong-skipping considerations.
- Side effects: LaunchedEffect, DisposableEffect, SideEffect, rememberCoroutineScope.
- Layout, measurement, modifiers, custom layouts, and drawing.
- Navigation, adaptive UI, accessibility, and testing.
- Performance: recomposition tracing, lazy layouts, allocations, Baseline Profiles, Macrobenchmark.

## Interview framing

Explain what triggers recomposition, what is and is not guaranteed about it, how state reads are tracked, and how to measure rather than guess about performance. Distinguish correctness problems from unnecessary work.

## Starting resources

- [Kotlin for Jetpack Compose](https://developer.android.com/develop/ui/compose/kotlin)
- [Compose documentation](https://developer.android.com/develop/ui/compose)
- [Compose performance](https://developer.android.com/develop/ui/compose/performance)

Detailed notes and runnable examples will be added in subsequent iterations.
