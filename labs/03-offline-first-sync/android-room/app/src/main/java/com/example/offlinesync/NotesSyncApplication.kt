package com.example.offlinesync

import android.app.Application
import androidx.room.Room

/** Host apps override remoteFor with their authenticated API client. */
open class NotesSyncApplication : Application(), NotesSyncDependencies {
    override val notesDatabase: NotesDatabase by lazy {
        Room.databaseBuilder(this, NotesDatabase::class.java, "notes.db").build()
    }
    override fun remoteFor(accountId: String): NotesRemote =
        error("Provide an authenticated NotesRemote for account $accountId")
}
