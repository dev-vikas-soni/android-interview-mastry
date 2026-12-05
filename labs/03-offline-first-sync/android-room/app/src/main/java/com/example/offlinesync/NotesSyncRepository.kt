package com.example.offlinesync

import kotlinx.coroutines.CancellationException

data class SyncDrainResult(val applied: Int = 0, val deferred: Int = 0, val conflicts: Int = 0, val failed: Int = 0)

class NotesSyncRepository(private val dao: NotesDao, private val remote: NotesRemote, private val maxAttempts: Int = 8) {
    init { require(maxAttempts > 0) }
    suspend fun drain(accountId: String): SyncDrainResult {
        var result = SyncDrainResult()
        for (mutation in dao.pendingMutations(accountId)) {
            val response = try {
                remote.rename(mutation)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                RemoteRenameResult.Retryable(failure.message ?: failure::class.simpleName.orEmpty())
            }
            when (response) {
                RemoteRenameResult.Applied -> {
                    dao.acknowledge(accountId, mutation.idempotencyKey, mutation.noteId)
                    result = result.copy(applied = result.applied + 1)
                }
                is RemoteRenameResult.Retryable -> {
                    if (mutation.attempts + 1 >= maxAttempts) {
                        dao.markFailed(accountId, mutation.idempotencyKey, mutation.noteId, "Retry budget exhausted: ${response.reason}")
                        result = result.copy(failed = result.failed + 1)
                    } else {
                        dao.incrementAttempts(accountId, mutation.idempotencyKey, response.reason)
                        result = result.copy(deferred = result.deferred + 1)
                    }
                    break
                }
                is RemoteRenameResult.Conflict -> {
                    dao.markConflict(accountId, mutation.idempotencyKey, mutation.noteId, response.serverTitle, response.serverRevision)
                    result = result.copy(conflicts = result.conflicts + 1)
                    break
                }
                is RemoteRenameResult.PermanentFailure -> {
                    dao.markFailed(accountId, mutation.idempotencyKey, mutation.noteId, response.reason)
                    result = result.copy(failed = result.failed + 1)
                    break
                }
            }
        }
        return result
    }
}
