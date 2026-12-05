# Progress Tracker

Last updated: 2026-12-05

## Repository status

- Repository: `dev-vikas-soni/android-interview-mastry`
- Working branch: `main`
- Current tracked tree: approximately 85 files after this expansion (new Markdown labs/interview rounds and one GitHub Actions workflow, in addition to the prior 73 files). Confirm the exact count from the Git tree when auditing.
- Scope: 16 technical/leadership topic areas plus root navigation and progress documents.
- All changes in this preparation pass were committed directly to `main`; no feature branch or pull request was used.

## Depth standard applied

The core technical chapters have been expanded beyond short topic summaries. The deep-dive standard now aims to include, where relevant:

- A mental model and explanation of how the mechanism works.
- Practical Kotlin/Android/Gradle examples and implementation decisions.
- Lifecycle, concurrency, platform, runtime, and version caveats.
- Failure modes, debugging approach, and production consequences.
- Testing strategy and observable success criteria.
- Interview questions with strong-answer signals and common traps.
- Senior/Staff scenarios, trade-offs, and practice labs.
- Official documentation links for normative behavior.

The expanded pass covers Kotlin, Coroutines/Flow, Android internals, Compose, architecture/system design, modularization, KMP, performance, quality/testing, Gradle/CI, SDK engineering, LLM/AI mobile, security, leadership, production ownership, and Staff-level decision-making.

## Topic coverage

| Topic | Coverage in core chapters |
|---|---|
| Kotlin advanced | Type system, generics, inline/value classes, JVM interop, collections, compiler concepts |
| Coroutines & Flow | Structured concurrency, cancellation, Flow semantics, lifecycle, testing, scenario bank |
| Android internals | Process/task lifecycle, state restoration, background execution, rendering, storage, threading |
| Jetpack Compose | State/recomposition, effects, stability, performance, layout, navigation, testing/accessibility |
| Architecture & system design | Boundaries, data flow, offline-first, synchronization, system design cases |
| Modularization | Module graph, API boundaries, dependency governance, migration and team scenarios |
| Kotlin Multiplatform | Source sets, sharing decisions, Kotlin/Native, Swift interop, testing, SDK, Gradle/release |
| Performance | Profiling workflow, startup, memory, rendering/jank, battery |
| Quality & testing | Risk-based test strategy, coroutine/DB/contract tests, release confidence |
| Build & Gradle | Lifecycle, lazy configuration, caching, convention plugins, TestKit, CI security |
| SDK development | API design, compatibility, lifecycle/threading, publication, release operations |
| LLM & AI mobile | Streaming, tool authorization, RAG, prompt injection, agent safety, evaluation |
| Security | Threat modeling, authentication, Keystore, network, deep links, supply chain |
| Leadership & ownership | Cross-team influence, mentoring, rewrite decisions, quality/deadline trade-offs |
| Production ownership | Incidents, SLOs/error budgets, mobile observability, rollout/rollback |
| Staff scenarios | Technical strategy, reversibility, decision records, organizational execution |

## Remaining quality work

- [x] Add structured hands-on lab specifications for coroutine ownership, Compose state, offline-first sync, Gradle convention plugins, and KMP boundaries. These are lab briefs/acceptance criteria, not prebuilt runnable projects.
- [x] Add a GitHub Actions workflow to validate relative Markdown and local image references on pushes and pull requests. [x] Confirm successful GitHub Actions runs for the README, progress, and roadmap update commits. The check covers local relative references; it does not validate external URL availability or every Markdown extension.
- [ ] Recheck version-sensitive Kotlin, Compose, Android, Gradle, Xcode, and AI platform guidance as toolchains evolve.
- [x] Add four timed mock interview rounds with follow-up probes and Staff-level scoring criteria.

## Completion criteria for each deep-dive chapter

- [x] Explanation goes beyond a short definition.
- [x] Practical implementation reasoning and relevant examples are present.
- [x] Failure modes and debugging/testing are addressed.
- [x] Interview signals and realistic scenarios are included across the core syllabus.
- [x] Trade-offs and operational ownership are represented.
- [ ] Runnable sample projects and test suites are complete for every lab/topic; link-check workflow has a confirmed successful run.

## Important distinction

The core chapter depth expansion, lab specifications, mock interview rounds, and CI link-check workflow have been added. GitHub Actions completed the Markdown link-check workflow successfully for the documentation update commits. This is a local-reference check, not an external-link uptime audit. The lab directories currently contain implementation briefs and acceptance criteria, not complete buildable sample applications. Periodic version review remains ongoing.
