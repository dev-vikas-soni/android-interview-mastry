package com.example.offlinesync

import android.app.Application
import androidx.room.Room

/** Supply an authenticated account-aware NotesRemote implementation in the host app. */
abstract class NotesSyncApplication : Application(), NotesSyncDependencies {
    override val notesDatabase: NotesDatabase by lazy {
        Room.databaseBuilder(this, NotesDatabase::class.java, "notes.db").build()
    }
}
