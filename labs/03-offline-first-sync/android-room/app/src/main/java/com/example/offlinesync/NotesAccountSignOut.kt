package com.example.offlinesync

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class SignOutDataPolicy {
    /** Keep encrypted/local account data for an explicit re-authentication flow. */
    RETAIN_FOR_REAUTHENTICATION,
    /** Remove this account's notes and pending mutations from the local database. */
    DELETE_LOCAL_DATA,
}

/**
 * Host integration boundary for sign-out.
 *
 * Revoke the account session before cancellation so an already-running worker cannot
 * continue authorizing new requests with a still-valid credential. Work cancellation is
 * awaited before optional local deletion. The backend must still enforce token revocation
 * and idempotency; cancellation cannot roll back a request already accepted remotely.
 */
object NotesAccountSignOut {
    suspend fun apply(
        context: Context,
        database: NotesDatabase,
        accountId: String,
        dataPolicy: SignOutDataPolicy,
        revokeSession: suspend (String) -> Unit,
    ) {
        require(accountId.isNotBlank())
        try {
            revokeSession(accountId)
        } finally {
            withContext(Dispatchers.IO) {
                NotesSyncScheduler.cancelDrain(context, accountId).result.get()
            }
        }

        if (dataPolicy == SignOutDataPolicy.DELETE_LOCAL_DATA) {
            database.notesDao().deleteAccountData(accountId)
        }
    }
}
