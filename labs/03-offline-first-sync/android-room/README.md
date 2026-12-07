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
- Conflicts preserve the server snapshot on the outbox row and block later revisions. The DAO exposes two explicit policies: accept server (discard queued local revisions) or keep local (rebase the latest local title on the server revision with a new idempotency key). `showConflictResolutionDialog` presents both snapshots and asks the user to choose; the host handles the callback in a coroutine and observes Room for the resulting state. This is a reusable confirmation component, not a complete product conflict screen.
- Sign-out integration is explicit: revoke the account session, cancel and await that account's unique work, then either retain local rows for re-authentication or delete only that account's notes/outbox. Cancellation cannot undo an already-accepted server write; backend revocation and idempotency remain mandatory.
- Room's single-process invalidation/transaction model is assumed. If multiple app processes access the database, define process ownership and use a single designated sync process or explicit cross-process coordination.

## Host integration

Implement `NotesSyncDependencies` in the Application, provide an authenticated `NotesRemote` per account, and call `NotesSyncScheduler.enqueueDrain(context, accountId)` after a successful local transaction. Never store auth tokens in WorkManager input data.

## Implemented validation and remaining host-owned work

- Room schema version 2 adds `lastEditedAtMillis` with a defaulted 1-to-2 migration; the generated v2 snapshot is checked in at `app/schemas/com.example.offlinesync.NotesDatabase/2.json`, and instrumentation creates the legacy v1 database, opens it through Room migration, and verifies existing rows survive.
- WorkManager TestDriver coverage checks account-specific input, connected-network constraints, worker start after constraints are satisfied, and cancellation isolation (signing out Account A does not cancel Account B's queue).
- DAO tests cover transaction visibility, account isolation/deletion, stable idempotency-key reuse across retry, conflict blocking, server-wins resolution, local rebase, retry-budget exhaustion, FIFO blocking after a retryable failure, and coroutine cancellation without consuming retry budget.
- `NotesDatabaseDurabilityTest` writes a pending mutation, increments retry metadata, closes the on-disk Room database, reopens it, and verifies the note, outbox row, retry count/error, and original idempotency key survive.
- `NotesProcessDeathDurabilityTest` binds to a debug-only service in a separate Android process. That process commits a note + outbox mutation, closes Room, acknowledges the test, and kills itself. The test waits for Binder death, then opens the same database in the test process and verifies the mutation and idempotency key survived actual writer-process death. This validates process death after a committed transaction; it does not simulate sudden device power loss or a kill during an uncommitted transaction.
- The sign-out helper exposes retain-versus-delete policy and awaits account-scoped work cancellation after session revocation. Instrumentation verifies that a failed revocation still cancels only that account's work while retaining local data, and that successful delete policy removes only the selected account's rows.
- A host app still must supply a real authenticated backend, prove atomic idempotency-key enforcement and revision preconditions with server contract tests, choose retention/deletion policy, add a user-facing conflict confirmation UI, and instrument network/worker outcomes. The included fake-remote test verifies client key reuse only; it cannot prove server-side exactly-once effects.
- Device/network fault tests and multi-process coordination remain host/fleet-specific. A workflow failure before emulator boot is not evidence that assertions failed.

Host sign-out integration example:

```kotlin
NotesAccountSignOut.apply(
    context = context,
    database = dependencies.notesDatabase,
    accountId = accountId,
    dataPolicy = SignOutDataPolicy.DELETE_LOCAL_DATA,
) { account ->
    authRepository.revokeSession(account)
}
```

Use `RETAIN_FOR_REAUTHENTICATION` only when the product explicitly permits local retention and the data is protected appropriately. The host should also clear account-specific in-memory caches and credentials; this helper owns only the Room rows and WorkManager queue shown in this lab.

## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
