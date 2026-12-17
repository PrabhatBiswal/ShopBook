package com.prabhat.shopbook.sync

import com.prabhat.shopbook.data.*
import com.prabhat.shopbook.data.SyncStatus.*
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class SyncManagerTest {
    private val rows = mutableMapOf<String, Visit>()
    private val calls = mutableListOf<String>()
    private val failures = mutableSetOf<String>()
    private val store = object : SyncStore {
        override suspend fun outstanding() = rows.values.filter { it.syncStatus != SYNCED }
        override suspend fun acknowledge(id: String) {
            rows[id] = rows.getValue(id).copy(syncStatus = SYNCED)
        }
        override suspend fun fail(id: String) {
            val old = rows.getValue(id)
            rows[id] = old.copy(syncStatus = FAILED, retryCount = old.retryCount + 1)
        }
    }
    private val manager = SyncManager(store) {
        calls.add(it.id)
        if (it.id in failures) throw IOException()
    }

    private fun add(id: String = "a") {
        rows[id] = Visit("Shop", "No order", id = id)
    }

    @Test fun successfulUpload_marksVisitSynced() = runTest {
        add()
        assertFalse(manager.sync())
        assertEquals(SYNCED, rows.getValue("a").syncStatus)
    }

    @Test fun failedUpload_marksVisitFailedAndRequestsRetry() = runTest {
        add()
        failures.add("a")
        assertTrue(manager.sync())
        assertEquals(FAILED, rows.getValue("a").syncStatus)
        assertEquals(1, rows.getValue("a").retryCount)
    }

    @Test fun repeatedFailures_incrementCountWithoutChangingIdentity() = runTest {
        add()
        failures.add("a")
        repeat(3) { attempt ->
            assertTrue(manager.sync())
            assertEquals(attempt + 1, rows.getValue("a").retryCount)
        }
        failures.clear()
        assertFalse(manager.sync())
        assertEquals(List(4) { "a" }, calls)
        assertEquals(3, rows.getValue("a").retryCount)
        assertEquals(SYNCED, rows.getValue("a").syncStatus)
    }

    @Test fun retryAfterFailure_marksVisitSynced() = runTest {
        add()
        failures.add("a")
        manager.sync()
        failures.clear()
        assertFalse(manager.sync())
        assertEquals(listOf("a", "a"), calls)
        assertEquals(SYNCED, rows.getValue("a").syncStatus)
    }

    @Test fun partialFailure_continuesProcessingOtherVisits() = runTest {
        add()
        add("b")
        failures.add("a")
        assertTrue(manager.sync())
        assertEquals(FAILED, rows.getValue("a").syncStatus)
        assertEquals(SYNCED, rows.getValue("b").syncStatus)
    }

    @Test fun alreadySyncedVisits_areNotUploadedAgain() = runTest {
        add()
        manager.sync()
        manager.sync()
        assertEquals(listOf("a"), calls)
    }

    @Test fun emptyQueue_returnsSuccess() = runTest {
        assertFalse(manager.sync())
        assertTrue(calls.isEmpty())
    }

    @Test fun interruption_keepsVisitPending() = runTest {
        add()
        try {
            SyncManager(store) { throw CancellationException() }.sync()
            fail("Expected cancellation")
        } catch (_: CancellationException) {
            assertEquals(PENDING, rows.getValue("a").syncStatus)
        }
    }
}
