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

## Hands-on practice and mock interviews

- [Five focused engineering labs](labs/README.md) cover coroutine ownership, Compose state, offline-first synchronization, Gradle convention plugins, and KMP boundaries. They include acceptance criteria and interview probes; complete them in the relevant toolchain.
- [Four timed mock interview rounds](interview-rounds/README.md) cover Kotlin/Android, Compose/architecture, KMP/SDK/build engineering, and Staff leadership/production ownership.
- A [GitHub Actions workflow](.github/workflows/markdown-links.yml) checks relative Markdown and local image references on pushes and pull requests. A green workflow run is the evidence of validation; adding the workflow alone is not a passing check.

## How to use this repository

1. Follow the [roadmap](ROADMAP.md) and [progress tracker](PROGRESS.md).
2. Read each chapter for its mental model, implementation details, edge cases, and trade-offs.
3. Recreate diagrams from memory and explain boundaries, invariants, and failure modes.
4. Complete the practice labs; write tests for cancellation, lifecycle, process death, offline behavior, compatibility, and recovery.
5. Answer scenario questions aloud: clarify requirements, state assumptions, compare alternatives, make a decision, define validation, and explain operational ownership.
6. Revisit production and leadership scenarios; Staff interviews assess outcomes and influence as much as implementation.

## Expected depth standard

Core deep-dive chapters are intended to include more than brief definitions: mechanism-level explanations, practical examples, platform/runtime caveats, debugging and failure analysis, testing strategy, interview answer signals, Senior/Staff scenarios, and practice exercises. Topic landing pages and resource indexes remain concise by design; use them as navigation into the detailed chapters.

## Quality and resource policy

- Prefer official platform and language documentation for normative behavior.
- Label community articles and talks as supplementary, not specifications.
- Verify external URLs and describe what each resource covers.
- Use Mermaid for maintainable architecture, sequence, state, and decision diagrams.
- Include practical Kotlin examples, edge cases, failure modes, testing, and observability.
- Discuss alternatives, costs, migration, and operational ownership.
- Add videos only after checking exact title, publisher, and destination. Prefer original Mermaid diagrams over copied images; attribute any external image.
- Mark version-sensitive guidance with relevant version/platform caveats.
- Never present an unverified link, fabricated benchmark, or invented production result as fact.

The guide is maintained directly on the `main` branch in reviewable commits. Cross-link related topics instead of duplicating long explanations.
