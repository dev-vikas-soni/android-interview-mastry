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
