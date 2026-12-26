package com.example.data
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Entity(
    tableName = "habits"
)
@Immutable
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "Allgemein",
    val icon: String = "sparkle",
    val color: String = "purple",
    val isNegative: Boolean = false, // true = "Abgewöhnen", false = "Aufbauen"
    val type: String = "BINARY", // "BINARY" (Ja/Nein) or "NUMBER" (Zahlenbasiert)
    val unit: String = "", // e.g. "Liter", "Std", "km"
    val targetValue: Float = 1.0f,
    val frequency: String = "DAILY", // "DAILY", etc.
    val specificDays: String = "", // e.g. "1,3,5" for Monday, Wednesday, Friday
    val startDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val sortOrder: Int = 0,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val customReminders: String = "",
    val isArchived: Boolean = false,
    val description: String = "",
    val clickIncrement: Float = 1.0f,
    val longPressIncrement: Float? = null,
    val minimalViableValue: Float? = null,
    val minimalViableText: String = "",
    val why: String = "",
    val stackedOnHabitId: Int? = null,
    val isFinishable: Boolean = false,
    val totalTargetValue: Float? = null,
    val isCompletedGoal: Boolean = false,
    val completedAt: Long? = null,
    val completionNote: String = "",
    val difficulty: String = "MEDIUM", // "EASY", "MEDIUM", "HARD", "ULTRA"
    @ColumnInfo(defaultValue = "'ACCUMULATE'")
    val challengeMode: String = "ACCUMULATE", // "ACCUMULATE", "STREAK", "SUCCESS_RATE"
    @ColumnInfo(defaultValue = "90")
    val challengeSuccessRate: Int = 90, // e.g. 90%
    val folderId: Int? = null,
    @ColumnInfo(defaultValue = "''")
    val syncUuid: String = "",
    @ColumnInfo(defaultValue = "0")
    val isAggregateSum: Boolean = false,
    @ColumnInfo(defaultValue = "''")
    val scheduleExceptions: String = "",
    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId"]), Index(value = ["date"])]
)
@Immutable
data class HabitLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val date: String, // format: "yyyy-MM-dd"
    val value: Float = 1.0f, // 1.0f for binary complete, or logged amount for numbers
    val timestamp: Long = System.currentTimeMillis(),
    val isPaused: Boolean = false,
    val isMinimalViable: Boolean = false
)

const val SICK_LOG_VALUE: Float = -4f

val HabitLog.isSick: Boolean
    get() = isPaused && value == SICK_LOG_VALUE

@Entity(tableName = "daily_notes")
@Immutable
data class DailyNote(
    @PrimaryKey val date: String, // format: "yyyy-MM-dd"
    val content: String,
    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "time_capsule_notes")
@Immutable
data class TimeCapsuleNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "MONTHLY" or "YEARLY"
    val targetPeriod: String, // format: "yyyy-MM" or "yyyy"
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "milestone_rewards",
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MilestoneReward(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(index = true) val habitId: Int,
    val rewardText: String,
    val description: String = "",
    val isRedeemed: Boolean = false,
    val unlockedAt: Long = 0L,
    val conditionType: String = "", // "STREAK", "COMPLETIONS", "TROPHY_COUPLED"
    val conditionValue: Int = 0, // e.g., 30 for 30 completions
    val trophyId: String = "", // if conditionType == "TROPHY_COUPLED", e.g., "STREAK_BRONZE"
    @ColumnInfo(defaultValue = "''")
    val syncUuid: String = "",
    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis()
) : java.io.Serializable

@Immutable
data class StableHabitLogs(val list: List<HabitLog>)

@Immutable
data class StableHabitList(val list: List<Habit>)

@Immutable
data class StableHabitLogsMap(val map: Map<String, HabitLog>)

@Immutable
data class CalendarCellState(
    val id: String,
    val dayNum: String,
    val isCompleted: Boolean,
    val status: String = "PENDING" // "SUCCESS", "FAILED", "PENDING"
)

@Immutable
data class HabitStatModel(
    val habit: Habit,
    val strength: Int,
    val past7DaysStatuses: List<String>,
    val past7DaysDates: List<String> = emptyList(),
    val monthGridData: List<List<CalendarGridCellData?>>,
    val yearGridData: List<List<CalendarGridCellData>>,
    val yearMonthLabels: List<Pair<Int, String>>
)

@Immutable
data class TargetPeriodStats(
    val actualValue: Float,
    val targetValue: Float,
    val isNumerical: Boolean
)

@Immutable
data class HabitTargetStats(
    val today: TargetPeriodStats,
    val week: TargetPeriodStats,
    val month: TargetPeriodStats,
    val quarter: TargetPeriodStats,
    val year: TargetPeriodStats
)



@Immutable
data class HabitDetailUiState(
    val habit: Habit,
    val currentStreak: Int,
    val longestStreak: Int,
    val strength: Int,
    val thisWeekCount: Int,
    val thisMonthCount: Int,
    val thisYearCount: Int,
    val totalCount: Int,
    val calendarGridRows: List<List<CalendarCellState?>>,
    val monthName: String,
    val canPrevMonth: Boolean = true,
    val canNextMonth: Boolean = true,
    val completionRate: Int = 0,
    val targetStats: HabitTargetStats? = null,
    val weekdayStats: List<Triple<Int, Int, Int>> = emptyList(),
    val weekdayGridData: List<List<Pair<java.time.LocalDate, String>>> = emptyList(),
    val weeksWithMonthLabels: List<String> = emptyList(),
    val hasPendingPastDays: Boolean = false
)

@Immutable
data class PerfectDaysStats(
    val totalPerfectDays: Int = 0,
    val perfectDaysStreak: Int = 0,
    val currentStreak: Int = 0,
    val totalCompletedHabits: Int = 0,
    val totalCompletionRate: Int = 0,
    val hasPendingPastDays: Boolean = false
)

fun isHabitActiveOnDate(
    habit: Habit,
    dateStr: String,
    logs: List<HabitLog>? = null,
    todayStr: String = EffectiveDateHelper.todayString()
): Boolean {
    if (habit.isArchived) return false
    if (habit.isCompletedGoal) {
        val compDateStr = habit.completedAt?.let {
            EffectiveDateHelper.epochMillisToEffectiveDateString(it)
        } ?: EffectiveDateHelper.todayString()
        if (dateStr > compDateStr) return false
    }
    val date = try {
        java.time.LocalDate.parse(dateStr)
    } catch (e: Exception) {
        return false
    }

    val validStart = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
    val startLocalDate = try {
        java.time.Instant.ofEpochMilli(validStart.coerceIn(946684800000L, 4102444800000L))
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    } catch (_: Throwable) {
        EffectiveDateHelper.today()
    }

    if (startLocalDate.isAfter(date)) {
        return false
    }

    if (habit.scheduleExceptions.isNotBlank()) {
        if (HabitScheduleExceptionHelper.isSwappedOutOnDate(habit, dateStr)) return false
        if (HabitScheduleExceptionHelper.isSwappedInOnDate(habit, dateStr)) {
            val deferToAutoEngine = logs != null && HabitSchedulePatternHelper.hasAutoDeferralBehavior(habit)
            if (!deferToAutoEngine) return true
        }
    }

    return isHabitActiveOnBaseSchedule(habit, dateStr, logs, date, startLocalDate, todayStr)
}

fun isHabitActiveOnBaseSchedule(
    habit: Habit,
    dateStr: String,
    logs: List<HabitLog>? = null,
    parsedDate: java.time.LocalDate? = null,
    parsedStartLocalDate: java.time.LocalDate? = null,
    todayStr: String = EffectiveDateHelper.todayString()
): Boolean {
    val date = parsedDate ?: try {
        java.time.LocalDate.parse(dateStr)
    } catch (_: Exception) {
        return false
    }
    val startLocalDate = parsedStartLocalDate ?: run {
        val validStart = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        try {
            java.time.Instant.ofEpochMilli(validStart.coerceIn(946684800000L, 4102444800000L))
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        } catch (_: Throwable) {
            EffectiveDateHelper.today()
        }
    }
    if (startLocalDate.isAfter(date)) return false

    return when (habit.frequency) {
        "DAILY", "TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY",
        HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> true
        "INTERVAL" -> {
            if (HabitSchedulePackageCHelper.isCarryOverHabit(habit) && logs != null) {
                val todayDate = try {
                    java.time.LocalDate.parse(todayStr)
                } catch (_: Exception) {
                    EffectiveDateHelper.today()
                }
                return HabitCarryOverHelper.evaluateDate(
                    habit = habit,
                    targetDate = date,
                    logs = logs,
                    startLocalDate = startLocalDate,
                    todayDate = todayDate
                ).isActive
            }
            when (val spec = HabitSchedulePatternHelper.parseIntervalSpec(habit.specificDays)) {
                is IntervalSpec.ActiveRest -> {
                    HabitSchedulePatternHelper.matchesActiveRest(startLocalDate, date, spec.activeDays, spec.restDays)
                }
                is IntervalSpec.Every -> {
                    if (!spec.isFlexible) {
                        HabitSchedulePatternHelper.matchesFixedInterval(startLocalDate, date, spec)
                    } else if (logs != null) {
                        val todayDate = try {
                            java.time.LocalDate.parse(todayStr)
                        } catch (_: Exception) {
                            EffectiveDateHelper.today()
                        }
                        HabitFlexibleIntervalHelper.evaluateDate(
                            habit = habit,
                            targetDate = date,
                            logs = logs,
                            startLocalDate = startLocalDate,
                            todayDate = todayDate
                        ).isActive
                    } else {
                        HabitSchedulePatternHelper.matchesFixedInterval(startLocalDate, date, spec)
                    }
                }
            }
        }
        "SPECIFIC", "SPECIFIC_DAYS" -> {
            if (HabitSchedulePackageCHelper.isCarryOverHabit(habit) && logs != null) {
                val todayDate = try {
                    java.time.LocalDate.parse(todayStr)
                } catch (_: Exception) {
                    EffectiveDateHelper.today()
                }
                return HabitCarryOverHelper.evaluateDate(
                    habit = habit,
                    targetDate = date,
                    logs = logs,
                    startLocalDate = startLocalDate,
                    todayDate = todayDate
                ).isActive
            }
            val spec = HabitSchedulePackageCHelper.stripCarryOver(habit.specificDays)
            when {
                spec.startsWith("month:") -> {
                    HabitSchedulePatternHelper.parseMonthSpecificSpec(spec).matches(startLocalDate, date)
                }
                spec.startsWith("year:") -> {
                    HabitSchedulePackageBHelper.parseYearSpecificSpec(spec).matches(date)
                }
                else -> {
                    val weekSpec = HabitSchedulePackageBHelper.parseWeekSpecificSpec(spec)
                    HabitSchedulePackageBHelper.matchesWeekSpecific(startLocalDate, date, weekSpec)
                }
            }
        }
        else -> true
    }
}

fun isLogCompleted(habit: Habit, log: HabitLog?): Boolean {
    if (log == null) {
        return false
    }
    if (log.isPaused) {
        return false
    }
    val targetVal = if (log.isMinimalViable && habit.type == "NUMBER" && habit.minimalViableValue != null) {
        habit.minimalViableValue
    } else {
        habit.targetValue
    }
    return when (log.value) {
        -3f -> false
        -2f -> true
        -1f -> false
        0f -> false
        else -> {
            if (habit.type == "BINARY") {
                if (log.value > 0f) !habit.isNegative else false
            } else {
                if (habit.isNegative) {
                    log.value <= targetVal
                } else {
                    log.value >= targetVal
                }
            }
        }
    }
}

fun isLogFailedOrRelapsed(habit: Habit, log: HabitLog?): Boolean {
    if (log == null || log.isPaused) return false
    if (log.value == -1f) return true
    if (log.value == -2f || log.value == -3f || log.value == 0f) return false
    val targetVal = if (log.isMinimalViable && habit.type == "NUMBER" && habit.minimalViableValue != null) {
        habit.minimalViableValue
    } else {
        habit.targetValue
    }
    return if (habit.type == "BINARY") {
        habit.isNegative && log.value > 0f
    } else {
        habit.isNegative && log.value > targetVal
    }
}

fun Habit.isPeriodicFrequency(): Boolean {
    return this.frequency == "TIMES_WEEKLY" ||
        this.frequency == "TIMES_MONTHLY" ||
        this.frequency == "TIMES_YEARLY" ||
        this.frequency == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM
}

fun Habit.getPeriodicTargetCount(defaultTarget: Int = 3): Int {
    if (this.frequency == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
        return HabitSchedulePackageCHelper.parseCustomPeriodicSpec(this.specificDays, defaultTarget).targetCount
    }
    return HabitSchedulePackageBHelper.parsePeriodicSpec(this.specificDays, defaultTarget).targetCount
}

fun Habit.getPeriodicMultiplier(): Int {
    if (this.frequency == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
        return HabitSchedulePackageCHelper.parseCustomPeriodicSpec(this.specificDays).periodAmount
    }
    return HabitSchedulePackageBHelper.parsePeriodicSpec(this.specificDays).periodMultiplier
}

fun Habit.isCalendarPeriodicMode(): Boolean {
    if (this.frequency == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
        return HabitSchedulePackageCHelper.parseCustomPeriodicSpec(this.specificDays).isCalendar
    }
    return HabitSchedulePackageBHelper.parsePeriodicSpec(this.specificDays).isCalendar
}

fun Habit.getApproxPeriodicWindowDays(): Double {
    if (this.frequency == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
        return HabitSchedulePackageCHelper.approxPeriodDays(
            HabitSchedulePackageCHelper.parseCustomPeriodicSpec(this.specificDays)
        )
    }
    val mult = getPeriodicMultiplier().toDouble()
    return when (this.frequency) {
        "TIMES_WEEKLY" -> 7.0 * mult
        "TIMES_MONTHLY" -> 30.0 * mult
        else -> 365.0 * mult
    }
}

fun Habit.resolvePeriodicWindow(
    curDate: java.time.LocalDate,
    habitStartDate: java.time.LocalDate,
    isCalendar: Boolean,
    todayDate: java.time.LocalDate
): PeriodicWindow {
    if (this.frequency == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
        val spec = HabitSchedulePackageCHelper.parseCustomPeriodicSpec(this.specificDays).copy(isCalendar = isCalendar)
        return HabitSchedulePackageCHelper.calculateCustomWindow(spec, curDate, habitStartDate, todayDate)
    }
    return HabitSchedulePackageBHelper.calculatePeriodicWindow(
        frequency = this.frequency,
        periodMultiplier = getPeriodicMultiplier(),
        curDate = curDate,
        habitStartDate = habitStartDate,
        isCalendar = isCalendar,
        todayDate = todayDate
    )
}

fun getLogStatus(
    habit: Habit,
    log: HabitLog?,
    dateStr: String,
    startSdfStr: String,
    todayStr: String,
    isWeeklyTargetReached: Boolean = false,
    logs: List<HabitLog>? = null,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
): String {
    val startOk = dateStr >= startSdfStr && dateStr <= todayStr
    val isActive = if (startOk) isHabitActiveOnDate(habit, dateStr, logs, todayStr) else false
    val isBonus = if (startOk && !isActive && !habit.isArchived) {
        HabitScheduleExceptionHelper.isBonusOnDate(habit, dateStr)
    } else false

    if (!isActive && !isBonus) {
        return "INACTIVE"
    }
    if (log != null && log.isPaused) {
        return "PAUSED"
    }
    if (log != null && isLogFailedOrRelapsed(habit, log)) {
        return "FAILED"
    }
    if (isBonus) {
        if (log != null && isLogCompleted(habit, log)) {
            return "SUCCESS"
        }
        return if (dateStr == todayStr) "PENDING" else "INACTIVE"
    }
    val inPendingWindow = isHabitDateInPendingWindow(habit, dateStr, todayStr, pendingWindowDays)
    if (habit.isPeriodicFrequency()) {
        val targetVal = if (log != null && log.isMinimalViable && habit.type == "NUMBER" && habit.minimalViableValue != null) {
            habit.minimalViableValue
        } else {
            habit.targetValue
        }
        if (habit.isNegative && habit.type == "NUMBER" && habit.isAggregateSum) {
            if (log != null && (log.value == -2f || log.value > 0f)) {
                return if (log.value > targetVal || !isWeeklyTargetReached) "FAILED" else "SUCCESS"
            }
            if (log != null && log.value != -3f && log.value != 0f) {
                return "FAILED"
            }
            if (dateStr == todayStr) {
                return if (isWeeklyTargetReached && log?.value == -3f) "REST" else "PENDING"
            }
            if (isWeeklyTargetReached) return "REST"
            return if (logs != null && inPendingWindow && !PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, logs, todayStr)) "PENDING" else "INACTIVE"
        }
        if (!habit.isNegative && habit.type == "NUMBER" && habit.isAggregateSum) {
            return PeriodicStreakCalculator.evaluatePositiveAggregatePeriodStatus(
                habit = habit,
                log = log,
                dateStr = dateStr,
                todayStr = todayStr,
                logs = logs,
                pendingWindowDays = pendingWindowDays
            )
        }
        if (log != null && isLogCompleted(habit, log)) {
            return "SUCCESS"
        }
        if (log != null && log.value != -3f && log.value != 0f) {
            if (inPendingWindow && !habit.isNegative && habit.type == "NUMBER" && log.value > 0f && log.value < targetVal) {
                return "PENDING"
            }
            return "FAILED"
        }
        if (dateStr == todayStr) {
            return if (isWeeklyTargetReached && log?.value == -3f) "REST" else "PENDING"
        }
        if (isWeeklyTargetReached) return "REST"
        if (!inPendingWindow) {
            return if (logs != null && PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, logs, todayStr)) "INACTIVE" else "FAILED"
        }
        return if (logs != null && !PeriodicStreakCalculator.isPeriodicBufferDay(habit, dateStr, logs, todayStr)) "PENDING" else "INACTIVE"
    }
    if (HabitSchedulePackageCHelper.isAutoDeferralDateCompleted(habit, dateStr, log, logs, todayStr)) {
        return "SUCCESS"
    }
    if (inPendingWindow && (log == null || log.value == 0f || log.value == -3f || (!habit.isNegative && habit.type == "NUMBER" && log.value >= 0f))) {
        return "PENDING"
    }
    return "FAILED"
}

@Immutable
data class ProfileHabitStreak(
    val habit: Habit,
    val longestStreak: Int,
    val totalCompletions: Int = 0
)

@Immutable
data class ProfileStats(
    val totalGlobalCompletions: Int = 0,
    val unlockedCompletions: Int = 0,
    val perfectDaysStreak: Int = 0,
    val unlockedPerfectDays: Int = 0,
    val habitStreaks: List<ProfileHabitStreak> = emptyList(),
    val unlockedHabitStreaks: Int = 0,
    val totalUnlockedCount: Int = 0,
    val totalPossibleCount: Int = 0
)

data class UnlockedAchievementInfo(
    val id: String,
    val type: String, // "STREAK", "COMPLETIONS", "PERFECT_DAYS", "CUSTOM_MILESTONE"
    val tier: String, // "WOOD", "BRONZE", "SILVER", "GOLD", "COMP_10", "PERF_7", etc.
    val title: String,
    val description: String,
    val rewardText: String? = null,
    val rewardDescription: String? = null,
    val habitName: String? = null,
    val habitColor: String? = null,
    val habitIcon: String? = null,
    val milestoneRewardId: Int? = null
)

@Immutable
data class DayRingBreakdown(
    val completedCount: Int = 0,
    val pendingCount: Int = 0,
    val failedCount: Int = 0,
    val pausedCount: Int = 0,
    val partialCreditSum: Float = 0f,
    val totalActiveCount: Int = 0
)

@Immutable
data class OverallCalendarData(
    val statusMap: Map<String, String> = emptyMap(),
    val progressMap: Map<String, Pair<Int, Int>> = emptyMap(),
    val breakdownMap: Map<String, DayRingBreakdown> = emptyMap()
)

@Immutable
data class HabitUiItem(
    val habit: Habit,
    val currentValue: Float,
    val isCompleted: Boolean,
    val isFailed: Boolean,
    val isPaused: Boolean,
    val hasLog: Boolean,
    val isWeeklyTargetReached: Boolean = false,
    val weeklyLoggedCount: Int = 0,
    val weeklyTargetCount: Int = 0,
    val streak: Int = 0,
    val isMinimalViable: Boolean = false,
    val totalAchievedValue: Float = 0f,
    val isGoalTargetReached: Boolean = false,
    val isMonthlyTargetReached: Boolean = false,
    val monthlyLoggedCount: Int = 0,
    val monthlyTargetCount: Int = 0,
    val isWeeklyNumeric: Boolean = false,
    val weeklySum: Float = 0f,
    val isMonthlyNumeric: Boolean = false,
    val monthlySum: Float = 0f,
    val isYearlyTargetReached: Boolean = false,
    val yearlyLoggedCount: Int = 0,
    val yearlyTargetCount: Int = 0,
    val isYearlyNumeric: Boolean = false,
    val yearlySum: Float = 0f,
    val isCustomTargetReached: Boolean = false,
    val customLoggedCount: Int = 0,
    val customTargetCount: Int = 0,
    val isCustomNumeric: Boolean = false,
    val customSum: Float = 0f,
    val isPeriodicBufferOptional: Boolean = false,
    val isSwappedDay: Boolean = false,
    val swapReplacedDate: String? = null,
    val isSwappedOutDay: Boolean = false,
    val swappedToDate: String? = null,
    val isAutoDeferred: Boolean = false,
    val isBonusDay: Boolean = false,
    val isRest: Boolean = false,
    val isSick: Boolean = false,
    val hasPendingPastDays: Boolean = false,
    val isPendingHighlight: Boolean = true,
    val carriedProgressOffset: Float = 0f
)

@Immutable
data class CalendarGridCellData(
    val day: Int,
    val dateStr: String,
    val combinedStatus: String,
    val isToday: Boolean,
    val isFuture: Boolean,
    val total: Int,
    val completed: Int,
    val isOutOfRange: Boolean = false
)

@Immutable
data class HabitFolder(
    val id: Int = 0,
    val name: String = "",
    val icon: String = "folder",
    val color: String = "purple",
    val isCollapsed: Boolean = false,
    val sortOrder: Int = 0,
    val syncUuid: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

typealias HabitWithStats = HabitStatModel
