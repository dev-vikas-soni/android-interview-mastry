package com.example.offlinesync

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Debug-only isolated process used by instrumentation to prove data survives real process death.
 * It writes and closes the database, acknowledges the test process, then kills only itself.
 */
class DurabilityProbeService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val messenger = Messenger(object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(message: Message) {
            if (message.what != MSG_WRITE_AND_DIE) return
            scope.launch {
                withContext(Dispatchers.IO) {
                    val database = Room.databaseBuilder(
                        applicationContext,
                        NotesDatabase::class.java,
                        DATABASE_NAME,
                    ).addMigrations(NotesDatabase.MIGRATION_1_2).build()
                    try {
                        val dao = database.notesDao()
                        dao.insertNote(
                            NoteEntity(PROBE_ACCOUNT, PROBE_NOTE, "before crash", 1, "SYNCED"),
                        )
                        dao.renameOffline(
                            PROBE_ACCOUNT, PROBE_NOTE, "persisted before process kill", 77L,
                        )
                    } finally {
                        database.close()
                    }
                }
                message.replyTo?.send(Message.obtain(null, MSG_WRITE_COMPLETE))
                Handler(Looper.getMainLooper()).postDelayed(
                    { Process.killProcess(Process.myPid()) },
                    KILL_DELAY_MILLIS,
                )
            }
        }
    })

    override fun onBind(intent: Intent?): IBinder = messenger.binder

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val DATABASE_NAME = "process-death-probe.db"
        const val MSG_WRITE_AND_DIE = 1
        const val MSG_WRITE_COMPLETE = 2
        const val PROBE_ACCOUNT = "process-account"
        const val PROBE_NOTE = "process-note"
        private const val KILL_DELAY_MILLIS = 300L
    }
}
