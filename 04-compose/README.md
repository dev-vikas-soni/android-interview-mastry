# Jetpack Compose — Senior and Staff Interview Guide

This track is designed to be read **without needing an AI tutor or a second explanation beside it**. Each chapter starts from a realistic feature or production symptom, explains the underlying mental model, walks through implementation choices, calls out failure modes, and ends with exercises and acceptance criteria. Treat it as a learning guide, not a list of interview flashcards.

## How to use this guide

For each chapter:
1. Read the feature scenario and identify the user-visible requirement.
2. Trace the explanation before looking at the code.
3. Explain why the naive implementation fails.
4. Rebuild the example and verify its assumptions against your project's versions.
5. Complete the hands-on assignment and acceptance criteria.
6. Answer the interview questions aloud using invariants, ownership, trade-offs, and verification.

If a section names an API but does not explain the problem it solves, return to the linked official documentation and add a reproducible example to your notes. Avoid memorizing rules without understanding the failure mode.

## Learning path

1. [State and recomposition](01-state-and-recomposition.md) — product search screen, ownership, UDF, immutable UI state, request races, restoration.
2. [Stability and performance](02-stability-and-performance.md) — chat feed, stability contracts, strong skipping, lazy identity, phase-specific reads, trace-led diagnosis.
3. [Testing and interview scenarios](03-testing-and-interview-scenarios.md) — checkout, test-layer selection, semantics, deterministic async tests, accessibility.
4. [Effects and lifecycle integration](04-layout-effects-and-navigation.md) — account screen, effect ownership, keys, cancellation, listener cleanup, Flow collection.
5. [Advanced case studies and labs](05-advanced-state-effects-and-performance-lab.md) — request races, row identity, jank, listener leaks, process-death/payment recovery, capstone.
6. [Runtime internals](06-compose-runtime-internals.md) — Like-button state write, Composer, groups, identity, recomposition scheduling.
7. [Compiler, stability, and snapshots](07-compiler-stability-and-snapshots.md) — shared UI models, stability inference, strong skipping, snapshots, derivedStateOf, snapshotFlow.
8. [Modifiers, layout, and measurement](08-modifiers-layout-and-measurement.md) — product tile, modifier order, constraints, custom Layout, Modifier.Node.
9. [Input, gestures, and nested scroll](09-input-gestures-and-nested-scroll.md) — swipe-to-remove feed, gesture arbitration, nested-scroll accounting, accessibility alternatives.
10. [Drawing, graphics, and animation](10-drawing-graphics-and-animation.md) — fitness dashboard, Canvas, graphics layers, animation ownership, performance.
11. [Navigation, lifecycle, and restoration](11-navigation-lifecycle-and-restoration.md) — banking app, deep links, back stacks, ViewModel scope, durable operations.
12. [Testing, semantics, and accessibility](12-testing-semantics-and-accessibility.md) — custom seat map, semantics, accessibility, screenshot and interaction testing.
13. [Architecture, adaptive UI, and multiplatform](13-architecture-adaptive-and-multiplatform.md) — travel experience across phone, tablet, desktop, and iOS.
14. [Performance profiling and production](14-performance-profiling-and-production.md) — home-feed incident, Perfetto, Macrobenchmark, Baseline Profiles, production guardrails.
15. [Official resources](resources.md) · [Talks](videos-and-talks.md) · [Kotlin example validation](code-validation.md).

## What a strong senior/staff answer contains

For every technical decision, explain:
- **Invariant:** what must always remain true?
- **Ownership:** who owns the state/resource/operation, and for how long?
- **Mechanism:** what does Compose/Kotlin actually do?
- **Failure mode:** what breaks with the naive implementation?
- **Trade-off:** what complexity or cost does the chosen approach add?
- **Verification:** which test, trace, benchmark, or production metric proves it?

For performance claims, identify the device, build, user journey, trace evidence, metric, change, and before/after result. A lower recomposition count is not by itself a performance improvement.

## Code and version policy

Kotlin snippets are focused educational excerpts, not one single application. Each chapter calls out imports, assumptions, or dependencies where relevant. Version-sensitive guidance includes strong skipping, lifecycle-aware collection, Modifier.Node, shared transitions, and multiplatform integrations; verify exact APIs against the target project's toolchain.

The repository is currently a Markdown guide, not a Gradle Android sample project. Static review is not equivalent to compilation. See [code validation](code-validation.md) for what has and has not been verified.

## Current scope and honest limitation

The chapters now include worked feature scenarios and guided exercises, but some examples remain excerpts rather than a single end-to-end runnable app. The next quality gate is to add a pinned sample module, compile every extracted snippet, run instrumented tests, and add a Macrobenchmark journey. Do not claim build validation until those checks actually run.
