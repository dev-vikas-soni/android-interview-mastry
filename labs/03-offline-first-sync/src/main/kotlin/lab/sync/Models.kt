package lab.sync

enum class SyncState { SYNCED, PENDING, CONFLICT, FAILED }

data class Note(
    val id: String,
    val title: String,
    val revision: Long,
    val syncState: SyncState,
)

data class OutboxMutation(
    val idempotencyKey: String,
    val noteId: String,
    val title: String,
    val revision: Long,
    val createdAtMillis: Long,
    val attempts: Int,
)

sealed interface RemoteRenameResult {
    data object Applied : RemoteRenameResult
    data class Conflict(val serverTitle: String, val serverRevision: Long) : RemoteRenameResult
    data class RetryableFailure(val reason: String) : RemoteRenameResult
    data class PermanentFailure(val reason: String) : RemoteRenameResult
}

data class SyncSummary(
    val applied: Int = 0,
    val deferred: Int = 0,
    val conflicts: Int = 0,
    val failed: Int = 0,
)
