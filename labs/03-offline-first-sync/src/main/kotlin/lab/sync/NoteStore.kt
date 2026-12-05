package lab.sync

interface NoteStore {
    suspend fun create(noteId: String, title: String)
    suspend fun renameOffline(noteId: String, title: String, nowMillis: Long): OutboxMutation
    suspend fun note(noteId: String): Note?
    suspend fun pendingMutations(): List<OutboxMutation>
    suspend fun acknowledge(idempotencyKey: String)
    suspend fun incrementAttempts(idempotencyKey: String)
    suspend fun markConflict(idempotencyKey: String, serverTitle: String, serverRevision: Long)
    suspend fun markFailed(idempotencyKey: String, reason: String)
}
