package com.prabhat.shopbook

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ExistingWorkPolicy
import com.prabhat.shopbook.data.ShopBookDatabase
import com.prabhat.shopbook.data.SyncStatus
import com.prabhat.shopbook.data.Visit
import com.prabhat.shopbook.data.VisitRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class VisitRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val file = "visit-test-${UUID.randomUUID()}.db"
    private fun open() = Room.databaseBuilder(context, ShopBookDatabase::class.java, file).build()
    private var db = open()

    @After fun close() {
        db.close()
        context.deleteDatabase(file)
    }

    @Test fun failedVisitSurvivesReopeningDatabase() = runBlocking {
        val visit = Visit("Gupta Traders", "Follow-up required")
        db.visits().insert(visit)
        db.visits().fail(visit.id)
        db.close()
        db = open()
        assertEquals(visit.copy(syncStatus = SyncStatus.FAILED, retryCount = 1),
            db.visits().outstanding().single())
    }

    @Test fun invalidInputNeverInsertsOrSchedules() = runBlocking {
        val repo = VisitRepository(db.visits()) { error("Invalid input scheduled work") }
        for (visit in listOf(Visit("  ", "No order"), Visit("City Mart", ""))) {
            try {
                repo.save(visit)
                fail("Expected invalid visit to be rejected")
            } catch (_: IllegalArgumentException) {
                assertFalse(db.visits().hasOutstanding())
            }
        }
    }

    @Test fun schedulingFailureKeepsRowAndForegroundRecoveryPreservesExistingWork() = runBlocking {
        val visit = Visit("Sharma Store", "Order placed")
        val calls = mutableListOf<ExistingWorkPolicy>()
        val repo = VisitRepository(db.visits()) { policy ->
            calls.add(policy)
            calls.size > 1
        }
        assertTrue(repo.reconcile())
        assertTrue(calls.isEmpty())
        assertFalse(repo.save(visit))
        assertEquals(listOf(visit), db.visits().outstanding())
        assertTrue(repo.reconcile())
        assertTrue(repo.retry())
        db.visits().acknowledge(visit.id)
        assertTrue(repo.reconcile())
        assertEquals(listOf(ExistingWorkPolicy.APPEND_OR_REPLACE, ExistingWorkPolicy.KEEP,
            ExistingWorkPolicy.REPLACE), calls)
    }
}
