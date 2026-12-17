package com.prabhat.shopbook.sync

import android.content.Context
import androidx.work.*
import com.prabhat.shopbook.ShopBookApplication
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.*

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as ShopBookApplication
        return if (app.manager.sync()) Result.retry() else Result.success()
    }
}

class SyncScheduler(private val context: Context) {
    suspend fun request(policy: ExistingWorkPolicy = ExistingWorkPolicy.APPEND_OR_REPLACE) =
        withContext(Dispatchers.IO) {
            try {
                val job = OneTimeWorkRequestBuilder<SyncWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
                    .build()
                WorkManager.getInstance(context).enqueueUniqueWork("visit_sync", policy, job).result.get()
                true
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                false
            }
        }
}
