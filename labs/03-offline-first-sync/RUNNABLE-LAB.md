# Run the durable offline-sync lab

## Requirements

- JDK 17
- Gradle 8.13
- Network access on first build to resolve Maven Central dependencies

From this directory:

~~~bash
gradle test --no-daemon
~~~

The repository's offline-sync GitHub Actions workflow runs this same JVM test task. The separate `android-room/` project has its own emulator-backed instrumentation workflow; passing this SQLite/JDBC lab does not validate the Room adapter or WorkManager scheduling.

## What is executable

This Kotlin/JVM project uses SQLite through JDBC to demonstrate a durable local mutation outbox:

1. A local note update and outbox insert happen in one database transaction.
2. Every mutation receives a stable idempotency key derived from note ID and local revision.
3. Pending work survives creation of a new store instance (simulated process restart).
4. A sync engine serializes work in-process and preserves FIFO order by stopping at the first non-applied mutation.
5. Retryable failures increment a persisted attempt count and become terminal after a configurable retry budget.
6. Conflicts preserve the local edit and store the conflict state rather than silently overwriting user data.
7. A simulated crash after remote commit but before local acknowledgement proves the same idempotency key is retried and the remote side effect occurs once.

## Critical distributed-systems boundary

The client cannot guarantee exactly-once effects by itself. The remote service must atomically persist and deduplicate idempotency keys with the mutation result. If the server forgets keys too early or performs the side effect outside its deduplication transaction, duplicate effects remain possible.

The SQLite implementation is a portable executable model of the transaction boundary. Android production code should implement the same interface using Room @Transaction and use WorkManager with network constraints, backoff, and unique work. Do not put blocking JDBC on Android's main thread.

## Failure and conflict policy

- Retryable transport failure: increment attempts; stop this drain to preserve FIFO; retry later under scheduler backoff.
- Retry budget exhausted: mark mutation FAILED for explicit user/operator recovery.
- Conflict: preserve local value and mark CONFLICT with server snapshot metadata; stop the drain so later revisions do not overtake it.
- Permanent failure: mark FAILED and stop the drain.
- Remote success + local crash: replay identical idempotency key; server must return the prior result without repeating the effect.

## Production follow-up

Add per-account outbox partitioning, mutation coalescing rules, server-side idempotency retention contract, conflict resolution UI, observability, jittered scheduling, WorkManager unique work, database migration tests, and multi-process coordination if the app can sync from more than one process.
