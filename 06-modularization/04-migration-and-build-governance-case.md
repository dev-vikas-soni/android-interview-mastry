# Modularization Case Study — Extracting Checkout from a Monolith

## Scenario and success criteria
A mature Android app has a single app module, slow incremental builds, frequent merge conflicts around checkout, and two teams changing the same packages. The goal is not "more modules"; it is independent ownership and safer change. Establish a baseline: configuration time, task execution time, affected-module fan-out, clean/incremental build distributions, CI duration, merge-conflict frequency, and checkout defect rate.

## Choose a vertical boundary
Checkout owns its UI, orchestration, validation policy, and feature-specific state. Shared contracts belong in a stable domain/API module only when multiple consumers genuinely need them. Navigation is composed by the app; checkout should not reach into another feature's ViewModel or implementation.

~~~text
:app -> :feature:checkout-api
:app -> :feature:checkout
:feature:checkout -> :feature:checkout-api
:feature:checkout -> :core:domain
:feature:checkout -> :core:designsystem
:core:data -> :core:domain
~~~

Keep the API small: entry destination contract, externally observable result, and shared domain identifiers. Do not expose UI state, database entities, or implementation classes.

## Migration sequence
1. Map package dependencies and runtime ownership; identify cycles and reflection/service-locator edges.
2. Define public API and dependency direction before moving source.
3. Add architecture tests or Gradle dependency checks to prevent new reverse edges.
4. Move one vertical slice with behavior unchanged; preserve DI bindings and resource namespace behavior.
5. Compare screenshots, analytics, navigation, deep links, startup, and critical checkout tests.
6. Remove old code only after all callers migrate and rollback is no longer needed.
7. Measure the original problem again. If build feedback or ownership did not improve, revisit the boundary.

## Build engineering
A module boundary can increase configuration overhead and task graph size. API dependencies expand consumer compile classpaths; prefer implementation unless a type is part of the public ABI. Avoid configuring every subproject eagerly. Use convention plugins for role-based policy, not a single plugin with dozens of flags.

## Governance and failure modes
Every shared module needs an owner, API compatibility policy, release/change process, and deprecation path. A shared module without ownership becomes a central bottleneck. Avoid circular feature dependencies, broad API exposure, duplicate DI scopes, and moving files without changing coupling.

## Interview answer
"I would first prove the pain with build and team-flow metrics. Then I would extract one vertical slice around checkout, define a narrow contract, enforce dependency direction, migrate without changing behavior, and compare the same metrics. I would not claim success from module count or package cleanliness."

## Exercise
Produce a dependency graph, list forbidden edges, define a migration rollback, and write a CI check that fails when a feature depends on another feature's implementation. State which metrics prove the extraction helped.

**Validation:** design exercise and Gradle guidance only; no runnable repository sample or build test is included.