package com.example.data

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * Immutable snapshot of the user's Story Mode progression for both UI display
 * (XP bar on Achievements screen, Today banner, Settings card, Universe Overview)
 * and automatic chapter unlock / graduation checks.
 */
@Immutable
data class StoryModeProgress(
    val gameMode: String = "FREE",
    val isCompleted: Boolean = false,
    val hasExited: Boolean = false,
    val unlockedSlots: Int = 1,
    val currentChapter: Int = 1,
    val activeHabitCount: Int = 0,
    val cycleStartDateStr: String = "",
    val cycleDaysElapsed: Int = 0,
    val cycleTargetDays: Int = StoryModeEngine.DAYS_PER_CHAPTER,
    val totalXpDays: Int = 0,
    val totalTargetXpDays: Int = StoryModeEngine.TOTAL_STORY_DAYS,
    val evaluatedCount: Int = 0,
    val completedCount: Int = 0,
    val missedCount: Int = 0,
    val pendingCount: Int = 0,
    val sickOrPausedDayCount: Int = 0,
    val successRatePercent: Float = 100f,
    val targetSuccessRate: Int = 85,
    val canAdvanceSlot: Boolean = false,
    val canGraduateToFreePlay: Boolean = false,
    val needsRetry: Boolean = false,
    val hasFreeSlot: Boolean = false
) {
    val isStoryActive: Boolean
        get() = gameMode == "STORY" && !isCompleted

    val totalProgressFraction: Float
        get() = if (isCompleted) 1f else (totalXpDays.toFloat() / totalTargetXpDays.toFloat()).coerceIn(0f, 1f)

    val cycleProgressFraction: Float
        get() = if (isCompleted) 1f else (cycleDaysElapsed.toFloat() / cycleTargetDays.toFloat()).coerceIn(0f, 1f)

    val isOnTrack: Boolean
        get() = evaluatedCount == 0 || successRatePercent >= targetSuccessRate.toFloat()

    val roundedSuccessRate: Int
        get() = successRatePercent.roundToInt().coerceIn(0, 100)

    val daysRemainingInCycle: Int
        get() = (cycleTargetDays - cycleDaysElapsed).coerceAtLeast(0)

    /** Per-chapter fill fractions (0f..1f) for the 3-segment XP bar. */
    fun chapterProgressFraction(chapterIndex1Based: Int): Float {
        if (isCompleted) return 1f
        return when {
            chapterIndex1Based < currentChapter -> 1f
            chapterIndex1Based == currentChapter -> cycleProgressFraction
            else -> 0f
        }
    }
}

sealed class StoryMilestoneEvent {
    data class SlotUnlocked(val newSlotCount: Int, val completedChapter: Int) : StoryMilestoneEvent()
    data object GraduatedToFreePlay : StoryMilestoneEvent()
}

object StoryModeEngine {
    const val DAYS_PER_CHAPTER = 30
    const val TOTAL_CHAPTERS = 3
    const val TOTAL_STORY_DAYS = DAYS_PER_CHAPTER * TOTAL_CHAPTERS

    const val PREF_GAME_MODE = "game_mode"
    const val PREF_UNLOCKED_SLOTS = "unlocked_story_slots"
    const val PREF_STORY_COMPLETED = "story_mode_completed"
    const val PREF_STORY_EXITED = "story_mode_exited"
    const val PREF_CYCLE_START_DATE = "story_cycle_start_date"

    /**
     * Resolves a sensible cycle start date when none is explicitly persisted yet
     * (e.g., for users upgrading from an earlier build).
     */
    fun resolveDefaultCycleStartDate(
        habits: List<Habit>,
        logs: List<HabitLog>,
        todayDateStr: String
    ): String {
        val today = parseDateOrNull(todayDateStr) ?: EffectiveDateHelper.today()
        val activeHabits = habits.filter { !it.isArchived }
        if (activeHabits.isEmpty()) return today.toString()

        val earliestHabitDate = activeHabits.mapNotNull { h ->
            val ms = if (h.startDate > 946684800000L) h.startDate else h.createdAt
            if (ms > 946684800000L) {
                try {
                    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                } catch (_: Exception) {
                    null
                }
            } else {
                null
            }
        }.minOrNull()

        val earliestLogDate = logs.asSequence()
            .filter { !it.isPaused && it.date <= today.toString() }
            .mapNotNull { parseDateOrNull(it.date) }
            .minOrNull()

        val candidate = listOfNotNull(earliestHabitDate, earliestLogDate).minOrNull() ?: today
        return if (candidate.isAfter(today)) today.toString() else candidate.toString()
    }

    /**
     * Evaluates Story Mode strictly over the current 30-day cycle window `[cycleStartDate, today]`.
     *
     * Key guarantees:
     * - Unlogged missed scheduled days outside `pendingWindowDays` DO count as missed (never ignored).
     * - Days inside the pending catch-up window (unless explicitly failed) are tracked as pending.
     * - Sick Days & Pause Credit skips (`log.isPaused`) never penalize the score.
     * - Days where ALL scheduled habits are paused/sick pause the 30-day cycle clock.
     * - Periodic habit buffer days (Moon rest days) never penalize the score.
     * - Habits archived during the current cycle still count for days they had logs or were active,
     *   preventing accidental or intentional skewing by archiving a habit.
     */
    fun calculateProgress(
        gameMode: String,
        unlockedSlots: Int,
        isCompleted: Boolean,
        hasExited: Boolean,
        cycleStartDateStr: String,
        habits: List<Habit>,
        logs: List<HabitLog>,
        todayDateStr: String,
        targetSuccessRate: Int,
        pendingWindowDays: Int = PendingWindowPreferences.DEFAULT_WINDOW_DAYS
    ): StoryModeProgress {
        val effectiveUnlocked = unlockedSlots.coerceAtLeast(1)
        val clampedTarget = targetSuccessRate.coerceIn(50, 100)
        val activeHabits = habits.filter { !it.isArchived }
        val activeCount = activeHabits.size
        val today = parseDateOrNull(todayDateStr) ?: EffectiveDateHelper.today()
        val effectiveTodayStr = today.toString()

        if (isCompleted) {
            return StoryModeProgress(
                gameMode = gameMode,
                isCompleted = true,
                hasExited = true,
                unlockedSlots = effectiveUnlocked.coerceAtLeast(TOTAL_CHAPTERS),
                currentChapter = TOTAL_CHAPTERS,
                activeHabitCount = activeCount,
                cycleStartDateStr = cycleStartDateStr,
                cycleDaysElapsed = DAYS_PER_CHAPTER,
                totalXpDays = TOTAL_STORY_DAYS,
                successRatePercent = 100f,
                targetSuccessRate = clampedTarget,
                hasFreeSlot = true
            )
        }

        val currentChapter = effectiveUnlocked.coerceIn(1, TOTAL_CHAPTERS)
        val effectiveStartStr = cycleStartDateStr
            .takeIf { parseDateOrNull(it) != null }
            ?: resolveDefaultCycleStartDate(habits, logs, effectiveTodayStr)
        val startDate = (parseDateOrNull(effectiveStartStr) ?: today).let {
            if (it.isAfter(today)) today else it
        }

        if (gameMode != "STORY" || activeCount == 0) {
            return StoryModeProgress(
                gameMode = gameMode,
                isCompleted = false,
                hasExited = hasExited,
                unlockedSlots = effectiveUnlocked,
                currentChapter = currentChapter,
                activeHabitCount = activeCount,
                cycleStartDateStr = startDate.toString(),
                cycleDaysElapsed = 0,
                totalXpDays = if (gameMode == "STORY") (currentChapter - 1) * DAYS_PER_CHAPTER else 0,
                evaluatedCount = 0,
                completedCount = 0,
                missedCount = 0,
                pendingCount = 0,
                sickOrPausedDayCount = 0,
                successRatePercent = 100f,
                targetSuccessRate = clampedTarget,
                canAdvanceSlot = false,
                canGraduateToFreePlay = false,
                needsRetry = false,
                hasFreeSlot = gameMode == "FREE" || activeCount < effectiveUnlocked
            )
        }

        val logsByHabit = logs.groupBy { it.habitId }
        val logMapByHabit = logsByHabit.mapValues { (_, list) -> list.associateBy { it.date } }

        // Include active habits + any archived habit that has activity/start within this cycle
        val startMillisThreshold = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val relevantHabits = habits.filter { h ->
            if (!h.isArchived) {
                true
            } else {
                val hLogs = logsByHabit[h.id].orEmpty()
                val hasLogInCycle = hLogs.any { it.date >= startDate.toString() && it.date <= effectiveTodayStr }
                val archivedDuringCycle = h.updatedAt >= startMillisThreshold && hLogs.isNotEmpty()
                hasLogInCycle || archivedDuringCycle
            }
        }

        var cycleDays = 0
        var sickOrPausedDays = 0
        var evaluatedCount = 0
        var completedCount = 0
        var missedCount = 0
        var pendingCount = 0

        var cursor = startDate
        while (!cursor.isAfter(today)) {
            val dStr = cursor.toString()
            var scheduledOnDay = 0
            var pausedOrSickOnDay = 0
            var bonusCompletedOnDay = 0

            for (habit in relevantHabits) {
                val hLogs = logsByHabit[habit.id].orEmpty()
                val log = logMapByHabit[habit.id]?.get(dStr)
                val isPaused = log?.isPaused == true
                val isScheduled = isHabitActiveOnDate(habit, dStr, hLogs, effectiveTodayStr)
                val isBonus = !isScheduled && HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)

                if (isScheduled) {
                    if (isPaused) {
                        scheduledOnDay++
                        pausedOrSickOnDay++
                    } else {
                        val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
                        val isBufferOptional = isPeriodic &&
                            PeriodicStreakCalculator.isPeriodicBufferDay(habit, dStr, hLogs, effectiveTodayStr)
                        if (!isBufferOptional) {
                            scheduledOnDay++
                            val isExplicitFail = log != null && log.value == -1f
                            val isPeriodicMet = isPeriodic &&
                                PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dStr, hLogs, effectiveTodayStr)
                            val isSuccess = !isExplicitFail &&
                                (ChallengeCalculationEngine.isDaySuccessful(habit, log) || isPeriodicMet)
                            val isPending = !isExplicitFail && !isSuccess &&
                                isHabitDateInPendingWindow(habit, dStr, effectiveTodayStr, pendingWindowDays)

                            when {
                                isSuccess -> {
                                    evaluatedCount++
                                    completedCount++
                                }
                                isPending -> {
                                    pendingCount++
                                }
                                else -> {
                                    evaluatedCount++
                                    missedCount++
                                }
                            }
                        }
                    }
                } else if (isBonus && !isPaused && log != null && ChallengeCalculationEngine.isDaySuccessful(habit, log)) {
                    bonusCompletedOnDay++
                    evaluatedCount++
                    completedCount++
                }
            }

            if (scheduledOnDay > 0 && pausedOrSickOnDay == scheduledOnDay && bonusCompletedOnDay == 0) {
                // Full sick/paused day: pause the Story cycle clock without penalty
                sickOrPausedDays++
            } else if (scheduledOnDay > 0 || bonusCompletedOnDay > 0) {
                cycleDays++
            }

            cursor = cursor.plusDays(1)
        }

        val cappedCycleDays = cycleDays.coerceIn(0, DAYS_PER_CHAPTER)
        val successRate = if (evaluatedCount > 0) {
            (completedCount.toFloat() / evaluatedCount.toFloat()) * 100f
        } else {
            100f
        }
        val meetsRate = evaluatedCount > 0 && successRate >= clampedTarget.toFloat()
        val canAdvance = cycleDays >= DAYS_PER_CHAPTER && meetsRate && effectiveUnlocked < TOTAL_CHAPTERS
        val canGraduate = cycleDays >= DAYS_PER_CHAPTER && meetsRate && effectiveUnlocked >= TOTAL_CHAPTERS
        val needsRetry = cycleDays >= DAYS_PER_CHAPTER && evaluatedCount > 0 && !meetsRate
        val totalXp = ((currentChapter - 1) * DAYS_PER_CHAPTER + cappedCycleDays).coerceIn(0, TOTAL_STORY_DAYS)

        return StoryModeProgress(
            gameMode = gameMode,
            isCompleted = false,
            hasExited = hasExited,
            unlockedSlots = effectiveUnlocked,
            currentChapter = currentChapter,
            activeHabitCount = activeCount,
            cycleStartDateStr = startDate.toString(),
            cycleDaysElapsed = cappedCycleDays,
            totalXpDays = totalXp,
            evaluatedCount = evaluatedCount,
            completedCount = completedCount,
            missedCount = missedCount,
            pendingCount = pendingCount,
            sickOrPausedDayCount = sickOrPausedDays,
            successRatePercent = successRate,
            targetSuccessRate = clampedTarget,
            canAdvanceSlot = canAdvance,
            canGraduateToFreePlay = canGraduate,
            needsRetry = needsRetry,
            hasFreeSlot = activeCount < effectiveUnlocked
        )
    }

    private fun parseDateOrNull(dateStr: String): LocalDate? {
        if (dateStr.isBlank()) return null
        return try {
            LocalDate.parse(dateStr)
        } catch (_: Exception) {
            null
        }
    }
}
