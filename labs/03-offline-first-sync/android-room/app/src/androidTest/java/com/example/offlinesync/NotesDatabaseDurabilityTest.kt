package com.example.offlinesync

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies durable Room state across closing and reopening the database file.
 * This is a process-restart persistence proxy, not a force-stop/process-kill test.
 */
@RunWith(AndroidJUnit4::class)
class NotesDatabaseDurabilityTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val databaseName = "durability-reopen-test.db"

    @Before fun removePreviousDatabase() {
        context.deleteDatabase(databaseName)
    }

    @Test fun pendingMutationAndRetryIdentitySurviveDatabaseReopen() = runBlocking {
        val firstOpen = Room.databaseBuilder(
            context,
            NotesDatabase::class.java,
            databaseName,
        ).addMigrations(NotesDatabase.MIGRATION_1_2).build()

        firstOpen.notesDao().insertNote(
            NoteEntity("account-a", "note-1", "before", 1, "SYNCED"),
        )
        val mutation = firstOpen.notesDao().renameOffline(
            "account-a", "note-1", "after", 1234L,
        )
        firstOpen.notesDao().incrementAttempts(
            "account-a", mutation.idempotencyKey, "connection lost",
        )
        firstOpen.close()

        val reopened = Room.databaseBuilder(
            context,
            NotesDatabase::class.java,
            databaseName,
        ).addMigrations(NotesDatabase.MIGRATION_1_2).build()

        try {
            val restoredNote = reopened.notesDao().note("account-a", "note-1")
            val restoredMutation = reopened.notesDao().pendingMutations("account-a").singleOrNull()

            assertEquals("after", restoredNote?.title)
            assertEquals(2L, restoredNote?.revision)
            assertNotNull(restoredMutation)
            assertEquals(mutation.idempotencyKey, restoredMutation?.idempotencyKey)
            assertEquals(1, restoredMutation?.attempts)
            assertEquals("connection lost", restoredMutation?.lastError)
        } finally {
            reopened.close()
            context.deleteDatabase(databaseName)
        }
    }
}
