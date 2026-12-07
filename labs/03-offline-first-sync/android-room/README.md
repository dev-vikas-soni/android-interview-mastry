# Android Room + WorkManager offline outbox

This Android integration ports the SQLite lab's durable mutation/outbox contract to Room and WorkManager.

## Run

Requirements: JDK 17, Android SDK 35, Gradle 8.13.

```bash
gradle :app:testDebugUnitTest --no-daemon
gradle :app:connectedDebugAndroidTest --no-daemon
```

## Guarantees and boundaries

- The local note revision and its outbox mutation are written in one Room transaction.
- Each mutation receives a fresh opaque idempotency key that is persisted in the outbox and reused across worker retries. The remote API **must** enforce idempotency atomically with its mutation; client retries alone cannot provide exactly-once effects.
- One unique work chain serializes one-time drains per account. Account ID is part of every local key/query and worker input; the host must only enqueue after authentication and must clear/account-retain data according to its privacy policy on sign-out.
- Retryable failures preserve FIFO and use WorkManager exponential backoff. The finite mutation attempt budget marks a mutation FAILED; operator/user resolution is required before later revisions proceed.
- Conflicts preserve server state on the outbox row and block later revisions. Add a product-specific conflict resolution UI before shipping.
- Room's single-process invalidation/transaction model is assumed. If multiple app processes access the database, define process ownership and use a single designated sync process or explicit cross-process coordination.

## Host integration

Implement `NotesSyncDependencies` in the Application, provide an authenticated `NotesRemote` per account, and call `NotesSyncScheduler.enqueueDrain(context, accountId)` after a successful local transaction. Never store auth tokens in WorkManager input data.

## Remaining production work

Add a real backend contract, sign-out retention/deletion policy, conflict resolution UI, schema export/migration tests, WorkManager TestDriver tests, telemetry, and device/network fault tests. The included instrumentation tests cover Room transaction visibility and account isolation; they do not validate backend idempotency. A workflow failure before emulator boot is not evidence that these assertions failed.


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
