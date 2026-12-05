package com.example.offlinesync

sealed interface RemoteRenameResult {
    data object Applied : RemoteRenameResult
    data class Retryable(val reason: String) : RemoteRenameResult
    data class Conflict(val serverTitle: String, val serverRevision: Long) : RemoteRenameResult
    data class PermanentFailure(val reason: String) : RemoteRenameResult
}
fun interface NotesRemote { suspend fun rename(mutation: OutboxEntity): RemoteRenameResult }
interface NotesSyncDependencies {
    val notesDatabase: NotesDatabase
    fun remoteFor(accountId: String): NotesRemote
}
