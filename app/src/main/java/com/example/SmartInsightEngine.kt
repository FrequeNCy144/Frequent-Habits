package com.example

import android.content.Context
import com.example.data.Habit
import com.example.data.HabitCalculationEngine
import com.example.data.HabitLog
import com.example.data.PendingWindowPreferences
import com.example.data.calculateHabitStrength
import com.example.data.getLogStatus
import com.example.data.isLogCompleted
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

enum class SmartInsightIconType {
    REVIEW,
    COMPLETION,
    BOLT,
    TRENDING_UP,
    FIRE,
    TARGET,
    STAR,
    SPARKLE,
    LIGHTBULB,
    TRENDING_DOWN,
    DATE_RANGE,
    CHART,
    ARROW_UP,
    CATCH_UP
}

data class SmartInsight(
    val type: String,
    val text: String,
    val cleanText: String,
    val iconType: SmartInsightIconType,
    val isReviewPrompt: Boolean = false,
    val reviewYear: Int? = null,
    val reviewMonth: Int? = null,
    val isCatchUpPrompt: Boolean = false,
    val id: String = type,
    val priority: Int = 50,
    val isOneTimeMilestone: Boolean = false,
    val idCooldownDays: Int = 0
)

object SmartInsightEngine {

    const val REQUIRED_LOGGED_DAYS = 7
    private const val PREFS_NAME = "habits_settings"
    private const val KEY_DISMISSED_MILESTONES = "dismissed_insight_milestones"
    private const val KEY_DISMISSED_DAY_PREFIX = "dismissed_insights_"
    private const val KEY_COOLDOWN_PREFIX = "insight_cooldown_"
    private const val KEY_ID_COOLDOWN_PREFIX = "insight_id_cooldown_"
    private const val MAX_REGULAR_STACK_INSIGHTS = 3

    private val TOTAL_COMPLETION_MILESTONES = listOf(
        25, 50, 75, 100, 150, 200, 250, 300, 400, 500, 750, 1000, 1500, 2000, 2500, 3000, 5000, 7500, 10000
    )
    private val HABIT_COMPLETION_MILESTONES = listOf(
        25, 50, 100, 150, 200, 250, 365, 500, 750, 1000, 1500, 2000
    )
    private val PERFECT_STREAK_MILESTONES = setOf(
        3, 5, 7, 10, 14, 21, 30, 50, 66, 75, 100, 150, 200, 365
    )
    private val HABIT_STREAK_MILESTONES = setOf(
        7, 14, 21, 30, 50, 66, 75, 100, 150, 200, 365
    )
    private val NUMERIC_MILESTONES = listOf(
        10L, 25L, 50L, 100L, 250L, 500L, 1_000L, 2_500L, 5_000L,
        10_000L, 25_000L, 50_000L, 100_000L, 250_000L, 500_000L, 1_000_000L
    )
    private val MASTERY_TIERS = listOf(95, 85)

    fun getUniqueLoggedDaysCount(allLogs: List<HabitLog>): Int {
        return allLogs
            .filter { !it.isPaused && (it.value > 0f || it.value == -2f || it.value == -1f) }
            .map { it.date }
            .distinct()
            .size
    }

    fun hasUnlockedSmartInsights(allLogs: List<HabitLog>): Boolean {
        return getUniqueLoggedDaysCount(allLogs) >= REQUIRED_LOGGED_DAYS
    }

    private fun isCompletedInsightLog(log: HabitLog, habitsById: Map<Int, Habit>): Boolean {
        if (log.isPaused) return false
        val habit = habitsById[log.habitId] ?: return log.value > 0f
        return isLogCompleted(habit, log)
    }

    private fun parseDate(dateStr: String): LocalDate? = try {
        LocalDate.parse(dateStr)
    } catch (_: Exception) {
        null
    }

    private fun habitStartLocalDate(habit: Habit): LocalDate {
        val validStart = when {
            habit.startDate > 946684800000L -> habit.startDate
            habit.createdAt > 946684800000L -> habit.createdAt
            else -> System.currentTimeMillis()
        }
        return try {
            Instant.ofEpochMilli(validStart.coerceIn(946684800000L, 4102444800000L))
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        } catch (_: Throwable) {
            LocalDate.now()
        }
    }

    private fun cooldownDaysForType(type: String): Int = when (type) {
        "REVIEW_PROMPT", "CATCH_UP_PENDING" -> 0
        "PERFECT_DAYS_STREAK" -> 7
        "COMEBACK" -> 14
        "RECORD_WEEK", "MONTH_OVER_MONTH", "WEEK_OVER_WEEK", "HABIT_IMPROVEMENT" -> 21
        "HABIT_SYNERGY", "WEEKEND_VS_WEEKDAY", "MOST_ACTIVE_DAY", "LEAST_ACTIVE_DAY",
        "COMPLETION_RATE", "LOWEST_PERFORMER" -> 30
        else -> 21
    }

    fun isInsightTypeInCooldown(context: Context, type: String, todayDateString: String): Boolean {
        val cooldownDays = cooldownDaysForType(type)
        if (cooldownDays <= 0) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastShown = prefs.getString("$KEY_COOLDOWN_PREFIX$type", null) ?: return false
        val d1 = parseDate(lastShown) ?: return false
        val d2 = parseDate(todayDateString) ?: return false
        val diffDays = ChronoUnit.DAYS.between(d1, d2).toInt()
        return diffDays in 1 until cooldownDays
    }

    private fun isInsightIdInCooldown(context: Context, id: String, cooldownDays: Int, todayDateString: String): Boolean {
        if (cooldownDays <= 0) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastDate = prefs.getString("$KEY_ID_COOLDOWN_PREFIX$id", null) ?: return false
        val d1 = parseDate(lastDate) ?: return false
        val d2 = parseDate(todayDateString) ?: return false
        val diffDays = ChronoUnit.DAYS.between(d1, d2).toInt()
        return diffDays in 0 until cooldownDays
    }

    private fun isMilestoneDismissed(context: Context, id: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_DISMISSED_MILESTONES, emptySet()) ?: emptySet()
        return id in set
    }

    fun isInsightDismissed(context: Context, insight: SmartInsight, todayDateString: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val todayDismissed = prefs.getStringSet("$KEY_DISMISSED_DAY_PREFIX$todayDateString", emptySet()) ?: emptySet()
        if (insight.id in todayDismissed) return true
        if (insight.isOneTimeMilestone && isMilestoneDismissed(context, insight.id)) return true
        if (insight.idCooldownDays > 0 && isInsightIdInCooldown(context, insight.id, insight.idCooldownDays, todayDateString)) return true
        return false
    }

    fun dismissInsight(context: Context, insight: SmartInsight, todayDateString: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val todayKey = "$KEY_DISMISSED_DAY_PREFIX$todayDateString"
        val updatedToday = (prefs.getStringSet(todayKey, emptySet()) ?: emptySet()).toMutableSet()
        updatedToday.add(insight.id)

        val editor = prefs.edit().putStringSet(todayKey, updatedToday)

        if (insight.isOneTimeMilestone) {
            val updatedMilestones = (prefs.getStringSet(KEY_DISMISSED_MILESTONES, emptySet()) ?: emptySet()).toMutableSet()
            updatedMilestones.add(insight.id)
            editor.putStringSet(KEY_DISMISSED_MILESTONES, updatedMilestones)
        }

        if (insight.idCooldownDays > 0) {
            editor.putString("$KEY_ID_COOLDOWN_PREFIX${insight.id}", todayDateString)
        }

        if (!insight.isCatchUpPrompt && !insight.isReviewPrompt && !insight.isOneTimeMilestone && insight.idCooldownDays == 0) {
            editor.putString("$KEY_COOLDOWN_PREFIX${insight.type}", todayDateString)
        }

        // Clean up stale daily dismissed sets from previous days
        val todayDate = parseDate(todayDateString)
        if (todayDate != null) {
            prefs.all.keys.forEach { key ->
                if (key.startsWith(KEY_DISMISSED_DAY_PREFIX) && key != todayKey) {
                    val keyDate = parseDate(key.removePrefix(KEY_DISMISSED_DAY_PREFIX))
                    if (keyDate == null || ChronoUnit.DAYS.between(keyDate, todayDate) > 2L) {
                        editor.remove(key)
                    }
                }
            }
        }
        editor.apply()
    }

    fun recordInsightTypeShown(context: Context, type: String, todayDateString: String) {
        if (cooldownDaysForType(type) <= 0) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("$KEY_COOLDOWN_PREFIX$type", todayDateString).apply()
    }

    fun recordInsightShown(context: Context, insight: SmartInsight, todayDateString: String) {
        if (insight.isCatchUpPrompt || insight.isReviewPrompt || insight.isOneTimeMilestone || insight.idCooldownDays > 0) {
            return
        }
        recordInsightTypeShown(context, insight.type, todayDateString)
    }

    fun generateInsights(
        context: Context,
        allHabits: List<Habit>,
        allLogs: List<HabitLog>,
        language: String,
        userName: String = "",
        todayDateString: String,
        currentStreak: Int = 0,
        completionRate: Int = 0,
        dismissedReviews: Set<String> = emptySet(),
        checkCooldowns: Boolean = true,
        pendingCatchUpCount: Int = 0,
        pendingCatchUpDaysCount: Int = 0,
        pendingMinDaysUntilExpiry: Int? = null,
        includeCatchUpInsight: Boolean = true,
        longestStreak: Int = 0,
        pendingTodayCount: Int = 0,
        allowStrictSameDayCatchUp: Boolean = false
    ): List<SmartInsight> {
        val list = mutableListOf<SmartInsight>()
        val greeting = if (userName.isNotBlank()) "Hey $userName, " else ""

        // 0. Urgent Catch-Up prompt (allowed even before 7-day unlock)
        if (includeCatchUpInsight &&
            pendingCatchUpCount > 0 &&
            pendingMinDaysUntilExpiry != null &&
            pendingMinDaysUntilExpiry <= 2
        ) {
            val text = SmartInsightTexts.catchUp(language, greeting, pendingMinDaysUntilExpiry)
            list.add(
                SmartInsight(
                    type = "CATCH_UP_PENDING",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.CATCH_UP,
                    isCatchUpPrompt = true,
                    id = "CATCH_UP_PENDING",
                    priority = 90
                )
            )
        } else if (includeCatchUpInsight &&
            allowStrictSameDayCatchUp &&
            pendingCatchUpCount == 0 &&
            pendingTodayCount > 0
        ) {
            val text = SmartInsightTexts.strictTodayReminder(language, greeting, pendingTodayCount)
            list.add(
                SmartInsight(
                    type = "CATCH_UP_PENDING",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.CATCH_UP,
                    isCatchUpPrompt = true,
                    id = "STRICT_TODAY_REMINDER",
                    priority = 90
                )
            )
        }

        if (!hasUnlockedSmartInsights(allLogs)) {
            return list
        }

        val todayLocal = parseDate(todayDateString) ?: return list
        val habitsById = allHabits.associateBy { it.id }
        val activeHabits = allHabits.filter { !it.isArchived && !it.isCompletedGoal }
        val pendingWindowDays = PendingWindowPreferences.getWindowDays(context)

        // Pre-parse completed logs up to today (ignore any future-dated entries)
        val completedLogsWithDate = allLogs.mapNotNull { log ->
            if (!isCompletedInsightLog(log, habitsById)) return@mapNotNull null
            val date = parseDate(log.date) ?: return@mapNotNull null
            if (date.isAfter(todayLocal)) return@mapNotNull null
            log to date
        }
        val uniqueLoggedDays = getUniqueLoggedDaysCount(allLogs)
        val logsByHabitId = allLogs.groupBy { it.habitId }
        val logMapsByHabitId = logsByHabitId.mapValues { (_, logs) -> logs.associateBy { it.date } }
        val startDateByHabitId = activeHabits.associate { it.id to habitStartLocalDate(it) }

        fun canEmitType(type: String): Boolean =
            !checkCooldowns || !isInsightTypeInCooldown(context, type, todayDateString)

        fun canEmitMilestone(id: String): Boolean =
            !checkCooldowns || !isMilestoneDismissed(context, id)

        fun canEmitIdCooldown(id: String, days: Int): Boolean =
            !checkCooldowns || !isInsightIdInCooldown(context, id, days, todayDateString)

        // 1. Scheduled Reviews (Yearly & Monthly evaluated independently — both can stack in early Jan!)
        addReviewInsights(list, todayLocal, allLogs, dismissedReviews, language, greeting)

        // 2. Perfect Days Streak (milestone or new personal record >= 5)
        addPerfectStreakInsight(
            list, currentStreak, longestStreak, language, greeting,
            canEmitType = ::canEmitType, canEmitIdCooldown = ::canEmitIdCooldown
        )

        // 3. Habit Streak Milestone (e.g. 7, 14, 21, 30, 50, 66, 100...)
        addHabitStreakMilestone(
            list, activeHabits, logsByHabitId, todayDateString, pendingWindowDays,
            language, greeting, ::canEmitIdCooldown
        )

        // 4. Total Completions Milestone (crossed in the last 2 days)
        addTotalCompletionsMilestone(
            list, completedLogsWithDate, todayLocal, language, greeting, ::canEmitMilestone
        )

        // 5. Individual Habit Completions Milestone (25, 50, 100...)
        addHabitCompletionsMilestone(
            list, activeHabits, completedLogsWithDate, todayLocal, language, greeting, ::canEmitMilestone
        )

        // 6. Cumulative Numeric Volume Milestone (e.g. 100 km, 500 pages)
        addNumericMilestone(
            list, activeHabits, logsByHabitId, todayLocal, language, greeting, ::canEmitMilestone
        )

        // 7. New All-Time Record 7-Day Week
        if (canEmitType("RECORD_WEEK")) {
            addRecordWeekInsight(list, completedLogsWithDate, uniqueLoggedDays, todayLocal, language, greeting)
        }

        // 8. Month-over-Month (beat full last month early OR fair same-day-elapsed pace comparison)
        addMonthComparisonInsight(
            list, completedLogsWithDate, todayLocal, language, greeting,
            canEmitType = ::canEmitType, canEmitMilestone = ::canEmitMilestone
        )

        // 9. Comeback after a dry spell (>= 5 consecutive scheduled fails, now 2–3 consecutive successes)
        if (canEmitType("COMEBACK")) {
            addComebackInsight(
                list, activeHabits, logsByHabitId, logMapsByHabitId, startDateByHabitId,
                todayLocal, todayDateString, pendingWindowDays, language, greeting
            )
        }

        // 10. Habit Strength Mastery Milestone (85% / 95%)
        val activeStrengths = activeHabits.map { habit ->
            habit to calculateHabitStrength(habit, logsByHabitId[habit.id].orEmpty(), todayStr = todayDateString, pendingWindowDays = pendingWindowDays)
        }
        addMasteryMilestone(
            list, activeStrengths, completedLogsWithDate, startDateByHabitId,
            todayLocal, language, greeting, ::canEmitMilestone
        )

        // 11. Habit Synergy (correlation between two active habits)
        if (canEmitType("HABIT_SYNERGY")) {
            addHabitSynergyInsight(
                list, activeHabits, logsByHabitId, logMapsByHabitId, startDateByHabitId,
                todayLocal, todayDateString, pendingWindowDays, language, greeting
            )
        }

        // 12. Real Week-over-Week Surge (>= +25% and >= +4 completions, baseline >= 5)
        if (canEmitType("WEEK_OVER_WEEK")) {
            addWeekOverWeekInsight(list, completedLogsWithDate, todayLocal, language, greeting)
        }

        // 13. Habit-Specific Improvement (only habits >= 14 days old!)
        if (canEmitType("HABIT_IMPROVEMENT")) {
            addHabitImprovementInsight(
                list, activeHabits, completedLogsWithDate, startDateByHabitId,
                todayLocal, language, greeting
            )
        }

        // 14. Rate-Based Weekday & Weekend Patterns (excludes unscheduled / rest / paused / pending!)
        val needWeekend = canEmitType("WEEKEND_VS_WEEKDAY")
        val needMostDay = canEmitType("MOST_ACTIVE_DAY")
        val needLeastDay = canEmitType("LEAST_ACTIVE_DAY")
        if (needWeekend || needMostDay || needLeastDay) {
            addWeekdayRateInsights(
                list, activeHabits, logsByHabitId, logMapsByHabitId, startDateByHabitId,
                uniqueLoggedDays, todayLocal, todayDateString, pendingWindowDays,
                needWeekend, needMostDay, needLeastDay, language, greeting
            )
        }

        // 15. High Overall Completion Rate (>= 85% with >= 21 logged days)
        if (canEmitType("COMPLETION_RATE") && completionRate >= 85 && uniqueLoggedDays >= 21) {
            val text = SmartInsightTexts.highCompletionRate(language, greeting, completionRate)
            list.add(
                SmartInsight(
                    type = "COMPLETION_RATE",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.TARGET,
                    id = "COMPLETION_RATE",
                    priority = 38
                )
            )
        }

        // 16. Constructive Nudge for Struggling Established Habit (>= 14d old, >= 5 recent fails, < 40% strength)
        if (canEmitType("LOWEST_PERFORMER") && activeStrengths.size >= 2) {
            addLowestPerformerInsight(
                list, activeStrengths, logsByHabitId, logMapsByHabitId, startDateByHabitId,
                todayLocal, todayDateString, pendingWindowDays, language, greeting
            )
        }

        return list
    }

    /**
     * Orders insights for the stacked card view:
     * 1. Scheduled Reviews (yearly first, then monthly) — never capped
     * 2. Urgent Catch-Up reminders — never capped
     * 3. Exciting milestones, records, comebacks & noteworthy pattern facts — capped to [MAX_REGULAR_STACK_INSIGHTS]
     */
    fun prioritizeInsights(
        insights: List<SmartInsight>,
        todayDateString: String,
        maxRegular: Int = MAX_REGULAR_STACK_INSIGHTS
    ): List<SmartInsight> {
        if (insights.isEmpty()) return emptyList()
        val reviews = insights
            .filter { it.isReviewPrompt }
            .sortedByDescending { if (it.reviewMonth == null) 1 else 0 }
        val catchUps = insights.filter { it.isCatchUpPrompt && !it.isReviewPrompt }
        val daySeed = todayDateString.hashCode()
        val regular = insights
            .filter { !it.isReviewPrompt && !it.isCatchUpPrompt }
            .sortedWith(
                compareByDescending<SmartInsight> { it.priority }
                    .thenBy { abs((it.id.hashCode() * 31) xor daySeed) }
            )
            .take(maxRegular)
        return reviews + catchUps + regular
    }

    fun selectBestInsight(insights: List<SmartInsight>, todayDateString: String): SmartInsight? {
        return prioritizeInsights(insights, todayDateString).firstOrNull()
    }

    // --- Evaluators ---

    private fun addReviewInsights(
        list: MutableList<SmartInsight>,
        todayLocal: LocalDate,
        allLogs: List<HabitLog>,
        dismissedReviews: Set<String>,
        language: String,
        greeting: String
    ) {
        val prevMonthDate = todayLocal.minusMonths(1)
        val prevYearForMonth = prevMonthDate.year
        val prevMonth = prevMonthDate.monthValue
        val prevYearPrefix = "${todayLocal.year - 1}-"
        val prevMonthPrefix = String.format(java.util.Locale.US, "%04d-%02d-", prevYearForMonth, prevMonth)

        val yearlyKey = "yearly_${todayLocal.year - 1}"
        if (todayLocal.monthValue == 1 &&
            todayLocal.dayOfMonth <= 15 &&
            yearlyKey !in dismissedReviews &&
            allLogs.any { !it.isPaused && it.date.startsWith(prevYearPrefix) && (it.value > 0f || it.value == -2f || it.value == -1f) }
        ) {
            val reviewYear = todayLocal.year - 1
            val text = SmartInsightTexts.yearlyReview(language, greeting, reviewYear)
            list.add(
                SmartInsight(
                    type = "REVIEW_PROMPT",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.REVIEW,
                    isReviewPrompt = true,
                    reviewYear = reviewYear,
                    reviewMonth = null,
                    id = "REVIEW_$yearlyKey",
                    priority = 100
                )
            )
        }

        val monthlyKey = "monthly_${prevYearForMonth}_${prevMonth}"
        if (todayLocal.dayOfMonth <= 7 &&
            monthlyKey !in dismissedReviews &&
            allLogs.any { !it.isPaused && it.date.startsWith(prevMonthPrefix) && (it.value > 0f || it.value == -2f || it.value == -1f) }
        ) {
            val text = SmartInsightTexts.monthlyReview(language, greeting)
            list.add(
                SmartInsight(
                    type = "REVIEW_PROMPT",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.REVIEW,
                    isReviewPrompt = true,
                    reviewYear = prevYearForMonth,
                    reviewMonth = prevMonth,
                    id = "REVIEW_$monthlyKey",
                    priority = 95
                )
            )
        }
    }

    private fun addPerfectStreakInsight(
        list: MutableList<SmartInsight>,
        currentStreak: Int,
        longestStreak: Int,
        language: String,
        greeting: String,
        canEmitType: (String) -> Boolean,
        canEmitIdCooldown: (String, Int) -> Boolean
    ) {
        if (currentStreak < 3) return
        val isMilestone = currentStreak in PERFECT_STREAK_MILESTONES
        val isRecord = longestStreak >= 5 && currentStreak >= longestStreak
        if (isMilestone) {
            val id = "PERFECT_DAYS_STREAK_$currentStreak"
            if (canEmitIdCooldown(id, 21)) {
                val text = SmartInsightTexts.perfectStreakMilestone(language, greeting, currentStreak, isNewRecord = isRecord)
                list.add(
                    SmartInsight(
                        type = "PERFECT_DAYS_STREAK",
                        text = text,
                        cleanText = text.replace("**", ""),
                        iconType = SmartInsightIconType.FIRE,
                        id = id,
                        priority = if (currentStreak >= 14) 84 else 80,
                        idCooldownDays = 21
                    )
                )
            }
        } else if (isRecord && canEmitType("PERFECT_DAYS_STREAK")) {
            val id = "PERFECT_DAYS_RECORD_$currentStreak"
            val text = SmartInsightTexts.perfectStreakMilestone(language, greeting, currentStreak, isNewRecord = true)
            list.add(
                SmartInsight(
                    type = "PERFECT_DAYS_STREAK",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.FIRE,
                    id = id,
                    priority = 82
                )
            )
        }
    }

    private fun addHabitStreakMilestone(
        list: MutableList<SmartInsight>,
        activeHabits: List<Habit>,
        logsByHabitId: Map<Int, List<HabitLog>>,
        todayDateString: String,
        pendingWindowDays: Int,
        language: String,
        greeting: String,
        canEmitIdCooldown: (String, Int) -> Boolean
    ) {
        var bestHabit: Habit? = null
        var bestStreak = 0
        for (habit in activeHabits) {
            val logs = logsByHabitId[habit.id].orEmpty()
            if (logs.size < 7) continue
            val (current, _) = HabitCalculationEngine.calculateStreak(
                habit = habit,
                logs = logs,
                targetDateStr = todayDateString,
                pendingWindowDays = pendingWindowDays
            )
            if (current in HABIT_STREAK_MILESTONES && current > bestStreak) {
                val id = "HABIT_STREAK_${habit.id}_$current"
                if (canEmitIdCooldown(id, 21)) {
                    bestHabit = habit
                    bestStreak = current
                }
            }
        }
        val habit = bestHabit ?: return
        val text = SmartInsightTexts.habitStreakMilestone(language, greeting, habit.name, bestStreak)
        list.add(
            SmartInsight(
                type = "HABIT_STREAK_MILESTONE",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.FIRE,
                id = "HABIT_STREAK_${habit.id}_$bestStreak",
                priority = if (bestStreak == 66 || bestStreak >= 30) 81 else 77,
                idCooldownDays = 21
            )
        )
    }

    private fun addTotalCompletionsMilestone(
        list: MutableList<SmartInsight>,
        completedLogs: List<Pair<HabitLog, LocalDate>>,
        todayLocal: LocalDate,
        language: String,
        greeting: String,
        canEmitMilestone: (String) -> Boolean
    ) {
        val total = completedLogs.size
        if (total < TOTAL_COMPLETION_MILESTONES.first()) return
        val recentCount = completedLogs.count { ChronoUnit.DAYS.between(it.second, todayLocal) in 0L..1L }
        if (recentCount <= 0) return
        val prevTotal = total - recentCount
        val crossed = TOTAL_COMPLETION_MILESTONES.lastOrNull { m -> prevTotal < m && total >= m } ?: return
        val id = "TOTAL_COMPLETIONS_$crossed"
        if (!canEmitMilestone(id)) return
        val text = SmartInsightTexts.totalCompletionsMilestone(language, greeting, crossed)
        list.add(
            SmartInsight(
                type = "TOTAL_COMPLETIONS",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.COMPLETION,
                id = id,
                priority = 76,
                isOneTimeMilestone = true
            )
        )
    }

    private fun addHabitCompletionsMilestone(
        list: MutableList<SmartInsight>,
        activeHabits: List<Habit>,
        completedLogs: List<Pair<HabitLog, LocalDate>>,
        todayLocal: LocalDate,
        language: String,
        greeting: String,
        canEmitMilestone: (String) -> Boolean
    ) {
        val byHabit = completedLogs.groupBy { it.first.habitId }
        var bestHabit: Habit? = null
        var bestMilestone = 0
        for (habit in activeHabits) {
            val hLogs = byHabit[habit.id] ?: continue
            val total = hLogs.size
            if (total < HABIT_COMPLETION_MILESTONES.first()) continue
            val recent = hLogs.count { ChronoUnit.DAYS.between(it.second, todayLocal) in 0L..1L }
            if (recent <= 0) continue
            val prev = total - recent
            val crossed = HABIT_COMPLETION_MILESTONES.lastOrNull { m -> prev < m && total >= m } ?: continue
            val id = "HABIT_COMPLETIONS_${habit.id}_$crossed"
            if (crossed > bestMilestone && canEmitMilestone(id)) {
                bestHabit = habit
                bestMilestone = crossed
            }
        }
        val habit = bestHabit ?: return
        val text = SmartInsightTexts.habitCompletionsMilestone(language, greeting, habit.name, bestMilestone)
        list.add(
            SmartInsight(
                type = "HABIT_COMPLETION_MILESTONE",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.STAR,
                id = "HABIT_COMPLETIONS_${habit.id}_$bestMilestone",
                priority = 72,
                isOneTimeMilestone = true
            )
        )
    }

    private fun addNumericMilestone(
        list: MutableList<SmartInsight>,
        activeHabits: List<Habit>,
        logsByHabitId: Map<Int, List<HabitLog>>,
        todayLocal: LocalDate,
        language: String,
        greeting: String,
        canEmitMilestone: (String) -> Boolean
    ) {
        var bestHabit: Habit? = null
        var bestMilestone = 0L
        var bestScore = -1.0
        for (habit in activeHabits) {
            if ((habit.type != "NUMBER" && habit.type != "NUMERICAL") || habit.isNegative || habit.unit.isBlank()) continue
            val logs = logsByHabitId[habit.id].orEmpty()
            var total = 0.0
            var recent = 0.0
            for (log in logs) {
                if (log.isPaused || log.value <= 0f) continue
                val d = parseDate(log.date) ?: continue
                if (d.isAfter(todayLocal)) continue
                total += log.value.toDouble()
                if (ChronoUnit.DAYS.between(d, todayLocal) in 0L..1L) {
                    recent += log.value.toDouble()
                }
            }
            if (recent <= 0.0) continue
            val minMilestone = maxOf(10.0, habit.targetValue.toDouble().coerceAtLeast(1.0) * 7.0)
            val prevTotal = total - recent
            val crossed = NUMERIC_MILESTONES.lastOrNull { m ->
                m.toDouble() >= minMilestone && prevTotal < m.toDouble() && total >= m.toDouble()
            } ?: continue
            val id = "NUMERIC_MILESTONE_${habit.id}_$crossed"
            val score = crossed.toDouble() / habit.targetValue.toDouble().coerceAtLeast(1.0)
            if (score > bestScore && canEmitMilestone(id)) {
                bestHabit = habit
                bestMilestone = crossed
                bestScore = score
            }
        }
        val habit = bestHabit ?: return
        val text = SmartInsightTexts.numericMilestone(language, greeting, habit.name, bestMilestone, habit.unit.trim())
        list.add(
            SmartInsight(
                type = "NUMERIC_MILESTONE",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.STAR,
                id = "NUMERIC_MILESTONE_${habit.id}_$bestMilestone",
                priority = 74,
                isOneTimeMilestone = true
            )
        )
    }

    private fun addRecordWeekInsight(
        list: MutableList<SmartInsight>,
        completedLogs: List<Pair<HabitLog, LocalDate>>,
        uniqueLoggedDays: Int,
        todayLocal: LocalDate,
        language: String,
        greeting: String
    ) {
        if (uniqueLoggedDays < 21) return
        val weekBuckets = mutableMapOf<Int, Int>()
        for ((_, date) in completedLogs) {
            val diff = ChronoUnit.DAYS.between(date, todayLocal).toInt()
            if (diff < 0) continue
            val bucket = diff / 7
            weekBuckets[bucket] = (weekBuckets[bucket] ?: 0) + 1
        }
        val currentWeekCount = weekBuckets[0] ?: 0
        if (currentWeekCount < 10) return
        val priorBest = weekBuckets.filterKeys { it >= 1 }.values.maxOrNull() ?: 0
        if (priorBest < 5 || currentWeekCount < priorBest + 2) return
        val text = SmartInsightTexts.recordWeek(language, greeting, currentWeekCount, priorBest)
        list.add(
            SmartInsight(
                type = "RECORD_WEEK",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.BOLT,
                id = "RECORD_WEEK",
                priority = 70
            )
        )
    }

    private fun addMonthComparisonInsight(
        list: MutableList<SmartInsight>,
        completedLogs: List<Pair<HabitLog, LocalDate>>,
        todayLocal: LocalDate,
        language: String,
        greeting: String,
        canEmitType: (String) -> Boolean,
        canEmitMilestone: (String) -> Boolean
    ) {
        val curYear = todayLocal.year
        val curMonth = todayLocal.monthValue
        val curDay = todayLocal.dayOfMonth
        val prevMonthRef = todayLocal.minusMonths(1)
        val prevYear = prevMonthRef.year
        val prevMonth = prevMonthRef.monthValue
        val prevPaceCutoffDay = minOf(curDay, prevMonthRef.lengthOfMonth())

        var currCount = 0
        var prevFullCount = 0
        var prevSamePaceCount = 0

        for ((_, date) in completedLogs) {
            if (date.year == curYear && date.monthValue == curMonth) {
                currCount++
            } else if (date.year == prevYear && date.monthValue == prevMonth) {
                prevFullCount++
                if (date.dayOfMonth <= prevPaceCutoffDay) {
                    prevSamePaceCount++
                }
            }
        }

        // Case A: Already beat last month's entire total before the month ended!
        if (prevFullCount >= 10 && currCount > prevFullCount && curDay < todayLocal.lengthOfMonth()) {
            val id = "BEAT_LAST_MONTH_${curYear}_$curMonth"
            if (canEmitMilestone(id)) {
                val text = SmartInsightTexts.beatLastMonth(language, greeting, currCount, prevFullCount)
                list.add(
                    SmartInsight(
                        type = "BEAT_LAST_MONTH",
                        text = text,
                        cleanText = text.replace("**", ""),
                        iconType = SmartInsightIconType.DATE_RANGE,
                        id = id,
                        priority = 66,
                        isOneTimeMilestone = true
                    )
                )
            }
            return
        }

        // Case B: Fair same-elapsed-day pace comparison (only after day 10!)
        if (curDay >= 10 &&
            canEmitType("MONTH_OVER_MONTH") &&
            prevSamePaceCount >= 10 &&
            currCount >= prevSamePaceCount + 5
        ) {
            val pctAhead = (((currCount - prevSamePaceCount) * 100.0) / prevSamePaceCount).roundToInt()
            if (pctAhead >= 25) {
                val text = SmartInsightTexts.monthPaceAhead(language, greeting, currCount, prevSamePaceCount, pctAhead, curDay)
                list.add(
                    SmartInsight(
                        type = "MONTH_OVER_MONTH",
                        text = text,
                        cleanText = text.replace("**", ""),
                        iconType = SmartInsightIconType.DATE_RANGE,
                        id = "MONTH_OVER_MONTH",
                        priority = 52
                    )
                )
            }
        }
    }

    private fun addComebackInsight(
        list: MutableList<SmartInsight>,
        activeHabits: List<Habit>,
        logsByHabitId: Map<Int, List<HabitLog>>,
        logMapsByHabitId: Map<Int, Map<String, HabitLog>>,
        startDateByHabitId: Map<Int, LocalDate>,
        todayLocal: LocalDate,
        todayDateString: String,
        pendingWindowDays: Int,
        language: String,
        greeting: String
    ) {
        var bestHabit: Habit? = null
        var bestMissed = 0
        var bestBack = 0

        for (habit in activeHabits) {
            val startDate = startDateByHabitId[habit.id] ?: continue
            if (ChronoUnit.DAYS.between(startDate, todayLocal) < 14L) continue
            val startStr = startDate.toString()
            val logs = logsByHabitId[habit.id].orEmpty()
            val logMap = logMapsByHabitId[habit.id].orEmpty()

            var recentSuccess = 0
            var priorFails = 0
            var mostRecentSuccessDiff = -1
            var phase = 0 // 0 = looking for fresh success, 1 = counting successes, 2 = counting prior fails

            for (diff in 0..35) {
                val d = todayLocal.minusDays(diff.toLong())
                if (d.isBefore(startDate)) break
                val dStr = d.toString()
                val status = getLogStatus(
                    habit = habit,
                    log = logMap[dStr],
                    dateStr = dStr,
                    startSdfStr = startStr,
                    todayStr = todayDateString,
                    logs = logs,
                    pendingWindowDays = pendingWindowDays
                )
                if (status == "INACTIVE" || status == "PAUSED" || status == "REST") continue
                if (phase == 0) {
                    if (status == "PENDING" && diff <= 1) continue
                    if (status == "SUCCESS" && diff <= 1) {
                        mostRecentSuccessDiff = diff
                        recentSuccess = 1
                        phase = 1
                    } else {
                        break
                    }
                } else if (phase == 1) {
                    if (status == "SUCCESS") {
                        recentSuccess++
                        if (recentSuccess > 3) break // already well past comeback window
                    } else if (status == "FAILED") {
                        priorFails = 1
                        phase = 2
                    } else {
                        break
                    }
                } else {
                    if (status == "FAILED") {
                        priorFails++
                    } else {
                        break
                    }
                }
            }

            if (mostRecentSuccessDiff in 0..1 && recentSuccess in 2..3 && priorFails >= 5 && priorFails > bestMissed) {
                bestHabit = habit
                bestMissed = priorFails
                bestBack = recentSuccess
            }
        }

        val habit = bestHabit ?: return
        val text = SmartInsightTexts.comeback(language, greeting, habit.name, bestMissed, bestBack)
        list.add(
            SmartInsight(
                type = "COMEBACK",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.BOLT,
                id = "COMEBACK_${habit.id}",
                priority = 64
            )
        )
    }

    private fun addMasteryMilestone(
        list: MutableList<SmartInsight>,
        activeStrengths: List<Pair<Habit, Int>>,
        completedLogs: List<Pair<HabitLog, LocalDate>>,
        startDateByHabitId: Map<Int, LocalDate>,
        todayLocal: LocalDate,
        language: String,
        greeting: String,
        canEmitMilestone: (String) -> Boolean
    ) {
        val byHabit = completedLogs.groupBy { it.first.habitId }
        var bestHabit: Habit? = null
        var bestStrength = 0
        var bestTier = 0
        for ((habit, strength) in activeStrengths) {
            val start = startDateByHabitId[habit.id] ?: continue
            if (ChronoUnit.DAYS.between(start, todayLocal) < 14L) continue
            val hLogs = byHabit[habit.id] ?: continue
            if (hLogs.size < 10) continue
            val hasRecent = hLogs.any { ChronoUnit.DAYS.between(it.second, todayLocal) in 0L..1L }
            if (!hasRecent) continue
            val tier = MASTERY_TIERS.firstOrNull { strength >= it } ?: continue
            val id = "HIGH_MOMENTUM_${habit.id}_$tier"
            if (tier > bestTier && canEmitMilestone(id)) {
                bestHabit = habit
                bestStrength = strength
                bestTier = tier
            }
        }
        val habit = bestHabit ?: return
        val text = SmartInsightTexts.habitMastery(language, greeting, habit.name, bestStrength)
        list.add(
            SmartInsight(
                type = "HIGH_MOMENTUM",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.SPARKLE,
                id = "HIGH_MOMENTUM_${habit.id}_$bestTier",
                priority = 62,
                isOneTimeMilestone = true
            )
        )
    }

    private fun addHabitSynergyInsight(
        list: MutableList<SmartInsight>,
        activeHabits: List<Habit>,
        logsByHabitId: Map<Int, List<HabitLog>>,
        logMapsByHabitId: Map<Int, Map<String, HabitLog>>,
        startDateByHabitId: Map<Int, LocalDate>,
        todayLocal: LocalDate,
        todayDateString: String,
        pendingWindowDays: Int,
        language: String,
        greeting: String
    ) {
        val eligible = activeHabits.filter {
            val start = startDateByHabitId[it.id] ?: return@filter false
            ChronoUnit.DAYS.between(start, todayLocal) >= 21L
        }.take(16)
        if (eligible.size < 2) return

        // Precompute status vector (1 = SUCCESS, -1 = FAILED, 0 = excluded) over last 60 days
        val windowDays = 60
        val vectors = eligible.associate { habit ->
            val start = startDateByHabitId[habit.id]!!
            val startStr = start.toString()
            val logs = logsByHabitId[habit.id].orEmpty()
            val logMap = logMapsByHabitId[habit.id].orEmpty()
            val arr = IntArray(windowDays)
            for (diff in 0 until windowDays) {
                val d = todayLocal.minusDays(diff.toLong())
                if (d.isBefore(start)) break
                val dStr = d.toString()
                val st = getLogStatus(habit, logMap[dStr], dStr, startStr, todayDateString, logs = logs, pendingWindowDays = pendingWindowDays)
                arr[diff] = when (st) {
                    "SUCCESS" -> 1
                    "FAILED" -> -1
                    else -> 0
                }
            }
            habit.id to arr
        }

        var bestAnchor: Habit? = null
        var bestTarget: Habit? = null
        var bestWithPct = 0
        var bestWithoutPct = 0
        var bestGap = 0

        for (anchor in eligible) {
            val aVec = vectors[anchor.id] ?: continue
            for (target in eligible) {
                if (anchor.id == target.id) continue
                val tVec = vectors[target.id] ?: continue
                var aDone = 0
                var bothDone = 0
                var aMissed = 0
                var tWhenAMissed = 0
                for (i in 0 until windowDays) {
                    val a = aVec[i]
                    val t = tVec[i]
                    if (a == 0 || t == 0) continue
                    if (a == 1) {
                        aDone++
                        if (t == 1) bothDone++
                    } else {
                        aMissed++
                        if (t == 1) tWhenAMissed++
                    }
                }
                if (aDone + aMissed < 14 || aDone < 6 || aMissed < 4) continue
                val withPct = ((bothDone * 100.0) / aDone).roundToInt()
                val withoutPct = ((tWhenAMissed * 100.0) / aMissed).roundToInt()
                val gap = withPct - withoutPct
                if (withPct >= 85 && gap >= 35 && gap > bestGap) {
                    bestAnchor = anchor
                    bestTarget = target
                    bestWithPct = withPct
                    bestWithoutPct = withoutPct
                    bestGap = gap
                }
            }
        }

        val anchor = bestAnchor ?: return
        val target = bestTarget ?: return
        val text = SmartInsightTexts.habitSynergy(language, greeting, anchor.name, target.name, bestWithPct, bestWithoutPct)
        list.add(
            SmartInsight(
                type = "HABIT_SYNERGY",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.SPARKLE,
                id = "HABIT_SYNERGY",
                priority = 56
            )
        )
    }

    private fun addWeekOverWeekInsight(
        list: MutableList<SmartInsight>,
        completedLogs: List<Pair<HabitLog, LocalDate>>,
        todayLocal: LocalDate,
        language: String,
        greeting: String
    ) {
        var thisWeek = 0
        var prevWeek = 0
        for ((_, d) in completedLogs) {
            val diff = ChronoUnit.DAYS.between(d, todayLocal).toInt()
            if (diff in 0..6) thisWeek++
            else if (diff in 7..13) prevWeek++
        }
        if (prevWeek < 5 || thisWeek < prevWeek + 4) return
        val pctUp = (((thisWeek - prevWeek) * 100.0) / prevWeek).roundToInt()
        if (pctUp < 25) return
        val text = SmartInsightTexts.weekOverWeekSurge(language, greeting, thisWeek, prevWeek, pctUp)
        list.add(
            SmartInsight(
                type = "WEEK_OVER_WEEK",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.CHART,
                id = "WEEK_OVER_WEEK",
                priority = 50
            )
        )
    }

    private fun addHabitImprovementInsight(
        list: MutableList<SmartInsight>,
        activeHabits: List<Habit>,
        completedLogs: List<Pair<HabitLog, LocalDate>>,
        startDateByHabitId: Map<Int, LocalDate>,
        todayLocal: LocalDate,
        language: String,
        greeting: String
    ) {
        val byHabit = completedLogs.groupBy { it.first.habitId }
        var bestHabit: Habit? = null
        var bestDiff = 0
        var bestThis = 0
        var bestLast = 0

        for (habit in activeHabits) {
            val start = startDateByHabitId[habit.id] ?: continue
            if (ChronoUnit.DAYS.between(start, todayLocal) < 14L) continue
            var tw = 0
            var lw = 0
            for ((_, d) in byHabit[habit.id].orEmpty()) {
                val diff = ChronoUnit.DAYS.between(d, todayLocal).toInt()
                if (diff in 0..6) tw++
                else if (diff in 7..13) lw++
            }
            val diff = tw - lw
            val qualifies = if (habit.frequency == "DAILY") {
                diff >= 3 && tw >= 4
            } else {
                diff >= 2 && tw >= 3 && lw >= 1
            }
            if (qualifies && diff > bestDiff) {
                bestHabit = habit
                bestDiff = diff
                bestThis = tw
                bestLast = lw
            }
        }

        val habit = bestHabit ?: return
        val text = SmartInsightTexts.habitImprovement(language, greeting, habit.name, bestThis, bestLast)
        list.add(
            SmartInsight(
                type = "HABIT_IMPROVEMENT",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.ARROW_UP,
                id = "HABIT_IMPROVEMENT",
                priority = 48
            )
        )
    }

    private fun addWeekdayRateInsights(
        list: MutableList<SmartInsight>,
        activeHabits: List<Habit>,
        logsByHabitId: Map<Int, List<HabitLog>>,
        logMapsByHabitId: Map<Int, Map<String, HabitLog>>,
        startDateByHabitId: Map<Int, LocalDate>,
        uniqueLoggedDays: Int,
        todayLocal: LocalDate,
        todayDateString: String,
        pendingWindowDays: Int,
        needWeekend: Boolean,
        needMostDay: Boolean,
        needLeastDay: Boolean,
        language: String,
        greeting: String
    ) {
        if (activeHabits.isEmpty()) return
        val successByDow = IntArray(8)
        val totalByDow = IntArray(8)
        var wdSuccess = 0
        var wdTotal = 0
        var weSuccess = 0
        var weTotal = 0

        for (habit in activeHabits) {
            val start = startDateByHabitId[habit.id] ?: continue
            val startStr = start.toString()
            val logs = logsByHabitId[habit.id].orEmpty()
            val logMap = logMapsByHabitId[habit.id].orEmpty()
            for (diff in 0 until 90) {
                val d = todayLocal.minusDays(diff.toLong())
                if (d.isBefore(start)) break
                val dStr = d.toString()
                val st = getLogStatus(habit, logMap[dStr], dStr, startStr, todayDateString, logs = logs, pendingWindowDays = pendingWindowDays)
                if (st != "SUCCESS" && st != "FAILED") continue
                val isSuccess = st == "SUCCESS"
                val dow = d.dayOfWeek.value // 1=Mon..7=Sun
                totalByDow[dow]++
                if (isSuccess) successByDow[dow]++
                if (diff < 60) {
                    if (dow <= 5) {
                        wdTotal++
                        if (isSuccess) wdSuccess++
                    } else {
                        weTotal++
                        if (isSuccess) weSuccess++
                    }
                }
            }
        }

        if (needWeekend && wdTotal >= 15 && weTotal >= 6) {
            val wdRate = ((wdSuccess * 100.0) / wdTotal).roundToInt()
            val weRate = ((weSuccess * 100.0) / weTotal).roundToInt()
            if (abs(wdRate - weRate) >= 25) {
                val text = SmartInsightTexts.weekendVsWeekday(language, greeting, wdRate, weRate)
                list.add(
                    SmartInsight(
                        type = "WEEKEND_VS_WEEKDAY",
                        text = text,
                        cleanText = text.replace("**", ""),
                        iconType = SmartInsightIconType.CHART,
                        id = "WEEKEND_VS_WEEKDAY",
                        priority = 44
                    )
                )
            }
        }

        if (uniqueLoggedDays < 28 || (!needMostDay && !needLeastDay)) return
        val qualifying = (1..7).mapNotNull { dow ->
            val total = totalByDow[dow]
            if (total < 4) null
            else dow to ((successByDow[dow] * 100.0) / total).roundToInt()
        }
        if (qualifying.size < 4) return
        val strongest = qualifying.maxByOrNull { it.second } ?: return
        val weakest = qualifying.minByOrNull { it.second } ?: return
        if (strongest.second - weakest.second < 25) return

        val strongName = SmartInsightTexts.weekdayName(language, DayOfWeek.of(strongest.first))
        val weakName = SmartInsightTexts.weekdayName(language, DayOfWeek.of(weakest.first))

        // Emit at most one weekday insight so the stack doesn't show redundant weekday facts together
        if (needMostDay && strongest.second >= 80) {
            val text = SmartInsightTexts.strongestWeekday(language, greeting, strongName, strongest.second, weakName, weakest.second)
            list.add(
                SmartInsight(
                    type = "MOST_ACTIVE_DAY",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.TRENDING_UP,
                    id = "MOST_ACTIVE_DAY",
                    priority = 40
                )
            )
        } else if (needLeastDay && weakest.second <= 50) {
            val text = SmartInsightTexts.weakestWeekday(language, greeting, weakName, weakest.second)
            list.add(
                SmartInsight(
                    type = "LEAST_ACTIVE_DAY",
                    text = text,
                    cleanText = text.replace("**", ""),
                    iconType = SmartInsightIconType.LIGHTBULB,
                    id = "LEAST_ACTIVE_DAY",
                    priority = 34
                )
            )
        }
    }

    private fun addLowestPerformerInsight(
        list: MutableList<SmartInsight>,
        activeStrengths: List<Pair<Habit, Int>>,
        logsByHabitId: Map<Int, List<HabitLog>>,
        logMapsByHabitId: Map<Int, Map<String, HabitLog>>,
        startDateByHabitId: Map<Int, LocalDate>,
        todayLocal: LocalDate,
        todayDateString: String,
        pendingWindowDays: Int,
        language: String,
        greeting: String
    ) {
        val candidate = activeStrengths
            .filter { (habit, strength) ->
                if (strength >= 40) return@filter false
                val start = startDateByHabitId[habit.id] ?: return@filter false
                if (ChronoUnit.DAYS.between(start, todayLocal) < 14L) return@filter false
                val startStr = start.toString()
                val logs = logsByHabitId[habit.id].orEmpty()
                val logMap = logMapsByHabitId[habit.id].orEmpty()
                var recentFails = 0
                for (diff in 0 until 30) {
                    val d = todayLocal.minusDays(diff.toLong())
                    if (d.isBefore(start)) break
                    val dStr = d.toString()
                    if (getLogStatus(habit, logMap[dStr], dStr, startStr, todayDateString, logs = logs, pendingWindowDays = pendingWindowDays) == "FAILED") {
                        recentFails++
                        if (recentFails >= 5) return@filter true
                    }
                }
                false
            }
            .minByOrNull { it.second } ?: return

        val text = SmartInsightTexts.lowestPerformerNudge(language, greeting, candidate.first.name, candidate.second)
        list.add(
            SmartInsight(
                type = "LOWEST_PERFORMER",
                text = text,
                cleanText = text.replace("**", ""),
                iconType = SmartInsightIconType.TRENDING_DOWN,
                id = "LOWEST_PERFORMER",
                priority = 30
            )
        )
    }
}
