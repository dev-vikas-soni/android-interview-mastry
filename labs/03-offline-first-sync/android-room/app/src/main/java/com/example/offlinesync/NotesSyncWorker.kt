package com.example.offlinesync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException

class NotesSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val account = inputData.getString(KEY_ACCOUNT_ID)?.takeIf(String::isNotBlank) ?: return Result.failure()
        val dependencies = applicationContext as? NotesSyncDependencies ?: return Result.failure()
        return try {
            val outcome = NotesSyncRepository(
                dependencies.notesDatabase.notesDao(), dependencies.remoteFor(account),
            ).drain(account)
            if (outcome.deferred > 0) Result.retry() else Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }
    companion object { const val KEY_ACCOUNT_ID = "account_id" }
}
