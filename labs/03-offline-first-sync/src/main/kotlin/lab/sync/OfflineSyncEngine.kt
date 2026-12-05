package lab.sync

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

fun interface NotesRemote {
    suspend fun rename(
        noteId: String,
        title: String,
        idempotencyKey: String,
        localRevision: Long,
    ): RemoteRenameResult
}

/**
 * Serializes sync attempts in this process. The backend must persistently deduplicate
 * the idempotency key; client-side serialization alone cannot provide exactly-once effects.
 */
class OfflineSyncEngine(
    private val store: NoteStore,
    private val remote: NotesRemote,
    private val maxAttempts: Int = 8,
) {
    init { require(maxAttempts > 0) }
    private val mutex = Mutex()

    suspend fun syncPending(): SyncSummary = mutex.withLock {
        var summary = SyncSummary()
        for (mutation in store.pendingMutations()) {
            when (
                val result = remote.rename(
                    mutation.noteId,
                    mutation.title,
                    mutation.idempotencyKey,
                    mutation.revision,
                )
            ) {
                RemoteRenameResult.Applied -> {
                    store.acknowledge(mutation.idempotencyKey)
                    summary = summary.copy(applied = summary.applied + 1)
                }
                is RemoteRenameResult.RetryableFailure -> {
                    if (mutation.attempts + 1 >= maxAttempts) {
                        store.markFailed(mutation.idempotencyKey, "Retry budget exhausted: ${result.reason}")
                        summary = summary.copy(failed = summary.failed + 1)
                    } else {
                        store.incrementAttempts(mutation.idempotencyKey)
                        summary = summary.copy(deferred = summary.deferred + 1)
                    }
                    // Stop at the first non-applied item to preserve FIFO ordering.
                    break
                }
                is RemoteRenameResult.Conflict -> {
                    store.markConflict(
                        mutation.idempotencyKey,
                        result.serverTitle,
                        result.serverRevision,
                    )
                    summary = summary.copy(conflicts = summary.conflicts + 1)
                    break
                }
                is RemoteRenameResult.PermanentFailure -> {
                    store.markFailed(mutation.idempotencyKey, result.reason)
                    summary = summary.copy(failed = summary.failed + 1)
                    break
                }
            }
        }
        summary
    }
}
