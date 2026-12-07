# Android Internals — Interview Scenarios

These prompts test whether you understand the difference between component lifecycle, task/back-stack behavior, process lifetime, and durable work. A strong answer starts by clarifying the user-visible contract; it does not jump straight to an API name.

## 1. A draft disappears after returning from another app

**Clarify:** Was the Activity recreated, was the process killed, was the task removed, or did the app explicitly clear the draft? Does the draft need to survive rotation, process death, force-stop, reinstall, or sign-out?

**Investigation and design:**
- Reproduce with "Don't keep activities" only as a recreation aid; it does not fully simulate process death.
- Inspect Activity/Fragment lifecycle and saved-state restoration.
- Keep small reconstruction inputs such as selected tab or item ID in saved state.
- Keep user-authored content that must survive process death in durable storage (Room/DataStore/files as appropriate).
- Keep ViewModel for configuration-change continuity and screen orchestration, not as the only durable copy.
- Test cold process restoration and migration of saved drafts.

**Strong answer:** "I would first identify which lifetime the product promises. Saved state is for restoring a small UI state after system recreation; it is not a database. A ViewModel survives configuration changes but not process death. If losing the draft is unacceptable, I persist it as the user edits and restore by stable ID. Then I test rotation, background process kill, cold launch, and sign-out separately."

## 2. A notification opens the right screen, but Back goes to the wrong place

Inspect the PendingIntent's identity (component/action/data/categories/request code), mutability flag, task-stack construction, deep-link destination, and launch mode. Two PendingIntents can be considered the same when their identifying fields match even if extras differ; do not rely on extras alone to distinguish them.

For a normal navigation destination, construct the expected parent stack (for example, with TaskStackBuilder where appropriate) and use an explicit immutable PendingIntent unless mutability is genuinely required. Test cold process, existing task, another screen already open, two notifications targeting different records, and Back/Up behavior.

**Strong answer:** "I would reproduce both cold and warm task cases, inspect PendingIntent identity and flags, and verify the intended parent stack. I would not add arbitrary CLEAR_TOP or NEW_TASK flags until I can state the desired back-stack behavior."

## 3. An upload stops when the user navigates away

**Clarify:** Must it survive only navigation, Activity recreation, process death, reboot, force-stop, or all of these? Is exact start time required? Is it user-visible ongoing work?

A ViewModel coroutine is appropriate for screen-owned work and should stop when the ViewModel is cleared. WorkManager is a fit for deferrable work that must be scheduled durably under constraints. A foreground service may be appropriate for immediate, ongoing, user-noticeable work when current platform policy permits it. Neither option removes the need for persisted operation state and idempotent server behavior.

**Strong answer:** "I would persist an upload ID, file reference, byte/checkpoint state, and account owner before scheduling. I would choose WorkManager for deferrable resumable work or evaluate a foreground service if the user expects immediate visible progress. The server must tolerate retries with the same operation identity. I would test process death, network loss, duplicate scheduling, logout, and ambiguous success where the server committed but the client did not receive the response."

## 4. State disappears without a crash

Do not assume Android lost data. Establish whether the process died, the task was removed, the Activity was recreated, the app was force-stopped, or a saved-state payload exceeded its intended role. Correlate process/session identifiers, launch source, lifecycle callbacks, durable write completion, and restoration inputs. onDestroy is not guaranteed when the process is killed; it is not a persistence hook.

**Strong answer:** "I would separate UI reconstruction state from domain data, inspect whether the write reached durable storage, and reproduce a cold start after process death. I would not depend on onDestroy to save critical information."

## 5. ANRs happen only on low-end devices

Start with the ANR type and traces, then segment by app version, API level, device class, memory pressure, and thermal state. Inspect the main-thread stack and what it is waiting for: disk/network I/O, lock contention, Binder, class loading, synchronous initialization, CPU contention, or a blocked dependency. Correlate with startup or user-journey traces and reproduce on representative hardware.

Do not assume every ANR is a main-thread CPU loop. A thread can be blocked waiting for a lock or synchronous IPC. Fix the cause, then add a regression benchmark or production indicator for the affected journey.

## 6. A broadcast receiver occasionally misses work

Clarify the delivery guarantee, broadcast type, process state, target SDK, and whether the event is allowed to be deferred. A receiver callback has a short execution window; it is not a general long-running worker. Persist the intent/operation if losing it would violate the product contract, then enqueue durable work. goAsync() extends the receiver's completion window only for bounded work; it is not permission to run indefinitely. Handle duplicate delivery idempotently and respect implicit-broadcast/background restrictions.

## 7. A Binder call fails with TransactionTooLargeException

Inspect what is being placed in a Bundle, Intent, saved state, or IPC transaction. Do not send large object graphs, bitmaps, or entire result sets through Binder. Pass stable identifiers or content URIs and load the data from an appropriate store. Keep saved-state payloads small and reconstruct the rest from durable sources. Test realistic payload sizes and process recreation.

## 8. Memory pressure kills a background process

Understand that Android may kill a process without calling application cleanup callbacks. Persist important state before the process becomes disposable. Release rebuildable caches when memory callbacks are delivered, but do not treat those callbacks as guaranteed final warnings. On next launch, reconstruct from durable state and reconcile pending operations.

## 9. Interview evaluation rubric

Strong answers distinguish Activity/Fragment lifecycle from process lifetime and task lifetime; saved state from durable user data; screen work from persistent work; and callback execution windows from background scheduling. They clarify exact requirements before selecting APIs and include process-death, cold-start, duplicate-delivery, account-switch, and low-end-device tests.

Weak answers jump to "use a Service", "save in onDestroy", or "increase the timeout" without stating the user contract or platform constraints.
## 10. A screen is smooth on flagship devices but janks on mid-range devices

Start with frame-time evidence, not a generic "optimize Compose" response. Capture a reproducible scroll/interaction trace on representative hardware. Separate main-thread work (input, measure/layout, composition, allocations, locks) from RenderThread/GPU work (recording, rasterization, texture upload, overdraw) and scheduler/thermal contention. Compare p50/p90/p95 frame durations and slow-frame clusters, then correlate with the exact UI state and device class. A fix is accepted only when the same scenario improves without regressing memory, startup or correctness.

## 11. A bound service reconnects but requests execute twice

Track connection generations and registration ownership. On disconnect, invalidate the old binder reference and clean up local callback state; on reconnect, register once for the new connection. Make remote operations idempotent using operation IDs because a response can be lost after remote completion. Test rapid disconnect/reconnect, duplicate callbacks, late callbacks from the old connection, and client process recreation.

## 12. A worker appears stuck despite being enqueued

Inspect WorkInfo state, constraints, initial delay, unique-work predecessor chain, quota/out-of-quota behavior, app standby/force-stop state, and scheduler logs. Distinguish ENQUEUED from RUNNING and from BLOCKED behind prerequisites. Do not use a foreground service just to force a deferrable job to start. If the product truly requires immediate user-visible progress, revisit the requirement and evaluate an appropriate foreground execution path under current policy.


## 13. Compose screen leaks after leaving a legacy Fragment

**Symptom:** a Fragment is navigated away from, but its Compose collector continues emitting and the old screen appears in memory.

**Investigate:** distinguish Fragment lifetime from Fragment view lifetime; inspect the ComposeView's ViewCompositionStrategy, view-tree lifecycle owner, collector owner, and retained references from listeners or adapters. Recreate the Fragment view repeatedly and inspect heap paths.

**Fix invariant:** composition and view-owned subscriptions end when the Fragment view is destroyed. A ViewModel may outlive that view only when its navigation owner is intended to remain.

**Regression test:** navigate away/back repeatedly, destroy/recreate the view, and assert one active collector and no retained old View/Activity.

**Answer signal:** naming ComposeView is not enough; explain lifecycle ownership and disposal.

## 14. Payment is duplicated after a timeout

**Symptom:** client receives a timeout, user retries, and two charges appear.

**Investigate:** capture operation ID, request attempt, server commit, response delivery and local persistence timeline. Determine whether retry layers exist in UI, repository, interceptor and worker.

**Fix invariant:** one durable payment-attempt ID maps to at most one server outcome. Server idempotency must bind the key to the original payload; a timeout leaves the outcome unknown until reconciliation.

**Regression test:** fake server commits then drops response; kill client before local acknowledgement; retry same key and verify one charge/outcome.

**Answer signal:** client-side debounce is not payment idempotency and “exactly once” cannot be promised by the mobile process.

## 15. Account A data appears after signing in as Account B

**Symptom:** cached orders or queued uploads from the previous account become visible after account switch.

**Investigate:** inspect account scoping in database keys/queries, Flow subscriptions, worker input, credentials lookup, cache keys, backup/restore and logout cleanup. Check in-flight requests from the previous session.

**Fix invariant:** every persisted operation and cache record has an immutable owner/session generation; reads and remote writes verify that owner. Logout invalidates old credentials and cancels or quarantines work according to product policy.

**Regression test:** enqueue work under A, sign out, sign in as B, then trigger workers and observe all flows. Assert no A data is rendered or sent with B credentials.

**Answer signal:** clearing a singleton or refreshing a token is not a complete tenant-isolation design.

## 16. Notification deep link opens an unauthorized order

**Symptom:** a crafted or stale notification Intent opens an order that belongs to another account.

**Investigate:** inspect merged manifest export state, intent filters, PendingIntent identity/mutability, extras, URI grants, task/back-stack and repository authorization. Reproduce with malformed IDs and a second account.

**Fix invariant:** navigation input is untrusted. The destination reloads by stable ID through an authorization-enforcing repository and handles missing/forbidden/expired resources. UI visibility is not access control.

**Regression test:** invoke the exported/deep-link entry point with another tenant's ID, malformed extras and expired link. Assert no protected data is exposed.

**Answer signal:** distinguish routing validation from domain authorization.

## 17. Cold start regresses after adding an SDK

**Symptom:** p95 cold-start time worsens after an analytics or attribution dependency is added.

**Investigate:** compare same-device/build Macrobenchmark distributions; inspect Perfetto for ContentProvider initializers, class loading, disk, Binder, main-thread work and first-frame dependency. Check duplicate initializers and process scope.

**Fix invariant:** only work required for a correct first frame stays on the critical path. Optional setup is deferred without violating consent, event ordering or reliability.

**Regression test:** benchmark cold start and verify consent/event behavior plus first-event delivery after deferred initialization.

**Answer signal:** do not simply move initialization to a background thread; define what the first frame depends on and preserve the SDK contract.


## Platform scenario references

Use the [Views/Compose interoperability guide](08-views-compose-interoperability.md) for composition lifetime and nested-scroll issues; [networking and HTTP](09-networking-and-http.md) for timeout/retry/payment ambiguity; [storage engineering](10-storage-room-files-and-backup.md) for durability and account isolation; [permissions/security](11-permissions-and-app-security.md) and [component routing](14-components-intents-and-manifest.md) for untrusted entry points; and [startup initialization](12-startup-components-and-app-initialization.md) for first-frame regressions.


## Related platform-depth chapters

Use [Views and Compose interoperability](08-views-compose-interoperability.md), [networking and HTTP](09-networking-and-http.md), [storage engineering](10-storage-room-files-and-backup.md), [permissions and app security](11-permissions-and-app-security.md), [startup and initialization](12-startup-components-and-app-initialization.md), [platform compatibility](13-platform-compatibility-and-testing-matrix.md), [components and manifest](14-components-intents-and-manifest.md), and [Android 12–16 background execution](15-background-execution-android-12-to-16.md) as the deeper reference for each incident.


## 18. A long data sync is stopped by the system on Android 15+

**Symptom:** a data export or media processing operation used to run for hours, but now the foreground service stops or the app records an ANR.

**Investigate:** confirm target SDK, declared foreground-service type, runtime type passed to `startForeground`, whether the work is genuinely user-visible, and the service's timeout callback/logs. For apps targeting Android 15+, the `dataSync` and `mediaProcessing` foreground-service types have separate time budgets (six hours per type in a 24-hour period). When the budget expires, the service receives the API 35 timeout callback and must stop promptly; treating the callback as an opportunity to restart the same work is not a valid recovery strategy.

**Fix invariant:** choose an execution API from the product contract. Use a user-initiated data transfer job for an explicitly user-started transfer that needs to continue under that contract; use WorkManager for deferrable, constraint-based work; use a foreground service only while its type, visibility and policy requirements are satisfied. Persist checkpoints and make server writes idempotent.

**Regression test:** test timeout handling on API 35, checkpoint persistence, user cancellation, app backgrounding and resumption through the selected supported mechanism.

**Answer signal:** foreground does not mean unlimited, and the six-hour budget is tracked by FGS type rather than as one generic service timer.

## 19. Work started from a foreground service still hits job quota on Android 16

**Symptom:** a team starts a foreground service and then enqueues WorkManager/JobScheduler work, expecting the foreground state to exempt the job from scheduler limits. The job is delayed or stopped.

**Investigate:** identify which execution primitive actually performs the work. A foreground service and a scheduled job have distinct lifecycles and quotas. On Android 16, jobs started while an app is running a foreground service are still subject to job runtime quota rules. Inspect JobScheduler/WorkManager state and stop reason rather than inferring eligibility from the app's foreground-service notification.

**Fix invariant:** do not use an FGS as a quota bypass. If the task is deferrable, schedule it normally and tolerate system timing. If it is a user-initiated data transfer, evaluate the dedicated UIDT JobScheduler API and its notification, cancellation and eligibility contract. Keep a compatibility path for older releases and persist progress independently of the scheduler.

**Regression test:** exercise the same operation on API 35 and API 36, recording job state/stop reason, user-visible progress, cancellation and restart behavior. Verify that no correctness property depends on an assumed quota exemption.

**Answer signal:** distinguish the process's foreground importance from the job's scheduler policy; an FGS does not grant an unlimited JobScheduler runtime budget.
