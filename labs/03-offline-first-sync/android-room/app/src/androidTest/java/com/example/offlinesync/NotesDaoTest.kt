package com.example.offlinesync

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotesDaoTest {
    private lateinit var database: NotesDatabase
    private lateinit var dao: NotesDao
    @Before fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(), NotesDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = database.notesDao()
    }
    @After fun closeDb() = database.close()

    @Test fun localWriteAndOutboxAreAtomicAndAccountScoped() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "note-1", "old", 1, "SYNCED"))
        val mutation = dao.renameOffline("acct-a", "note-1", "new", 10)
        assertNotNull(mutation.idempotencyKey)
        assertEquals("new", dao.note("acct-a", "note-1")?.title)
        assertNotNull(dao.pendingMutations("acct-a").singleOrNull())
        assertEquals(0, dao.pendingMutations("acct-b").size)

        dao.insertNote(NoteEntity("acct-b", "note-1", "old", 1, "SYNCED"))
        val otherAccountMutation = dao.renameOffline("acct-b", "note-1", "other", 10)
        assertNotEquals(mutation.idempotencyKey, otherAccountMutation.idempotencyKey)
    }

    @Test fun outboxInsertFailureRollsBackTheLocalNoteUpdate() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "n", "original", 1, "SYNCED"))
        dao.insertOutbox(OutboxEntity("acct-a", "reserved-key", "n", "reserved", 2, 1))

        val failure = runCatching { dao.renameOffline("acct-a", "n", "must roll back", 2) }

        assertNotNull(failure.exceptionOrNull())
        assertEquals("original", dao.note("acct-a", "n")?.title)
        assertEquals(1L, dao.note("acct-a", "n")?.revision)
        assertEquals(1, dao.pendingMutations("acct-a").size)
    }
    @Test fun conflictBlocksLaterRevisionUntilExplicitResolution() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "n", "v1", 1, "SYNCED"))
        val first = dao.renameOffline("acct-a", "n", "v2", 1)
        dao.renameOffline("acct-a", "n", "v3", 2)
        dao.markConflict("acct-a", first.idempotencyKey, "n", "server", 9)
        assertEquals(0, dao.pendingMutations("acct-a").size)

        dao.resolveConflictUseServer("acct-a", "n")
        assertEquals("server", dao.note("acct-a", "n")?.title)
        assertEquals(9L, dao.note("acct-a", "n")?.revision)
        assertEquals(0, dao.pendingMutations("acct-a").size)
    }
    @Test fun keepingLocalConflictRebasesLatestValueOnServerRevision() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "n", "v1", 1, "SYNCED"))
        val first = dao.renameOffline("acct-a", "n", "v2", 1)
        dao.renameOffline("acct-a", "n", "latest local", 2)
        dao.markConflict("acct-a", first.idempotencyKey, "n", "server", 40)

        val rebased = dao.resolveConflictKeepLocal("acct-a", "n", 50)

        assertEquals("latest local", dao.note("acct-a", "n")?.title)
        assertEquals(41L, dao.note("acct-a", "n")?.revision)
        assertEquals(41L, rebased.revision)
        assertEquals(1, dao.pendingMutations("acct-a").size)
        assertNotEquals(first.idempotencyKey, rebased.idempotencyKey)
    }
    @Test fun retryReusesThePersistedIdempotencyKey() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "n", "before", 1, "SYNCED"))
        val mutation = dao.renameOffline("acct-a", "n", "after", 10)
        val seenKeys = mutableListOf<String>()
        var calls = 0
        val remote = NotesRemote { submitted ->
            seenKeys += submitted.idempotencyKey
            calls += 1
            if (calls == 1) RemoteRenameResult.Retryable("connection lost")
            else RemoteRenameResult.Applied
        }
        val repository = NotesSyncRepository(dao, remote)

        val firstAttempt = repository.drain("acct-a")
        val secondAttempt = repository.drain("acct-a")

        assertEquals(1, firstAttempt.deferred)
        assertEquals(1, secondAttempt.applied)
        assertEquals(listOf(mutation.idempotencyKey, mutation.idempotencyKey), seenKeys)
        assertEquals(0, dao.pendingMutations("acct-a").size)
    }
    @Test fun deletingAnAccountRemovesOnlyItsNotesAndOutbox() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "same-id", "A", 1, "SYNCED"))
        dao.insertNote(NoteEntity("acct-b", "same-id", "B", 1, "SYNCED"))
        dao.renameOffline("acct-a", "same-id", "A pending", 10)
        dao.renameOffline("acct-b", "same-id", "B pending", 10)

        dao.deleteAccountData("acct-a")

        assertEquals(null, dao.note("acct-a", "same-id"))
        assertEquals(0, dao.pendingMutations("acct-a").size)
        assertEquals("B pending", dao.note("acct-b", "same-id")?.title)
        assertEquals(1, dao.pendingMutations("acct-b").size)
    }

    @Test fun retryBudgetExhaustionMarksMutationFailedAndBlocksLaterRevision() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "n", "before", 1, "SYNCED"))
        val first = dao.renameOffline("acct-a", "n", "first", 10)
        val repository = NotesSyncRepository(
            dao,
            NotesRemote { RemoteRenameResult.Retryable("still offline") },
            maxAttempts = 2,
        )

        val firstDrain = repository.drain("acct-a")
        assertEquals(1, firstDrain.deferred)
        assertEquals(1, dao.pendingMutations("acct-a").single().attempts)

        val secondDrain = repository.drain("acct-a")
        assertEquals(1, secondDrain.failed)
        assertEquals(0, dao.pendingMutations("acct-a").size)
        assertEquals("FAILED", dao.note("acct-a", "n")?.syncState)

        dao.renameOffline("acct-a", "n", "later revision", 20)
        assertEquals("later revision", dao.note("acct-a", "n")?.title)
        assertEquals(0, dao.pendingMutations("acct-a").size)
    }

    @Test fun retryableEarlierMutationStopsDrainBeforeLaterRevision() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "n", "v1", 1, "SYNCED"))
        dao.renameOffline("acct-a", "n", "v2", 10)
        dao.renameOffline("acct-a", "n", "v3", 20)
        val submitted = mutableListOf<Long>()
        val repository = NotesSyncRepository(
            dao,
            NotesRemote { mutation ->
                submitted += mutation.revision
                RemoteRenameResult.Retryable("offline")
            },
        )

        val outcome = repository.drain("acct-a")

        assertEquals(1, outcome.deferred)
        assertEquals(listOf(2L), submitted)
        assertEquals(2, dao.pendingMutations("acct-a").size)
    }

    @Test fun coroutineCancellationIsPropagatedWithoutConsumingRetryBudget() = runBlocking {
        dao.insertNote(NoteEntity("acct-a", "n", "before", 1, "SYNCED"))
        val mutation = dao.renameOffline("acct-a", "n", "after", 10)
        val repository = NotesSyncRepository(
            dao,
            NotesRemote { throw kotlinx.coroutines.CancellationException("worker stopped") },
        )

        val failure = runCatching { repository.drain("acct-a") }

        assertTrue(failure.exceptionOrNull() is kotlinx.coroutines.CancellationException)
        assertEquals(mutation.idempotencyKey, dao.pendingMutations("acct-a").single().idempotencyKey)
        assertEquals(0, dao.pendingMutations("acct-a").single().attempts)
    }

}
