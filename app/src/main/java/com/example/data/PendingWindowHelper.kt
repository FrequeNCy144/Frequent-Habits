package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object PendingWindowPreferences {
    private const val PREFS_NAME = "habits_settings"
    private const val FALLBACK_PREFS_NAME = "habit_app_prefs"
    const val KEY_PENDING_WINDOW_DAYS = "pending_window_days"
    const val DEFAULT_WINDOW_DAYS = 7
    const val MIN_WINDOW_DAYS = 1
    const val MAX_WINDOW_DAYS = 30
    val PRESET_DAYS = listOf(1, 3, 7, 14)

    @Volatile
    private var cachedWindowDays: Int = DEFAULT_WINDOW_DAYS

    @Volatile
    private var isInitialized: Boolean = false

    private val _windowDaysState = MutableStateFlow(DEFAULT_WINDOW_DAYS)
    val windowDaysState: StateFlow<Int> = _windowDaysState.asStateFlow()

    fun init(context: Context) {
        if (!isInitialized) {
            synchronized(this) {
                if (!isInitialized) {
                    loadFromPrefs(context)
                    isInitialized = true
                }
            }
        }
    }

    fun reload(context: Context) {
        synchronized(this) {
            loadFromPrefs(context)
            isInitialized = true
        }
    }

    private fun loadFromPrefs(context: Context) {
        val primary = getPrefs(context)
        val raw = if (primary.contains(KEY_PENDING_WINDOW_DAYS)) {
            primary.getInt(KEY_PENDING_WINDOW_DAYS, DEFAULT_WINDOW_DAYS)
        } else {
            try {
                context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
                    .getInt(KEY_PENDING_WINDOW_DAYS, DEFAULT_WINDOW_DAYS)
            } catch (_: Throwable) {
                DEFAULT_WINDOW_DAYS
            }
        }
        val clamped = raw.coerceIn(MIN_WINDOW_DAYS, MAX_WINDOW_DAYS)
        cachedWindowDays = clamped
        _windowDaysState.value = clamped
    }

    fun currentWindowDays(): Int = cachedWindowDays

    fun getWindowDays(context: Context): Int {
        init(context)
        return cachedWindowDays
    }

    fun setWindowDays(context: Context, days: Int) {
        val clamped = days.coerceIn(MIN_WINDOW_DAYS, MAX_WINDOW_DAYS)
        getPrefs(context).edit()
            .putInt(KEY_PENDING_WINDOW_DAYS, clamped)
            .putLong("settings_updated_at", System.currentTimeMillis())
            .commit()
        try {
            context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_PENDING_WINDOW_DAYS, clamped)
                .commit()
        } catch (_: Throwable) {}

        cachedWindowDays = clamped
        _windowDaysState.value = clamped
        isInitialized = true
    }

    fun setWindowDaysForTest(days: Int) {
        val clamped = days.coerceIn(MIN_WINDOW_DAYS, MAX_WINDOW_DAYS)
        cachedWindowDays = clamped
        _windowDaysState.value = clamped
        isInitialized = true
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}

fun isDateInPendingWindow(
    dateStr: String,
    todayStr: String,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
): Boolean {
    val window = pendingWindowDays.coerceAtLeast(1).toLong()
    val date = try {
        LocalDate.parse(dateStr)
    } catch (_: Exception) {
        return false
    }
    val today = try {
        LocalDate.parse(todayStr)
    } catch (_: Exception) {
        return false
    }
    if (date.isAfter(today)) return false
    val diff = ChronoUnit.DAYS.between(date, today)
    return diff in 0 until window
}

fun habitStartLocalDate(habit: Habit, fallback: LocalDate = EffectiveDateHelper.today()): LocalDate {
    val validStart = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
    return try {
        Instant.ofEpochMilli(validStart.coerceIn(946684800000L, 4102444800000L))
            .atZone(ZoneId.systemDefault()).toLocalDate()
    } catch (_: Throwable) {
        fallback
    }
}

fun habitCreatedEffectiveLocalDate(habit: Habit, fallback: LocalDate = EffectiveDateHelper.today()): LocalDate {
    return try {
        EffectiveDateHelper.epochMillisToEffectiveDate(habit.createdAt)
    } catch (_: Throwable) {
        fallback
    }
}

fun isHabitDateInPendingWindow(
    habit: Habit,
    dateStr: String,
    todayStr: String,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
): Boolean {
    // 1. Standard rolling window check:
    if (isDateInPendingWindow(dateStr, todayStr, pendingWindowDays)) {
        return true
    }
    // 2. Backdated habit grace window:
    // If a habit was created with a past startDate (startDate < createdDate), all active unlogged days
    // between startDate and createdDate are granted an initial pending grace window anchored at createdDate.
    val habitDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { return false }
    val todayDate = try { LocalDate.parse(todayStr) } catch (_: Exception) { return false }
    if (habitDate.isAfter(todayDate)) return false

    val startDate = habitStartLocalDate(habit, todayDate)
    val createdDate = habitCreatedEffectiveLocalDate(habit, todayDate)

    if (createdDate.isAfter(startDate) && habitDate.isBefore(createdDate) && !habitDate.isBefore(startDate)) {
        return isDateInPendingWindow(createdDate.toString(), todayStr, pendingWindowDays)
    }
    return false
}

fun pendingDaysUntilExpiry(
    habit: Habit,
    dateStr: String,
    todayDate: LocalDate,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
): Int {
    val window = pendingWindowDays.coerceAtLeast(1)
    val entryDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { return Int.MAX_VALUE }
    val startDate = habitStartLocalDate(habit, todayDate)
    val createdDate = habitCreatedEffectiveLocalDate(habit, todayDate)

    val anchorDate = if (createdDate.isAfter(startDate) && entryDate.isBefore(createdDate) && !entryDate.isBefore(startDate)) {
        createdDate
    } else {
        entryDate
    }
    val ageDays = ChronoUnit.DAYS.between(anchorDate, todayDate).toInt()
    return (window - ageDays).coerceAtLeast(1)
}

fun minDaysUntilExpiryForDate(
    entries: List<PendingCatchUpEntry>,
    dateStr: String,
    todayDate: LocalDate,
    windowDays: Int
): Int {
    if (entries.isEmpty()) {
        val entryDate = try { LocalDate.parse(dateStr) } catch (_: Exception) { return Int.MAX_VALUE }
        val age = ChronoUnit.DAYS.between(entryDate, todayDate).toInt()
        return (windowDays - age).coerceAtLeast(1)
    }
    return entries.minOfOrNull { pendingDaysUntilExpiry(it.habit, it.dateStr, todayDate, windowDays) } ?: Int.MAX_VALUE
}

data class HabitStreakResult(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val hasPendingPastDays: Boolean = false
)

data class PendingCatchUpEntry(
    val habit: Habit,
    val dateStr: String,
    val currentValue: Float = 0f,
    val isMinimalViable: Boolean = false,
    val isPeriodicTargetReached: Boolean = false
)

data class PendingCatchUpSummary(
    val todayPendingCount: Int = 0,
    val pastPendingCount: Int = 0,
    val pastEntries: List<PendingCatchUpEntry> = emptyList(),
    val minDaysUntilExpiry: Int? = null,
    val expiringSoonCount: Int = 0
)

object PendingCatchUpCalculator {

    fun calculate(
        habits: List<Habit>,
        logs: List<HabitLog>,
        todayStr: String = EffectiveDateHelper.todayString(),
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): PendingCatchUpSummary {
        val nonArchived = habits.filter { !it.isArchived }
        if (nonArchived.isEmpty()) return PendingCatchUpSummary()

        val todayDate = try {
            LocalDate.parse(todayStr)
        } catch (_: Exception) {
            EffectiveDateHelper.today()
        }
        val window = pendingWindowDays.coerceAtLeast(1)
        val logsByHabit = logs.groupBy { it.habitId }
        val logsByDateAndHabit = logs.groupBy { it.date }.mapValues { entry ->
            entry.value.associateBy { it.habitId }
        }

        val hasAnyBackdatedGrace = nonArchived.any { habit ->
            val startLocalDate = habitStartLocalDate(habit, todayDate)
            val createdDate = habitCreatedEffectiveLocalDate(habit, todayDate)
            createdDate.isAfter(startLocalDate) && isDateInPendingWindow(createdDate.toString(), todayStr, window)
        }

        val minDateToScan = if (hasAnyBackdatedGrace) {
            val oldestBackdatedStart = nonArchived.filter { habit ->
                val startLocalDate = habitStartLocalDate(habit, todayDate)
                val createdDate = habitCreatedEffectiveLocalDate(habit, todayDate)
                createdDate.isAfter(startLocalDate) && isDateInPendingWindow(createdDate.toString(), todayStr, window)
            }.minOfOrNull { habitStartLocalDate(it, todayDate) } ?: todayDate.minusDays((window - 1).toLong())
            oldestBackdatedStart.coerceAtLeast(todayDate.minusYears(3))
        } else {
            todayDate.minusDays((window - 1).toLong())
        }

        val maxOffset = ChronoUnit.DAYS.between(minDateToScan, todayDate).toInt().coerceAtLeast(window - 1)

        var todayPendingCount = 0
        val pastEntries = mutableListOf<PendingCatchUpEntry>()

        for (offset in 0..maxOffset) {
            val date = todayDate.minusDays(offset.toLong())
            val dateStr = date.toString()
            val dayLogs = logsByDateAndHabit[dateStr] ?: emptyMap()

            for (habit in nonArchived) {
                val isCompletedInFuture = if (habit.isFinishable && habit.isCompletedGoal && habit.completedAt != null) {
                    val compDateStr = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
                    dateStr > compDateStr
                } else {
                    false
                }
                if (isCompletedInFuture) continue

                val habitLogs = logsByHabit[habit.id].orEmpty()
                if (!isHabitActiveOnDate(habit, dateStr, habitLogs, todayStr)) continue

                val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
                val startSdfStr = try {
                    Instant.ofEpochMilli(validStartMillis.coerceIn(946684800000L, 4102444800000L))
                        .atZone(ZoneId.systemDefault()).toLocalDate().toString()
                } catch (_: Throwable) {
                    todayStr
                }
                if (dateStr < startSdfStr) continue

                val log = dayLogs[habit.id]
                if (log != null && log.isPaused) continue

                val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
                val isBufferOptional = isPeriodic && PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, habitLogs, todayStr)
                if (isBufferOptional) continue

                val isPeriodicMet = isPeriodic && PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, habitLogs, todayStr)
                val status = getLogStatus(
                    habit = habit,
                    log = log,
                    dateStr = dateStr,
                    startSdfStr = startSdfStr,
                    todayStr = todayStr,
                    isWeeklyTargetReached = isPeriodicMet,
                    logs = habitLogs,
                    pendingWindowDays = window
                )

                if (status == "PENDING") {
                    if (offset == 0) {
                        todayPendingCount++
                    } else {
                        pastEntries.add(
                            PendingCatchUpEntry(
                                habit = habit,
                                dateStr = dateStr,
                                currentValue = log?.value ?: 0f,
                                isMinimalViable = log?.isMinimalViable == true,
                                isPeriodicTargetReached = isPeriodicMet
                            )
                        )
                    }
                }
            }
        }

        val sortedEntries = pastEntries.sortedWith(
            compareByDescending<PendingCatchUpEntry> { it.dateStr }
                .thenBy { it.habit.sortOrder }
                .thenBy { it.habit.id }
        )

        var minDaysUntilExpiry: Int? = null
        var expiringSoonCount = 0
        for (entry in sortedEntries) {
            val daysLeft = pendingDaysUntilExpiry(entry.habit, entry.dateStr, todayDate, window)
            if (minDaysUntilExpiry == null || daysLeft < minDaysUntilExpiry) {
                minDaysUntilExpiry = daysLeft
            }
            if (daysLeft <= 2) {
                expiringSoonCount++
            }
        }

        return PendingCatchUpSummary(
            todayPendingCount = todayPendingCount,
            pastPendingCount = sortedEntries.size,
            pastEntries = sortedEntries,
            minDaysUntilExpiry = minDaysUntilExpiry,
            expiringSoonCount = expiringSoonCount
        )
    }

    fun getPendingPastDates(
        habits: List<Habit>,
        logs: List<HabitLog>,
        todayStr: String = EffectiveDateHelper.todayString(),
        pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
    ): Set<String> {
        return calculate(habits, logs, todayStr, pendingWindowDays)
            .pastEntries
            .mapTo(mutableSetOf()) { it.dateStr }
    }
}
