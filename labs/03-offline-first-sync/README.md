# Lab 03 — Offline-first repository and synchronization

## Objective

Implement a local-source-of-truth repository. Reads observe local persistence; writes update local state optimistically and synchronize with a remote service using explicit retry and conflict rules.

## Contract

```kotlin
interface NotesRepository {
    fun observeNotes(): Flow<List<Note>>
    suspend fun rename(id: String, title: String)
    suspend fun synchronize()
}

data class Note(
    val id: String,
    val title: String,
    val localRevision: Long,
    val syncState: SyncState,
)

enum class SyncState { PENDING, SYNCED, CONFLICT }
```

## Design tasks

- Local database is the read source of truth.
- Persist a mutation/outbox record in the same transaction as the local edit.
- Give each mutation a stable idempotency key.
- Make remote acknowledgement update local sync metadata transactionally.
- Define conflict policy explicitly (server-wins, client-wins, field merge, or user resolution); do not silently imply last-write-wins is universally correct.
- Use bounded retry with backoff and jitter; distinguish retryable transport failures from permanent validation/auth failures.
- Ensure synchronization is safe to run more than once and after process death.

## Acceptance tests

- Offline rename is immediately visible from the local Flow.
- Restarting the repository retains pending work.
- Replaying the same outbox mutation does not create duplicate remote effects when the server honors idempotency keys.
- A crash between remote success and local acknowledgement is recoverable.
- Permanent failures are surfaced and do not retry forever.
- Conflicts follow the documented policy and preserve enough metadata for resolution.

## Runnable project

This lab now includes a Kotlin/JVM SQLite implementation of a durable mutation outbox, an idempotent sync engine, bounded retry attempts, conflict preservation, and tests for restart persistence and the remote-success/local-ack crash window. See [RUNNABLE-LAB.md](RUNNABLE-LAB.md). CI executes the SQLite/JVM tests; the separate Room + WorkManager Android adapter has its own emulator instrumentation workflow and validation status. The project is a portable model; Android production integration should use Room transactions and WorkManager.

## Interview probes

1. Why is the database the source of truth rather than a network-first repository?
2. What is the transactional boundary between entity update and outbox insertion?
3. Can exactly-once delivery be guaranteed across a client/server boundary? Explain practical idempotency.
4. How do you handle account switching and stale queued mutations?
5. What metrics distinguish a temporary offline population from a stuck sync pipeline?


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
