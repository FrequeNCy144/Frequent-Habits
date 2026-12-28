package com.example.widget

import com.example.data.HabitLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Habits just tapped on a widget. They stay visible and in place for a moment even if their new status
 * is hidden, so the next tap can still change it. Every tap restarts the wait for all of them, which keeps rows
 * from moving while the user is still tapping.
 */
internal object RecentWidgetTaps {
    const val KEEP_VISIBLE_MS = 5_000L

    private val logsBeforeTap = mutableMapOf<Int, List<HabitLog>>()
    private var expiryJob: Job? = null

    /** Tapped habit ids with the logs they had that day before the first tap. */
    @Synchronized
    fun current(): Map<Int, List<HabitLog>> = logsBeforeTap.toMap()

    @Synchronized
    fun record(
        habitIds: Collection<Int>,
        dayLogs: List<HabitLog>,
        scope: CoroutineScope,
        onExpired: () -> Unit
    ) {
        habitIds.forEach { id ->
            if (id !in logsBeforeTap) logsBeforeTap[id] = dayLogs.filter { it.habitId == id }
        }
        expiryJob?.cancel()
        expiryJob = scope.launch {
            delay(KEEP_VISIBLE_MS)
            val expired = synchronized(RecentWidgetTaps) {
                // A tap may have restarted the wait just as this one ended
                isActive.also { if (it) logsBeforeTap.clear() }
            }
            if (expired) onExpired()
        }
    }
}
