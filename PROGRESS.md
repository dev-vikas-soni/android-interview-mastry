# Progress Tracker

Last updated: 2026-12-05

## Repository status

- Repository: `dev-vikas-soni/android-interview-mastry`
- Working branch: `main`
- Changes in this pass were committed directly to `main`; no feature branch or pull request was used.
- Syllabus: 16 core technical/leadership domains plus dedicated coding, mobile system-design, and production-debugging tracks.

## Preparation assets

| Asset | Status | Evidence / scope |
|---|---|---|
| Core technical chapters | Expanded | Kotlin, Coroutines/Flow, Android internals, Compose, architecture, modularization, KMP, performance, testing, Gradle, SDKs, AI, security, leadership, production, Staff scenarios |
| Five lab specifications | Added | Coroutine ownership, Compose state, offline-first sync, Gradle convention plugin, KMP boundary |
| Coroutine ownership lab | Runnable project authored | Kotlin/JVM Gradle project, bounded concurrency implementation, six coroutine tests; CI execution has previously passed |
| Compose/offline-first feed | Runnable Android project authored | Compose UI, ViewModel/StateFlow, Room local cache, Retrofit API, debounced search, refresh, manual pagination, stale-cache fallback, two JVM ViewModel tests |
| Compose Android CI | Added | GitHub Actions workflow builds debug APK and runs JVM unit tests on JDK 17 / Android SDK 35; latest run must be checked before claiming pass |
| Mock interview rounds | Added | Four timed rounds with interviewer probes and scoring rubrics |
| Kotlin coding practice | Added | 15 curated prompts; 10 reference implementations with contracts, complexity, and test guidance |
| Mobile system design | Added | Ride-hailing, food delivery, e-commerce cases with client boundaries, state, consistency, recovery, metrics |
| Production debugging | Added | Five incident drills: ANR, Compose jank, memory, retry storm, stale UI |
| Documentation CI | Added | GitHub Actions workflow checks relative Markdown and local image references |

## Compose app scope and limitations

The app is an interview lab using JSONPlaceholder sample data, not a production-ready client. It demonstrates Room as the observable source of truth and preserves cached rows when remote refresh fails. It uses offset pagination, query-scoped cache rows, and a simple demo search contract.

Not yet implemented or validated:
- [ ] Android instrumentation tests for Room transaction and migration behavior.
- [ ] Compose UI tests, accessibility checks, and Macrobenchmark/device performance baselines.
- [ ] Cursor pagination, Paging 3 RemoteMediator, account/tenant cache partitioning, and authenticated API integration.
- [ ] Full offline mutation outbox, idempotency, conflict resolution, deletion tombstones, and sync reconciliation.
- [ ] Production observability, retry budget, server rate-limit handling, and schema migration coverage.

## Remaining work

- [ ] Verify the latest Android CI workflow run and fix any compilation/test issues it reveals.
- [ ] Add runnable Gradle convention plugin with TestKit tests.
- [ ] Add runnable KMP sample with Android and iOS integration.
- [ ] Add reference solutions for coding prompts 11–15 and Android-specific machine-coding exercises.
- [ ] Add deeper system-design API contracts, sequence diagrams, data models, and capacity assumptions.
- [ ] Recheck version-sensitive Kotlin, Compose, Android, Gradle, Xcode, and AI platform guidance as toolchains evolve.
- [ ] Verify external URLs separately; the documentation workflow does not test external URL availability.
- [ ] Run all mock rounds under timed conditions and capture scored answer reviews.

## Quality standard

Each substantial chapter or exercise should state assumptions and contracts, explain mechanisms and invariants, include practical implementation guidance, discuss failure modes and trade-offs, define tests and observable success, and provide realistic Senior/Staff follow-up probes.

## Validation record

- Documentation link-check workflow has passed for the most recent documentation navigation update.
- Coroutine lab CI has previously completed successfully; a later run after a test cleanup was also observed passing at the test step.
- Compose project source, unit tests, and Android CI workflow have been committed. Do not treat authored tests as passing until the latest workflow run completes successfully.
- No external-link audit, emulator/device validation, instrumentation test run, or performance benchmark is claimed.
