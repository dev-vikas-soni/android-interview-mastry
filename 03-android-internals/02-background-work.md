# Android Background Work & Execution Limits

## 1. Choose by product requirement

| Requirement | Starting point | Caveat |
|---|---|---|
| Work only while screen is active | Lifecycle/ViewModel coroutine | Expected cancellation |
| Deferrable work survives process restart | WorkManager | Inexact, constraint-driven |
| Immediate user-visible ongoing work | Foreground service when policy permits | Notification and platform restrictions |
| Short component callback | Component-specific API | Limited execution window |
| Exact user-facing alarm | AlarmManager when justified | Special access/battery constraints |

WorkManager is not a generic replacement for every service; a coroutine is not a durable scheduler. Clarify whether work must survive navigation, process death, reboot, app update, network loss, force-stop, and account change. Ask whether exact timing is required and whether the user sees ongoing progress.

## 2. Decision flow

```mermaid
flowchart TD
 A[Background operation] --> B{Must survive process death?}
 B -->|No| C[Lifecycle or app-owned coroutine]
 B -->|Yes| D{Deferrable and constraint based?}
 D -->|Yes| E[WorkManager]
 D -->|No| F{Immediate and user-visible ongoing?}
 F -->|Yes| G[Evaluate foreground service policy]
 F -->|No| H[Revisit requirement and platform API]
```

## 3. Durable worker design

A durable worker should be idempotent, checkpointable where useful, bounded by time/concurrency/resource budgets, observable, constraint-aware, and tolerant of app upgrades. Persist operation identity and state before scheduling if losing the request would violate product semantics.

WorkManager may run work more than once under retry/recovery conditions. Use unique work policies intentionally and make remote writes idempotent. Worker input data is for small serializable values, not large payloads or secrets; store durable references in a database.

## 4. Constraints, retries, and backoff

Use network, charging, battery/storage constraints only when they match user/product needs. Retry transient errors with backoff; do not retry permanent validation or authorization failures indefinitely. Respect server Retry-After where appropriate. Avoid synchronized retry storms by adding jitter at the application/network layer where needed.

## 5. Foreground services

Foreground services are for ongoing work noticeable to the user and are subject to type declarations, permissions, start restrictions, notification requirements, and evolving platform policy. They are not a workaround for arbitrary background execution. Validate current target SDK requirements and service type for the exact use case.

## 6. Cancellation and account changes

Define what cancellation means: stop local worker, abort remote operation, preserve resumable state, or mark failed. Bind queued operations to account/tenant identity. On logout or account switch, pause/reject work and isolate data according to policy. Never let a worker send account A's payload using account B's refreshed credentials.

## 7. Observability

Track enqueue-to-start delay, execution duration, retry count, terminal failures, constraints preventing execution, queue depth/age, and user-visible completion. Avoid logging sensitive input. Provide support correlation IDs for durable operations.

## 8. Interview questions and answer signals

- **WorkManager vs coroutine?** Durable deferrable work vs owner-bound in-memory work.
- **Can Worker run more than once?** Design for retry/re-execution and idempotency.
- **When foreground service?** Ongoing user-visible work meeting current platform policy.
- **Why unique work?** Coordinate duplicate scheduling, but choose replace/keep/append semantics carefully.
- **How handle logout?** Account-bound operation state and credential/data isolation.

## 9. Practice lab

Implement a resumable upload with WorkManager, constraints, progress persistence, retries, cancellation, and idempotency. Simulate process death, network loss, app update, account switch, and server success followed by client crash.

## References
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Background tasks overview](https://developer.android.com/develop/background-work/background-tasks)
- [Foreground services](https://developer.android.com/develop/background-work/services/foreground-services)

## 10. Senior interview answers and platform guardrails

### “Should I use WorkManager for every operation that must finish?”

No. I start with the user-visible execution contract. WorkManager is for persistent, deferrable work that should be scheduled under constraints; it is not an exact-time scheduler and execution time is not guaranteed. An in-memory coroutine is appropriate when cancellation with its owner is correct. A foreground service is appropriate only for qualifying ongoing, user-noticeable work under current platform policy. Exact alarms and specialized APIs have narrower use cases and access requirements. I clarify reboot, force-stop, app standby, battery restrictions, timing, and user visibility before choosing.

### “Can WorkManager guarantee exactly-once delivery?”

No. Work may be retried or rescheduled, and a process can die after the server commits but before the worker records success. I design at-least-once execution with an idempotent server operation key, persist the operation before enqueueing, and make local state transitions transactional. Unique work controls scheduling collisions; it does not make a remote side effect exactly once. The server must enforce deduplication for the operation identity.

### “How do you handle cancellation of an upload?”

I define cancellation semantics explicitly. Stopping a Worker does not necessarily undo bytes already accepted by the server. I persist the upload session and state, attempt a best-effort remote abort if the protocol supports it, and record whether the operation is cancelled locally, remotely aborted, or resumable. The UI must not claim the server-side object was deleted unless the backend confirms it.

### “How do you prevent a queued operation from crossing accounts?”

Every durable operation stores the account/tenant identity and a stable operation ID. Before execution, the worker verifies that the intended account is still valid and obtains credentials for that same identity; it must never silently use whichever account happens to be active. On logout, policy decides whether to cancel, retain encrypted pending work for the same account, or delete it. Tests should switch accounts between enqueue and execution.

### “What does unique work actually guarantee?”

It provides coordination around WorkManager's named work chains and a selected ExistingWorkPolicy such as KEEP, REPLACE, APPEND, or APPEND_OR_REPLACE. Those policies have different semantics and affect only WorkManager scheduling. They do not deduplicate requests already accepted by a backend or guarantee one execution across every external side effect.

### Platform caveats

- WorkManager is not guaranteed to run immediately; constraints, quotas, system health and scheduling policy affect timing.
- Force-stop places an app in a stopped state; do not promise that scheduled work will execute while the package remains force-stopped.
- Foreground-service start restrictions, service types, permissions and notification behavior vary by Android release and target SDK. Verify current requirements for the exact service use case.
- Worker input Data is size-limited and intended for small values. Store large payloads in durable storage and pass identifiers/URIs.
- Retry only transient failures. Return failure for permanent errors only when retry is not appropriate; use backoff and server guidance to avoid retry storms.
## 11. WorkManager execution model and worker boundaries

WorkManager persists a work specification and schedules execution through platform schedulers appropriate to the device/API level. It coordinates constraints, retries, chaining and state; it is not a real-time scheduler and does not promise a precise execution deadline. A Worker instance is not a durable object: WorkManager may instantiate a new worker when executing or retrying. Put durable progress in a database or remote upload session, not worker fields.

Choose the worker type to match execution needs:

- `Worker`: synchronous work within the worker's execution call.
- `CoroutineWorker`: suspending Kotlin work; cancellation is signalled through coroutine cancellation.
- `ListenableWorker`: callback/future-based integration with explicit completion and cancellation handling.

Do not block a worker thread waiting on a coroutine or future. Do not assume a worker instance will receive a final cleanup callback after process death. Use try/finally for in-process resource cleanup and durable state for recovery.

## 12. Unique work is a scheduling policy, not remote deduplication

- KEEP avoids enqueuing a new chain when unfinished work with that unique name already exists.
- REPLACE cancels/replaces unfinished work with the new request.
- APPEND adds work after existing work; failure/cancellation propagation matters.
- APPEND_OR_REPLACE appends while avoiding a failed/cancelled predecessor blocking the new chain.

Verify exact semantics against the WorkManager version in use. Unique names should include the intended account/operation scope. None of these policies makes a backend write exactly once; use server-side idempotency keys.

## 13. Foreground service versus expedited work

Expedited WorkManager work is intended for important, time-sensitive work that should be scheduled promptly, subject to quota and fallback/out-of-quota policy. It is not equivalent to a foreground service and does not imply an indefinite user-visible operation. A foreground service is for qualifying ongoing user-noticeable work and must satisfy current start restrictions, service-type declarations, permissions and notification requirements. Select based on the actual user contract and current target SDK/platform rules, not merely a desire to avoid scheduling delay.

## 14. Worker cancellation and cooperative dependencies

When WorkManager stops a worker, the worker should stop promptly and release local resources. CoroutineWorker cancellation is cooperative; blocking calls may not stop unless the client library exposes cancellation/interruption. Bridge cancellation to the underlying request when possible. If a remote operation may already have committed, record an unknown/reconciliation state rather than claiming rollback. Test cancellation while queued, while waiting on I/O, during upload, and after remote commit but before local success persistence.


## 15. Platform behavior traps: force-stop, reboot, expedited work and FGS types

### Force-stop is different from process death

A process kill or ordinary process recreation does not mean the user force-stopped the package. Force-stop places the package in a stopped state; scheduled work, alarms and component delivery must not be treated as a reliable way to relaunch it. WorkManager work can resume only after the package is explicitly launched again and platform scheduling permits it. Test force-stop separately from swipe-away/task removal and process kill.

### Reboot and app update

WorkManager persists its scheduling state and normally reschedules eligible work across reboot/app update through its platform integration. That does not mean every worker runs immediately after reboot: constraints, quotas, app state and scheduler policy still apply. Verify the exact dependency/version and do not build correctness around a precise restart time.

### Expedited work is quota-limited

Expedited WorkManager work is intended for short, important work that should run promptly, not arbitrary long uploads. It is subject to quota and out-of-quota policy. Choose whether to fall back to ordinary work or fail/replace the request; do not silently assume expedited execution is unlimited.

### Foreground services require a declared purpose

Foreground services are subject to start restrictions, notification requirements, service-type declarations and type-specific permissions/eligibility that vary by OS and target SDK. A location, media playback, data sync or health use case must use the correct declared type and satisfy the current policy. A foreground service is not a general-purpose keep-alive mechanism and does not guarantee process immortality.

### Exact alarms are a separate contract

Use AlarmManager only when the product truly requires user-visible exact timing and the app qualifies for the relevant access. Exact alarm access and behavior are platform/version-sensitive. WorkManager is deferrable scheduling; it is not a substitute for an exact alarm.

## 16. Test the platform transition, not only Worker code

For a durable upload, include separate tests for:
- Process kill while the worker is running.
- Task removal/swipe-away.
- Package force-stop, followed by explicit relaunch.
- Device reboot with eligible and ineligible constraints.
- App update while work is enqueued.
- Network loss after server commit but before local acknowledgement.
- Expedited quota exhaustion and the configured fallback.
- Foreground-service start denied by platform policy.

Use WorkManager TestDriver for deterministic constraint tests, but retain at least one emulator/device integration path because TestDriver does not reproduce all OS scheduler and background restriction behavior.

## Senior follow-up

If an interviewer says “WorkManager guarantees the upload continues even after force-stop,” correct the premise. WorkManager provides persistent scheduling for eligible work across normal process death and reboot, but force-stop is a user/system stop boundary. The product must show pending state and resume/reconcile after the user relaunches the app; it must not promise background execution while the package remains force-stopped.

See also [components and Intent routing](14-components-intents-and-manifest.md) for receiver/service entry-point rules and [storage engineering](10-storage-room-files-and-backup.md) for durable outbox state.


## 17. Android 12–16 execution changes

The platform contract has continued to evolve. Do not answer a background-work interview question using only the WorkManager-versus-Service distinction.

- Android 12 / target 31+: background foreground-service starts are restricted and can throw `ForegroundServiceStartNotAllowedException`.
- Android 13: handle the `POST_NOTIFICATIONS` runtime permission. Denial does not by itself remove the FGS notification requirement; notification visibility and Task Manager behavior differ.
- Android 14 / target 34+: declare the appropriate foreground-service type and type-specific permission, and satisfy any runtime prerequisites. Android 14 also introduced JobScheduler user-initiated data transfer jobs (UIDT).
- Android 15 / target 35+: `dataSync` and `mediaProcessing` foreground services have a shared six-hour-per-type allowance in a 24-hour period while the app is backgrounded. Implement `Service.onTimeout()` and stop promptly.
- Android 16: jobs running alongside an FGS still consume job runtime quota. A long user-started data transfer should be evaluated for UIDT rather than wrapping a WorkManager job in an FGS to evade quota.

UIDT is for an explicit user-started transfer with progress notification; it is not for automatic sync. It requires JobScheduler, a JobService, `RUN_USER_INITIATED_JOBS`, a required network, and a notification. Persist transfer checkpoints because the user can stop the job from system UI and the process may be terminated without a cleanup callback.

See [Android 12–16 background execution platform matrix](15-background-execution-android-12-to-16.md) for the API-level matrix, scheduling example, upload case study, and test plan.


## Related platform-depth chapters

[Android 12–16 execution changes](15-background-execution-android-12-to-16.md) expands the version-specific limits; [networking and HTTP](09-networking-and-http.md) covers retry/idempotency boundaries; [storage engineering](10-storage-room-files-and-backup.md) covers durable operation state.
