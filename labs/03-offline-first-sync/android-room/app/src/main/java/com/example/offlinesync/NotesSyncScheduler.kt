package com.example.offlinesync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/** APPEND_OR_REPLACE serializes drains and does not drop an enqueue arriving during an active drain. */
object NotesSyncScheduler {
    private fun accountDigest(accountId: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(accountId.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun accountWorkName(accountId: String) = "notes-outbox:${accountDigest(accountId)}"

    internal fun accountWorkTag(accountId: String) = "notes-outbox-account:${accountDigest(accountId)}"

    private val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    fun cancelDrain(context: Context, accountId: String) =
        WorkManager.getInstance(context).cancelUniqueWork(accountWorkName(accountId))

    fun enqueueDrain(context: Context, accountId: String) {
        require(accountId.isNotBlank())
        val request = OneTimeWorkRequestBuilder<NotesSyncWorker>()
            .setInputData(Data.Builder().putString(NotesSyncWorker.KEY_ACCOUNT_ID, accountId).build())
            .setConstraints(constraints)
            .addTag(TAG_DRAIN)
            .addTag(accountWorkTag(accountId))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            accountWorkName(accountId), ExistingWorkPolicy.APPEND_OR_REPLACE, request,
        )
    }

    const val TAG_DRAIN = "notes-outbox-drain"
}
