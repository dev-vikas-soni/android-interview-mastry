package lab.sync

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SqliteNoteStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun store(name: String = "notes.db") =
        SqliteNoteStore("jdbc:sqlite:${temporaryFolder.root.resolve(name).absolutePath}")

    @Test
    fun localRenameAndOutboxInsertAreDurableTogether() = runBlocking {
        val firstProcessStore = store()
        firstProcessStore.create("n1", "Original")

        val mutation = firstProcessStore.renameOffline("n1", "Edited offline", 100L)

        val afterRestart = store()
        assertEquals("Edited offline", afterRestart.note("n1")?.title)
        assertEquals(SyncState.PENDING, afterRestart.note("n1")?.syncState)
        assertEquals(listOf(mutation), afterRestart.pendingMutations())
    }

    @Test
    fun acknowledgingOlderMutationDoesNotMarkNewerEditSynced() = runBlocking {
        val store = store()
        store.create("n1", "Original")
        val first = store.renameOffline("n1", "First", 100L)
        val second = store.renameOffline("n1", "Second", 200L)

        store.acknowledge(first.idempotencyKey)
        assertEquals(SyncState.PENDING, store.note("n1")?.syncState)
        assertEquals(listOf(second), store.pendingMutations())

        store.acknowledge(second.idempotencyKey)
        assertEquals(SyncState.SYNCED, store.note("n1")?.syncState)
        assertTrue(store.pendingMutations().isEmpty())
    }

    @Test
    fun crashAfterRemoteCommitRetriesSameIdempotencyKey() = runBlocking {
        val delegate = store()
        delegate.create("n1", "Before")
        val mutation = delegate.renameOffline("n1", "After", 100L)
        val remote = IdempotentFakeRemote()
        var failAcknowledgement = true
        val crashWindowStore = object : NoteStore by delegate {
            override suspend fun acknowledge(idempotencyKey: String) {
                if (failAcknowledgement) {
                    failAcknowledgement = false
                    error("simulated process death before local acknowledgement")
                }
                delegate.acknowledge(idempotencyKey)
            }
        }

        val firstAttempt = runCatching {
            OfflineSyncEngine(crashWindowStore, remote).syncPending()
        }
        assertTrue(firstAttempt.isFailure)
        assertEquals(1, remote.sideEffects)

        val secondAttempt = OfflineSyncEngine(delegate, remote).syncPending()
        assertEquals(1, secondAttempt.applied)
        assertEquals(2, remote.calls)
        assertEquals(1, remote.sideEffects)
        assertTrue(delegate.pendingMutations().isEmpty())
        assertEquals(SyncState.SYNCED, delegate.note("n1")?.syncState)
        assertEquals(mutation.idempotencyKey, remote.lastKey)
    }

    @Test
    fun retryableFailureKeepsMutationAndIncrementsAttempt() = runBlocking {
        val store = store()
        store.create("n1", "Before")
        val mutation = store.renameOffline("n1", "After", 100L)
        val engine = OfflineSyncEngine(
            store = store,
            remote = NotesRemote { _, _, _, _ ->
                RemoteRenameResult.RetryableFailure("timeout")
            },
        )

        val summary = engine.syncPending()

        assertEquals(1, summary.deferred)
        assertEquals(1, store.pendingMutations().single().attempts)
        assertEquals(mutation.idempotencyKey, store.pendingMutations().single().idempotencyKey)
        assertEquals(SyncState.PENDING, store.note("n1")?.syncState)
    }

    @Test
    fun retryBudgetMovesMutationToFailedState() = runBlocking {
        val store = store()
        store.create("n1", "Before")
        store.renameOffline("n1", "After", 100L)
        val engine = OfflineSyncEngine(
            store = store,
            remote = NotesRemote { _, _, _, _ ->
                RemoteRenameResult.RetryableFailure("still unavailable")
            },
            maxAttempts = 1,
        )

        val summary = engine.syncPending()

        assertEquals(1, summary.failed)
        assertTrue(store.pendingMutations().isEmpty())
        assertEquals(SyncState.FAILED, store.note("n1")?.syncState)
    }

    @Test
    fun conflictPreservesLocalValueAndMarksConflict() = runBlocking {
        val store = store()
        store.create("n1", "Before")
        val mutation = store.renameOffline("n1", "Local edit", 100L)
        val engine = OfflineSyncEngine(
            store = store,
            remote = NotesRemote { _, _, _, _ ->
                RemoteRenameResult.Conflict("Server edit", serverRevision = 7)
            },
        )

        val summary = engine.syncPending()

        assertEquals(1, summary.conflicts)
        assertEquals("Local edit", store.note("n1")?.title)
        assertEquals(SyncState.CONFLICT, store.note("n1")?.syncState)
        assertTrue(store.pendingMutations().isEmpty())
        assertEquals(1L, mutation.revision)
    }

    @Test
    fun unresolvedConflictBlocksLaterRevisionForSameNote() = runBlocking {
        val store = store()
        store.create("n1", "Before")
        val first = store.renameOffline("n1", "First", 100L)
        store.renameOffline("n1", "Second", 200L)

        store.markConflict(first.idempotencyKey, "Server value", 9L)

        assertTrue(store.pendingMutations().isEmpty())
        assertEquals("Second", store.note("n1")?.title)
        assertEquals(SyncState.CONFLICT, store.note("n1")?.syncState)
    }

    @Test
    fun failedLocalTransactionDoesNotCreateOrphanOutboxEntry() = runBlocking {
        val store = store()
        val result = runCatching { store.renameOffline("missing", "Edit", 100L) }

        assertTrue(result.isFailure)
        assertTrue(store.pendingMutations().isEmpty())
        assertNull(store.note("missing"))
    }

    private class IdempotentFakeRemote : NotesRemote {
        private val committedKeys = HashSet<String>()
        var calls = 0
            private set
        var sideEffects = 0
            private set
        var lastKey: String? = null
            private set

        override suspend fun rename(
            noteId: String,
            title: String,
            idempotencyKey: String,
            localRevision: Long,
        ): RemoteRenameResult {
            calls++
            lastKey = idempotencyKey
            if (committedKeys.add(idempotencyKey)) sideEffects++
            return RemoteRenameResult.Applied
        }
    }
}
