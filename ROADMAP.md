# Preparation Roadmap

The sequence below is a learning order, not a completion tracker. Work through the topics, then demonstrate competence through the coding bank, labs, system-design exercises, and mock interviews. Repository implementation status and validation evidence live in [PROGRESS.md](PROGRESS.md) and [VALIDATION.md](VALIDATION.md).\n\n## Execution phases\n\n- [x] **Phase 1 — Trust, consistency and validation refresh:** documentation/status consistency and pending Room/Compose emulator checks closed; exact evidence is in [PROGRESS.md](PROGRESS.md) and [VALIDATION.md](VALIDATION.md).\n- [ ] **Phase 2 — Android platform depth:** implementation and Android 15 CI gates are substantially covered; Room/WorkManager (10 instrumentation tests) and SQLite outbox validations pass on commit 7e4d4ac. API 29 + API 35 Compose device/UI/accessibility and startup-benchmark emulator matrix now passes (workflow 47822824560). The isolated Room writer-process death test now passes in [run 47825002208](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47825002208), and the API 29 + API 35 Compose matrix passes in [run 47822824560](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47822824560). Remaining evidence gates: a controlled physical-device performance baseline, manual TalkBack review, and host-owned real-backend idempotency/auth contract tests. See [PROGRESS.md](PROGRESS.md) and [VALIDATION.md](VALIDATION.md).\n- [ ] **Phase 3 — Architecture and scale.**\n- [ ] **Phase 4 — Specialist depth.**\n- [ ] **Phase 5 — Staff-level execution and interview simulation.**

## Core engineering fluency (prerequisite)

- Advanced Kotlin: type system, generics, variance, inline/value classes, JVM interop, compiler/runtime.
- Coroutines and Flow: structured concurrency, cancellation, exception propagation, dispatchers, hot/cold streams, testing.
- Android fundamentals: lifecycle, process recreation/death, tasks, services, permissions, storage, threading.
- Compose: state ownership, recomposition, stability, effects, navigation, accessibility, performance.

## Phase 2 — Android platform depth

Use the [Android internals track](03-android-internals/README.md) as a platform-mechanics curriculum. The expanded chapters cover [Views/Compose interoperability](03-android-internals/08-views-compose-interoperability.md), [networking and HTTP](03-android-internals/09-networking-and-http.md), [storage and migrations](03-android-internals/10-storage-room-files-and-backup.md), [permissions and app security](03-android-internals/11-permissions-and-app-security.md), [startup and components](03-android-internals/12-startup-components-and-app-initialization.md), the [compatibility/testing matrix](03-android-internals/13-platform-compatibility-and-testing-matrix.md), and [component/Intent/manifest contracts](03-android-internals/14-components-intents-and-manifest.md). Treat these as D0/D1 learning material until a named fixture or device run proves more.

## Phase 3 — Architecture and scale

- Architecture/system design: boundaries, offline-first, synchronization, caching, resiliency, migration.
- Modularization: dependency direction, API surfaces, build graph, feature isolation.
- Performance: startup, jank, memory, battery, network, profiling methodology.
- Quality: test strategy, deterministic tests, contracts, release gates, production signals.

## Phase 4 — Specialist depth

- KMP: source sets, Kotlin/Native runtime, interop, framework distribution, iOS integration.
- Build engineering: Gradle lifecycle, configuration/build cache, convention plugins, CI.
- SDK/library engineering: API evolution, semantic versioning, binary compatibility, publishing.
- LLM/AI mobile: streaming UX, tool calling, RAG, privacy, latency, cost, failure handling.
- Security: threat modeling, secure storage, transport, authentication, privacy, supply chain.

## Phase 5 — Staff-level execution

- Technical strategy and multi-quarter roadmaps.
- Cross-team influence without authority.
- Mentoring, delegation, and raising engineering standards.
- Incident leadership and durable reliability improvements.
- Ambiguous decisions, reversibility, stakeholder communication.
- Behavioral stories with measurable business and engineering outcomes.

## Interview execution tracks

Treat each item as an exercise to complete and repeat—not as evidence that reading the linked material alone makes the skill interview-ready.

- Solve the [Kotlin coding bank](17-coding-practice/README.md) under time limits; reference solutions cover all fifteen prompts.
- Complete the [mobile system design cases](18-mobile-system-design/README.md), including the [API contracts and sequence diagrams](18-mobile-system-design/contracts-and-sequences.md), and defend state, consistency, and recovery choices.
- Complete the timed [Android machine-coding exercises](17-coding-practice/android-machine-coding.md) without relying on the reference app.
- Complete the [production debugging drills](19-production-debugging/README.md) using evidence-first incident reasoning.
- Run the [coroutine ownership lab](labs/01-coroutine-ownership/RUNNABLE-LAB.md) and review its tests.
- Run the [Compose offline-first feed app](labs/02-compose-state/RUNNABLE-APP.md), execute its JVM and Compose instrumentation/accessibility tests, and capture the cold-start Macrobenchmark on a documented device.
- Run the [offline-first sync lab](labs/03-offline-first-sync/RUNNABLE-LAB.md) and its [Android Room + WorkManager adapter](labs/03-offline-first-sync/android-room/README.md); explain the remote idempotency contract, account isolation, retry budget, and conflict policy.
- Run the [Gradle convention plugin lab](labs/04-gradle-convention-plugin/RUNNABLE-LAB.md), inspect TestKit functional tests and configuration-cache reuse, and extend the supported version matrix.
- Run the [KMP boundary lab](labs/05-kmp-boundary/RUNNABLE-LAB.md): JVM/Android API checks, Swift consumer import, iOS simulator framework link, and review the API snapshot before changing public signatures.
- Run the [real-time messaging reducer lab](labs/06-realtime-messaging/README.md), then extend it with durable local history, reconnect catch-up, and a Compose UI.
- Complete the [recorded five-session Senior/Staff mock loop](interview-rounds/05-recorded-staff-mobile-loop/README.md), store recordings/transcripts privately, and score/re-record weak segments.
