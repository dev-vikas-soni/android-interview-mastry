# Progress Tracker

Last updated: 2026-12-07

## Prior curriculum-expansion status

**Status: COMPLETE** The requested chapter-improvement and coding-practice expansion phase is marked complete. This means the planned targeted chapter additions, senior-level interview-answer improvements, and Kotlin/JVM coding fixtures for problems 01–15 are committed. It does **not** mean every Markdown file has received a line-by-line audit or that every Android/iOS integration path is production-validated; the outstanding validation and future-practice items below remain explicitly open.

Latest documentation link check: [run 47790827719](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47790827719) — passed after the Android platform-depth chapter and Staff follow-up updates.

## Phase 1 CI refresh — 2026-12-07

The initial eight-workflow refresh on [4f84ca3](https://github.com/dev-vikas-soni/android-interview-mastry/commit/4f84ca398287dcc7999ef648502d69699109c89f) produced six non-emulator passes, a Compose build/unit pass, and two emulator-startup failures before tests. The logs confirmed ADB could not find emulator-5554 and the runner timed out. The first retry's KVM override used an invalid action input and omitted the action's documented KVM udev setup; this has now been corrected. The action input was corrected and the KVM setup step was moved into the Compose device job (not its build/unit job). Both emulator workflows are now aligned on [commit 86d1ccd](https://github.com/dev-vikas-soni/android-interview-mastry/commit/86d1ccd7b28dda8a5953c53f84a1941cb9418e39): [Compose 47792631661](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631661) and [Room 47792631638](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631638). The matching Markdown check passed [run 47792631743](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631743). Compose build/unit tests passed in [run 47792631661](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631661). The Compose device job booted the emulator but exposed two instrumentation source compile errors (onAllNodes import and SemanticsConfiguration.getOrNull); these were fixed in [080a9eb](https://github.com/dev-vikas-soni/android-interview-mastry/commit/080a9eb6fd4f7b862b11a74d4f6555bc0f9814d9). That rerun compiled the instrumentation source but then found a Java 1.8/Kotlin 17 target mismatch in the Macrobenchmark module; the module now aligns both to Java 17 in [a366e81](https://github.com/dev-vikas-soni/android-interview-mastry/commit/a366e812ef60d5863ff77e8d121b065d2115c314). That run then found a wrong MacrobenchmarkRule import and an accessibility assertion against the unmerged semantics tree. Both are fixed in [67bbef5](https://github.com/dev-vikas-soni/android-interview-mastry/commit/67bbef510be1f124bc9a28312ef2ed6669e63cf5) and [48592b4](https://github.com/dev-vikas-soni/android-interview-mastry/commit/48592b4f1a1d3b3ec8acc0ba2a329238440f8529); the latest combined rerun is [47794915572](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47794915572), queued. Room instrumentation [run 47792631638](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631638) completed successfully: emulator booted, both tests ran, and the workflow concluded success. A full eight-workflow refresh was also triggered against shared commit [fd755bd](https://github.com/dev-vikas-soni/android-interview-mastry/commit/fd755bd438582e9091b7b1a2b104525870f9988a). At the latest check, coroutine, SQLite sync, messaging and coding-practice passed; Compose device, Room instrumentation, Gradle TestKit and KMP were still running/queued. The shared-revision Markdown check passed [run 47790385017](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47790385017). The follow-up cross-link/Phase 2 exit-criteria check is [run 47790557108](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47790557108), queued at the time of this update.

## Repository status

- Repository: `dev-vikas-soni/android-interview-mastry`
- Working branch: `main`
- Work is committed directly to `main`, as requested.
- Preparation tracks: 16 core technical/leadership domains, coding practice, mobile system design, production debugging, mock rounds, and seven hands-on labs.

## Executable engineering assets

| Lab | Implementation | Validation status |
|---|---|---|
| 01 — Coroutine ownership | Standalone Kotlin/JVM Gradle project; bounded concurrent fetch, order preservation, fail-fast structured concurrency, cancellation | Previously passed CI; see workflow history |
| 02 — Compose offline-first feed | Compose, ViewModel/StateFlow, Room, Retrofit, debounced search, refresh, manual pagination, stale-cache fallback; Compose instrumentation/accessibility semantics tests and cold-start Macrobenchmark | Build/unit job and device job passed in [run 47796788245](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47796788245): two Compose instrumentation tests and one Macrobenchmark test executed on an Android 15 emulator. This is a smoke validation, not a performance baseline or fleet SLO |
| 03 — Offline mutation sync | Kotlin/JVM SQLite store plus Android Room/WorkManager adapter with transactional local write + outbox, account partitioning, stable idempotency keys, bounded retry budget, conflict blocking, and unique account-scoped work | SQLite suite passed (run 47548156711). Room instrumentation passed in [run 47792631638](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631638): emulator booted, two instrumentation tests executed, and the job concluded success |
| 04 — Gradle convention plugin | Included build, Kotlin/JVM convention plugin, Java 17 toolchain, lazy task configuration, sample library | Gradle TestKit and configuration-cache tests passed (run 47547290617) |
| 05 — KMP boundary | commonMain/commonTest, JVM, Android, iOS targets, expect/actual platform adapter, static framework; Swift consumer smoke test and Kotlin binary API snapshots/check | JVM tests + API compatibility, Android target compile, iOS simulator framework link, and Swift consumer compile all passed in run 47551307612 |
| 06 — Real-time messaging | Pure Kotlin reducer for optimistic send, ACK/echo race, duplicate suppression, server ordering, read receipts, typing and connection state | Reducer test suite passed (run 47550261495), including null server-ID edge case |

## External interview article review

- Added [Android Runtime, DEX, APK and AAB](03-android-internals/05-runtime-dex-apk-aab.md) in plain English. It covers the build-to-runtime path, DEX, 64K method references, multidex, APK/AAB, D8/R8, desugaring, startup, release-only crashes, exercises, and interview answers.
- Reviewed the accessible outlines for series Parts 26–28 and added [Android design patterns](05-architecture-system-design/04-android-design-patterns.md), [image-loading library system design](18-mobile-system-design/04-image-loading-library.md), [OTT video streaming system design](18-mobile-system-design/05-ott-video-streaming.md), and [RxJava for Android engineers](02-coroutines-flow/06-rxjava-for-android-engineers.md), with plain-English explanations, examples, trade-offs, interview questions, and exercises.
- Opened Parts 2–4 individually from the series index. Their publicly visible introductions and first topics confirm that Part 2 starts with inline functions, Part 3 explains coroutine suspension versus thread blocking, and Part 4 begins with scope/context/Job ownership; the rest of each page is member-only. Added a practical comparison of Kotlin `let`, `run`, `with`, `apply`, and `also` to the functions/collections chapter. The full articles are not marked as read.
- Expanded the author-wide inventory beyond the 28-part series: opened Parts 16–20 through profile links; reviewed searchable excerpts for Parts 21 and 24–28; located standalone posts on R8/reflection, nested vs inner classes, serialization, inline visibility/allocations, GC requests, Binder transaction size, OTT streaming, and output-prediction puzzles. Added [Android memory management, garbage collection, and leak debugging](08-performance/04-memory-management-and-leak-debugging.md) in plain English. In this pass, verified the direct URL for the pinned Clean Architecture guide, confirmed Part 23's title but not its article contents, and used cross-references from Parts 24–25 and 27 to add [Performance investigation and startup](08-performance/05-performance-investigation-and-startup.md). The new performance chapter covers startup, Baseline Profiles, frame budgets, jank, battery, production metrics, and a repeatable profiling workflow. Parts 5–15 and 22–23 still need individual article retrieval and review; Part 23's title is visible in the author's tag archive but its direct story page is still missing.

## Interview preparation assets

- Kotlin coding bank: 15 problems with reference implementations for all 15, complexity, contracts, edge cases, and test matrix.
- Mobile system design: ride-hailing, food delivery, e-commerce, API contracts, data models, sequence diagrams, and illustrative capacity calculations.
- Android machine coding: timed search, offline feed, cart/checkout, and messaging exercises.
- Real-time messaging: runnable reducer lab plus a 60-minute interview brief with follow-up architecture requirements.
- Production debugging: ANR, Compose jank, memory growth, retry storms, and stale UI incident drills.
- Mock interviews: four existing rounds plus a five-session timed Senior/Staff loop, local recording protocol, transcript template, weighted scorecard, and re-record plan. Actual recordings/transcripts remain private and are not stored in this repository.

## Newly added validation workflows

- [Compose UI/accessibility + Macrobenchmark](.github/workflows/offline-feed-android.yml)
- [Room + WorkManager instrumentation](.github/workflows/offline-room-sync.yml)
- [KMP Swift consumer + binary API check](.github/workflows/kmp-boundary.yml)
- [Real-time messaging reducer tests](.github/workflows/realtime-messaging.yml)

## Previously verified CI runs

- Compose Android build and unit tests: [run 47547059748](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547059748) — success.
- New Compose app build/unit tests: [run 47550125581](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47550125581) — build/unit job passed; device job failed only because the emulator did not boot. A hardened retry completed but its device test/benchmark step failed: [run 47551270671](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47551270671). The Android build/unit job passed; emulator-level UI and benchmark validation remain outstanding.
- Gradle convention plugin TestKit + sample: [run 47547290617](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47547290617) — success.
- KMP full validation: [run 47551307612](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47551307612) — JVM tests + binary API check, Android target compilation, iOS simulator framework link, and Swift consumer compile all succeeded.
- SQLite offline-sync outbox tests: [run 47548156711](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47548156711) — success.
- Real-time messaging reducer tests: [run 47550261495](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47550261495) — success.
- Room + WorkManager instrumentation: [run 47551493874](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47551493874) — failed during emulator startup (emulator-5554 unavailable); instrumentation tests did not start, so this is an environment failure rather than a test assertion failure.
- Markdown/local-reference checks passed for commit 7cb2fbd286198f138c6a756e90239855e2fd0b6f (run 47617656272). The workflow checks local references, not external URL availability. Newer documentation commits still need their own link-check result.

## Remaining gaps before claiming full production readiness

- [ ] Verify the new Compose emulator tests and Macrobenchmark; establish a device-specific performance baseline before setting thresholds.
- [ ] Add full TalkBack/manual accessibility review and broader accessibility scanner coverage.
- [ ] Verify Room instrumentation; add schema export/migration tests, WorkManager TestDriver tests, conflict-resolution UI, backend idempotency contract tests, and account sign-out retention/deletion policy.
- [ ] Validate multi-process access policy if the host app uses multiple processes.
- [ ] Verify KMP API snapshot check; add iOS unit tests, XCFramework packaging/signing/distribution, and release compatibility policy.
- [ ] Expand messaging lab to a Compose UI, durable Room history/outbox, reconnect catch-up, and attachment handling.
- [ ] Add deeper system-design capacity modeling, regional failure analysis, and rollout/rollback exercises.
- [ ] Recheck version-sensitive Kotlin, Compose, Android, Gradle, Xcode, and AI platform guidance as toolchains evolve.
- [ ] Verify external URLs separately; current CI checks local relative references only.
- [ ] Complete recorded mock rounds and capture private scored reviews; templates and prompts do not themselves constitute completed practice.

## Phase-based improvement status

- [x] Initial curriculum expansion and targeted chapter improvements.
- [x] Phase 1 — trust, consistency, and validation refresh (Room instrumentation and Compose UI/Macrobenchmark emulator runs now completed successfully; see exact evidence below).
- [ ] Phase 2 — Android platform depth (in progress: chapters 08–15, 17 production scenarios, Android 12–16 execution matrix including UIDT and job quotas, cross-links through chapters 01–07, and targeted Compose/Room/security instrumentation; remaining gates are terminal CI results, schema snapshot review, manual accessibility, and host-specific backend/auth contracts).
- [ ] Phase 3 — coding and machine-coding interview execution.
- [ ] Phase 4 — system design and performance proof.
- [ ] Phase 5 — interview simulation and evidence-based Staff stories.
- [ ] Phase 6 — runnable GenAI engineering.

Phase completion is based on the exit criteria in the project plan, not on the existence of documentation. See [VALIDATION.md](VALIDATION.md) for the evidence model.

## Quality standard

A lab is not complete merely because source files exist. CI evidence is scoped to the checks listed above. Device-level behavior, backend contracts, distribution, production rollout, and the remaining integration work must be validated separately before claiming production readiness.

- Added [ViewModel, coroutine and Compose testing](09-quality-testing/03-viewmodel-coroutine-and-compose-testing.md) and linked it from the quality/testing index. It covers fakes, test Main dispatchers, virtual time, hot Flow collection, Robolectric, instrumented tests, Compose UI tests, flaky-test causes, and natural interview answers.

- Part 5 — Kotlin Flow remains individually unverified; the handbook's existing Flow semantics chapter and new drills cover the known topic area, but are not counted as a full source review.

## Kotlin advanced section quality reset — 2026-12-06

- The previous `01-kotlin-advanced` section was too shallow for the stated Senior/Staff interview goal. This was acknowledged and corrected with a deeper learning path rather than simply adding more short revision notes.
- Added [Functions, lambdas and dispatch](01-kotlin-advanced/05-functions-lambdas-and-dispatch.md): function types, receiver lambdas, static extension resolution, overloads/default arguments, inline control flow, contracts, callable references and API design.
- Added [Properties, delegation and initialization](01-kotlin-advanced/06-properties-delegation-and-initialization.md): backing fields, initialization order, lateinit/lazy, delegates, interface delegation, Fragment view lifecycle and JVM accessors.
- Added [Type system deep dive](01-kotlin-advanced/07-type-system-deep-dive.md): Any/Unit/Nothing, smart-cast stability, declaration/use-site variance, star projections, bounds, erasure, reified types and platform boundaries.
- Added [JVM bytecode and library compatibility](01-kotlin-advanced/08-jvm-bytecode-and-library-compatibility.md): Kotlin-to-JVM-to-DEX pipeline, boxing, descriptors, bridges, Java interop, R8/reflection and compatibility testing.
- Added [Kotlin compiler and code generation](01-kotlin-advanced/09-kotlin-compiler-and-code-generation.md): compilation stages, K2, IR/lowering, compiler plugins, KSP/KAPT, generated-code debugging and build reproducibility.
- Added [Senior Kotlin interview drills](01-kotlin-advanced/10-senior-kotlin-interview-drills.md): worked output-prediction examples, Fragment leak and release-only failure diagnosis, API design, compatibility scenarios and answer rubric.
- Reworked [the Kotlin advanced index](01-kotlin-advanced/README.md) into a recommended learning order and made the depth standard explicit.
- Scope of this reset: six new substantive chapters plus a rebuilt index. The original foundation chapters remain in place and still need a further editorial/deepening pass; this update does not claim exhaustive coverage of every Kotlin language feature.
- Validation: documentation-only changes were committed directly to `main`. No Kotlin compilation or CI workflow was run for these Markdown chapters; no CI pass is claimed.

## Cross-folder quality audit and expansion — 2026-12-06

The user asked for a quality reset beyond Kotlin. I inventoried the Markdown tree and inspected representative full chapters in Coroutines/Flow, Android internals, modularization, KMP, performance, testing, Gradle, SDK engineering, LLM/AI, security, leadership, production ownership, Staff scenarios, coding practice, and mobile system design. The content is not uniformly shallow: several of the larger chapters already contain useful implementation details, failure modes, exercises, and interview prompts. The gaps were concentrated in a few narrow tracks and in the depth of some indexes.

### Added chapters

- [Kotlin collections, sequences and performance](01-kotlin-advanced/11-collections-sequences-and-performance.md): implementation trade-offs, complexity, eager vs lazy pipelines, mutability/ownership, Android traps, benchmarking and interview questions.
- [SDK consumer contract testing](11-sdk-library-development/03-consumer-contract-testing.md): external Kotlin/Java/Android/Swift consumers, published artifact validation, R8, binary compatibility, variants, release gates.
- [Mobile security testing and incident response](13-security/03-mobile-security-testing-and-response.md): threat-to-test mapping, deep links, backup/storage, TLS, token lifecycle, third-party SDK review and response to possible exposure.
- [Staff influence, mentoring and execution](14-leadership-ownership/02-influence-mentoring-and-execution.md): influence without authority, mentoring vs rescuing, delegation, mechanisms, communication and behavioral story practice.
- [Staff architecture and organization-scale cases](16-staff-engineer-scenarios/01-architecture-and-org-scale-cases.md): modularization, KMP adoption, SDK bottlenecks, CI, data loss, cross-team API and performance scenarios.
- [ANR and main-thread investigation](19-production-debugging/01-anr-and-main-thread-investigation.md): trace reading, lock/Binder/I/O/CPU stalls, investigation sequence and prevention.
- [Memory leaks and growth](19-production-debugging/02-memory-leaks-and-growth-investigation.md): retaining paths, heap dumps, allocation churn, native memory, caches and lifecycle ownership.
- [Network, sync and stale-state debugging](19-production-debugging/03-network-sync-and-stale-state-investigation.md): operation tracing, retry ownership, idempotency, response ordering, offline recovery and account isolation.

### Index updates

- Rebuilt the Kotlin, SDK, Security, Leadership, Staff Scenarios, and Production Debugging indexes to give a clear learning order and link the new chapters.
- The root README already linked all 19 subject areas and did not need a new top-level directory entry.

### Audit findings and remaining work

- Coroutines/Flow, Android internals, Compose, architecture/offline-first, modularization, KMP, performance, testing, Gradle, LLM/AI and mobile system design contain substantive chapters. They still deserve a later line-by-line accuracy and consistency review, but the inventory did not justify rewriting them merely because their directories are parallel to Kotlin.
- The next highest-value gaps are deeper Compose architecture/performance labs, Android internals exercises around Binder/process death, a fuller leadership interview question bank, and additional mobile system-design cases with explicit capacity/failure analysis.
- This was a targeted quality expansion, not a claim that every file in all 19 directories has been exhaustively edited or independently verified.
- Validation: changes are Markdown documentation and index updates. No application build or test suite was run for these edits. A Markdown link-check should be run on the latest commit; no new CI pass is claimed until the workflow reports success.

## Follow-up quality completion — 2026-12-06

The next set of previously identified gaps has now been addressed with dedicated chapters and updated indexes.

### New deep-dive chapters

- [Advanced Compose state, effects and performance lab](04-compose/05-advanced-state-effects-and-performance-lab.md): snapshot-state mutation pitfalls, state ownership, effect keys, remember/rememberSaveable/ViewModel boundaries, stability contracts, lazy-list identity, trace-led performance investigation, and four hands-on labs.
- [Binder, process death and memory pressure](03-android-internals/06-binder-process-death-and-memory-pressure.md): IPC behavior, Binder threading/reentrancy, remote process death, transaction payload design, durable restoration and memory-pressure handling.
- [Mobile system design — capacity, failure and rollout](18-mobile-system-design/06-capacity-failure-and-rollout.md): explicit traffic estimates, latency decomposition, retries/idempotency, offline consistency, backpressure, degraded modes, SLOs, rollout/rollback and worked upload/chat designs.
- [Staff behavioral question bank](14-leadership-ownership/03-staff-behavioral-question-bank.md): realistic prompts, strong-answer signals, challenging follow-ups, evidence checklist and scoring rubric.

### Navigation updated

Updated the Compose, Android internals, Mobile System Design and Leadership indexes with recommended reading order and Senior/Staff expectations.

### Editorial review status

The repository tree contains 128 Markdown files at the prior inventory point, before these additions. This pass reviewed the subject-level structure and targeted the outstanding gaps identified in the previous audit. It did **not** complete a line-by-line technical fact-check and editorial rewrite of every Markdown file. That requires reviewing each chapter against its Kotlin/Android/toolchain version and testing code snippets; it must not be represented as complete based on a directory inventory.

The next editorial pass should prioritize:
1. Version-sensitive claims and code examples (Kotlin, Compose compiler, Android APIs, Gradle, KMP, Media3 and AI APIs).
2. Broken local links and stale external references.
3. Duplicate explanations and inconsistent terminology across chapters.
4. Code snippets that need runnable tests or compiler verification.
5. Clear separation between platform guarantees, implementation details and recommendations.

### Validation

These are documentation changes. The Markdown link-check workflow is configured to run on pushes, but its result for the latest commit must be checked before claiming validation. No Android build, benchmark, or application test is implied by these documentation commits.

## Additional parallel-track completion — 2026-12-06

Added three further senior-level chapters after identifying narrow coverage in architecture, mobile AI client engineering, and production release ownership:

- [Consistency, caching, and resilient data flows](05-architecture-system-design/05-consistency-caching-and-resilient-data-flows.md): source-of-truth decisions, cache freshness, outbox states, idempotency, conflict handling, account isolation, retry policy, and failure-oriented tests.
- [Mobile LLM client architecture and streaming](12-llm-ai-mobile/03-mobile-llm-client-architecture-and-streaming.md): backend trust boundary, typed stream protocol, transport choices, UI state machine, cancellation, reconnect, tool authorization, privacy, and deterministic tests.
- [Release rollout and incident command](15-production-ownership/03-release-rollout-and-incident-command.md): app/backend compatibility, staged rollout, feature flags, user-facing SLOs, incident roles, mitigation, timeline, and blameless follow-up.

Updated the three section indexes. These are documentation additions only. No Android build, provider integration test, backend contract test, or production rollout was run; no such validation is claimed. A repository-wide technical fact-check and link-check remain separate work.

## Technical accuracy and executable-code audit — first remediation pass — 2026-12-06

The current repository inventory is 135 Markdown files across 19 subject areas. This pass reviewed individual chapters and executable lab sources rather than using file count as a proxy for quality. It is a first remediation pass, not a declaration that all 135 Markdown files have received a complete line-by-line review.

### Chapter-level editorial changes

- Expanded [Android internals interview scenarios](03-android-internals/03-interview-scenarios.md) with stronger model answers for process death, saved state, PendingIntent identity/back stack, durable uploads, ANRs, broadcasts, Binder payload limits, and memory pressure.
- Reworked [Android lifecycle integration](02-coroutines-flow/03-android-lifecycle-integration.md) to include a self-contained latest-query-wins ViewModel example, explicit lifecycle ownership, cancellation caveats, and expected-vs-unexpected failure handling.
- Corrected the sliding-window limiter explanation in [coding solutions 11–15](17-coding-practice/solutions-11-15.md): the implementation already removed empty per-key queues; the previous explanatory sentence incorrectly described that behavior.
- Reviewed Kotlin type-system, inline/value-class, compiler, collections, coroutine semantics, Compose state/stability, KMP source-set/native interop, offline-first architecture, modularization, Gradle lifecycle, SDK publishing, security, leadership, and Staff scenario chapters for version-sensitive wording and interview depth. Further per-file review remains.

### Executable code and CI defects fixed

- Real-time messaging lab: removed a project-level Maven repository declaration that contradicted settings-level FAIL_ON_PROJECT_REPOS. The lab workflow passed after the fix.
- Real-time messaging reducer: an own-message WebSocket echo now confirms the optimistic message as SENT even if the separate ACK arrives later. Client IDs are matched within sender identity, and deduplication distinguishes server IDs from sender-scoped client IDs. Added regression tests for echo-before-ACK and sender-scoped client IDs. The messaging test workflow passed after these changes.
- Compose feed CI: upgraded Android SDK setup from v3 to v4 because the old action attempted to install the removed SDK tools package. The Android unit-test and debug-APK job passed. The emulator UI/macrobenchmark job was still running at the time of this note; its later recorded run 47551270671 failed before instrumentation because the emulator did not boot.
- Android Room outbox: changed the idempotency key from a predictable note/revision string to a fresh opaque UUID persisted with the mutation, and added account-isolation coverage. The Room emulator workflow was still running at the time of this note; its later recorded run 47551493874 failed before instrumentation because the emulator did not boot.
- Updated runnable-lab instructions to match the CI Gradle versions and distinguish JVM model tests from Android instrumentation and Swift consumer validation.

### CI evidence observed during this pass

- Coroutine ownership JVM lab: passed.
- Offline-first SQLite outbox JVM lab: passed.
- Gradle convention plugin/TestKit and sample: passed.
- KMP boundary JVM/API and Android/iOS target workflow: previously passed.
- Real-time messaging reducer tests: passed after the Gradle and reducer fixes.
- Compose Android unit tests and debug APK assembly: passed after the SDK setup action upgrade.
- Markdown local-link check: passed on the reviewed commits.
- Compose emulator UI/macrobenchmark and Android Room instrumentation: pending at the time of writing.

### Validation boundaries and remaining work

- The coding-solution Markdown snippets are not all compiled as a single source set. Treat snippets as interview examples unless a runnable lab explicitly says otherwise; create executable fixtures for any snippet promoted as production-ready.
- Android emulator jobs are required to validate device UI/instrumentation behavior; JVM unit tests alone do not prove rendering, WorkManager scheduling, Room instrumentation, or performance.
- KMP Swift consumer validation requires the macOS/Xcode workflow; JVM success alone is insufficient.
- Continue file-by-file review of all remaining chapters, especially version-sensitive APIs, code samples, incomplete model answers, duplicated concepts, and cross-chapter terminology. Record each confirmed defect and its test evidence rather than marking a whole directory complete based on its README.

## Follow-up corrections from executable validation — 2026-12-06

- Added a compiled coroutine Flow test fixture for debounce and cancellation in the coroutine ownership lab. The first CI attempt caught an invalid import of TestScope.backgroundScope; removed the import (it is a TestScope property), reran the workflow, and the corrected coroutine lab passed.
- Updated the matching Coroutines & Flow testing chapter so its examples use the correct backgroundScope access pattern.
- Added Flow opt-in annotations to the latest-query ViewModel example for compatibility with coroutines versions where debounce/flatMapLatest remain preview/experimental.
- Strengthened the coroutine interview scenario chapter with model answers covering latest-wins search, optional dashboard panels, duplicate cold-flow collection, durable uploads, cancellation, and event delivery semantics.
- Expanded the Staff technical-strategy chapter with a worked cross-platform adoption decision and an evidence-based answer example.
- Audited the section README indexes against their chapter files. Found two performance chapters that existed but were omitted from the learning path; restored both links. Fixed a duplicate numbered step in the recorded Staff mock-interview guide.
- Latest Markdown link-check run passed. Coroutine ownership lab, offline SQLite sync lab, Gradle convention plugin/TestKit lab, and real-time messaging reducer lab have green CI runs. Compose Android unit tests/debug APK assembly are green. Compose emulator UI/Macrobenchmark and Android Room instrumentation did not pass in the subsequent runs: both jobs stopped at emulator startup before the instrumentation tasks began. See the linked run details and VALIDATION.md.

## Chapter-by-chapter continuation and CI follow-up — 2026-12-06

### Individual chapter improvements in this continuation

- [Properties, delegation and initialization](01-kotlin-advanced/06-properties-delegation-and-initialization.md): added senior-level model answers for property/field distinction, initialization order, `lateinit`/lazy/nullability, Fragment binding ownership, delegated-property lowering and interface-delegation dispatch. Added precision notes on lazy modes, delegate overhead and binding cleanup.
- [JVM bytecode and library compatibility](01-kotlin-advanced/08-jvm-bytecode-and-library-compatibility.md): added concrete binary-compatibility investigation steps, Java default-argument behavior, value-class boxing caveats, release-only R8/reflection diagnosis, SDK compatibility gates and descriptor/bridge precision.
- [Compose stability and performance](04-compose/02-stability-and-performance.md): added model answers that prioritize traces over recomposition counts, clarify stability annotations as correctness contracts, explain strong skipping, derivedStateOf trade-offs and Macrobenchmark evidence. Added compiler/version and state-lifetime guardrails.
- [Android background work](03-android-internals/02-background-work.md): added model answers on WorkManager's at-least-once execution, remote idempotency, cancellation semantics, account isolation and unique-work policy. Added force-stop, scheduling, foreground-service and Worker Data constraints.

### CI recheck and failure classification

- Markdown local-link workflow passed on commit `6782bae0418520841d5dbd563dc62aaea08e8920` (run 47623052075). Subsequent commits in this continuation still need a fresh link-check result.
- Android Room instrumentation run 47622427468 failed before tests because the configured emulator never appeared as `emulator-5554`; ADB repeatedly reported that the device was not found and the action timed out waiting for boot. This is an emulator provisioning/boot failure, not evidence of a Room assertion failure. The instrumentation suite remains unvalidated.
- Offline-first Compose feed run 47622195282 had a successful Android build/unit-test job, but its device UI/Macrobenchmark job failed for the same missing-emulator/boot-timeout symptom. Device UI and benchmark behavior remain unvalidated.
- The latest confirmed JVM lab successes remain coroutine ownership/Flow, offline SQLite sync, Gradle convention plugin/TestKit, and real-time messaging reducer tests. KMP boundary validation had passed in an earlier workflow. Compose Android build/unit tests and debug APK assembly passed; do not infer emulator behavior from that result.

### Remaining scope

This is still a targeted chapter-by-chapter continuation, not a complete line-by-line audit of all 135 Markdown files. Code snippets outside runnable labs remain examples unless compiled in a dedicated fixture. Continue the review through the remaining Kotlin, Compose, architecture, modularization, KMP, quality, build, SDK, security, AI, leadership and production chapters. Keep platform guarantees distinct from implementation details and recommendations. A new link-check and targeted executable tests are required after each batch of edits.

## Further individual chapter review — 2026-12-06

Additional chapter-level work after the first executable-validation pass:

- [Kotlin properties/delegation](01-kotlin-advanced/06-properties-delegation-and-initialization.md): added six senior interview answers and precision notes.
- [JVM bytecode/compatibility](01-kotlin-advanced/08-jvm-bytecode-and-library-compatibility.md): added binary-compatibility debugging, Java overload, value-class, R8 and SDK release answers.
- [Compose stability/performance](04-compose/02-stability-and-performance.md): added strong-skipping, stability-contract, derivedStateOf and benchmark model answers.
- [Android background work](03-android-internals/02-background-work.md): added WorkManager delivery semantics, cancellation, unique work and account-isolation answers.
- [Kotlin/Native and iOS integration](07-kotlin-multiplatform/02-native-and-ios-integration.md): clarified ARC/GC ownership, Flow cancellation and Swift consumer validation.
- [KMP Gradle/release](07-kotlin-multiplatform/04-gradle-build-and-release.md): added release-matrix, reproducibility and atomic-promotion guidance.
- [Mobile test strategy](09-quality-testing/01-test-strategy.md): added senior answers on boundaries, coroutine determinism, migrations and flakiness.
- [SDK publishing](11-sdk-library-development/02-publishing-and-release-engineering.md): added clean-consumer, R8 and immutable rollback guidance.
- [Mobile system design cases](05-architecture-system-design/03-system-design-cases.md): added a worked Staff-level offline-upload answer and distributed-systems precision checklist.

The link-check runs for those two documentation commits later completed successfully: [run 47623803231](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47623803231) and [run 47623799994](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47623799994).

No new Kotlin/Android compilation is claimed for the added Markdown-only examples. Existing runnable lab CI remains the evidence for executable behavior; broader compilation fixtures for the remaining Markdown code examples are still required.

## Security, AI, leadership and incident ownership review — 2026-12-06

- [Authentication, storage and network security](13-security/02-authentication-storage-and-network.md): added precise Keystore-vs-data-encryption explanation, token refresh race handling, certificate-pinning trade-offs, backend authorization and logout/offline-work answers.
- [Agent safety and evaluation](12-llm-ai-mobile/02-agent-safety-and-evaluation.md): added prompt-injection defense beyond system prompts, idempotent side effects, deterministic-vs-model evaluation boundaries, rollout evaluation and mobile interruption answers.
- [Staff behavioral scenarios](14-leadership-ownership/01-staff-behavioral-scenarios.md): added answer patterns for disagreement with leadership, mentoring outcomes, project misses and leverage beyond individual coding.
- [Incident response and SLOs](15-production-ownership/01-incident-response-and-slos.md): added mitigation-first, mobile SLI, error-budget and postmortem answers; clarified SLI/SLO/SLA distinctions.

These are documentation-level editorial improvements. No security penetration test, live model evaluation, incident exercise, or executable code validation is implied by these chapter edits.

## Chapter-by-chapter continuation and coding-practice executable fixtures — 2026-12-06

### Chapters reviewed and strengthened in this batch

- Kotlin type system/generics: platform-type boundaries, variance, reified erasure, sealed API evolution and Nothing.
- Inline/value classes/JVM interop: inline ABI, Java overloads, value-class boxing and compatibility.
- Kotlin compiler/code generation: guarantees vs implementation details, allocation profiling and consumer validation.
- Senior Kotlin drills and collections/sequences: evidence-based answers, mutability ownership, complexity and benchmarking.
- Coroutines structured concurrency and Flow semantics: child failure/supervision, cooperative cancellation, scope ownership, hot/cold sources, flowOn boundaries, catch direction and buffering semantics.
- RxJava migration and Flow output prediction: disposal/cancellation distinctions, hot/cold migration hazards, scheduler/backpressure behavior and deterministic timing.
- Android process/task lifecycle, rendering/storage/threading, DEX/APK/AAB and Binder/process/memory pressure: lifecycle durability, main-thread diagnosis, storage boundaries, build pipeline, IPC payload and memory-pressure trade-offs.
- Compose state/recomposition, UI testing and effects/navigation: state lifetime, phase invalidation, semantics testing, effect key behavior and durable navigation boundaries.
- Architecture/data flow and consistency/caching: meaningful dependency boundaries, one-shot vs stream contracts, freshness, offline command state and conflict policy.
- Modularization/dependency governance, KMP source sets/testing, performance profiling/memory, test strategy, Gradle lifecycle/plugin design: build graph trade-offs, version governance, native target proof, trace-driven optimization, retained memory diagnosis, test boundaries and cache correctness.
- SDK API design/consumer contracts, LLM streaming/client architecture, mobile threat modeling/security testing, Staff influence/question bank, observability/release command, image/OTT/capacity system design, and production ANR/memory debugging: added scenario-based answers and operational caveats.

### New executable coding-practice fixture

Added [Lab 07 — Coding practice JVM fixtures](labs/07-coding-practice/README.md), with Kotlin/JVM implementations and JUnit tests for coding solutions 11–15:

- Iterative preorder flattening with duplicate-ID/cycle protection.
- Per-key sliding-window rate limiter and exact expiry boundary.
- Cursor pagination with stable-ID deduplication and cursor checks.
- Dependency-first topological ordering, unknown-node validation and cycle reporting.
- HTTPS deep-link allowlisting, exact host validation, user-info rejection and path traversal checks.

Added the coding-practice GitHub Actions workflow to compile and run these tests on pushes/PRs. CI run [47624318338](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47624318338) completed successfully. Markdown local-reference check [47624318324](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47624318324) also passed for the lab/workflow commit. Subsequent Markdown/index changes require their own link-check result.

Solutions 01–10 are **not yet all compiled** in this new fixture. Their Markdown snippets remain interview examples until a corresponding executable harness is added. The new lab validates the copied implementations for 11–15, not every code block in the handbook.

### Validation boundaries

- Existing coroutine, SQLite sync, Gradle TestKit, messaging reducer and KMP target workflows retain their previously recorded pass evidence.
- Android Room instrumentation and Compose emulator UI/Macrobenchmark remain unvalidated because the hosted emulator failed to boot in the earlier runs. Android build/unit tests are not a substitute for emulator validation.
- Documentation edits do not imply security penetration tests, live model/provider evaluations, Swift consumer validation for every KMP change, or production rollout exercises.
- This batch is still not a full line-by-line audit of all 135 Markdown files. Some chapters received targeted answer additions; other chapters, code examples, external references and cross-chapter duplication remain to be audited individually.

### Additional remaining chapters covered in this continuation

- [Modularization interview scenarios](06-modularization/02-modularization-interview-scenarios.md): feature-to-feature coupling, build-time diagnosis and incremental monolith extraction.
- [Staff architecture and organization-scale cases](16-staff-engineer-scenarios/01-architecture-and-org-scale-cases.md): decision ownership, migration, reversible experiments, rollout and leverage beyond an individual team.
- [Network, sync and stale-state debugging](19-production-debugging/03-network-sync-and-stale-state-investigation.md): ambiguous server commit/timeouts and account-bound queued work.
- [Coroutine/Flow output prediction coding drills](17-coding-practice/04-kotlin-coroutines-flow-output-prediction.md): parent-child failure, async/await, StateFlow/SharedFlow, cancellation and virtual-time precision.

### Final validation refresh for this batch

- Coding-practice fixture: [run 47624490615](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47624490615) — passed; Kotlin/JVM compilation and JUnit tests succeeded.
- Latest repository Markdown/local-reference check: [run 47624601105](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47624601105) — passed on the current progress commit.
- An intermediate link-check run 47624477966 failed because the labs index linked to the new lab README one commit before that README was created. The README was added, and subsequent link checks 47624490679, 47624502458, 47624534673 and 47624601105 passed.

## Continued chapter audit and executable coding coverage — 2026-12-06

This pass targeted individual chapters whose remaining material needed more interview depth or sharper platform contracts:

- **Android design patterns** (`05-architecture-system-design/04-android-design-patterns.md`): added production scenarios for payment-provider strategies, repository boundaries, state/event delivery, upload state machines and decorators; added a decision table that makes the cost/selection criteria explicit.
- **Staff behavioral question bank** (`14-leadership-ownership/03-staff-behavioral-question-bank.md`): added rehearsal scaffolds for a recommendation changed by evidence and for a production failure with personal accountability. The templates explicitly require real examples and prohibit invented metrics.
- **Performance** (`08-performance/05-performance-investigation-and-startup.md`): corrected the claim that WorkManager guarantees background execution. It schedules persistent, deferrable work subject to constraints; it does not promise exact execution or unconditional completion.
- **Release/incident ownership** (`15-production-ownership/03-release-rollout-and-incident-command.md`): clarified mobile recovery semantics. Stopping a staged rollout is not the same as downgrading installed apps; practical recovery is usually halt expansion, server-side mitigation/flag, compatible backend rollback, or a forward app fix.
- **Coding practice 01–10**: added compiled Kotlin/JVM counterparts and tests for Unicode sliding window, closed interval merging, deterministic top-K, LRU, debounced search, bounded concurrency, TTL expiry, anagram grouping, first unique character and cancellation-safe retry. Tests also cover a cancellation-ignoring stale search dependency and non-retryable failures.
- **Coding practice 11–15**: strengthened the rate limiter's clock contract in both implementation and chapter snippet: a non-negative monotonic clock is required and regressions are rejected. Added a regression test.

The shared [coding-practice JVM lab](labs/07-coding-practice/README.md) now covers solutions 01–15. It remains a JVM algorithm fixture, not a substitute for Android instrumentation, Swift consumer validation, distributed rate limiting, or fuzz/property testing. The final expanded coding-practice JVM suite passed after adding stale-completion, permanent-failure and monotonic-clock regression tests (run [47625087716](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47625087716), commit dfb11ee70a548a48842828d598b5fad2cea8ae51). Markdown link validation also passed for the current progress update (run [47625152689](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47625152689)).

This is a targeted chapter continuation, not a claim that every Markdown file or every code sample in the 135-file repository has received a line-by-line audit. Existing Android emulator UI/benchmark and Room instrumentation limitations remain as recorded above.

## Further individual chapter continuation — 2026-12-06

Continued the remaining subject-file pass with focused additions to the files that needed stronger senior-level trade-off answers:

- **Modularization/dependency governance**: core-module sprawl, interface boundaries, dependency ownership and why catalogs do not lock/verify artifacts by themselves.
- **KMP build/release**: clean-machine Native/Xcode failures, Swift API compatibility and the distinction between a target build and a consumer-validated release.
- **Gradle convention plugins/CI**: diagnosing plugin overhead, remote-cache trust boundaries and narrowly classified CI retries.
- **Quality/testing**: historical Room migration validation, deterministic coroutine retry tests and choosing fakes vs mocks.
- **SDK consumer testing**: minified published-artifact failures and the limits of compile-only fixtures.
- **LLM/RAG**: prompt-injected retrieved documents, independent tool authorization and separating retrieval evaluation from generation evaluation.
- **Mobile security testing**: refresh-token leak response and the limits of certificate pinning on compromised clients.
- **Production incident response**: declaring incidents under uncertainty and detecting broken customer journeys when infrastructure dashboards remain green.
- **OTT streaming**: playback-session ownership and distinguishing segment/network stalls from decoder/rendering stalls.

All nine documentation updates passed the Markdown link workflow individually; latest checked run [47625402976](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47625402976) succeeded. The coding-practice executable suite remains green at [47625087716](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47625087716). This batch changed interview guidance and documentation, not executable source, so the JVM suite was not rerun for these prose-only commits.

Files still require targeted review and platform-level validation; a successful Markdown check is not a technical correctness proof. The earlier stated limits on Android emulator, Room instrumentation, and full-repository line-by-line audit remain in force.

## Repository-wide parallel subject-folder expansion — 2026-12-07

### Scope completed in this pass
The remaining numbered subject folders 06–19 were expanded directly on main. Each folder received an integrated scenario/case-study chapter, and each corresponding README was updated to link the new material. Existing chapters and representative excerpts were reviewed for topic coverage and technical precision; this pass was an expansion and navigation pass, not a claim that every legacy Markdown paragraph was line-edited.

New material:
- 06 modularization: checkout extraction, dependency boundaries, build governance, migration measurement.
- 07 KMP: shared authentication SDK, Swift facade, Kotlin/Native interop, target/release gates.
- 08 performance: missing frame-pipeline/benchmarking chapter; README sequence corrected.
- 09 quality/testing: offline checkout risk model, layered contracts, deterministic coroutine tests, release gates.
- 10 build/Gradle/CI: convention plugins, TestKit, cache trust, CI isolation, migration metrics.
- 11 SDK/library: consumer-only R8/metadata failure, compatibility dimensions, immutable remediation.
- 12 LLM/AI mobile: grounded support assistant, typed streaming, retrieval authorization, idempotent tools, evaluation.
- 13 security: credential exposure incident response, telemetry redaction, account isolation, negative tests.
- 14 leadership: evidence-backed Staff story workshop and follow-up pressure tests.
- 15 production ownership: checkout incident simulation, command roles, reconciliation, rollout guardrails.
- 16 Staff scenarios: organization-scale platform standardization, decision rights, paved roads, team autonomy.
- 17 coding practice: foundational algorithms, concurrency/API contracts, Android feature implementation.
- 18 mobile system design: chat/realtime, offline-first commerce, location-aware delivery.
- 19 production debugging: cross-layer duplicate-upload and stale-state investigation.

### Navigation and verification
- Added links for all new chapters in their folder READMEs.
- Re-fetched the 18 new Markdown chapters from main; confirmed their paths exist and code-fence markers are balanced.
- Re-fetched the 14 affected folder READMEs and confirmed the new chapter links are present.
- Corrected the recorded mock-loop README's duplicated numbered step.
- No new Kotlin/Android/KMP/Gradle implementation code was added in this pass. Therefore no new compiler, Android device, Xcode, TestKit, or benchmark validation is claimed.
- Existing executable labs remain separate validation assets; their prior CI evidence is not extended to the newly authored design chapters.
- This is not a line-by-line re-audit of every pre-existing chapter, nor a claim of production readiness. Legacy chapter-specific validation gaps remain as documented above.

### New scope boundary
The numbered subject curriculum 01–19 has now received a strengthening pass across the earlier work and this continuation. The separate hands-on labs, mock interview scripts, and external research tracker remain distinct assets and should be validated on their own lifecycle rather than inferred complete from the subject-folder expansion.


## Generative AI engineering track — 2026-12-07

- Added [20 — Generative AI Engineering](20-generative-ai/README.md), separate from [12 — LLM & AI mobile engineering](12-llm-ai-mobile/README.md). The mobile track remains focused on app/client integration; this track covers model/application engineering and production systems.
- Added 13 chapters spanning model foundations, inference and context, APIs and multimodal systems, RAG, search/reranking, fine-tuning, tools/agents/MCP, evaluation, security/privacy, production operations, system design, hands-on exercises, and Senior/Staff interview drills.
- Validation boundary: documentation-only. No runnable GenAI service or provider integration is claimed; no model API execution or code compilation was performed for this addition.


## Phase 1 closeout — 2026-12-07

Phase 1 is complete. The two previously pending Android emulator validations have now passed:

- **Room + WorkManager:** [run 47792631638](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631638) — emulator booted, both instrumentation tests executed, workflow success.
- **Compose UI + Macrobenchmark:** [run 47796788245](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47796788245) — Android build/unit job passed; on Android 15 emulator, two Compose instrumentation tests and one Macrobenchmark test executed; device job and workflow success.
- **Repository Markdown links:** [run 47796858741](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47796858741) passed for commit 4655d467756352ce3f343c5524f40e9448b5fdc9. New Phase 2 documentation commits trigger their own checks; see latest workflow status.

The Compose benchmark test is a successful execution smoke test only. No statistically meaningful startup baseline, regression threshold, Perfetto trace, or physical-device performance claim is made.

## Phase 2 implementation started — Android platform depth

- Added [Android 12–16 background execution platform matrix](03-android-internals/15-background-execution-android-12-to-16.md), covering target-SDK versus OS gates, Android 12 FGS starts, Android 13 notification permission nuance, Android 14 FGS types and UIDT, Android 15 timeouts, Android 16 job quotas, exact alarms, durable transfer design and test cases.
- Updated the background-work chapter and Android internals learning path to cross-link the new platform matrix.
- New chapter is D0/D1 documentation; the JobScheduler example has not been compiled in a dedicated Android fixture.


### Phase 2 coverage and exit criteria

**Current coverage (documentation/indexing):**
- [x] Views/ViewGroups and Compose interoperability: measurement, ComposeView/AndroidView lifecycle, state bridge, nested scroll, insets and migration.
- [x] Networking/HTTP: client ownership, cancellation, retry budgets, authentication refresh, cache semantics, ambiguous writes, streaming and observability.
- [x] Storage: Room transactions/outbox, SQLite WAL/contention, migrations, DataStore, file publication, URI grants, backup/restore and account isolation.
- [x] Permissions/security: partial media access, notification permission, location, exported components, deep links, providers, WebView, TLS, Keystore and telemetry.
- [x] Startup/components: process-scoped initialization, ContentProviders/App Startup, first-frame critical path, Baseline Profiles and measurement.
- [x] Compatibility/testing: API/target-SDK matrix, test-layer evidence and upgrade transitions.
- [x] Components/Intents/manifest: task/back behavior, PendingIntent identity/mutability, dynamic receivers, service/provider contracts and merged-manifest review.
- [x] Background execution: Android 12–16 matrix, FGS types/timeouts, UIDT jobs, Android 16 job quotas, exact alarms and durable transfer recovery.
- [x] Official normative references and local cross-links added; Markdown link checks passed through [run 47815100446](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47815100446). The next check for the compatibility-matrix cross-link is [run 47815110660](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47815110660), queued at this update.

**Still required before Phase 2 can be marked complete:**
- [ ] Complete a chapter-by-chapter technical audit of chapters 01–15, correcting claims and version assumptions rather than treating the presence of chapters as proof.
- [ ] Add a runnable Views/Compose interop fixture with lifecycle/disposal instrumentation coverage.
- [ ] Add focused Android integration coverage for selected-media permission revocation and target-SDK component/receiver behavior.
- [ ] Validate the JobScheduler UIDT example against a pinned compileSdk/minSdk toolchain or keep it clearly illustrative.
- [ ] Add/verify network fault tests for retry, cancellation, account-switch and commit-then-lost-response semantics in a named fixture.
- [ ] Add migration/backup-restore tests for Room and encrypted/account-scoped data.
- [ ] Capture physical-device traces/benchmarks where performance claims are made; the passing hosted-emulator Macrobenchmark is not a baseline.

Phase 2 is therefore active, not complete. The documentation is broad; implementation proof and the full chapter audit remain explicit work.


## Phase 2 implementation closeout update — 2026-12-07

### Implemented on `main`

- Fixed the Compose AndroidView interop fixture by moving it to a dedicated debug-only Activity; this avoids replacing the Activity's existing Compose content and keeps the test host out of release builds.
- Added negative instrumentation checks for app-owned exported components, unnecessary dangerous permissions, and arbitrary HTTPS deep-link resolution.
- Added Room schema version 2 with a defaulted `lastEditedAtMillis` column and a 1→2 migration. Added instrumentation that creates a version-1 database, opens it through Room, and verifies existing row data plus the default value.
- Added WorkManager TestDriver coverage for account-scoped worker input, connected-network constraints, and worker start after constraints are satisfied.
- Added explicit conflict policies: server-wins (discard queued local revisions) and keep-local (rebase latest local value on server revision with a fresh idempotency key). Added a reusable confirmation dialog for host UI integration.
- Added sign-out orchestration that revokes the account session, cancels and awaits that account's unique work, and supports either local-data retention or account-scoped deletion. DAO instrumentation verifies deletion does not affect another account.
- Added client-side retry coverage proving the persisted idempotency key is reused. Added a backend contract test matrix to the networking chapter; the repository has no backend, so atomic server-side idempotency cannot be claimed as tested.
- Cross-linked Android internals chapters 01–07 to the deeper platform chapters 08–15.

### CI evidence and remaining gate

- Compose Android build/unit job passed on [run 47818116875](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818116875); its Android 15 emulator UI/accessibility + Macrobenchmark job was still running at the time of this update.
- Room + WorkManager Android instrumentation was running on [run 47817839479](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47817839479) at the time of this update. This run targets the implementation through commit `0c15e254`; later changes to the reusable conflict dialog are documentation/API additions and need a subsequent compile run.
- Markdown/local-reference check [run 47818116799](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818116799) passed on the Compose README update revision.
- Earlier Compose emulator run [47817466835](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47817466835) exposed two test-fixture defects: the interop Activity was registered in the test APK rather than the target debug app, and the manifest assertion counted exported AndroidX tooling components. Both were corrected in subsequent commits; the newer run is the required confirmation.

**Phase 2 remains in progress until the latest Compose and Room device jobs reach terminal success.** Manual TalkBack/accessibility review, a real backend idempotency suite, and host-specific session revocation/retention decisions remain explicit production integration gates; they are not silently marked complete by the sample lab.


### Latest Phase 2 validation attempt

- Room schema export is now configured through KSP at `app/schemas/`; the Room workflow uploads generated snapshots as the `room-schema-snapshots` artifact so reviewers can inspect schema changes. [Run 47818430451](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818430451) includes the schema-export configuration and artifact step and was in progress when checked.
- The Room run after adding the conflict dialog and associated source changes is [run 47818237448](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818237448); the instrumentation step was still running when checked.
- Compose's latest Android 15 device validation is [run 47818116875](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818116875). Build/unit tests passed; the device UI/accessibility and Macrobenchmark job was still running when checked.
- A further Compose workflow [run 47818021602](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818021602) was triggered after moving the test Activity into the debug app source set; its terminal result must not be confused with the earlier failing test-host setup.

Do not mark Phase 2 complete until the latest device jobs are terminal and any failures are fixed and rerun. The generated Room schema artifact should be reviewed and committed as a versioned snapshot before treating schema evolution as a durable release gate.

- The AndroidView test now asserts native `TextView` content through Espresso while keeping Compose-node interaction for the removal button; latest run [47818616126](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818616126) was queued after this correction. It must pass before the interop test is considered closed.


### Final test-fixture corrections

- Compose AndroidView assertions now use Espresso for the embedded native TextView and give the interop view an explicit minimum measured height; Compose test APIs continue to drive the Compose button and assert release cleanup. Latest emulator run: [47819123337](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47819123337) (run 67), in progress at last check.
- WorkManager tests now initialize the test implementation in `LEGACY_OVERRIDE_WITH_SYNCHRONOUS_EXECUTORS` mode, obtain `TestDriver` using the documented Context API, close the test database after cancellation, and verify one account's queue can be cancelled without cancelling another's. Latest Room run: [47818962171](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818962171) (run 46), in progress at last check.
- Room migration setup now explicitly opens the legacy helper's writable database before closing it, ensuring the test really creates a version-1 file before Room performs the 1→2 migration.

These latest runs are the validation gate for the corrections above. Earlier failures are retained as history and are not represented as passing evidence.


### CI finding and follow-up

- Room [run 47818962171](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47818962171) reached compile and found that `NotesAccountSignOut` called `NotesSyncScheduler.cancelDrain`, but that API had not actually been committed. Added the missing unique-work cancellation method in commit `d6f815f`; [run 47819382764](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47819382764) is the follow-up validation and was in progress at last check.
- The Room v2 schema generated by KSP was retrieved from the CI artifact and committed as `app/schemas/com.example.offlinesync.NotesDatabase/2.json` in commit `18f8995`. The Room workflow also retains the schema artifact for review.
- Compose [run 47819123337](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47819123337) has a passing Android build/unit job; its Android 15 emulator UI/accessibility + Macrobenchmark job was still in progress at last check.

**No Phase 2 green closeout is claimed yet.** The latest Room run must compile and pass all Room/WorkManager instrumentation; the latest Compose run must pass its emulator UI tests and Macrobenchmark harness.


## Phase 2 Room validation closeout — 2026-12-07

The latest Room/WorkManager and SQLite sync validations passed on the same corrected source commit:

- **Room + WorkManager instrumentation:** [run 47821390892](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47821390892), commit [7e4d4ac](https://github.com/dev-vikas-soni/android-interview-mastry/commit/7e4d4ac61e15b316da57c530817d1886fa516370) — emulator Android 15 booted; all 10 instrumentation tests passed. The WorkInfo observer is now attached and removed on the instrumentation main thread; the latch wait remains off-main.
- **SQLite outbox regression suite:** [run 47821391077](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47821391077), same commit — passed.
- The prior Room failure [run 47820827815](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47820827815) was a test-threading defect (`LiveData.observeForever` called from a background thread), corrected in 7e4d4ac. It was not a scheduler behavior failure.

Phase 2 implementation evidence now includes Compose/View interop and manifest-security instrumentation, Room migration/schema/outbox/conflict/account policy tests, WorkManager TestDriver constraint/retry/account-isolation coverage, and the Android 12–16 platform guidance. Phase 2 remains **in progress**: the remaining gates are (1) CI confirmation of the new isolated writer-process death test, (2) API 29/35 emulator confirmation for manifest/UI checks, (3) a repeatable startup/performance baseline on controlled physical hardware (emulator benchmark is directional only), and (4) manual TalkBack/accessibility review plus host-owned real-backend idempotency/auth contracts. These cannot be inferred from the current green CI runs.


### Additional durability and API-level security work — 2026-12-07

- Added `NotesDatabaseDurabilityTest`: persists a note/outbox mutation and retry metadata, closes the on-disk Room database, reopens it, and verifies the original idempotency key, attempt count, and error survive. This is database reopen coverage, not a forced process-kill test.
- Room instrumentation run [47822353213](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47822353213) passed on commit `956e8080b88efb7d0d705604f4244ce165560325`, including the new durability test.
- Strengthened Compose manifest tests for disabled backup, disabled cleartext traffic, and a single exported app entry point.
- Changed the Compose emulator workflow to a two-API matrix (API 29 and API 35) so security/UI assertions are exercised on a legacy supported platform and the current target platform. Workflow validation is pending on commit `cc6281210d7de9ed59d2fbc597dd2bf5d47beb24`.


### Startup engineering depth — 2026-12-07

Expanded [Android startup and initialization](03-android-internals/12-startup-components-and-app-initialization.md) with a reproducible Macrobenchmark design, cold/warm/hot and compilation controls, initial-display versus fully-drawn semantics, trace interpretation, Baseline Profile verification boundaries, and multi-team startup budgets. The included Kotlin benchmark is explicitly a skeleton, not a claimed measured result.

The Compose API matrix workflow [47822824560](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47822824560) has its build/unit job passing; API 29 and API 35 emulator jobs were still executing at the time of this update. Do not mark the matrix complete until both device jobs pass.


### Actual process-death test implementation — 2026-12-07

Implemented a debug-only isolated writer service (`:durabilityprobe`) and `NotesProcessDeathDurabilityTest`. The service commits the note/outbox transaction, closes Room, acknowledges the instrumentation process, and kills its own process. The test waits for Binder death before opening the same database from the surviving test process and checking the note/revision/outbox/idempotency key. This closes the previously documented process-death implementation gap if CI passes; sudden power-loss and mid-transaction kill testing remain out of scope. The first compile/run with the full durability + sign-out + retry regression set is [Room run 47823848580](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47823848580), currently in progress.


**API matrix result:** Compose emulator workflow [run 47822824560](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47822824560) passed all jobs: build/unit plus device UI/accessibility and startup benchmark on both API 29 and API 35. This is emulator CI evidence; it does not replace physical-device performance baselines or manual TalkBack review.


### Android 15/16 interview scenario expansion

Expanded the Android platform scenario bank from 17 to 19 with concrete senior-level cases for Android 15 `dataSync`/`mediaProcessing` FGS timeout handling and Android 16 job runtime quota behavior while an FGS is active. The scenarios emphasize correct API selection, stop reasons, durable checkpoints, and tests across API 35/36. Corrected the Android 15 callback signature in chapter 15 to `Service.onTimeout(startId, fgsType)` against the current Android API reference.


**Process-death durability validation passed:** Room instrumentation [run 47825002208](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47825002208) completed successfully on commit `b27f31718451c73efb6c80747ffe4beb79bdc039`. All 17 instrumentation tests passed, including the isolated `:durabilityprobe` process writing and closing Room, killing itself, Binder-death observation, and verification of the persisted note/outbox/idempotency key from the surviving process. The same suite includes sign-out orchestration, retry-budget exhaustion, FIFO blocking and cancellation semantics. This validates committed-process-death recovery, not sudden power loss or a kill during an uncommitted transaction.


### Startup benchmark coverage expansion

The Compose Macrobenchmark now measures cold, warm and hot startup separately (10 iterations per mode, same partial-compilation configuration) rather than only cold start. The workflow runs the benchmark on API 29 and API 35 emulator legs. This improves mode coverage but still does not establish a physical-device release SLO; results must be collected on controlled representative hardware before setting thresholds.


The Compose device workflow now uploads per-API emulator instrumentation reports and Macrobenchmark report/additional-output directories as 14-day artifacts, so startup distributions can be inspected rather than relying only on a green job. Artifact availability/path coverage is pending the workflow run for commit `6dcde51649f7c8ff37ed0c2ae66fb3518b1d4e42`.
