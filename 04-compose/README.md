# Jetpack Compose

Compose describes UI with Kotlin functions. State changes can invalidate the scopes that read that state, and the runtime can update only the work that is needed. Senior engineers should understand state ownership, effects, identity, stability, layout and the tools used to prove performance claims.

## Learning path

1. [State and recomposition](01-state-and-recomposition.md) — state reads, snapshots, recomposition and ownership.
2. [Stability and performance](02-stability-and-performance.md) — stability contracts, skipping, lazy lists and performance patterns.
3. [Layout, effects and navigation](04-layout-effects-and-navigation.md) — measurement, modifiers, effect lifecycle and navigation.
4. [Testing and interview scenarios](03-testing-and-interview-scenarios.md) — UI tests, semantics, accessibility and interview exercises.
5. [Advanced state, effects and performance lab](05-advanced-state-effects-and-performance-lab.md) — mutable-state pitfalls, effect keys, list identity, profiling workflow and hands-on labs.
6. [Official resources](resources.md) · [Talks and videos](videos-and-talks.md).

## Senior/Staff expectations

Be able to explain why a state write invalidates a scope, when an effect restarts, why keys matter, how state survives recreation, and how to distinguish recomposition from actual frame-time cost. Use traces and repeatable benchmarks rather than relying on recomposition counters alone.

For performance questions, describe the device, build, journey, measurement, trace evidence, change, and before/after result. Treat annotations such as `@Stable` and `@Immutable` as correctness contracts, not decoration.
