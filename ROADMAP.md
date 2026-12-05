# Preparation Roadmap

The sequence below builds from core engineering fluency to specialist depth and Staff-level execution.

## Phase 1 — Core engineering fluency

- [ ] Advanced Kotlin: type system, generics, variance, inline/value classes, JVM interop, compiler/runtime.
- [ ] Coroutines and Flow: structured concurrency, cancellation, exception propagation, dispatchers, hot/cold streams, testing.
- [ ] Android fundamentals: lifecycle, process recreation/death, tasks, services, permissions, storage, threading.
- [ ] Compose: state ownership, recomposition, stability, effects, navigation, accessibility, performance.

## Phase 2 — Architecture and scale

- [ ] Architecture/system design: boundaries, offline-first, synchronization, caching, resiliency, migration.
- [ ] Modularization: dependency direction, API surfaces, build graph, feature isolation.
- [ ] Performance: startup, jank, memory, battery, network, profiling methodology.
- [ ] Quality: test strategy, deterministic tests, contracts, release gates, production signals.

## Phase 3 — Specialist depth

- [ ] KMP: source sets, Kotlin/Native runtime, interop, framework distribution, iOS integration.
- [ ] Build engineering: Gradle lifecycle, configuration/build cache, convention plugins, CI.
- [ ] SDK/library engineering: API evolution, semantic versioning, binary compatibility, publishing.
- [ ] LLM/AI mobile: streaming UX, tool calling, RAG, privacy, latency, cost, failure handling.
- [ ] Security: threat modeling, secure storage, transport, authentication, privacy, supply chain.

## Phase 4 — Staff-level execution

- [ ] Technical strategy and multi-quarter roadmaps.
- [ ] Cross-team influence without authority.
- [ ] Mentoring, delegation, and raising engineering standards.
- [ ] Incident leadership and durable reliability improvements.
- [ ] Ambiguous decisions, reversibility, stakeholder communication.
- [ ] Behavioral stories with measurable business and engineering outcomes.

## Hands-on labs and mock rounds

- [ ] Complete the [coroutine ownership lab](labs/01-coroutine-ownership/README.md) with deterministic cancellation and concurrency tests.
- [ ] Complete the [Compose state lab](labs/02-compose-state/README.md) and capture a Macrobenchmark baseline.
- [ ] Complete the [offline-first sync lab](labs/03-offline-first-sync/README.md), including crash-window and idempotency tests.
- [ ] Build and TestKit-test the [Gradle convention plugin lab](labs/04-gradle-convention-plugin/README.md).
- [ ] Build the [KMP boundary lab](labs/05-kmp-boundary/README.md) on Android/JVM and macOS/iOS.
- [ ] Complete all [four mock interview rounds](interview-rounds/README.md), record answers, and score with the rubric.

## Practice loop

1. Explain the concept in 60–90 seconds without notes.
2. Draw the runtime or architecture flow.
3. Implement a small example and test edge cases.
4. Explain at least two alternatives and why you reject one.
5. Answer a scenario with constraints, rollout, observability, and rollback.
6. Review one week later using spaced recall.
