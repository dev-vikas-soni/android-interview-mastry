# Progress Tracker

Last updated: 2026-12-05

## Repository status

- Repository: `dev-vikas-soni/android-interview-mastry`
- Working branch: `main`
- Work is committed directly to `main`, as requested.
- Preparation tracks: 16 core technical/leadership domains, coding practice, mobile system design, production debugging, mock rounds, and six hands-on labs.

## Executable engineering assets

| Lab | Implementation | Validation status |
|---|---|---|
| 01 — Coroutine ownership | Standalone Kotlin/JVM Gradle project; bounded concurrent fetch, order preservation, fail-fast structured concurrency, cancellation | Previously passed CI; see workflow history |
| 02 — Compose offline-first feed | Compose, ViewModel/StateFlow, Room, Retrofit, debounced search, refresh, manual pagination, stale-cache fallback; now includes Compose instrumentation/accessibility semantics tests and a cold-start Macrobenchmark module | Original Android build/unit suite passed (run 47547059748). New emulator UI + benchmark workflow has been added; its latest run must pass before calling the new coverage validated |
| 03 — Offline mutation sync | Kotlin/JVM SQLite store plus Android Room/WorkManager adapter with transactional local write + outbox, account partitioning, stable idempotency keys, bounded retry budget, conflict blocking, and unique account-scoped work | SQLite suite passed (run 47548156711). New Room instrumentation workflow is added; Android adapter is not yet CI-verified |
| 04 — Gradle convention plugin | Included build, Kotlin/JVM convention plugin, Java 17 toolchain, lazy task configuration, sample library | Gradle TestKit and configuration-cache tests passed (run 47547290617) |
| 05 — KMP boundary | commonMain/commonTest, JVM, Android, iOS targets, expect/actual platform adapter, static framework; now includes a Swift consumer smoke test and Kotlin binary API snapshot/check | Original JVM/Android/iOS framework matrix passed (run 47547634953). New Swift compile and API-check jobs are added; their latest run must pass before calling the additions validated |
| 06 — Real-time messaging | Pure Kotlin reducer for optimistic send, ACK/echo race, duplicate suppression, server ordering, read receipts, typing and connection state | Tests and workflow added; first CI run pending |

## Interview preparation assets

- Kotlin coding bank: 15 problems with reference implementations for all 15, complexity, contracts, edge cases, and test matrix.
- Mobile system design: ride-hailing, food delivery, e-commerce, API contracts, data models, sequence diagrams, and illustrative capacity calculations.
- Android machine coding: timed search, offline feed, cart/checkout, and messaging exercises.
- Real-time messaging: runnable reducer lab plus a 60-minute interview brief with follow-up architecture requirements.
- Production debugging: ANR, Compose jank, memory growth, retry storms, and stale UI incident drills.
- Mock interviews: four existing rounds plus a five-session timed Senior/Staff loop, local recording protocol, transcript template, weighted scorecard, and re-record plan. Actual recordings/transcripts remain private and are not stored in this repository.

## Newly added validation workflows

- [Compose UI/accessibility + Macrobenchmark](.github/workflows/offline-feed-android.yml)
- [Room + WorkManager instrumentation](.github/workflows/offline-room-sync.yml)
- [KMP Swift consumer + binary API check](.github/workflows/kmp-boundary.yml)
- [Real-time messaging reducer tests](.github/workflows/realtime-messaging.yml)

## Previously verified CI runs

- Compose Android build and unit tests: [run 47547059748](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547059748) — success.
- Gradle convention plugin TestKit + sample: [run 47547290617](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547290617) — success.
- KMP JVM + Android target + iOS framework matrix: [run 47547634953](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547634953) — all three jobs succeeded.
- SQLite offline-sync outbox tests: [run 47548156711](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47548156711) — success.
- Markdown/local-reference validation passed for the corresponding earlier documentation commits. The workflow checks local references, not external URL availability.

## Remaining gaps before claiming full production readiness

- [ ] Verify the newly added Compose emulator tests and Macrobenchmark workflow; establish a device-specific performance baseline before setting thresholds.
- [ ] Add full TalkBack/manual accessibility review and broader accessibility scanner coverage.
- [ ] Add Room schema export/migration tests, WorkManager TestDriver tests, conflict-resolution UI, backend idempotency contract tests, and account sign-out retention/deletion policy.
- [ ] Validate multi-process access policy if the host app uses multiple processes.
- [ ] Verify KMP API snapshot correctness and Swift consumer CI; add iOS unit tests, XCFramework packaging/signing/distribution, and release compatibility policy.
- [ ] Expand messaging lab to a Compose UI, durable Room history/outbox, reconnect catch-up, and attachment handling.
- [ ] Add deeper system-design capacity modeling, regional failure analysis, and rollout/rollback exercises.
- [ ] Recheck version-sensitive Kotlin, Compose, Android, Gradle, Xcode, and AI platform guidance as toolchains evolve.
- [ ] Verify external URLs separately; current CI checks local relative references only.
- [ ] Complete recorded mock rounds and capture private scored reviews; templates and prompts do not themselves constitute completed practice.

## Quality standard

A lab is not complete merely because source files exist. CI evidence is scoped to the checks listed above. Device-level behavior, backend contracts, distribution, production rollout, and the remaining integration work must be validated separately before claiming production readiness.
