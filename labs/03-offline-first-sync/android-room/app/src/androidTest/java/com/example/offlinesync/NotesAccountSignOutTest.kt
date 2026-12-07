package com.example.offlinesync

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class NotesAccountSignOutTest {
    private lateinit var context: Context
    private lateinit var database: NotesDatabase
    private lateinit var workManager: WorkManager

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(
            context,
            NotesDatabase::class.java,
        ).allowMainThreadQueries().build()
        WorkManagerTestInitHelper.initializeTestWorkManager(
            context,
            Configuration.Builder().setMinimumLoggingLevel(android.util.Log.DEBUG).build(),
            WorkManagerTestInitHelper.ExecutorsMode.LEGACY_OVERRIDE_WITH_SYNCHRONOUS_EXECUTORS,
        )
        workManager = WorkManager.getInstance(context)
    }

    @After fun tearDown() {
        workManager.cancelAllWork().result.get(5, TimeUnit.SECONDS)
        WorkManagerTestInitHelper.closeWorkDatabase()
        database.close()
    }

    @Test fun revokeFailureStillCancelsOnlyThatAccountAndRetainsLocalData() = runBlocking {
        database.notesDao().insertNote(
            NoteEntity("account-a", "note-a", "keep for recovery", 1, "SYNCED"),
        )
        NotesSyncScheduler.enqueueDrain(context, "account-a")
        NotesSyncScheduler.enqueueDrain(context, "account-b")

        val failure = runCatching {
            NotesAccountSignOut.apply(
                context = context,
                database = database,
                accountId = "account-a",
                dataPolicy = SignOutDataPolicy.DELETE_LOCAL_DATA,
            ) { error("Auth server unavailable") }
        }

        assertNotNull(failure.exceptionOrNull())
        val infos = workManager.getWorkInfosByTag(NotesSyncScheduler.TAG_DRAIN)
            .get(5, TimeUnit.SECONDS)
        assertTrue(infos.any {
            NotesSyncScheduler.accountWorkTag("account-a") in it.tags &&
                it.state == WorkInfo.State.CANCELLED
        })
        assertTrue(infos.any {
            NotesSyncScheduler.accountWorkTag("account-b") in it.tags &&
                it.state == WorkInfo.State.ENQUEUED
        })
        assertEquals("keep for recovery", database.notesDao().note("account-a", "note-a")?.title)
    }

    @Test fun successfulDeletePolicyRemovesOnlySignedOutAccountData() = runBlocking {
        database.notesDao().insertNote(
            NoteEntity("account-a", "same-id", "A", 1, "SYNCED"),
        )
        database.notesDao().insertNote(
            NoteEntity("account-b", "same-id", "B", 1, "SYNCED"),
        )

        NotesAccountSignOut.apply(
            context = context,
            database = database,
            accountId = "account-a",
            dataPolicy = SignOutDataPolicy.DELETE_LOCAL_DATA,
        ) { /* session revoked */ }

        assertEquals(null, database.notesDao().note("account-a", "same-id"))
        assertEquals("B", database.notesDao().note("account-b", "same-id")?.title)
    }
}
