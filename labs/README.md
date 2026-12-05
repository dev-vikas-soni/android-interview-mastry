# Hands-on Engineering Labs

These labs turn interview knowledge into observable engineering behavior. Each lab has a bounded objective, implementation tasks, tests or validation criteria, and Staff-level discussion prompts.

## Prerequisites

- JDK 17 or the version required by the selected Android/Kotlin toolchain.
- Android Studio for Android/Compose labs.
- Gradle installed locally or a project wrapper generated with an approved distribution.
- Xcode on macOS for Apple-target KMP builds.
- Read each lab's version notes before upgrading plugins.

## Labs

| Lab | Focus | Validation | Current artifact |
|---|---|---|---|
| [01 — Coroutine ownership](01-coroutine-ownership/README.md) | Structured concurrency, cancellation, bounded work | kotlinx-coroutines-test | Standalone Kotlin/JVM project in this folder; see [run instructions](01-coroutine-ownership/RUNNABLE-LAB.md) |
| [02 — Compose state](02-compose-state/README.md) | State ownership, stable inputs, effects, recomposition | Compose UI tests and Layout Inspector | Lab brief and acceptance criteria |
| [03 — Offline-first sync](03-offline-first-sync/README.md) | Local source of truth, retry, idempotency, conflict policy | Repository tests with fake remote | Lab brief and acceptance criteria |
| [04 — Gradle convention plugin](04-gradle-convention-plugin/README.md) | Plugin boundaries, configuration avoidance, TestKit | Gradle TestKit functional tests | Lab brief and acceptance criteria |
| [05 — KMP boundary](05-kmp-boundary/README.md) | commonMain/platform source sets, expect/actual, Swift API design | JVM tests plus Apple target build on macOS | Lab brief and acceptance criteria |

## Required lab write-up

For each lab, record:
1. The invariant the design must preserve.
2. The smallest implementation that proves the invariant.
3. At least one failing test you wrote before fixing the implementation.
4. A failure mode not covered by the happy path.
5. What you would instrument in production.
6. What you would change at 10x scale and what you would deliberately keep.

A lab is complete only when the tests run locally and the candidate can explain why they prove the intended behavior. Reading the solution is not completion.
