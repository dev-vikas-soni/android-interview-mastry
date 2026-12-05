# Progress Tracker

Last updated: 2026-12-05

## Repository status

- Repository: `dev-vikas-soni/android-interview-mastry`
- Working branch: `main`
- Changes in this pass were committed directly to `main`; no feature branch or pull request was used.
- Syllabus: 16 core technical/leadership domains plus dedicated coding, mobile system-design, and production-debugging tracks.

## Preparation assets added

| Asset | Status | Evidence / scope |
|---|---|---|
| Core technical chapters | Expanded | Kotlin, Coroutines/Flow, Android internals, Compose, architecture, modularization, KMP, performance, testing, Gradle, SDKs, AI, security, leadership, production, Staff scenarios |
| Five lab specifications | Added | Coroutine ownership, Compose state, offline-first sync, Gradle convention plugin, KMP boundary |
| Coroutine ownership lab | Runnable project authored | Kotlin/JVM Gradle project, bounded concurrency implementation, six deterministic coroutine tests; not yet executed in this environment |
| Mock interview rounds | Added | Four timed rounds with interviewer probes and scoring rubrics |
| Kotlin coding practice | Added | 15 curated prompts; 10 reference implementations with contracts, complexity, and test guidance |
| Mobile system design | Added | Ride-hailing, food delivery, e-commerce cases with client boundaries, state, consistency, recovery, metrics |
| Production debugging | Added | Five incident drills: ANR, Compose jank, memory, retry storm, stale UI |
| CI link check | Added | GitHub Actions workflow checks relative Markdown and local image references |

## Remaining work and honest limitations

- [ ] Execute the Kotlin/JVM coroutine lab using JDK 17 and the declared Gradle/dependency versions; fix any build/test failures and record the run.
- [ ] Add runnable Compose, offline-first database/sync, Gradle TestKit, and KMP projects. Their current folders are specifications, not complete applications.
- [ ] Add reference solutions for coding prompts 11–15 and expand the bank with Android-specific machine-coding exercises.
- [ ] Add deeper mobile system-design artifacts: sequence diagrams, API schemas, data models, capacity assumptions, and alternative designs.
- [ ] Recheck version-sensitive Kotlin, Compose, Android, Gradle, Xcode, and AI platform guidance as toolchains evolve.
- [ ] Verify external URLs separately; the current CI check does not test external URL availability.
- [ ] Run all mock rounds under timed conditions and capture scored answer reviews.

## Quality standard

Each substantial chapter or exercise should state assumptions and contracts, explain mechanisms and invariants, include practical implementation guidance, discuss failure modes and trade-offs, define tests and observable success, and provide realistic Senior/Staff follow-up probes.

## Validation record

- GitHub Actions Markdown/local-image link-check workflow was introduced earlier and has had successful runs for prior documentation commits. The latest progress update triggers a new run; its status must be checked before claiming this pass is green.
- The coroutine lab has source and test files committed, but no local Gradle execution has been performed here. Do not treat authored tests as passing tests.
- No external-link audit or Android/iOS device validation is claimed.
