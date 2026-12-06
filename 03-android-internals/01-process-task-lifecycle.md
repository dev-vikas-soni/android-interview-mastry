# Android Process, Task & Lifecycle — Deep Dive

This topic distinguishes engineers who know lifecycle callback names from engineers who understand Android's process model. The central idea is that UI instance lifetime, task lifetime, process lifetime, and durable-data lifetime are separate systems. Bugs appear when code assumes one lifetime implies another.

## 1. The four lifetimes

| Lifetime | Owner | Typical end condition | Suitable responsibility |
|---|---|---|---|
| Composition / View tree | UI runtime and owner | Content leaves composition or view is destroyed | Rendering and ephemeral UI state |
| Activity / screen instance | Android component manager | Finish, configuration recreation, task behavior, process death | Window, input, transient coordination |
| Process | Android/Linux process management | Reclaim, crash, force-stop, update, explicit kill | In-memory caches and active execution |
| Durable data | Database, files, DataStore, backend | Explicit deletion, corruption, retention policy | Business state that must outlive execution |

A task is a navigation construct: a stack of Activity records associated with a user journey. A task is not a process. Multiple tasks can be hosted by one process, and Android can recreate a process to restore a task after the original process disappears.

**Interview-quality framing:** I do not treat onStop, onDestroy, or a ViewModel as a persistence boundary. I identify which state must survive each failure boundary, persist it at the correct layer, and make screen reconstruction repeatable.

## 2. Configuration recreation versus process death

During a configuration change, Android may destroy and recreate the Activity instance. The old window and view hierarchy are replaced. A ViewModel can remain available because the relevant ViewModelStore is retained across that recreation. Activity fields, view references, bindings, and objects tied to the old instance must still be discarded. Retaining an Activity or View in a ViewModel can leak the old instance.

Process death is fundamentally different. The entire heap disappears: Activities, Compose runtime objects, ViewModels, coroutine scopes, in-flight requests, singleton objects, and in-memory caches. There is no guarantee that lifecycle callbacks run as a final cleanup opportunity. If the user returns to the task, Android may create a new process and reconstruct the Activity stack. Saved-state mechanisms can restore limited UI reconstruction inputs; domain data must be loaded from durable storage or a remote source.

Consider a checkout screen with an address, cart lines, coupon, and payment attempt. A selected tab or expanded panel is presentation state. A scroll anchor or small filter can be saved UI state. A cart draft that must survive process death belongs in durable local storage and/or the server-side cart. A payment attempt must be a durable operation with a stable identifier and server-side idempotency. It must not depend on an Activity or coroutine remaining alive.

A common production defect is keeping a draft only in a ViewModel. It passes rotation testing and fails when Android reclaims the process overnight.

## 3. State placement by recovery requirement

| Mechanism | Recomposition | Configuration recreation | Process death | Correct use |
|---|---|---|---|---|
| remember | Yes, while call remains in composition | No | No | Ephemeral UI element state |
| rememberSaveable | Yes | Usually for saveable values | Can restore saved values when owner is restored | Small UI state |
| ViewModel | Yes | Yes, for retained owner | No | Screen state and orchestration |
| SavedStateHandle | Yes | Yes | Can restore saved reconstruction values | IDs, query, selected tab, small inputs |
| Room / DataStore / files | After reload | Yes | Yes, subject to storage guarantees | Durable local state |
| Backend | Through a later fetch | Yes | Yes | Cross-device or server-authoritative state |

These are not automatic guarantees for arbitrary objects. rememberSaveable needs a supported saver and restoration of the saved-state owner. Saved-state bundles are size constrained; large object graphs and bitmaps do not belong there. A robust strategy stores keys and intent, then reloads domain data. Save an order ID, filter, or selected tab; observe the order from the repository. Persist edits incrementally if losing them would violate the product contract.

Do not duplicate a large database entity into SavedStateHandle just to avoid a reload. That snapshot can become stale, consumes saved-state capacity, and creates two competing copies. Use saved state to reconstruct the query; use the repository's source of truth to reconstruct the data.

## 4. Lifecycle callbacks are signals, not a persistence protocol

onCreate initializes an Activity instance and restores available instance state. onStart makes it visible. onResume moves it into the foreground interaction state. onPause indicates loss of foreground focus and should remain short. onStop means it is no longer visible. onDestroy can occur for finishing or recreation, but is not guaranteed before process termination.

Do not perform a long database flush, network synchronization, or business transaction in onPause or onStop. Persist meaningful changes when they happen, using transactions and durable queues where needed. Lifecycle callbacks are appropriate for resource coordination—pausing a camera preview, unregistering a listener, or releasing a UI-bound resource—but should not be the only place where business correctness is maintained.

Compose adds another distinction: composition lifetime is not identical to Activity lifecycle. A screen can remain composed while not in the foreground. For UI streams, use lifecycle-aware collection such as collectAsStateWithLifecycle. This controls collection while the UI is not active; it does not make upstream work durable. Repository ownership and work scheduling still need explicit design.

## 5. Tasks, launch modes, and deep links

A task is a back stack representing a user journey. Launch behavior depends on the manifest launch mode, Intent flags, task affinity, document-task behavior, and the existing stack.

- standard normally creates a new Activity instance.
- singleTop reuses the instance when the target is already at the top; the new Intent is delivered through onNewIntent.
- singleTask has stronger task-level reuse and stack-clearing behavior; use it only when that navigation contract is intended.
- singleInstance and singleInstancePerTask have specialized isolation semantics and are not default choices for ordinary screens.

Do not use launchMode as a generic fix for duplicate screens. Start with the intended user journey and Back behavior. If an existing Activity receives a new Intent, update the navigation state in onNewIntent and avoid rendering stale data from the previous Intent.

Deep links and notification intents need explicit cold-entry and warm-entry behavior. Cold entry means no app process or task exists; warm entry means a task or process already exists. Define the destination, Back behavior, authentication gate, expired/deleted-resource behavior, and duplicate-tap behavior for both. An identifier in an Intent is not authorization: validate access against the authenticated session and backend policy. PendingIntent mutability and flags must follow the app's target SDK and security requirements.

## 6. Background execution is a contract decision

The useful interview question is not 'Which API runs code in the background?' It is 'What must happen, how soon, for how long, and what happens if the process disappears?'

| Requirement | Typical mechanism | Constraint |
|---|---|---|
| Work only while a screen is active | viewModelScope or lifecycle scope | Cancellation is expected when owner ends |
| Deferrable work that should eventually run | WorkManager | Execution is inexact; constraints and quotas apply |
| User-noticeable ongoing operation | Foreground service where policy permits | Must satisfy foreground-service type, notification, and platform policy |
| Short immediate operation | In-process coroutine or executor | Not durable across process death |
| Exact alarm-like timing | AlarmManager when policy permits | Restricted; not a general job scheduler |

WorkManager persists scheduling metadata and can reschedule eligible work, but it does not promise immediate execution at an exact wall-clock time. Workers must be idempotent because retries and process restarts can repeat attempts. In-memory worker fields do not survive a retry. For an upload, persist an upload record and enqueue work using a stable identifier. The server should support idempotency or resumable upload semantics. A unique WorkManager name alone does not provide end-to-end exactly-once execution.

## 7. Failure-oriented testing

Test each boundary independently; rotating the device is not a process-death test.

1. Recomposition: trigger state updates and verify correctness without relying on composable invocation counts.
2. Configuration recreation: recreate the Activity and verify ViewModel-owned state remains while views and Activity references are recreated.
3. Process recreation: background the app, terminate its process using a controlled test workflow, relaunch from Recents, and verify reconstruction from saved state plus durable storage.
4. Task behavior: launch the same deep link from cold and warm states; verify Back behavior and duplicate-entry handling.
5. Work interruption: stop the process during a worker, allow WorkManager to reschedule, and verify idempotency and durable progress.
6. Storage failure: simulate database errors, schema migration, unavailable network, expired authentication, and missing referenced entities.

Use behavioral assertions: the same order is not charged twice, a draft reappears after process recreation, a stale Activity is not retained, and a notification opens the intended destination with correct Back behavior.

## 8. Production failure patterns

| Symptom | Root cause | Better design |
|---|---|---|
| Draft disappears after process reclaim | Draft existed only in ViewModel or singleton | Persist the draft incrementally |
| Duplicate upload or payment after retry | In-memory 'already sent' flag | Durable operation ID plus server idempotency |
| Old Activity leaks after rotation | Retained object holds Activity or View | Keep ViewModel dependencies UI-independent |
| Notification opens duplicate screens | Cold/warm task behavior was not designed | Define and test navigation contracts |
| Screen shows stale data after recreation | Restoration trusts a saved object snapshot | Restore identifiers and reload repository source of truth |
| Background task silently stops | In-process coroutine used for durable work | Persistent scheduling and retry-safe worker |

## 9. Senior/Staff interview walkthrough

**Question: How would you design a screen that must survive process death?**

First clarify what 'survive' means. Separate presentation state from domain state. Put small reconstruction inputs—selected tab, search query, entity ID—in saved state. Load the domain object from Room or the backend through a repository. Persist user edits incrementally when losing them is unacceptable. Represent pending remote mutations in a durable outbox with a stable operation ID and server idempotency. Render loading, cached, pending, success, and failure states explicitly. Test Activity recreation and process recreation as separate scenarios.

**Follow-up: Why not save the entire screen model in SavedStateHandle?**

Saved state is for small reconstruction inputs, not large durable object graphs. It has size constraints, can duplicate database data, and can become stale relative to the server. Persist the entity in the appropriate store and save only the key needed to reload it.

**Follow-up: Can WorkManager guarantee exactly-once execution?**

No. Scheduling and retries provide resilient eventual execution under constraints, not distributed exactly-once semantics. The worker must tolerate duplicate attempts; the remote side needs idempotency or deduplication.

**Follow-up: Does onStop mean the process is about to die?**

No. It describes Activity visibility. The process may remain alive, or it may later be reclaimed without a final callback. Correctness-critical state must already be durable.

## 10. Practice exercise

Build an order-details flow with a deep link to an order ID, filter and selected tab, locally persisted editable note, retryable send operation, and notification that opens the same order. Demonstrate rotation, cold launch, warm launch, process recreation, offline editing, duplicate worker execution, and expired authentication. Explain which state is saved where and why.

## References

- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle)
- [Save UI states](https://developer.android.com/topic/libraries/architecture/saving-states)
- [Tasks and back stack](https://developer.android.com/guide/components/activities/tasks-and-back-stack)
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)