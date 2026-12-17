package com.prabhat.shopbook.data

import androidx.work.ExistingWorkPolicy

class VisitRepository(
    private val dao: VisitDao,
    private val schedule: suspend (ExistingWorkPolicy) -> Boolean
) {
    fun today(start: Long, end: Long) = dao.today(start, end)

    suspend fun save(visit: Visit): Boolean {
        require(visit.shopName.isNotBlank() && visit.outcome.isNotBlank())
        dao.insert(visit)
        return schedule(ExistingWorkPolicy.APPEND_OR_REPLACE)
    }

    // Keep any running worker and its backoff when the app returns to the foreground.
    suspend fun reconcile(): Boolean =
        !dao.hasOutstanding() || schedule(ExistingWorkPolicy.KEEP)

    // Restart the queue to bypass backoff on an explicit retry.
    suspend fun retry() = schedule(ExistingWorkPolicy.REPLACE)
}
