# Android Interview Mastery

A practical Staff-level interview preparation knowledge base for Android and Kotlin engineers. The goal is not memorization: build the depth to explain implementation details, make defensible trade-offs, debug production failures, and lead technical decisions.

## Audience

Senior, Staff, and Lead Android candidates working with Kotlin/Java, Jetpack Compose, Coroutines and Flow, MVVM/Clean Architecture, modularization, Kotlin Multiplatform, SDK/library development, and Gradle engineering.

## Syllabus

| Area | Guide |
|---|---|
| Kotlin advanced | [Language and runtime deep dive](01-kotlin-advanced/README.md) |
| Coroutines & Flow | [Structured concurrency, streams, testing](02-coroutines-flow/README.md) |
| Android internals | [Process, lifecycle, background work](03-android-internals/README.md) |
| Jetpack Compose | [State, recomposition, stability, testing](04-compose/README.md) |
| Architecture & system design | [Boundaries, offline-first, system design cases](05-architecture-system-design/README.md) |
| Modularization | [Module boundaries and build graph](06-modularization/README.md) |
| Kotlin Multiplatform | [Source sets, Native, iOS integration, SDKs](07-kotlin-multiplatform/README.md) |
| Performance | [Profiling and optimization](08-performance/README.md) |
| Quality & testing | [Test strategy and release confidence](09-quality-testing/README.md) |
| Build, Gradle & CI/CD | [Lifecycle, caching, convention plugins](10-build-gradle-cicd/README.md) |
| SDK & library engineering | [API design and compatibility](11-sdk-library-development/README.md) |
| LLM & AI mobile engineering | [Streaming, tools, RAG, MCP](12-llm-ai-mobile/README.md) |
| Security | [Threat modeling and controls](13-security/README.md) |
| Leadership & ownership | [Staff behavioral scenarios](14-leadership-ownership/README.md) |
| Production ownership | [Incident response and SLOs](15-production-ownership/README.md) |
| Staff-level scenarios | [Scenario practice framework](16-staff-engineer-scenarios/README.md) |

## Interview execution tracks

- [Kotlin coding practice bank](17-coding-practice/README.md) — 15 curated problems with 15 reference implementations, plus timed Android machine-coding exercises for search, feed, cart/checkout, and messaging.
- [Mobile system design cases](18-mobile-system-design/README.md) — ride-hailing, food delivery, and e-commerce client architecture, state, consistency, failure recovery, and metrics.
- [Production debugging drills](19-production-debugging/README.md) — ANR, Compose jank, memory growth, retry storms, and stale UI incidents.
- [Hands-on labs](labs/README.md) — five focused engineering labs. The coroutine ownership lab is a standalone Kotlin/JVM Gradle project; the Compose lab is a runnable Android application with Room, Retrofit, debounced search, manual pagination, offline fallback, ViewModel tests, and Android build CI; the Gradle convention plugin lab is a runnable included-build plugin with TestKit and configuration-cache checks; and the KMP lab now has JVM, Android, and iOS targets with common tests and iOS framework CI. The offline-sync lab also includes a runnable SQLite outbox model with idempotency, retry budget, conflict preservation, and crash-window tests.
- [Timed mock interview rounds](interview-rounds/README.md) — four rounds across Kotlin/Android, Compose/architecture, KMP/SDK/build, and Staff leadership/production.
- [GitHub Actions link check](.github/workflows/markdown-links.yml) — checks relative Markdown and local image references on pushes and pull requests.
- Lab CI: [coroutine ownership](.github/workflows/coroutine-lab.yml), [Compose Android app](.github/workflows/offline-feed-android.yml), [SQLite offline sync](.github/workflows/offline-sync.yml), [Gradle convention plugin](.github/workflows/gradle-convention-plugin.yml), and [KMP JVM/Android/iOS matrix](.github/workflows/kmp-boundary.yml). Check each workflow's latest run before treating a change as validated.

## How to use this repository

1. Follow the [roadmap](ROADMAP.md) and [progress tracker](PROGRESS.md).
2. Read each chapter for its mental model, implementation details, edge cases, and trade-offs.
3. Solve coding prompts before reading reference implementations; write tests for boundaries and cancellation.
4. Complete labs in the relevant toolchain and preserve test output with your notes.
5. Answer system design and incident scenarios aloud: clarify requirements, state assumptions, compare alternatives, define recovery, metrics, rollout, and rollback.
6. Complete mock rounds under time limits and score answers against the rubrics.

## Expected depth standard

Core deep-dive chapters go beyond definitions: mechanism-level explanations, practical examples, platform/runtime caveats, debugging and failure analysis, testing strategy, interview answer signals, Senior/Staff scenarios, and practice exercises. Topic landing pages and resource indexes remain concise by design; use them as navigation into detailed chapters.

## Quality and resource policy

- Prefer official platform and language documentation for normative behavior.
- Label community articles and talks as supplementary, not specifications.
- Verify external URLs and describe what each resource covers.
- Use Mermaid for maintainable architecture, sequence, state, and decision diagrams.
- Include practical Kotlin examples, edge cases, failure modes, testing, and observability.
- Discuss alternatives, costs, migration, and operational ownership.
- Mark version-sensitive guidance with relevant version/platform caveats.
- Never present an unverified link, fabricated benchmark, or invented production result as fact.

The guide is maintained directly on the `main` branch in reviewable commits. Cross-link related topics instead of duplicating long explanations.
