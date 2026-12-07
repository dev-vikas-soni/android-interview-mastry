# Android Interview Handbook

A practical guide for Senior, Staff, and Lead Android/Kotlin interviews. It explains how things work, shows Kotlin examples, covers common problems, and helps you explain your decisions clearly.

## Audience

Senior, Staff, and Lead Android candidates working with Kotlin/Java, Jetpack Compose, Coroutines and Flow, MVVM/Clean Architecture, modularization, Kotlin Multiplatform, SDK/library development, and Gradle engineering.

## Syllabus

| Area | Guide |
|---|---|
| Kotlin advanced | [Language and runtime deep dive](01-kotlin-advanced/README.md) |
| Coroutines & Flow | [Structured concurrency, streams, testing](02-coroutines-flow/README.md) |
| Android internals | [Process, lifecycle, runtime, DEX and packaging](03-android-internals/README.md) |
| Jetpack Compose | [State, recomposition, stability, testing](04-compose/README.md) |
| Architecture & system design | [Boundaries, offline-first, system design cases](05-architecture-system-design/README.md) |
| Modularization | [Module boundaries and build graph](06-modularization/README.md) |
| Kotlin Multiplatform | [Source sets, Native, iOS integration, SDKs](07-kotlin-multiplatform/README.md) |
| Performance | [Profiling and optimization](08-performance/README.md) |
| Quality & testing | [Test strategy and release confidence](09-quality-testing/README.md) |
| Build, Gradle & CI/CD | [Lifecycle, caching, convention plugins](10-build-gradle-cicd/README.md) |
| SDK & library engineering | [API design and compatibility](11-sdk-library-development/README.md) |
| LLM & AI mobile engineering | [Mobile integration and app architecture](12-llm-ai-mobile/README.md) |
| Generative AI engineering | [Models, RAG, agents, evaluation and production](20-generative-ai/README.md) |
| Security | [Threat modeling and controls](13-security/README.md) |
| Leadership & ownership | [Staff behavioral scenarios](14-leadership-ownership/README.md) |
| Production ownership | [Incident response and SLOs](15-production-ownership/README.md) |
| Staff-level scenarios | [Scenario practice framework](16-staff-engineer-scenarios/README.md) |

## Interview execution tracks

- [Kotlin coding practice bank](17-coding-practice/README.md) — 15 curated problems with reference implementations, plus timed Android machine-coding exercises.
- [Mobile system design cases](18-mobile-system-design/README.md) — ride-hailing, food delivery, and e-commerce client architecture, state, consistency, failure recovery, and metrics.
- [Production debugging drills](19-production-debugging/README.md) — ANR, Compose jank, memory growth, retry storms, and stale UI incidents.
- [Generative AI engineering](20-generative-ai/README.md) — framework-independent preparation for building, evaluating, securing, and operating GenAI systems.
- [Hands-on labs](labs/README.md) — seven runnable engineering labs; see the [validation matrix](VALIDATION.md) for exact evidence and known limitations. Android quality now includes Compose instrumentation/accessibility semantics tests and a cold-start Macrobenchmark; offline sync has a Room + WorkManager adapter; KMP has a Swift consumer/API compatibility path; and real-time messaging has a tested reducer core. Check CI before treating newly added work as validated.
- [Timed mock interview rounds](interview-rounds/README.md) — four technical/leadership rounds plus a recorded five-session Senior/Staff mobile mock loop with private recording templates and an evidence-based scorecard.
- [GitHub Actions link check](.github/workflows/markdown-links.yml) — checks relative Markdown and local image references on pushes and pull requests.
- Lab CI: [coroutine ownership](.github/workflows/coroutine-lab.yml), [Compose UI + Macrobenchmark](.github/workflows/offline-feed-android.yml), [SQLite offline sync](.github/workflows/offline-sync.yml), [Room + WorkManager](.github/workflows/offline-room-sync.yml), [Gradle convention plugin](.github/workflows/gradle-convention-plugin.yml), [KMP Swift/API validation](.github/workflows/kmp-boundary.yml), and [real-time messaging](.github/workflows/realtime-messaging.yml).

## How to use this repository

Use [VALIDATION.md](VALIDATION.md) for the chapter quality gate and to distinguish documentation coverage from code compilation, JVM tests, Android instrumentation, iOS/Swift consumer checks, and device benchmarks. The [progress tracker](PROGRESS.md) records completed work and outstanding validation; the [roadmap](ROADMAP.md) is a learning sequence, not a completion checklist.

1. Follow the [roadmap](ROADMAP.md) and [progress tracker](PROGRESS.md).
2. Read each chapter for its mental model, implementation details, edge cases, and trade-offs.
3. Solve coding prompts before reading reference implementations; write tests for boundaries and cancellation.
4. Complete labs in the relevant toolchain and preserve test output with your notes.
5. Answer system design and incident scenarios aloud: clarify requirements, state assumptions, compare alternatives, define recovery, metrics, rollout, and rollback.
6. Complete mock rounds under time limits, record locally, and score answers against the rubrics.

## What each main chapter should teach

A full chapter should explain the idea in plain English, show how it works, include a practical Kotlin or Android example, explain the pros and cons, cover common bugs, show how to test it, and give you a clear way to explain it in an interview. Examples must state whether they are illustrative or compiled/tested; see the validation contract. Topic pages and resource lists are shorter because they help you find the right chapter.

## Writing style

All learning chapters follow the [Plain English writing guide](WRITING_STYLE.md). The explanations should be easy to read and easy to say out loud in an interview. Technical depth stays; difficult wording does not.

## Quality and resource policy

- Prefer official platform and language documentation for normative behavior.
- Label community articles and talks as supplementary, not specifications.
- Verify external URLs and describe what each resource covers.
- Use Mermaid for maintainable architecture, sequence, state, and decision diagrams.
- Include practical Kotlin examples, edge cases, failure modes, testing, and observability.
- Explain other options, what each option costs, how to move safely, and who will maintain the result.
- Mark version-sensitive guidance with relevant version/platform caveats.
- Never present an unverified link, fabricated benchmark, or invented production result as fact.

The guide is maintained directly on the `main` branch in reviewable commits. Cross-link related topics instead of duplicating long explanations.
