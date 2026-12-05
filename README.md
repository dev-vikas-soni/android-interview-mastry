# Android Interview Mastery

A practical Staff-level interview preparation knowledge base for Android and Kotlin engineers. The goal is not memorization: build the depth to explain implementation details, make defensible trade-offs, debug production failures, and lead technical decisions.

## Audience and background

Senior, Staff, and Lead Android candidates working with Kotlin/Java, Jetpack Compose, Coroutines and Flow, MVVM/Clean Architecture, modularization, Kotlin Multiplatform, SDK/library development, and Gradle engineering.

## Syllabus

| Area | Focus |
|---|---|
| [Kotlin advanced](01-kotlin-advanced/README.md) | Type system, generics, inline/value classes, JVM interop, compiler/runtime |
| [Coroutines & Flow](02-coroutines-flow/README.md) | Structured concurrency, cancellation, dispatchers, streams, testing |
| Android internals | Lifecycle, process death, services, storage, rendering |
| [Jetpack Compose](04-compose/README.md) | State, recomposition, stability, effects, performance |
| [Architecture & system design](05-architecture-system-design/README.md) | Boundaries, offline-first, scalability, migrations, trade-offs |
| Modularization | Module graphs, API boundaries, build performance |
| [Kotlin Multiplatform](07-kotlin-multiplatform/README.md) | Kotlin/Native, source sets, interop, shared SDKs, iOS integration |
| Performance & observability | Startup, frame time, memory, battery, profiling |
| Quality & testing | Unit, integration, UI, contract, reliability |
| Build, Gradle & CI/CD | Configuration, plugins, caching, pipelines, releases |
| SDK & library engineering | API design, compatibility, publication, supportability |
| LLM & AI mobile engineering | APIs, streaming, tool calling, agents, RAG, MCP |
| Security | Threat modeling, secrets, storage, network security |
| Leadership & ownership | Influence, mentoring, prioritization, stakeholders |
| Production ownership | Incident response, SLOs, rollout, root-cause analysis |
| Staff-level scenarios | Ambiguous cross-team problems, strategy, organizational leverage |

## How to use this repository

1. Follow the [roadmap](ROADMAP.md) and [progress tracker](PROGRESS.md).
2. Read fundamentals, then deep dives and implementation notes.
3. Recreate diagrams from memory and explain boundaries and failure modes.
4. Answer scenario questions aloud: assumptions, alternatives, risks, validation.
5. Revisit production and leadership scenarios; Staff interviews assess outcomes and influence as much as implementation.

## Quality and resource policy

- Prefer official platform and language documentation for normative behavior.
- Label community articles and talks as supplementary, not specifications.
- Verify external URLs and describe what each resource covers.
- Use Mermaid for maintainable architecture, sequence, state, and decision diagrams.
- Include practical Kotlin examples, edge cases, failure modes, testing, and observability.
- Discuss alternatives, costs, migration, and operational ownership.
- Add videos only after checking exact title, publisher, and destination. Prefer original Mermaid diagrams over copied images; attribute any external image.
- Mark version-sensitive guidance with relevant version/platform caveats.

The guide is built incrementally. Each topic should have a landing page, deep-dive notes, realistic scenarios, and a resource list. Cross-link related topics instead of duplicating long explanations.
