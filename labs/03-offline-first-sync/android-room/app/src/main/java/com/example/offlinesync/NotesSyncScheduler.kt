package com.example.offlinesync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object NotesSyncScheduler {
    private fun accountWorkName(accountId: String) = "notes-outbox:$accountId"
    private val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    fun enqueueDrain(context: Context, accountId: String) {
        require(accountId.isNotBlank())
        val request = OneTimeWorkRequestBuilder<NotesSyncWorker>()
            .setInputData(Data.Builder().putString(NotesSyncWorker.KEY_ACCOUNT_ID, accountId).build())
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            accountWorkName(accountId), ExistingWorkPolicy.KEEP, request,
        )
    }

    fun ensurePeriodicDrain(context: Context, accountId: String) {
        require(accountId.isNotBlank())
        val request = PeriodicWorkRequestBuilder<NotesSyncWorker>(15, TimeUnit.MINUTES)
            .setInputData(Data.Builder().putString(NotesSyncWorker.KEY_ACCOUNT_ID, accountId).build())
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "${accountWorkName(accountId)}:periodic", ExistingPeriodicWorkPolicy.KEEP, request,
        )
    }
}
