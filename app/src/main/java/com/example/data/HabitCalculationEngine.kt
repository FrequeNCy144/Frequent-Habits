package com.example.data

import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

object HabitCalculationEngine {

    private val epochDaysCache = ConcurrentHashMap<String, Int>()

    fun dateToEpochDaysFast(dateStr: String): Int {
        return epochDaysCache.getOrPut(dateStr) {
            try {
                val parts = dateStr.split("-")
                if (parts.size == 3) {
                    val year = parts[0].toInt()
                    val month = parts[1].toInt()
                    val day = parts[2].toInt()
                    LocalDate.of(year, month, day).toEpochDay().toInt()
                } else {
                    0
                }
            } catch (e: Exception) {
                0
            }
        }
    }

    fun millisToEpochDays(millis: Long): Int {
        return try {
            val instant = java.time.Instant.ofEpochMilli(millis)
            val zoneId = ZoneId.systemDefault()
            instant.atZone(zoneId).toLocalDate().toEpochDay().toInt()
        } catch (e: Exception) {
            (millis / 86400000L).toInt()
        }
    }
    fun calculateStreak(habit: Habit, logs: List<HabitLog>, targetDateStr: String? = null): Pair<Int, Int> {
        // Return (currentStreak, longestStreak)
        val validStartMillis = if (habit.startDate > 946684800000L) {
            habit.startDate
        } else if (habit.createdAt > 946684800000L) {
            habit.createdAt
        } else {
            System.currentTimeMillis()
        }
        val startSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val startSdfStr = startSdf.format(Date(validStartMillis))

        val targetMaxDateStr = targetDateStr ?: "9999-12-31"
        val habitLogs = logs.filter { it.habitId == habit.id && it.date >= startSdfStr && it.date <= targetMaxDateStr }
        if (habitLogs.isEmpty() && !habit.isNegative) return 0 to 0

        val completedDates = mutableSetOf<String>()
        val loggedDates = mutableSetOf<String>()
        val pausedDates = mutableSetOf<String>()
        val failedDates = mutableSetOf<String>()
        habitLogs.forEach { log ->
            if (log.isPaused) {
                pausedDates.add(log.date)
            }
            if (log.value == -1f) {
                failedDates.add(log.date)
            }
            val isCompleted = isLogCompleted(habit, log)
            if (isCompleted && !log.isPaused) {
                completedDates.add(log.date)
            }
            if (!log.isPaused) {
                loggedDates.add(log.date)
            }
        }

        val periodicResult = PeriodicStreakCalculator.calculatePeriodicStreak(
            habit = habit,
            logs = logs,
            validStartMillis = validStartMillis,
            targetDateStr = targetDateStr,
            completedDates = completedDates,
            failedDates = failedDates,
            pausedDates = pausedDates
        )
        if (periodicResult != null) {
            return periodicResult
        }

        if (habit.isNegative && loggedDates.isEmpty() && validStartMillis >= System.currentTimeMillis()) return 0 to 0

        val actualTodayEpoch = millisToEpochDays(System.currentTimeMillis())
        val targetEpoch = if (targetDateStr != null) dateToEpochDaysFast(targetDateStr) else actualTodayEpoch
        val todayEpoch = targetEpoch.coerceAtMost(actualTodayEpoch)
        val startEpoch = millisToEpochDays(validStartMillis)

        if (startEpoch > todayEpoch) return 0 to 0

        val completedEpochDays = completedDates.map { dateToEpochDaysFast(it) }.toSet()
        val loggedEpochDays = loggedDates.map { dateToEpochDaysFast(it) }.toSet()
        val pausedEpochDays = pausedDates.map { dateToEpochDaysFast(it) }.toSet()

        val getDayStr = { ep: Int ->
            val localDate = java.time.LocalDate.ofEpochDay(ep.toLong())
            String.format(Locale.US, "%04d-%02d-%02d", localDate.year, localDate.monthValue, localDate.dayOfMonth)
        }

        var longest = 0
        var tempStreak = 0

        for (d in startEpoch..todayEpoch) {
            val dStr = getDayStr(d)
            if (!isHabitActiveOnDate(habit, dStr) || pausedEpochDays.contains(d)) {
                continue
            }

            val successful = if (habit.isNegative) {
                !loggedEpochDays.contains(d) || completedEpochDays.contains(d)
            } else {
                completedEpochDays.contains(d)
            }

            if (successful) {
                tempStreak++
                if (tempStreak > longest) longest = tempStreak
            } else {
                tempStreak = 0
            }
        }

        // Current streak backwards
        var currentStreak = 0
        var cursor = todayEpoch
        var continueChecking = true

        while (continueChecking && cursor >= startEpoch) {
            val dStr = getDayStr(cursor)
            if (!isHabitActiveOnDate(habit, dStr) || pausedEpochDays.contains(cursor)) {
                cursor--
                continue
            }

            val successful = if (habit.isNegative) {
                !loggedEpochDays.contains(cursor) || completedEpochDays.contains(cursor)
            } else {
                completedEpochDays.contains(cursor)
            }

            if (successful) {
                currentStreak++
                cursor--
            } else {
                if (cursor == todayEpoch) {
                    // Check yesterday (and skip inactive days)
                    var prev = cursor - 1
                    var prevStr = getDayStr(prev)
                    while (prev >= startEpoch && (!isHabitActiveOnDate(habit, prevStr) || pausedEpochDays.contains(prev))) {
                        prev--
                        if (prev >= startEpoch) {
                            prevStr = getDayStr(prev)
                        }
                    }
                    
                    val yesterdaySuccessful = if (prev >= startEpoch) {
                        if (habit.isNegative) {
                            !loggedEpochDays.contains(prev) || completedEpochDays.contains(prev)
                        } else {
                            completedEpochDays.contains(prev)
                        }
                    } else {
                        false
                    }

                    if (yesterdaySuccessful && prev >= startEpoch) {
                        cursor = prev
                    } else {
                        continueChecking = false
                    }
                } else {
                    continueChecking = false
                }
            }
        }

        return currentStreak to longest
    }

    fun calculateTotalStrength(habits: List<Habit>, logs: List<HabitLog>): Int {
        if (habits.isEmpty()) return 0
        // Calculate average strength score of all habits
        val strengths = habits.map { calculateHabitStrength(it, logs) }
        return strengths.average().toInt().coerceIn(0, 100)
    }

    fun calculateHabitStrength(habit: Habit, logs: List<HabitLog>, todayStr: String? = null): Int {
        return com.example.data.calculateHabitStrength(habit, logs, todayStr)
    }

    fun calculateCompletionRate(habit: Habit, logs: List<HabitLog>, todayStr: String? = null): Int {
        return HabitCompletionCalculators.calculateCompletionRate(habit, logs, todayStr)
    }

    fun getCompletedLogsCount(habit: Habit, logs: List<HabitLog>, period: String, referenceTimeMs: Long? = null): Int {
        return HabitCompletionCalculators.getCompletedLogsCount(habit, logs, period, referenceTimeMs)
    }

    // Helper functions for dates
    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun calculatePerfectDaysStats(habits: List<Habit>, logs: List<HabitLog>, targetDateStr: String? = null): PerfectDaysStats {
        if (habits.isEmpty()) return PerfectDaysStats(0, 0, 0, 0)

        val actualTodayEpoch = millisToEpochDays(System.currentTimeMillis())
        val targetEpoch = if (targetDateStr != null) dateToEpochDaysFast(targetDateStr) else actualTodayEpoch
        val todayEpoch = targetEpoch.coerceAtMost(actualTodayEpoch)
        
        // Oldest start epoch
        var oldestStartEpoch = todayEpoch
        habits.forEach { habit ->
            val validStartMillis = if (habit.startDate > 946684800000L) {
                habit.startDate
            } else if (habit.createdAt > 946684800000L) {
                habit.createdAt
            } else {
                System.currentTimeMillis()
            }
            val startEpoch = millisToEpochDays(validStartMillis)
            if (startEpoch < oldestStartEpoch) {
                oldestStartEpoch = startEpoch
            }
        }


        if (oldestStartEpoch > todayEpoch) return PerfectDaysStats(0, 0, 0, 0)

        // Pre-group logs by date for fast lookup
        val logsByDateAndHabit = logs.groupBy { it.date }.mapValues { entry ->
            entry.value.associateBy { it.habitId }
        }

        var totalPerfectDays = 0
        var perfectDaysStreak = 0
        var currentPerfectStreak = 0

        var totalCompletedCompletions = 0
        var totalPossibleCompletions = 0

        for (epochDay in oldestStartEpoch..todayEpoch) {
            val date = java.time.LocalDate.ofEpochDay(epochDay.toLong())
            val dateStr = String.format(Locale.US, "%04d-%02d-%02d", date.year, date.monthValue, date.dayOfMonth)
            val dateMillis = date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()

            val activeHabits = habits.filter { habit ->
                isHabitActiveOnDate(habit, dateStr)
            }

            if (activeHabits.isEmpty()) {
                continue
            }

            val dayLogs = logsByDateAndHabit[dateStr] ?: emptyMap()
            var allCompletedThisDay = true
            var checkedAnyOnDay = false

            activeHabits.forEach { habit ->
                if (habit.frequency == "TIMES_WEEKLY" || habit.frequency == "TIMES_MONTHLY" || habit.frequency == "TIMES_YEARLY") {
                    return@forEach
                }
                val log = dayLogs[habit.id]
                val isPaused = log != null && log.isPaused
                if (!isPaused) {
                    checkedAnyOnDay = true
                    totalPossibleCompletions++
                    val successful = if (log != null) {
                        when (log.value) {
                            -1f -> false
                            -2f -> true
                            else -> {
                                if (habit.type == "BINARY") {
                                    if (habit.isNegative) false else true
                                } else {
                                    if (habit.isNegative) log.value < habit.targetValue else log.value >= habit.targetValue
                                }
                            }
                        }
                    } else {
                        habit.isNegative
                    }

                    if (successful) {
                        totalCompletedCompletions++
                    } else {
                        allCompletedThisDay = false
                    }
                }
            }

            if (checkedAnyOnDay && allCompletedThisDay) {
                totalPerfectDays++
                currentPerfectStreak++
                if (currentPerfectStreak > perfectDaysStreak) {
                    perfectDaysStreak = currentPerfectStreak
                }
            } else if (checkedAnyOnDay) {
                if (epochDay < actualTodayEpoch) {
                    currentPerfectStreak = 0
                }
            }
        }

        val completionRate = if (totalPossibleCompletions > 0) {
            (totalCompletedCompletions.toFloat() / totalPossibleCompletions.toFloat() * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }

        return PerfectDaysStats(
            totalPerfectDays = totalPerfectDays,
            perfectDaysStreak = perfectDaysStreak,
            currentStreak = currentPerfectStreak,
            totalCompletedHabits = totalCompletedCompletions,
            totalCompletionRate = completionRate
        )
    }

    fun calculateTotalAchievedValue(habit: Habit, logs: List<HabitLog>): Float {
        if (habit.isNegative) {
            return ChallengeCalculationEngine.calculateTotalAchieved(habit, logs)
        }
        val habitLogs = logs.filter { it.habitId == habit.id }
        if (habit.type == "NUMBER" || habit.type == "NUMERICAL") {
            return habitLogs.filter { it.value > 0f && !it.isPaused }.sumOf { it.value.toDouble() }.toFloat()
        }
        return habitLogs.count { isLogCompleted(habit, it) }.toFloat()
    }

    fun isGoalTargetReached(habit: Habit, logs: List<HabitLog>): Boolean {
        return ChallengeCalculationEngine.isGoalTargetReached(habit, logs)
    }

    private val dateToMillisCache = java.util.concurrent.ConcurrentHashMap<String, Long>()

    private fun parseDateStringToMillis(dateStr: String): Long {
        return dateToMillisCache.getOrPut(dateStr) {
            try {
                val parts = dateStr.split("-")
                if (parts.size == 3) {
                    val year = parts[0].toInt()
                    val month = parts[1].toInt()
                    val day = parts[2].toInt()
                    val localDate = java.time.LocalDate.of(year, month, day)
                    localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                } else {
                    System.currentTimeMillis()
                }
            } catch (e: Exception) {
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    sdf.parse(dateStr)?.time ?: System.currentTimeMillis()
                } catch (ex: Exception) {
                    System.currentTimeMillis()
                }
            }
        }
    }

    // Achievement Unlocked Popup State
    private val achievementQueue = MutableStateFlow<List<com.example.data.UnlockedAchievementInfo>>(emptyList())
    private val _newlyUnlockedAchievement = MutableStateFlow<com.example.data.UnlockedAchievementInfo?>(null)
    val newlyUnlockedAchievement: StateFlow<com.example.data.UnlockedAchievementInfo?> = _newlyUnlockedAchievement.asStateFlow()

    private var knownUnlockedAchievementIds: MutableSet<String>? = null

}
