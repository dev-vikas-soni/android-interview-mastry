# Jetpack Compose — Senior and Staff Interview Guide

This track is organized by engineering concern. The first five chapters establish the core model and applied reasoning; the added chapters cover runtime/compiler internals, UI engineering, architecture, testing, and production performance. Avoid treating recomposition count as a performance metric or annotations as a substitute for correct state ownership.

## Learning path

1. [State and recomposition](01-state-and-recomposition.md) — state ownership, UDF, state restoration boundaries, Flow-to-UI.
2. [Stability and performance](02-stability-and-performance.md) — stability contracts, strong skipping, trace-led optimization, lazy layout cost.
3. [Testing and interview scenarios](03-testing-and-interview-scenarios.md) — semantics, deterministic UI tests, screenshot/benchmark strategy, interview drills.
4. [Effects and lifecycle integration](04-layout-effects-and-navigation.md) — effect ownership, keys, cancellation, callback freshness, lifecycle collection.
5. [Advanced case studies and labs](05-advanced-state-effects-and-performance-lab.md) — production failure analysis and end-to-end exercises, not a second API glossary.
6. [Runtime internals](06-compose-runtime-internals.md) — Composer, groups, identity, recomposition scheduling.
7. [Compiler, stability, and snapshots](07-compiler-stability-and-snapshots.md) — inference, strong skipping, snapshots, derivedStateOf, snapshotFlow.
8. [Modifiers, layout, and measurement](08-modifiers-layout-and-measurement.md).
9. [Input, gestures, and nested scroll](09-input-gestures-and-nested-scroll.md).
10. [Drawing, graphics, and animation](10-drawing-graphics-and-animation.md).
11. [Navigation, lifecycle, and restoration](11-navigation-lifecycle-and-restoration.md).
12. [Architecture, adaptive UI, and multiplatform](13-architecture-adaptive-and-multiplatform.md).
13. [Testing, semantics, and accessibility](12-testing-semantics-and-accessibility.md).
14. [Performance profiling and production](14-performance-profiling-and-production.md).
15. [Official resources](resources.md) · [Talks](videos-and-talks.md) · [Kotlin example validation](code-validation.md).

## Interview standard

For every answer, explain the invariant, the lifecycle/ownership boundary, the failure mode, and how you would verify the behavior. For performance claims, identify the device, build, user journey, trace evidence, metric, change, and before/after result.

## Example validation policy

Kotlin snippets in this guide are educational excerpts, not a single compilable sample app. Each snippet should state required imports/dependencies and API/version assumptions. The repository currently contains Markdown interview notes rather than a Gradle Android sample module, so examples can be reviewed for API correctness and syntax but cannot honestly be called build-validated until a runnable sample module and CI build are added.
