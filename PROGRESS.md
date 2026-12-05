# Progress Tracker

Last updated: 2026-12-05

## Repository status

- Repository: `dev-vikas-soni/android-interview-mastry`
- Working branch: `main`
- Work was committed directly to `main`, as requested.
- Preparation tracks: 16 core technical/leadership domains, coding practice, mobile system design, production debugging, timed mock rounds, and five hands-on labs.

## Executable engineering assets

| Lab | Implementation | Validation |
|---|---|---|
| 01 — Coroutine ownership | Standalone Kotlin/JVM Gradle project; bounded concurrent fetch, order preservation, fail-fast structured concurrency, cancellation | CI has executed the coroutine test suite successfully |
| 02 — Compose offline-first feed | Android application with Compose, ViewModel/StateFlow, Room source of truth, Retrofit, debounced search, refresh, manual pagination, stale-cache fallback | Android CI passed debug APK assembly and JVM ViewModel tests (run 47547059748) |
| 03 — Offline mutation sync | Kotlin/JVM SQLite store, transactional note + outbox write, persisted idempotency key, serialized sync, retry budget, conflict preservation | SQLite tests passed, including restart persistence, crash-after-remote-commit replay, retry exhaustion, and conflict ordering (run 47548156711) |
| 04 — Gradle convention plugin | Included build, Kotlin/JVM convention plugin, Java 17 toolchain, lazy task configuration, sample library | Gradle TestKit and configuration-cache tests passed; sample library test passed (run 47547290617) |
| 05 — KMP boundary | commonMain/commonTest, JVM, Android, iOS targets, expect/actual platform adapter, static framework configuration | Common/JVM tests, Android target compilation, and iOS simulator framework linking passed (run 47547634953) |

## Interview preparation assets

- Kotlin coding bank: 15 problems with reference implementations for all 15, complexity, contracts, edge cases, and test matrix.
- Mobile system design: ride-hailing, food delivery, e-commerce, API contracts, data models, sequence diagrams, and explicitly illustrative capacity calculations.
- Android machine coding: timed search, offline feed, cart/checkout, and messaging exercises with acceptance criteria, failure cases, and a 25-point rubric.
- Production debugging: ANR, Compose jank, memory growth, retry storms, and stale UI incident drills.
- Four timed mock rounds with interviewer probes and evaluation rubrics.
- Core technical chapters across Kotlin, Coroutines/Flow, Android, Compose, architecture, modularization, KMP, performance, testing, Gradle, SDKs, AI, security, leadership, and production ownership.

## Verified CI runs

- Compose Android build and unit tests: [run 47547059748](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547059748) — success.
- Gradle convention plugin TestKit + sample: [run 47547290617](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547290617) — success.
- KMP JVM + Android target + iOS framework matrix: [run 47547634953](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547634953) — all three jobs succeeded.
- SQLite offline-sync outbox tests: [run 47548156711](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47548156711) — success.
- Markdown/local-reference validation passed for the corresponding documentation commits. The workflow does not validate external URL availability.

## Remaining gaps before claiming full production readiness

- [ ] Compose instrumentation/UI tests, accessibility checks, Room migration tests, and Macrobenchmark/device performance baseline.
- [ ] Port the SQLite outbox contract into the Android Room + WorkManager stack; add account partitioning, conflict-resolution UI, scheduler/backoff integration, and multi-process coordination where needed.
- [ ] KMP Swift import/API smoke test, iOS unit tests, XCFramework distribution, and binary API compatibility checks. CI currently links the iOS simulator framework but does not run a Swift consumer app.
- [ ] Expand machine-coding practice with a real-time messaging UI and more timed Android exercises.
- [ ] Add deeper system-design capacity modeling, regional failure analysis, and rollout/rollback exercises.
- [ ] Recheck version-sensitive Kotlin, Compose, Android, Gradle, Xcode, and AI platform guidance as toolchains evolve.
- [ ] Verify external URLs separately; current CI checks local relative references only.
- [ ] Complete mock rounds under timed conditions and capture scored answer reviews.

## Quality standard

A lab is not considered complete merely because source files exist. The current runnable projects have CI evidence for the scopes listed above. Device-level behavior, external backend contracts, production rollout, and the remaining integration work must be validated separately before claiming production readiness.
