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
) {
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
                    store.incrementAttempts(mutation.idempotencyKey)
                    summary = summary.copy(deferred = summary.deferred + 1)
                    // Preserve ordering for mutations to this and later notes; retry on next scheduled run.
                    break
                }
                is RemoteRenameResult.Conflict -> {
                    store.markConflict(
                        mutation.idempotencyKey,
                        result.serverTitle,
                        result.serverRevision,
                    )
                    summary = summary.copy(conflicts = summary.conflicts + 1)
                }
                is RemoteRenameResult.PermanentFailure -> {
                    store.markFailed(mutation.idempotencyKey, result.reason)
                    summary = summary.copy(failed = summary.failed + 1)
                }
            }
        }
        summary
    }
}
