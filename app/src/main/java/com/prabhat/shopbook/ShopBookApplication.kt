package com.prabhat.shopbook

import android.app.Application
import androidx.core.content.edit
import androidx.room.Room
import com.prabhat.shopbook.data.*
import com.prabhat.shopbook.sync.*

class ShopBookApplication : Application() {
    private val prefs by lazy { getSharedPreferences("demo", MODE_PRIVATE) }
    var simulateFailure: Boolean
        get() = prefs.getBoolean("fail", false)
        set(value) { prefs.edit { putBoolean("fail", value) } }

    private val dao by lazy {
        Room.databaseBuilder(this, ShopBookDatabase::class.java, "shopbook.db").build().visits()
    }
    val repository by lazy { VisitRepository(dao, SyncScheduler(this)::request) }
    val manager by lazy { SyncManager(dao, FakeVisitApi { simulateFailure }) }
}
