package lab.sync

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager

/**
 * Durable JDBC reference store. Android production code should use Room transactions
 * for the same note-update + outbox-insert atomic boundary.
 */
class SqliteNoteStore(
    private val jdbcUrl: String,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : NoteStore {
    init {
        openConnection().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS notes (
                        id TEXT PRIMARY KEY,
                        title TEXT NOT NULL,
                        revision INTEGER NOT NULL,
                        sync_state TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS outbox (
                        idempotency_key TEXT PRIMARY KEY,
                        note_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        revision INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        attempts INTEGER NOT NULL DEFAULT 0,
                        status TEXT NOT NULL DEFAULT 'PENDING',
                        server_title TEXT,
                        server_revision INTEGER,
                        error TEXT,
                        FOREIGN KEY(note_id) REFERENCES notes(id)
                    )
                    """.trimIndent()
                )
                statement.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS index_outbox_status_created ON outbox(status, created_at)"
                )
            }
        }
    }

    override suspend fun create(noteId: String, title: String): Unit = withContext(ioDispatcher) {
        openConnection().use { connection ->
            connection.prepareStatement(
                "INSERT INTO notes(id, title, revision, sync_state) VALUES(?, ?, 0, 'SYNCED')"
            ).use {
                it.setString(1, noteId)
                it.setString(2, title)
                it.executeUpdate()
            }
            Unit
        }
    }

    override suspend fun renameOffline(
        noteId: String,
        title: String,
        nowMillis: Long,
    ): OutboxMutation = withContext(ioDispatcher) {
        require(title.isNotBlank())
        openConnection().use { connection ->
            connection.autoCommit = false
            try {
                val oldRevision = connection.prepareStatement(
                    "SELECT revision FROM notes WHERE id = ?"
                ).use {
                    it.setString(1, noteId)
                    it.executeQuery().use { rows ->
                        check(rows.next()) { "Note not found: $noteId" }
                        rows.getLong("revision")
                    }
                }
                val newRevision = oldRevision + 1
                val key = "$noteId:$newRevision"
                connection.prepareStatement(
                    "UPDATE notes SET title = ?, revision = ?, sync_state = 'PENDING' WHERE id = ?"
                ).use {
                    it.setString(1, title)
                    it.setLong(2, newRevision)
                    it.setString(3, noteId)
                    check(it.executeUpdate() == 1)
                }
                connection.prepareStatement(
                    """
                    INSERT INTO outbox(idempotency_key, note_id, title, revision, created_at)
                    VALUES(?, ?, ?, ?, ?)
                    """.trimIndent()
                ).use {
                    it.setString(1, key)
                    it.setString(2, noteId)
                    it.setString(3, title)
                    it.setLong(4, newRevision)
                    it.setLong(5, nowMillis)
                    it.executeUpdate()
                }
                connection.commit()
                OutboxMutation(key, noteId, title, newRevision, nowMillis, 0)
            } catch (failure: Throwable) {
                connection.rollback()
                throw failure
            } finally {
                connection.autoCommit = true
            }
        }
    }

    override suspend fun note(noteId: String): Note? = withContext(ioDispatcher) {
        openConnection().use { connection ->
            connection.prepareStatement(
                "SELECT id, title, revision, sync_state FROM notes WHERE id = ?"
            ).use {
                it.setString(1, noteId)
                it.executeQuery().use { rows ->
                    if (!rows.next()) null else Note(
                        id = rows.getString("id"),
                        title = rows.getString("title"),
                        revision = rows.getLong("revision"),
                        syncState = SyncState.valueOf(rows.getString("sync_state")),
                    )
                }
            }
        }
    }

    override suspend fun pendingMutations(): List<OutboxMutation> = withContext(ioDispatcher) {
        openConnection().use { connection ->
            connection.prepareStatement(
                """
                SELECT idempotency_key, note_id, title, revision, created_at, attempts
                FROM outbox pending
                WHERE pending.status = 'PENDING'
                  AND NOT EXISTS (
                    SELECT 1 FROM outbox blocked
                    WHERE blocked.note_id = pending.note_id
                      AND blocked.revision < pending.revision
                      AND blocked.status IN ('CONFLICT', 'FAILED')
                  )
                ORDER BY created_at, revision
                """.trimIndent()
            ).use { statement ->
                statement.executeQuery().use { rows ->
                    buildList {
                        while (rows.next()) add(
                            OutboxMutation(
                                idempotencyKey = rows.getString("idempotency_key"),
                                noteId = rows.getString("note_id"),
                                title = rows.getString("title"),
                                revision = rows.getLong("revision"),
                                createdAtMillis = rows.getLong("created_at"),
                                attempts = rows.getInt("attempts"),
                            )
                        )
                    }
                }
            }
        }
    }

    override suspend fun acknowledge(idempotencyKey: String): Unit = withContext(ioDispatcher) {
        openConnection().use { connection ->
            connection.autoCommit = false
            try {
                val noteId = connection.prepareStatement(
                    "SELECT note_id FROM outbox WHERE idempotency_key = ?"
                ).use {
                    it.setString(1, idempotencyKey)
                    it.executeQuery().use { rows ->
                        check(rows.next()) { "Unknown outbox key: $idempotencyKey" }
                        rows.getString("note_id")
                    }
                }
                connection.prepareStatement("DELETE FROM outbox WHERE idempotency_key = ?").use {
                    it.setString(1, idempotencyKey)
                    it.executeUpdate()
                }
                connection.prepareStatement(
                    """
                    UPDATE notes SET sync_state = CASE
                        WHEN EXISTS(SELECT 1 FROM outbox WHERE note_id = notes.id AND status = 'CONFLICT') THEN 'CONFLICT'
                        WHEN EXISTS(SELECT 1 FROM outbox WHERE note_id = notes.id AND status = 'PENDING') THEN 'PENDING'
                        WHEN EXISTS(SELECT 1 FROM outbox WHERE note_id = notes.id AND status = 'FAILED') THEN 'FAILED'
                        ELSE 'SYNCED' END
                    WHERE id = ?
                    """.trimIndent()
                ).use {
                    it.setString(1, noteId)
                    it.executeUpdate()
                }
                connection.commit()
            } catch (failure: Throwable) {
                connection.rollback()
                throw failure
            } finally {
                connection.autoCommit = true
            }
            Unit
        }
    }

    override suspend fun incrementAttempts(idempotencyKey: String): Unit = withContext(ioDispatcher) {
        openConnection().use { connection ->
            connection.prepareStatement(
                "UPDATE outbox SET attempts = attempts + 1 WHERE idempotency_key = ? AND status = 'PENDING'"
            ).use {
                it.setString(1, idempotencyKey)
                it.executeUpdate()
            }
            Unit
        }
    }

    override suspend fun markConflict(
        idempotencyKey: String,
        serverTitle: String,
        serverRevision: Long,
    ): Unit = withContext(ioDispatcher) {
        openConnection().use { connection ->
            connection.autoCommit = false
            try {
                val noteId = connection.prepareStatement(
                    "SELECT note_id FROM outbox WHERE idempotency_key = ?"
                ).use {
                    it.setString(1, idempotencyKey)
                    it.executeQuery().use { rows ->
                        check(rows.next())
                        rows.getString("note_id")
                    }
                }
                connection.prepareStatement(
                    """
                    UPDATE outbox SET status = 'CONFLICT', server_title = ?, server_revision = ?
                    WHERE idempotency_key = ?
                    """.trimIndent()
                ).use {
                    it.setString(1, serverTitle)
                    it.setLong(2, serverRevision)
                    it.setString(3, idempotencyKey)
                    it.executeUpdate()
                }
                connection.prepareStatement(
                    "UPDATE notes SET sync_state = 'CONFLICT' WHERE id = ?"
                ).use {
                    it.setString(1, noteId)
                    it.executeUpdate()
                }
                connection.commit()
            } catch (failure: Throwable) {
                connection.rollback()
                throw failure
            } finally {
                connection.autoCommit = true
            }
        }
    }

    override suspend fun markFailed(idempotencyKey: String, reason: String): Unit = withContext(ioDispatcher) {
        openConnection().use { connection ->
            connection.autoCommit = false
            try {
                val noteId = connection.prepareStatement(
                    "SELECT note_id FROM outbox WHERE idempotency_key = ?"
                ).use {
                    it.setString(1, idempotencyKey)
                    it.executeQuery().use { rows ->
                        check(rows.next())
                        rows.getString("note_id")
                    }
                }
                connection.prepareStatement(
                    "UPDATE outbox SET status = 'FAILED', error = ? WHERE idempotency_key = ?"
                ).use {
                    it.setString(1, reason)
                    it.setString(2, idempotencyKey)
                    it.executeUpdate()
                }
                connection.prepareStatement(
                    """
                    UPDATE notes SET sync_state = CASE
                        WHEN EXISTS(SELECT 1 FROM outbox WHERE note_id = notes.id AND status = 'CONFLICT') THEN 'CONFLICT'
                        WHEN EXISTS(SELECT 1 FROM outbox WHERE note_id = notes.id AND status = 'PENDING') THEN 'PENDING'
                        ELSE 'FAILED' END
                    WHERE id = ?
                    """.trimIndent()
                ).use {
                    it.setString(1, noteId)
                    it.executeUpdate()
                }
                connection.commit()
            } catch (failure: Throwable) {
                connection.rollback()
                throw failure
            } finally {
                connection.autoCommit = true
            }
            Unit
        }
    }

    private fun openConnection(): Connection =
        DriverManager.getConnection(jdbcUrl).also { connection ->
            connection.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
        }
}
