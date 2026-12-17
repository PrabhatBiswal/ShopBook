package com.prabhat.shopbook.data

import androidx.work.ExistingWorkPolicy
import com.prabhat.shopbook.sync.SyncScheduler

class VisitRepository(private val dao: VisitDao, private val scheduler: SyncScheduler) {
    fun today(start: Long, end: Long) = dao.today(start, end)

    suspend fun save(visit: Visit): Boolean {
        dao.insert(visit)
        return scheduler.request()
    }

    suspend fun reconcile() {
        if (dao.outstanding().isNotEmpty()) scheduler.request(ExistingWorkPolicy.KEEP)
    }

    // Restart the queue to bypass backoff on an explicit retry.
    suspend fun retry() = scheduler.request(ExistingWorkPolicy.REPLACE)
}
