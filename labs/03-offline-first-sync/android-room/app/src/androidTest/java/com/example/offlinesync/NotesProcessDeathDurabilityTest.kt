package com.example.offlinesync

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@RunWith(AndroidJUnit4::class)
class NotesProcessDeathDurabilityTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test fun outboxAndRetryIdentitySurviveWriterProcessBeingKilled() = runBlocking {
        context.deleteDatabase(DurabilityProbeService.DATABASE_NAME)
        val serviceConnected = CountDownLatch(1)
        val writerProcessDied = CountDownLatch(1)
        val requestSent = AtomicBoolean(false)
        lateinit var writer: Messenger
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                binder.linkToDeath({ writerProcessDied.countDown() }, 0)
                serviceConnected.countDown()
                if (requestSent.compareAndSet(false, true)) {
                    writer = Messenger(binder)
                    writer.send(
                        Message.obtain(null, DurabilityProbeService.MSG_WRITE_AND_DIE).apply {
                            },
                    )
                }
            }

            override fun onServiceDisconnected(name: ComponentName) = Unit
        }

        val bound = context.bindService(
            Intent(context, DurabilityProbeService::class.java),
            connection,
            Context.BIND_AUTO_CREATE,
        )
        assertTrue("Could not bind isolated writer process", bound)
        try {
            assertTrue("Writer service did not connect", serviceConnected.await(5, TimeUnit.SECONDS))
            assertTrue("Writer process did not finish its committed write and die", writerProcessDied.await(15, TimeUnit.SECONDS))
        } finally {
            runCatching { context.unbindService(connection) }
        }

        val reopened = Room.databaseBuilder(
            context,
            NotesDatabase::class.java,
            DurabilityProbeService.DATABASE_NAME,
        ).addMigrations(NotesDatabase.MIGRATION_1_2).build()
        try {
            val note = reopened.notesDao().note(
                DurabilityProbeService.PROBE_ACCOUNT,
                DurabilityProbeService.PROBE_NOTE,
            )
            val mutation = reopened.notesDao().pendingMutations(
                DurabilityProbeService.PROBE_ACCOUNT,
            ).singleOrNull()

            assertEquals("persisted before process kill", note?.title)
            assertEquals(2L, note?.revision)
            assertNotNull(mutation)
            assertEquals("persisted before process kill", mutation?.title)
            assertEquals(2L, mutation?.revision)
            assertTrue("Idempotency key must be persisted", !mutation?.idempotencyKey.isNullOrBlank())
        } finally {
            reopened.close()
            context.deleteDatabase(DurabilityProbeService.DATABASE_NAME)
        }
    }
}
