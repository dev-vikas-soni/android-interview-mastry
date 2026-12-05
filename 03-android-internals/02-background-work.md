# Background Work & Execution Limits

## 1. Choose by requirement, not by API familiarity

| Requirement | Starting point | Key caveat |
|---|---|---|
| Work only while screen is active | ViewModel/lifecycle coroutine | Cancellation is expected when owner ends |
| Deferrable work that should persist across process restarts | WorkManager | Scheduling is inexact and constraint-driven |
| Immediate, user-noticeable ongoing work | Foreground service where policy permits | Requires visible notification and current platform compliance |
| Short event callback | Appropriate component callback | Execution window is limited |
| Exact alarm/time-critical user feature | AlarmManager only when policy and use case justify it | Restricted access and battery impact |

WorkManager is not a generic replacement for every service, nor is a coroutine a durable job scheduler.

## 2. Decision flow

~~~mermaid
flowchart TD
    A[Background operation requested] --> B{Must survive process death?}
    B -->|No| C[Use lifecycle or app-owned coroutine scope]
    B -->|Yes| D{Deferrable and constraint-based?}
    D -->|Yes| E[WorkManager]
    D -->|No| F{Immediate and user-visible ongoing work?}
    F -->|Yes| G[Evaluate foreground service policy]
    F -->|No| H[Revisit product requirement and platform API]
~~~

## 3. Durable work design

A durable worker should be idempotent, checkpointable where useful, bounded by time/concurrency/resource budgets, observable, constraint-aware, and tolerant of app upgrades between scheduling and execution.

Do not assume a worker executes exactly at the requested time. Design for retries, delays, and interruption.

## 4. Retry and idempotency

Use exponential backoff with jitter for transient failures, but do not retry permanent errors indefinitely. For server mutations, use idempotency keys or stable operation IDs where the API supports them. Persist enough state to distinguish pending, in-flight, succeeded, and terminally failed operations.

## 5. Foreground service trade-offs

Foreground services are for work noticeable to the user, not a way to bypass background restrictions. Check current foreground service types, permissions, start restrictions, notification requirements, and Play policy for the target SDK. Prefer platform-supported alternatives when work is deferrable.

## 6. Interview scenario

**A user starts a large upload and closes the screen. What do you choose?**

Clarify whether upload must continue after navigation, process death, reboot, or only while the app is visible. Define user feedback, cancellation, metered-network behavior, retry, resumability, and duplicate prevention. For deferrable persistent transfer, WorkManager may fit. For an immediate user-visible session, evaluate the applicable foreground-service contract. Persist upload session metadata and make server operations resumable/idempotent.

## References
- [Background tasks overview](https://developer.android.com/develop/background-work/background-tasks)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Foreground services](https://developer.android.com/develop/background-work/services/foreground-services)
