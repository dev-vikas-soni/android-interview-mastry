# Build Platform Case — Convention Plugin and CI Migration

## Scenario
A multi-module Android repository has inconsistent compile SDK, Kotlin compiler options, lint, test conventions, and publishing logic. Build scripts contain copy-pasted blocks. The objective is reproducibility and developer feedback, not hiding all configuration behind one plugin.

## Design the build logic
Use an included build such as build-logic for substantial convention plugins. Model module roles explicitly (Android application, Android library, Kotlin/JVM, KMP library). Expose a small typed extension only where teams need a legitimate choice. Keep plugin application lazy and task registration based on Providers. Avoid cross-project mutation and eager realization.

Do not put arbitrary product policy in a universal plugin with dozens of booleans. A plugin should have one coherent responsibility and documented compatibility.

## Custom task contract
A cacheable task needs declared, complete inputs and outputs. Inputs must capture every value affecting output; output paths must be deterministic and relocatable where possible. Task actions should avoid reading undeclared environment state, current time, network services, or mutable global state. If the task is not safely cacheable, do not annotate it merely to gain speed.

## CI pipeline
1. Checkout exact commit and verify wrapper/toolchain.
2. Resolve dependencies from approved repositories.
3. Run formatting/static checks and fast unit tests.
4. Run affected integration/instrumented tests based on risk.
5. Build release variants and inspect artifacts.
6. Run consumer tests for published libraries.
7. Publish only immutable, traceable artifacts after gates.
8. Retain reports, provenance, and rollback metadata.

Forked/untrusted pull requests must not receive release credentials or write access to trusted caches. Remote build cache writes need authentication and trust separation; cache poisoning can distribute incorrect outputs.

## Measure before optimizing
Separate configuration, dependency resolution, task execution, Kotlin/Java compilation, resource processing, dexing, packaging, and test execution. Compare clean and incremental builds. Use build scans/profiling, task outcome data, and cache hit/miss reasons. Retry only transient infrastructure failures; rerunning deterministic compiler/test failures hides defects.

## Test plugin behavior
Use Gradle TestKit functional tests against a temporary consumer build. Verify task outcomes, configuration-cache compatibility, build-cache relocatability where promised, failure messages, and supported Gradle/AGP matrix. A unit test of a helper class is not enough to prove plugin application works.

## Migration plan
Adopt one module role at a time. Preserve behavior, compare generated tasks and artifacts, and provide opt-out only for documented exceptions with owners and expiry. Track build time distributions, cache hit rate, CI queue time, failure reruns, and developer friction.

## Interview answer
"I would baseline build stages, define module roles, implement small convention plugins with lazy task registration, and prove them through TestKit. CI would isolate untrusted jobs from signing secrets and trusted cache writes. I'd measure build feedback and failure rates before and after adoption."

## Exercise
Design a convention plugin for a Kotlin library, a TestKit matrix, and a cache-trust model for forked PRs.

**Validation:** illustrative build-platform design; no plugin was compiled or run in this repository.