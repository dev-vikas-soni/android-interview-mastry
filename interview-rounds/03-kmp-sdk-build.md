# Round 3 — KMP, SDKs, and build engineering

**Format:** 55 minutes. Expect detailed platform and release questions.

## 1. KMP adoption decision (15 min)

**Prompt:** Android and iOS teams duplicate validation, pricing, and account policy. Should the company adopt KMP?

Probe:
- Which code is worth sharing and which remains native?
- Team ownership, Swift interop, source-set hierarchy, test strategy.
- Kotlin/Native compilation and debugging implications.
- Framework distribution, API surface, binary compatibility.
- Migration plan with a measurable pilot and exit criteria.

Constraint change: iOS build times increase materially and Swift engineers reject the exported API. Explain how you diagnose and adjust the boundary rather than defending KMP ideologically.

## 2. SDK compatibility (15 min)

**Prompt:** Your mobile SDK is embedded in hundreds of host apps. A new release changes callback threading and removes a deprecated method.

Probe:
- Semantic versioning versus actual compatibility guarantees.
- Binary/API compatibility checks and consumer integration tests.
- Threading, lifecycle, initialization, and shutdown contracts.
- Deprecation window, migration guide, staged release, rollback/kill switch.
- Support policy for old host app versions.

## 3. Gradle build engineering (15 min)

**Prompt:** CI build time doubled after a modularization initiative.

Probe:
- Separate configuration time, task execution, dependency resolution, and cache misses.
- Build scans and profiling methodology.
- Configuration cache, build cache, parallelism, task avoidance, worker utilization.
- Correct task inputs/outputs and non-deterministic build logic.
- How to measure improvements without gaming cache-warm benchmarks.

Constraint change: configuration cache adoption breaks custom plugins. Describe a compatibility-first remediation strategy and TestKit coverage.

## 4. Release engineering (10 min)

Design a release pipeline for an Android+iOS shared SDK, including signing, provenance, artifact validation, staged rollout, and release rollback.
