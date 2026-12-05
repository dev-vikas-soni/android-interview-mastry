# Hands-on Engineering Labs

These labs turn interview knowledge into observable engineering behavior. Each lab has a bounded objective, implementation tasks, tests or validation criteria, and Staff-level discussion prompts.

## Prerequisites

- JDK 17 or the version required by the selected Android/Kotlin toolchain.
- Android Studio for Android/Compose labs.
- Android SDK Platform 35 for the Compose feed app.
- Gradle installed locally or a project wrapper generated with an approved distribution.
- Xcode on macOS for Apple-target KMP builds.

## Labs

| Lab | Focus | Validation | Current artifact |
|---|---|---|---|
| [01 — Coroutine ownership](01-coroutine-ownership/README.md) | Structured concurrency, cancellation, bounded work | kotlinx-coroutines-test | Runnable Kotlin/JVM project; [run instructions](01-coroutine-ownership/RUNNABLE-LAB.md); CI workflow |
| [02 — Compose state and offline-first feed](02-compose-state/README.md) | Compose, ViewModel, Room source of truth, Retrofit paging, search, offline fallback | JVM ViewModel tests and Android debug build in CI; device/UI tests remain follow-up | Runnable Android application; [run guide](02-compose-state/RUNNABLE-APP.md); [design notes](02-compose-state/DESIGN-NOTES.md); CI workflow |
| [03 — Offline-first sync](03-offline-first-sync/README.md) | Durable outbox, retry, idempotency, conflict policy | SQLite/JVM tests in CI, including crash window and restart persistence | Runnable SQLite reference implementation; [run guide](03-offline-first-sync/RUNNABLE-LAB.md); Android production adapter remains a follow-up |
| [04 — Gradle convention plugin](04-gradle-convention-plugin/README.md) | Plugin boundaries, configuration avoidance, TestKit, configuration cache | Gradle TestKit functional tests and sample library build in CI | Runnable included-build plugin, sample library, functional tests; [run guide](04-gradle-convention-plugin/RUNNABLE-LAB.md) |
| [05 — KMP boundary](05-kmp-boundary/README.md) | commonMain/platform source sets, expect/actual, Swift API design | JVM tests and iOS simulator framework link in CI; Android target command documented | Runnable multiplatform library; [run guide](05-kmp-boundary/RUNNABLE-LAB.md) |

## Required lab write-up

For each lab, record:
1. The invariant the design must preserve.
2. The smallest implementation that proves the invariant.
3. At least one failing test you wrote before fixing the implementation.
4. A failure mode not covered by the happy path.
5. What you would instrument in production.
6. What you would change at 10x scale and what you would deliberately keep.

A lab is complete only when the tests run locally and the candidate can explain why they prove the intended behavior. Reading the solution is not completion.
