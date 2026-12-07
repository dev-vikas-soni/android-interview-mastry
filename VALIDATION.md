# Validation contract and evidence matrix

Last reviewed: 2026-12-07  
Branch policy: changes are made directly on main.

This file separates **content coverage** from **executable evidence**. A chapter containing Kotlin does not mean that snippet was compiled. A lab having a Gradle project does not mean every task or target has passed. A green workflow proves only the commands and environment that workflow actually exercised.

## Evidence levels

| Level | Meaning | What it does not prove |
|---|---|---|
| D0 — Documentation | Explanations, diagrams, prompts, and code excerpts exist | Compilation, runtime behavior, or correctness of every claim |
| D1 — Static review | Source/docs inspected; syntax, contracts, and obvious consistency issues reviewed | Compiler acceptance or runtime behavior |
| D2 — JVM/host tests | The stated JVM/host Gradle tasks compiled and tests passed | Android device behavior, iOS integration, backend contracts |
| D3 — Platform compile | A named Android/iOS target or published artifact compiled | UI behavior, device compatibility, or semantic API correctness |
| D4 — Instrumentation/device | Tests ran on a booted emulator or physical device | Full accessibility, real-world fleet behavior, or production SLOs |
| D5 — Benchmark/production evidence | A named benchmark/trace/production measurement was collected with environment and baseline | Universal performance guarantees |

Always state the exact task, target, run, and commit. “CI passed” without its scope is insufficient.

## Lab matrix

| Lab | Automated command / workflow scope | Evidence boundary |
|---|---|---|
| 01 — Coroutine ownership | gradle test --no-daemon; [workflow](.github/workflows/coroutine-lab.yml) | Kotlin/JVM tests only |
| 02 — Compose offline-first feed | :app:testDebugUnitTest :app:assembleDebug; device job runs :app:connectedDebugAndroidTest :benchmark:connectedCheck; [workflow](.github/workflows/offline-feed-android.yml) | Includes screen semantics, readable action labels, isolated AndroidView lifecycle/release, app-owned manifest export/permission/deep-link checks, and Macrobenchmark; not a manual TalkBack audit or production SLO |
| 03 — SQLite offline sync | gradle test --no-daemon; [workflow](.github/workflows/offline-sync.yml) | JVM/SQLite model only |
| 03A — Room + WorkManager adapter | :app:connectedDebugAndroidTest; [workflow](.github/workflows/offline-room-sync.yml) | Includes Room 1→2 migration preservation, DAO transaction/account isolation, conflict resolution policies, stable client idempotency-key retry, sign-out data deletion, and WorkManager TestDriver network gating; not real backend idempotency or host auth integration |
| 04 — Gradle convention plugin | TestKit tests and sample-library tests; [workflow](.github/workflows/gradle-convention-plugin.yml) | Tested Gradle/plugin fixture and sample only |
| 05 — KMP boundary | JVM tests/API check, Android target compile, iOS simulator framework link and Swift consumer compile; [workflow](.github/workflows/kmp-boundary.yml) | Target/consumer smoke checks; not XCFramework distribution or full Swift app integration |
| 06 — Real-time messaging | gradle test --no-daemon; [workflow](.github/workflows/realtime-messaging.yml) | Pure Kotlin reducer tests; no socket, database, Android UI, or backend |
| 07 — Coding practice | gradle test --no-daemon; [workflow](.github/workflows/coding-practice.yml) | Compiled Kotlin/JVM fixtures for solutions 01–15 and their checked tests; not Android or distributed-system validation |

## Known validation history at Phase 1 start

The following runs are historical evidence, not a claim that they ran against the current Phase 1 commit:

- Compose app build/unit job passed in [run 47551270671](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47551270671). Its device job failed before tests because the hosted emulator did not boot (emulator-5554 was unavailable).
- Room + WorkManager instrumentation [run 47551493874](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47551493874) failed at emulator startup; the instrumentation task did not execute.
- Coroutine ownership, Gradle convention plugin, KMP boundary, SQLite offline sync, messaging reducer, and coding-practice fixture have recorded successful runs in [PROGRESS.md](PROGRESS.md). These are scoped to their listed commands and historical commits.
- The current main revision before the Phase 1 documentation update was e2ddc35fe213d699db69270d9203e935878bc9a2; its Markdown/local-reference workflow passed in [run 47785000528](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47785000528).

## Phase 1 current-main CI refresh

All eight executable lab workflows were triggered by the lab-entry-point update on commit 4f84ca398287dcc7999ef648502d69699109c89f. The results below are scoped to that source revision:

- Coroutine ownership: [run 47786762848](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762848) — passed.
- Compose feed: [run 47786762900](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762900) — Android build, unit tests, and debug APK assembly passed; device UI/accessibility and Macrobenchmark job was still running at the latest status check.
- SQLite offline sync: [run 47786762670](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762670) — passed.
- Room + WorkManager: [run 47786762637](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762637) — emulator instrumentation job was still running at the latest status check; no pass is claimed.
- Gradle convention plugin: [run 47786762713](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762713) — passed.
- KMP boundary: [run 47786762753](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762753) — JVM/API check, Android target compile, iOS simulator framework link, and Swift consumer compile passed.
- Real-time messaging: [run 47786762829](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762829) — passed.
- Coding-practice JVM fixtures: [run 47786762649](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762649) — passed.
- Markdown/local-reference check on the same lab commit: [run 47786762644](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47786762644) — passed.
- Final documentation-only follow-up link check after the chapter quality gate was added: [run 47787429821](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47787429821) — passed.

The Compose device and Room emulator jobs subsequently failed before instrumentation. Logs show the emulator process did not expose emulator-5554 to ADB; the runner repeatedly returned device-not-found and ended with “Timeout waiting for emulator to boot.” The Gradle instrumentation commands did not run. This is classified as emulator infrastructure/startup failure, not an application test failure.

## Emulator retry configuration and current attempts

The workflow files now set a bounded job timeout and extend emulator boot allowance to 900 seconds. The first retry attempt used an invalid input name, so the action ignored the hardware-acceleration override; it also lacked the documented KVM udev permission setup. The corrected workflow uses the action's actual input name, disable-linux-hw-accel: false, and installs the KVM udev rule before launching the emulator. The first KVM-enabled attempts were triggered separately while diagnosing the configuration:

- Compose retry: [run 47789074580](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47789074580).
- Room retry: [run 47789082609](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47789082609).

The first retry attempts were superseded after finding two configuration mistakes: the action input name was invalid, and the KVM setup step was placed in the Compose build job rather than its device job. Both workflow files were corrected and aligned on [commit 86d1ccd](https://github.com/dev-vikas-soni/android-interview-mastry/commit/86d1ccd7b28dda8a5953c53f84a1941cb9418e39). The current paired runs are [Compose run 47792631661](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631661) and [Room run 47792631638](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631638); the corresponding Markdown check passed [run 47792631743](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631743). On the corrected run, KVM setup completed successfully in both device jobs. Room instrumentation [run 47792631638](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631638) booted emulator-5554, executed both instrumentation tests and reported BUILD SUCCESSFUL (the workflow was in post-job cleanup at the last status check). Compose Android build/unit tests passed, but the device job reached the emulator and failed while compiling the instrumentation source: the test imported a nonexistent onAllNodes extension and used getOrNull on SemanticsConfiguration. Both test-source issues were fixed in [commit 080a9eb](https://github.com/dev-vikas-soni/android-interview-mastry/commit/080a9eb6fd4f7b862b11a74d4f6555bc0f9814d9). The next run found two more defects: the MacrobenchmarkRule import used the wrong package, and the accessibility assertion inspected the unmerged semantics tree, where a clickable parent does not inherit its visible child's label. The import now uses androidx.benchmark.macro.junit4, and the assertion inspects merged semantics (the user-facing accessibility tree). Fixes are in [67bbef5](https://github.com/dev-vikas-soni/android-interview-mastry/commit/67bbef510be1f124bc9a28312ef2ed6669e63cf5) and [48592b4](https://github.com/dev-vikas-soni/android-interview-mastry/commit/48592b4f1a1d3b3ec8acc0ba2a329238440f8529). That run then exposed two final issues: measureRepeated is a MacrobenchmarkRule member in the current API (so the attempted top-level import was removed), and the accessibility check was matching non-button click semantics. The test now checks the merged semantics of actual Role.Button nodes and requires a readable text/contentDescription. These fixes are in [a68198c](https://github.com/dev-vikas-soni/android-interview-mastry/commit/a68198c0217a5eee4d4cfc3d3cd8dc671a914af3) and [893df75](https://github.com/dev-vikas-soni/android-interview-mastry/commit/893df7507fc36e7f10d3e0f4ec627f1463f2c22f); that run then exposed two runtime/configuration defects: the Macrobenchmark test APK was not self-instrumenting, and the Refresh button label changes to “Refreshing…” during initial load. The test module now sets android.experimental.self-instrumenting=true and the UI assertion accepts the dynamic label. Fixes are in [ea5fb22](https://github.com/dev-vikas-soni/android-interview-mastry/commit/ea5fb22ea0442dd7bf549f527c73d665ff9571ab) and [615f824](https://github.com/dev-vikas-soni/android-interview-mastry/commit/615f8247832fcc6de1fe117761b511f5cd968a52); that run's Compose accessibility instrumentation tests passed, but Macrobenchmark rejected the emulator/debuggable target combination. CI now suppresses only the expected EMULATOR warning, enables only the benchmark build variant in the test module, and explicitly sets the target app benchmark variant to non-debuggable. Changes are in [3c564b1](https://github.com/dev-vikas-soni/android-interview-mastry/commit/3c564b1f2bc21174d8323b18e24c57565d2785d6) and [0276802](https://github.com/dev-vikas-soni/android-interview-mastry/commit/027680261867ef28567f97abb7977f2501afd3d7). The final combined rerun [47796788245](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47796788245) completed successfully. The device job ran :app:connectedDebugAndroidTest (2 tests) and :benchmark:connectedBenchmarkAndroidTest (1 test) on an Android 15 emulator; :benchmark:connectedCheck completed with BUILD SUCCESSFUL. This closes the pending emulator execution, but does not establish a repeatable performance baseline or physical-device result. A retry is not a pass: instrumentation is validated only if the emulator boots and the Gradle connected task completes successfully.

## Chapter quality gate

A substantial interview-preparation chapter should contain the following, with depth appropriate to the topic:

- **Mental model:** what the concept solves, when it applies, and what it does not solve.
- **Mechanism/internals:** the runtime, framework, lifecycle, compiler, or distributed-system behavior that explains the outcome.
- **Implementation:** realistic Kotlin/Android examples with required context and ownership made explicit.
- **Production scenario:** a concrete product problem and the constraints that shape the design.
- **Trade-offs:** viable alternatives, selection criteria, costs, and migration considerations.
- **Failure modes:** race conditions, cancellation, process death, stale data, resource leaks, security risks, and operational failure where relevant.
- **Debugging evidence:** which logs, traces, metrics, heap/CPU/network evidence, or platform tools distinguish competing hypotheses.
- **Testing:** focused unit/contract/integration/device tests, negative cases, determinism, and known coverage gaps.
- **Interview execution:** a concise Senior-level answer plus Staff-level follow-ups on scale, ownership, rollout, and organizational impact.
- **Practice:** exercises with observable acceptance criteria, not only discussion prompts.

### Technical accuracy review

Before treating guidance as interview-ready, check API contracts and version assumptions against normative sources; distinguish platform guarantees from implementation details; verify lifecycle and threading ownership; inspect cancellation and exception propagation; reason about concurrency and consistency; qualify performance claims with measurement context; avoid unjustified exactly-once or durability claims; include security/privacy boundaries; and verify every claimed runnable example against its named fixture and command. If a point is not verified, label it as an assumption, illustrative example, or open question.

## Chapter and code-example contract

For each substantial chapter:

1. Label snippets as **illustrative**, **compile-checked**, or **test-checked**.
2. If checked, name the module, toolchain/version, command, and CI run/commit.
3. Keep snippets that depend on Android, Compose, Swift, backend, or generated APIs explicit about required context.
4. Never infer a runnable sample from a fenced code block.
5. Treat benchmark claims as device/configuration-specific; record warm/cold state, iterations, device/API, and measurement method.
6. Identify version-sensitive platform behavior and link normative official documentation where practical.

## Current known limitations

- Compose emulator UI/accessibility tests and Macrobenchmark need a successful device run; the previous hosted emulator did not boot.
- Room instrumentation needs a successful emulator run; the previous hosted emulator did not boot.
- Compose semantics assertions are not a full TalkBack/manual accessibility audit.
- Room tests do not establish backend idempotency, account deletion policy, or production WorkManager behavior under all constraints.
- KMP smoke tests do not establish signed XCFramework publication, distribution, or full Swift app compatibility.
- Documentation-only chapters and uncompiled snippets remain D0/D1 unless a specific fixture validates them.
- Markdown link CI checks relative Markdown/image references; it does not verify external links or technical accuracy.

## Phase 2 Android platform-depth additions

The Android internals learning path now includes seven new D0/D1 chapters:

- [08 — Views and Compose interoperability](03-android-internals/08-views-compose-interoperability.md): MeasureSpec, custom View/ViewGroup behavior, ComposeView, AndroidView, lifecycle disposal, state bridging, nested scroll, insets and migration.
- [09 — Networking and HTTP](03-android-internals/09-networking-and-http.md): HTTP semantics, OkHttp ownership, retries/deadlines, cancellation, auth refresh, cache policy, connectivity, transfer and idempotency.
- [10 — Storage engineering](03-android-internals/10-storage-room-files-and-backup.md): Room transactions/outbox, WAL/contention, migrations, DataStore, atomic files, URI permissions, backup and account isolation.
- [11 — Permissions and app security](03-android-internals/11-permissions-and-app-security.md): permission lifecycle, location, notifications, exported components, PendingIntent, providers, WebView, TLS, Keystore and telemetry.
- [12 — Startup and components](03-android-internals/12-startup-components-and-app-initialization.md): process startup, ContentProviders/App Startup, multi-process Application scope, components, StrictMode, Baseline Profiles and measurement.
- [13 — Platform compatibility/testing](03-android-internals/13-platform-compatibility-and-testing-matrix.md): target-SDK behavior, device/test layers, upgrade paths and release matrix.
- [14 — Components, Intents and manifest](03-android-internals/14-components-intents-and-manifest.md): explicit/implicit routing, tasks, PendingIntent identity, receivers, services, providers and merged-manifest review.

Added five production interview scenarios to [03-interview-scenarios.md](03-android-internals/03-interview-scenarios.md): ComposeView lifecycle leak, duplicate payment after timeout, cross-account data leak, unauthorized notification deep link and startup regression from SDK initialization.

**Evidence boundary:** these are documentation and illustrative examples only. All 14 Android internals chapters were fetched for static review; code-fence balance and local relative links were checked with no issues. Markdown CI passed after the chapter changes in [run 47790827719](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47790827719). No new executable Android sample, compiler check, instrumentation run, Perfetto trace or benchmark has been produced for these chapters. Existing lab CI validates only its named lab fixtures.

## Phase 2 exit criteria — Android platform depth

- [ ] Existing Android internals chapters 01–07 are reviewed against the new component, security, networking, storage, startup and interoperability material; overlaps and contradictions are resolved.
- [ ] Version-sensitive guidance is checked against official Android/AndroidX documentation for the repository's pinned target SDK and library versions.
- [ ] A runnable Android fixture demonstrates at least one real View/Compose interop boundary and lifecycle disposal, with an instrumentation test.
- [ ] Storage examples have a Room migration/outbox fixture with process-death, account-isolation and upgrade tests.
- [ ] Permission/deep-link/component behavior has negative instrumentation coverage on the supported API matrix.
- [ ] Startup/performance claims have a reproducible Macrobenchmark/Perfetto capture with device/build metadata; no generic performance claims are inferred from emulator numbers.
- [ ] Senior/Staff scenario answers include ownership, failure semantics, evidence, mitigation and regression tests.
- [ ] Every executable example is labelled and linked to exact compiler/test evidence; documentation-only examples remain D0/D1.

## Phase 1 exit criteria

- [x] Root README, roadmap, progress tracker, and lab index agree on repository structure and lab count.
- [x] Historical workflow states are accurate; stale running notes were reconciled with terminal results.
- [x] All eight executable lab workflows have been triggered against shared main revision fd755bd438582e9091b7b1a2b104525870f9988a (the sync entry has separate SQLite/JVM and Room/emulator workflows).
- [x] Known emulator startup failures are classified from logs as infrastructure failures before instrumentation; KVM-enabled retries are configured.
- [x] Markdown/local-reference check passed on shared validation revision [run 47790385017](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47790385017) and later documentation revisions.
- [x] Validation claims throughout the lab entry points link back to this contract.
- [ ] Compose emulator UI/Macrobenchmark and Room instrumentation jobs reach terminal results on the shared revision; if the emulator still cannot boot, record the final infrastructure evidence and keep device validation explicitly outstanding.


## Phase 1 validation closeout — 2026-12-07

The earlier pending emulator statements in the historical retry narrative above are superseded by these terminal results:

- **Room + WorkManager instrumentation:** [run 47792631638](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47792631638), commit 86d1ccd7b28dda8a5953c53f84a1941cb9418e39. Emulator booted; both instrumentation tests executed; workflow conclusion: success.
- **Compose UI/accessibility + Macrobenchmark:** [run 47796788245](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47796788245), commit 027680261867ef28567f97abb7977f2501afd3d7. Android build/unit job passed. On Android 15 emulator, :app:connectedDebugAndroidTest executed two tests, :benchmark:connectedBenchmarkAndroidTest executed one test, and :benchmark:connectedCheck completed successfully.
- **Markdown/local-reference check:** [run 47796858741](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47796858741) passed on commit 4655d467756352ce3f343c5524f40e9448b5fdc9. New commits after that run require their own link-check results.

The Macrobenchmark test execution proves the benchmark harness can build, install, launch and complete its test on the hosted Android 15 emulator. It is not a stable performance baseline: no controlled physical-device cohort, repeated distribution, Perfetto diagnosis, regression threshold, or release gate is claimed.

## Phase 2 documentation validation boundary

[Android 12–16 background execution platform matrix](03-android-internals/15-background-execution-android-12-to-16.md) and the updated background-work chapter are D0/D1. The JobScheduler UIDT example is illustrative and has not been compiled in a dedicated Android fixture. The official references are linked in the chapter; verify service type, target-SDK, permissions and policy for the app's exact release configuration.


## Phase 2 technical-source review

The Android platform chapters now cross-link current official guidance for:
- Android 12–16 background execution, foreground-service types/timeouts, UIDT jobs and exact alarms.
- Android 12 exported-component and PendingIntent mutability changes.
- Android 14 dynamic receiver export flags, implicit Intent restrictions and selected-photo access.
- Android 13 notification permission and granular media permissions.

The documentation updates are D0/D1. External links are normative references, not proof that every code excerpt compiles. The new UIDT scheduling example remains illustrative until it is compiled and exercised in a pinned Android fixture. See [PROGRESS.md](PROGRESS.md) for the Phase 2 implementation exit criteria.


## Phase 2 implementation additions — 2026-12-07

- Compose lab adds an isolated debug-only Activity for AndroidView lifecycle testing and negative manifest checks for app-owned exported components, unneeded dangerous permissions, and arbitrary HTTPS deep links.
- Room adapter adds an explicit 1→2 migration and migration-preservation instrumentation test; WorkManager TestDriver coverage for account-scoped requests and connected-network gating; server-wins/local-rebase conflict policies; a reusable confirmation dialog; account sign-out cancellation plus retain/delete policy; and a client-side stable idempotency-key retry test.
- The client fake-remote test does not prove server-side idempotency. A real backend contract suite must verify concurrent duplicate requests, payload mismatch rejection, commit-then-lost-response replay, tenant scoping, key retention and revision preconditions.
- `NotesAccountSignOut` is an integration helper. The host must supply a real session-revocation callback and decide whether account data is retained or deleted; a client-side cancellation cannot undo a remote write already accepted.
- Compose and Room emulator workflow results are tracked in the Phase 2 closeout in `PROGRESS.md`; do not infer D4 success from a successful compile or a still-running emulator job.


## Phase 2 Room observer-thread fix and latest validation

Commit [7e4d4ac61e15b316da57c530817d1886fa516370](https://github.com/dev-vikas-soni/android-interview-mastry/commit/7e4d4ac61e15b316da57c530817d1886fa516370) moves both `LiveData.observeForever` and `removeObserver` in `NotesSyncSchedulerTest` onto the instrumentation main thread via `InstrumentationRegistry.runOnMainSync`. The test waits on its latch from the instrumentation test thread, so it does not block the main thread needed by WorkManager/LiveData.

- Room + WorkManager [run 47821390892](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47821390892): Android 15 emulator instrumentation, 10 tests, success.
- SQLite outbox [run 47821391077](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47821391077): success.
- Earlier [run 47820827815](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47820827815) failed because the test called LiveData observer APIs from a background thread. This is a test-thread ownership issue, not evidence of a scheduler failure.

The latest passes close the immediate Room/WorkManager automated gate. They do not close Phase 2's wider gates: process-death durability/reconciliation, API-level spread for manifest/security behavior, physical-device performance baseline, manual TalkBack validation, or host backend/auth contract tests remain open.


## Durability reopen test and API-level security matrix

- `NotesDatabaseDurabilityTest.pendingMutationAndRetryIdentitySurviveDatabaseReopen` exercises a file-backed Room database across close/reopen and asserts note contents/revision, pending outbox row, stable idempotency key, retry count, and last error. Room instrumentation [run 47822353213](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47822353213) passed on commit `956e8080b88efb7d0d705604f4244ce165560325`.
- This test does **not** kill the app process or simulate abrupt power loss. A true process-death test needs a separate writer process/component and explicit process termination/relaunch; it remains an evidence gap.
- Compose manifest tests now assert backup is disabled, cleartext traffic is disabled, and the app has a single exported entry point. The Compose emulator job now runs API 29 and API 35. Latest workflow [run 47822824560](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47822824560) was queued when this entry was prepared; do not treat the matrix as passed until both legs complete successfully.


## Sign-out orchestration regression tests

Added `NotesAccountSignOutTest` to exercise orchestration, not just DAO deletion: when remote session revocation throws, the helper still awaits cancellation of the selected account's unique WorkManager queue, leaves another account's queue untouched, and does not execute the local-delete policy; on successful revocation with `DELETE_LOCAL_DATA`, only the selected account's rows are removed. Room workflow [run 47823204640](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47823204640) and SQLite workflow [run 47823204825](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47823204825) were queued/in progress at the time this was recorded; results must be checked before claiming these new tests passed.


## Retry semantics regression tests

Expanded Room DAO instrumentation to cover three subtle repository invariants: (1) a retryable earlier revision stops the drain before later revisions, (2) exhausting the configured retry budget marks the mutation failed and prevents a later revision from bypassing it, and (3) coroutine cancellation is rethrown without incrementing the retry budget. These tests complement the existing idempotency-key reuse and conflict tests. The first validation for the new cases is [Room run 47823374784](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47823374784); it was still running when documented.


## Actual writer-process death durability test

Added `NotesProcessDeathDurabilityTest` plus a debug-only `DurabilityProbeService` declared in the debug manifest with its own `android:process`. The isolated process commits a Room note and outbox row, closes the database, replies to the instrumentation process, then kills itself. The test waits for Binder death before reopening the same database from the test process and checking the note, revision, outbox mutation and persisted idempotency key. This is stronger than a database close/reopen test: it proves recovery after committed writer-process death. It does not simulate sudden power loss or death during an uncommitted SQLite transaction. First CI run is pending for commit `95ed4d1be5668488d3c76d2b8e98096e953d81b4`.


**API matrix result:** [Compose workflow 47822824560](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47822824560) completed successfully for build/unit and both emulator matrix legs (API 29 and API 35), including connected UI/accessibility tests and startup benchmark checks. Emulator benchmark values are not a physical-device SLO.


**Process-death durability validation passed:** [Room run 47825002208](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47825002208) succeeded on commit `b27f31718451c73efb6c80747ffe4beb79bdc039`. All 17 Android instrumentation tests passed. The isolated writer-process test observed Binder death after the service committed and closed its Room database, then verified the durable note and outbox mutation from the surviving process. Sign-out orchestration and retry ordering/budget/cancellation tests also passed in this suite. Scope remains bounded to committed writer-process death; it does not prove sudden power-loss durability or recovery from an interrupted transaction.


## Cold/warm/hot startup benchmark coverage

Expanded `FeedStartupBenchmark` to run separate `StartupTimingMetric` cases for `StartupMode.COLD`, `WARM` and `HOT`, each with 10 iterations and the same `CompilationMode.Partial()` configuration. The Compose workflow validates these on API 29 and API 35 emulators. This is mode coverage and a repeatable harness, not a physical-device baseline or a release regression threshold. Await the CI run for commit `3dd05103c41deebabad477268c7855c20ceafbc7` before claiming the expanded benchmark suite passed.


The Compose emulator workflow now uploads benchmark and connected-instrumentation report directories per API level (14-day retention). This is intended to preserve raw Macrobenchmark distributions and device test reports for review; verify the artifact contents in [workflow run 47825932857](https://github.com/dev-vikas-soni/android-interview-mastry/actions/runs/47825932857) before treating artifact collection as validated.
