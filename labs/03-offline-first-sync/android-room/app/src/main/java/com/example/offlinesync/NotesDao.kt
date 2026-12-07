package com.example.offlinesync

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class NotesDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) abstract suspend fun insertNote(note: NoteEntity)
    @Query("SELECT * FROM notes WHERE accountId = :account AND id = :id") abstract suspend fun note(account: String, id: String): NoteEntity?
    @Query("SELECT revision FROM notes WHERE accountId = :account AND id = :id") abstract suspend fun revision(account: String, id: String): Long?
    @Query("UPDATE notes SET title = :title, revision = :revision, syncState = 'PENDING' WHERE accountId = :account AND id = :id")
    abstract suspend fun updateLocalNote(account: String, id: String, title: String, revision: Long): Int
    @Insert(onConflict = OnConflictStrategy.ABORT) abstract suspend fun insertOutbox(mutation: OutboxEntity)

    @Query("""
        SELECT * FROM outbox p WHERE p.accountId = :account AND p.status = 'PENDING'
        AND NOT EXISTS (SELECT 1 FROM outbox b WHERE b.accountId = p.accountId AND b.noteId = p.noteId
        AND b.revision < p.revision AND b.status IN ('CONFLICT', 'FAILED'))
        ORDER BY createdAtMillis, noteId, revision
    """)
    abstract suspend fun pendingMutations(account: String): List<OutboxEntity>

    @Query("UPDATE outbox SET attempts = attempts + 1, lastError = :reason WHERE accountId = :account AND idempotencyKey = :key AND status = 'PENDING'")
    abstract suspend fun incrementAttempts(account: String, key: String, reason: String)
    @Query("DELETE FROM outbox WHERE accountId = :account AND idempotencyKey = :key")
    abstract suspend fun deleteMutation(account: String, key: String)
    @Query("SELECT COUNT(*) FROM outbox WHERE accountId = :account AND noteId = :note AND status = 'PENDING'")
    abstract suspend fun pendingCount(account: String, note: String): Int
    @Query("SELECT COUNT(*) FROM outbox WHERE accountId = :account AND noteId = :note AND status = 'CONFLICT'")
    abstract suspend fun conflictCount(account: String, note: String): Int
    @Query("SELECT COUNT(*) FROM outbox WHERE accountId = :account AND noteId = :note AND status = 'FAILED'")
    abstract suspend fun failedCount(account: String, note: String): Int
    @Query("UPDATE notes SET syncState = :state WHERE accountId = :account AND id = :note")
    abstract suspend fun setSyncState(account: String, note: String, state: String)
    @Query("UPDATE outbox SET status = 'CONFLICT', serverTitle = :title, serverRevision = :revision, lastError = 'Server revision conflict' WHERE accountId = :account AND idempotencyKey = :key")
    abstract suspend fun markConflictRow(account: String, key: String, title: String, revision: Long)
    @Query("UPDATE outbox SET status = 'FAILED', lastError = :reason WHERE accountId = :account AND idempotencyKey = :key")
    abstract suspend fun markFailedRow(account: String, key: String, reason: String)

    @Query("DELETE FROM outbox WHERE accountId = :account")
    abstract suspend fun deleteOutboxForAccount(account: String)

    @Query("DELETE FROM outbox WHERE accountId = :account AND noteId = :note")
    abstract suspend fun deleteOutboxForNote(account: String, note: String)

    @Query("SELECT * FROM outbox WHERE accountId = :account AND noteId = :note AND status = 'CONFLICT' ORDER BY revision DESC LIMIT 1")
    abstract suspend fun conflictMutation(account: String, note: String): OutboxEntity?

    @Query("UPDATE notes SET title = :title, revision = :revision, syncState = :state WHERE accountId = :account AND id = :note")
    abstract suspend fun setNoteSnapshot(account: String, note: String, title: String, revision: Long, state: String)
    @Query("DELETE FROM notes WHERE accountId = :account")
    abstract suspend fun deleteNotesForAccount(account: String)

    @Transaction
    open suspend fun deleteAccountData(account: String) {
        deleteOutboxForAccount(account)
        deleteNotesForAccount(account)
    }

    /** Server-wins policy. A host must obtain user confirmation before calling. */
    @Transaction
    open suspend fun resolveConflictUseServer(account: String, noteId: String) {
        val conflict = conflictMutation(account, noteId) ?: error("No conflict for $noteId")
        val serverTitle = conflict.serverTitle ?: error("Conflict has no server snapshot")
        val serverRevision = conflict.serverRevision ?: error("Conflict has no server revision")
        deleteOutboxForNote(account, noteId)
        setNoteSnapshot(account, noteId, serverTitle, serverRevision, "SYNCED")
    }

    /** Rebase the latest local title on the server revision using a fresh idempotency key. */
    @Transaction
    open suspend fun resolveConflictKeepLocal(
        account: String,
        noteId: String,
        nowMillis: Long,
    ): OutboxEntity {
        val conflict = conflictMutation(account, noteId) ?: error("No conflict for $noteId")
        val serverRevision = conflict.serverRevision ?: error("Conflict has no server revision")
        val local = note(account, noteId) ?: error("Note not found: $noteId")
        val rebasedRevision = serverRevision + 1
        deleteOutboxForNote(account, noteId)
        setNoteSnapshot(account, noteId, local.title, rebasedRevision, "PENDING")
        return OutboxEntity(
            accountId = account,
            idempotencyKey = java.util.UUID.randomUUID().toString(),
            noteId = noteId,
            title = local.title,
            revision = rebasedRevision,
            createdAtMillis = nowMillis,
        ).also { insertOutbox(it) }
    }
    @Transaction
    open suspend fun renameOffline(account: String, id: String, title: String, nowMillis: Long): OutboxEntity {
        require(account.isNotBlank() && title.isNotBlank())
        val next = (revision(account, id) ?: error("Note not found: $id")) + 1
        // Persist a fresh opaque key with this logical mutation; retries reuse the stored key.
        val key = java.util.UUID.randomUUID().toString()
        check(updateLocalNote(account, id, title, next) == 1)
        return OutboxEntity(account, key, id, title, next, nowMillis).also { insertOutbox(it) }
    }
    @Transaction
    open suspend fun acknowledge(account: String, key: String, note: String) {
        deleteMutation(account, key)
        val state = when {
            conflictCount(account, note) > 0 -> "CONFLICT"
            failedCount(account, note) > 0 -> "FAILED"
            pendingCount(account, note) > 0 -> "PENDING"
            else -> "SYNCED"
        }
        setSyncState(account, note, state)
    }
    @Transaction
    open suspend fun markConflict(account: String, key: String, note: String, title: String, revision: Long) {
        markConflictRow(account, key, title, revision); setSyncState(account, note, "CONFLICT")
    }
    @Transaction
    open suspend fun markFailed(account: String, key: String, note: String, reason: String) {
        markFailedRow(account, key, reason)
        val state = when {
            conflictCount(account, note) > 0 -> "CONFLICT"
            failedCount(account, note) > 0 -> "FAILED"
            pendingCount(account, note) > 0 -> "PENDING"
            else -> "FAILED"
        }
        setSyncState(account, note, state)
    }
}
