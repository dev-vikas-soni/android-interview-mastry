# Background Work & Execution Limits

## 1. Choose by requirement, not by API familiarity

| Requirement | Starting point | Key caveat |
|---|---|---|
| Work only while screen is active | ViewModel/lifecycle coroutine | Cancellation is expected when owner ends |
| Deferrable work that should persist across process restarts | WorkManager | Scheduling is inexact and constraint-driven |
| Immediate, user-noticeable ongoing work | Foreground service where policy permits | Requires visible notification and current platform compliance |
| Short event callback | Appropriate component callback | Execution window is limited |
| Exact alarm/time-critical user feature | AlarmManager only when policy and use case justify it | Restricted access and battery impact |

WorkManager is not a generic replacement for every service, nor is a coroutine a durable job scheduler. First define the product contract: must work survive navigation, process death, reboot, app update, network loss, or user force-stop? Is exact timing required? Can the user cancel? Is the work visible and ongoing? The API choice follows those answers.

## 2. Decision flow

```mermaid
flowchart TD
    A[Background operation requested] --> B{Must survive process death?}
    B -->|No| C[Use lifecycle or app-owned coroutine scope]
    B -->|Yes| D{Deferrable and constraint-based?}
    D -->|Yes| E[WorkManager]
    D -->|No| F{Immediate and user-visible ongoing work?}
    F -->|Yes| G[Evaluate foreground service policy]
    F -->|No| H[Revisit product requirement and platform API]
```

## 3. Durable work design

A durable worker should be idempotent, checkpointable where useful, bounded by time/concurrency/resource budgets, observable, constraint-aware, and tolerant of app upgrades between scheduling and execution.

Do not assume a worker executes exactly at the requested time. WorkManager persists scheduling intent and coordinates execution subject to constraints and OS policy; actual start time is not a real-time guarantee. Workers can be stopped when constraints become unmet or execution limits apply. A worker should therefore tolerate interruption and be safe to run again.

Use unique work when product semantics require deduplication or replacement. Choose KEEP, REPLACE, APPEND, or related policies intentionally: they encode whether a new request should be ignored, supersede existing work, or follow it. Tags are useful for observation/cancellation grouping but are not a substitute for unique-work semantics.

## 4. Worker execution model

A Worker performs bounded synchronous work; CoroutineWorker offers a suspending doWork implementation; ListenableWorker supports callback/future-based integration. Select the abstraction that matches the library and cancellation model. Do not launch detached coroutines from doWork and return success before they finish—the scheduler can consider the work complete while side effects are still running.

InputData and output Data are deliberately small key-value payloads, not a database. Put large work state in durable storage and pass stable identifiers to the worker. Use constraints for network, charging, battery-not-low, storage-not-low, and device idle requirements when they materially improve user/device outcomes.

## 5. Retry and idempotency

Use exponential backoff with jitter for transient failures, but do not retry permanent errors indefinitely. For server mutations, use idempotency keys or stable operation IDs where the API supports them. Persist enough state to distinguish pending, in-flight, succeeded, and terminally failed operations.

A retry policy needs classification. HTTP 400 validation errors generally need user correction; 401 may require credential refresh; 429 and selected 5xx/network failures may be transient; a timeout after a write is ambiguous because the server may have committed it. Query by operation ID or retry with the same idempotency key. Never create a new logical payment/upload operation for each retry.

## 6. Foreground service trade-offs

Foreground services are for work noticeable to the user, not a way to bypass background restrictions. Check current foreground service types, permissions, start restrictions, notification requirements, and Play policy for the target SDK. Prefer platform-supported alternatives when work is deferrable.

A foreground service changes process importance and requires a user-visible notification, but it does not guarantee infinite runtime or immunity from all termination. Platform versions impose type-specific requirements and time limits. Design stop conditions, notification actions, cancellation, and recovery if the service is interrupted. Use a foreground service only when the work is genuinely immediate and user-perceptible.

## 7. Alarms and exact timing

AlarmManager is for time-based triggers, not general background execution. Inexact alarms are preferred for battery efficiency. Exact alarms are restricted and should be used only for qualifying user-facing features with the required permission/access on applicable Android versions. An alarm callback should hand off quickly to an appropriate execution mechanism rather than performing long work in a receiver.

## 8. Interview scenario

**A user starts a large upload and closes the screen. What do you choose?**

Clarify whether upload must continue after navigation, process death, reboot, or only while the app is visible. Define user feedback, cancellation, metered-network behavior, retry, resumability, and duplicate prevention. For deferrable persistent transfer, WorkManager may fit. For an immediate user-visible session, evaluate the applicable foreground-service contract. Persist upload session metadata and make server operations resumable/idempotent.

## 9. Production failure modes

- Worker reports success after launching detached work: scheduler loses ownership of the real operation.
- Retry creates duplicate server mutations: missing idempotency key or stable operation identity.
- Work runs too often: no unique-work policy or poorly scoped periodic schedule.
- Work never runs: unmet constraints, force-stop, platform policy, or incorrect assumptions about exact timing.
- Worker crashes after server success but before local commit: reconciliation must query server state.
- Foreground service rejected: missing type/permission or background-start restriction.
- Large payload passed in Data: use a database/file and pass an identifier.

## 10. Senior/Staff scenario

Design an upload subsystem used by several product features. Separate upload session persistence, scheduler orchestration, transport, retry classification, and UI observation. Define concurrency limits, per-account fairness, metered-network policy, resumability, server idempotency, cancellation semantics, and telemetry. Explain why a single WorkManager request per chunk may be excessive, and how you would migrate existing uploads without duplicating active transfers.

## 11. Practice lab

Implement a resumable upload simulation backed by Room and WorkManager. Add network constraints, unique work, progress persistence, cancellation, bounded retry, and reconciliation after a simulated crash between server acknowledgement and local database update. Test process death and constraint changes. Record why the selected policy is correct for each test.

## References
- [Background tasks overview](https://developer.android.com/develop/background-work/background-tasks)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Foreground services](https://developer.android.com/develop/background-work/services/foreground-services)
