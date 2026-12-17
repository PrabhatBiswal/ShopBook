package com.prabhat.shopbook.sync

import com.prabhat.shopbook.data.SyncStore
import com.prabhat.shopbook.data.Visit
import kotlinx.coroutines.delay
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

fun interface VisitApi {
    suspend fun upload(visit: Visit)
}

class FakeVisitApi(private val shouldFail: () -> Boolean) : VisitApi {
    private val accepted = ConcurrentHashMap.newKeySet<String>()

    override suspend fun upload(visit: Visit) {
        delay(1000)
        if (visit.id in accepted) return
        if (shouldFail()) throw IOException("Simulated upload failure")
        accepted.add(visit.id)
    }
}

class SyncManager(private val store: SyncStore, private val api: VisitApi) {
    /** True if at least one upload needs another attempt. */
    suspend fun sync(): Boolean {
        var retry = false
        for (visit in store.outstanding()) {
            try {
                api.upload(visit)
            } catch (_: IOException) {
                store.fail(visit.id)
                retry = true
                continue
            }
            store.acknowledge(visit.id)
        }
        return retry
    }
}
