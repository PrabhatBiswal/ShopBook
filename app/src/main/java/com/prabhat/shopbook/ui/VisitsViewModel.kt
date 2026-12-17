package com.prabhat.shopbook.ui

import androidx.compose.runtime.*
import androidx.lifecycle.*
import com.prabhat.shopbook.ShopBookApplication
import com.prabhat.shopbook.data.Visit
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import java.util.Calendar

class VisitsViewModel(private val app: ShopBookApplication) : ViewModel() {
    private val repository = app.repository
    var editing by mutableStateOf(false)
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    var failures by mutableStateOf(app.simulateFailure)
        private set
    val messages = Channel<String>(Channel.BUFFERED)

    data class Day(val start: Long, val visits: List<Visit>)

    val today = flow {
        while (true) {
            val clock = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = clock.timeInMillis
            clock.add(Calendar.DAY_OF_MONTH, 1)
            val end = clock.timeInMillis
            withTimeoutOrNull((end - System.currentTimeMillis()).coerceAtLeast(1)) {
                repository.today(start, end).collect { emit(Day(start, it)) }
            }
        }
    }

    fun save(name: String, outcome: String, note: String) {
        if (saving) return
        if (name.isBlank() || outcome.isBlank()) {
            error = "Enter a shop name and choose an outcome."
            return
        }
        saving = true
        error = null
        viewModelScope.launch {
            try {
                val scheduled = repository.save(Visit(name.trim(), outcome, note.trim()))
                editing = false
                messages.send(if (scheduled) "Visit saved on this device" else "Visit saved. Reopen ShopBook to schedule sync.")
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                error = "Couldn’t save this visit. Try again."
            } finally {
                saving = false
            }
        }
    }

    fun simulate(enabled: Boolean) {
        app.simulateFailure = enabled
        failures = enabled
        if (!enabled) retry()
    }

    fun retry() {
        viewModelScope.launch {
            messages.send(if (repository.retry()) "Sync requested for unsynced visits" else "Couldn’t schedule sync. Try again.")
        }
    }
}
