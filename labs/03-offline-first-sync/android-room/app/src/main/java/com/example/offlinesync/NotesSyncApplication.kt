package com.example.offlinesync

import android.app.Application

/** Host apps override remoteFor with their authenticated API client. */
open class NotesSyncApplication : Application(), NotesSyncDependencies {
    override val notesDatabase: NotesDatabase by lazy {
        NotesDatabase.create(this)
    }
    override fun remoteFor(accountId: String): NotesRemote =
        error("Provide an authenticated NotesRemote for account $accountId")
}
