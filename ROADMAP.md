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

## Interview execution tracks

- [ ] Solve the [Kotlin coding bank](17-coding-practice/README.md) under time limits; reference solutions cover all fifteen prompts.
- [ ] Complete the [mobile system design cases](18-mobile-system-design/README.md), including the [API contracts and sequence diagrams](18-mobile-system-design/contracts-and-sequences.md), and defend state, consistency, and recovery choices.
- [ ] Complete the timed [Android machine-coding exercises](17-coding-practice/android-machine-coding.md) without relying on the reference app.
- [ ] Complete the [production debugging drills](19-production-debugging/README.md) using evidence-first incident reasoning.
- [ ] Run the [coroutine ownership lab](labs/01-coroutine-ownership/RUNNABLE-LAB.md) and review its tests.
- [ ] Run the [Compose offline-first feed app](labs/02-compose-state/RUNNABLE-APP.md); inspect [design notes](labs/02-compose-state/DESIGN-NOTES.md), run JVM tests and install on a device. Instrumentation/UI tests and Macrobenchmark remain follow-up work.
- [ ] Run the [offline-first sync lab](labs/03-offline-first-sync/RUNNABLE-LAB.md) and review the SQLite transaction, persisted outbox, idempotency replay, retry budget, and conflict tests. Port the proven contract to Room + WorkManager for a full Android implementation.
- [ ] Run the [Gradle convention plugin lab](labs/04-gradle-convention-plugin/RUNNABLE-LAB.md), inspect TestKit functional tests and configuration-cache reuse, and extend the supported version matrix.
- [ ] Run the [KMP boundary lab](labs/05-kmp-boundary/RUNNABLE-LAB.md): JVM tests, Android target compilation, and iOS simulator framework linking; add Swift smoke tests and binary compatibility checks.
- [ ] Complete all [four mock interview rounds](interview-rounds/README.md), record answers, and score with the rubric.

## Practice loop

1. Explain the concept in 60–90 seconds without notes.
2. Draw the runtime or architecture flow.
3. Implement a small example and test edge cases.
4. Explain at least two alternatives and why you reject one.
5. Answer a scenario with constraints, rollout, observability, and rollback.
6. Review one week later using spaced recall.
