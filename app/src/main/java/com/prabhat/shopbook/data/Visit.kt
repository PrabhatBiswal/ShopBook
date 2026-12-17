package com.prabhat.shopbook.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

enum class SyncStatus { PENDING, SYNCED, FAILED }

@Entity(tableName = "visits")
data class Visit(
    val shopName: String,
    val outcome: String,
    val note: String = "",
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val retryCount: Int = 0
)

interface SyncStore {
    suspend fun outstanding(): List<Visit>
    suspend fun acknowledge(id: String)
    suspend fun fail(id: String)
}

@Dao
interface VisitDao : SyncStore {
    @Query("SELECT EXISTS(SELECT 1 FROM visits WHERE syncStatus != 'SYNCED')")
    suspend fun hasOutstanding(): Boolean

    @Insert
    suspend fun insert(visit: Visit)

    @Query("SELECT * FROM visits WHERE timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC")
    fun today(start: Long, end: Long): Flow<List<Visit>>

    @Query("SELECT * FROM visits WHERE syncStatus != 'SYNCED' ORDER BY timestamp")
    override suspend fun outstanding(): List<Visit>

    @Query("UPDATE visits SET syncStatus = 'SYNCED' WHERE id = :id")
    override suspend fun acknowledge(id: String)

    @Query("UPDATE visits SET syncStatus = 'FAILED', retryCount = retryCount + 1 WHERE id = :id AND syncStatus != 'SYNCED'")
    override suspend fun fail(id: String)
}

@Database(entities = [Visit::class], version = 1, exportSchema = false)
abstract class ShopBookDatabase : RoomDatabase() {
    abstract fun visits(): VisitDao
}
