package com.example.data

import com.example.tr
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Computes which awards, streak/completion/perfect-day tiers, signal impulses, mastered goals,
 * and custom milestone rewards were unlocked specifically during [periodStart]..[effectivePeriodEnd].
 */
internal object ReviewAwardsCalculator {

    private fun habitStartDate(habit: Habit): LocalDate {
        val validMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val epochStr = EffectiveDateHelper.epochMillisToEffectiveDateString(validMillis)
        return try {
            LocalDate.parse(epochStr)
        } catch (_: Exception) {
            EffectiveDateHelper.today()
        }
    }

    private fun habitCompletedDate(habit: Habit): LocalDate? {
        if (!habit.isFinishable || !habit.isCompletedGoal || habit.completedAt == null) return null
        val str = EffectiveDateHelper.epochMillisToEffectiveDateString(habit.completedAt)
        return try {
            LocalDate.parse(str)
        } catch (_: Exception) {
            null
        }
    }

    private fun effectiveEvalDate(habit: Habit, boundary: LocalDate): LocalDate {
        val completed = habitCompletedDate(habit)
        return if (completed != null && completed.isBefore(boundary)) completed else boundary
    }

    private fun totalCompletionsUpTo(
        habits: List<Habit>,
        logs: List<HabitLog>,
        boundary: LocalDate
    ): Int {
        val boundaryStr = boundary.toString()
        val boundedLogs = logs.filter { it.date <= boundaryStr }
        return habits.sumOf { h ->
            if (habitStartDate(h).isAfter(boundary)) return@sumOf 0
            val evalEnd = effectiveEvalDate(h, boundary)
            val evalEndStr = evalEnd.toString()
            val habitLogs = boundedLogs.filter { it.date <= evalEndStr }
            val compDate = habitCompletedDate(h)
            val refMs = if (compDate != null && !compDate.isAfter(boundary)) h.completedAt else null
            HabitCalculationEngine.getCompletedLogsCount(
                habit = h,
                logs = habitLogs,
                period = "ALL",
                referenceTimeMs = refMs
            )
        }
    }

    private fun habitCompletionCountUpTo(
        habit: Habit,
        logs: List<HabitLog>,
        boundary: LocalDate
    ): Int {
        if (habitStartDate(habit).isAfter(boundary)) return 0
        val evalEnd = effectiveEvalDate(habit, boundary)
        val evalEndStr = evalEnd.toString()
        val boundedLogs = logs.filter { it.date <= evalEndStr }
        val compDate = habitCompletedDate(habit)
        val refMs = if (compDate != null && !compDate.isAfter(boundary)) habit.completedAt else null
        return HabitCalculationEngine.getCompletedLogsCount(
            habit = habit,
            logs = boundedLogs,
            period = "ALL",
            referenceTimeMs = refMs
        )
    }

    private fun habitLongestStreakUpTo(
        habit: Habit,
        logs: List<HabitLog>,
        boundary: LocalDate,
        pendingWindowDays: Int
    ): Int {
        if (habitStartDate(habit).isAfter(boundary)) return 0
        val evalEnd = effectiveEvalDate(habit, boundary)
        val evalEndStr = evalEnd.toString()
        val boundedLogs = logs.filter { it.date <= evalEndStr }
        return HabitCalculationEngine.calculateStreak(
            habit = habit,
            logs = boundedLogs,
            targetDateStr = evalEndStr,
            pendingWindowDays = pendingWindowDays
        ).second
    }

    fun computeUnlockedInPeriod(
        allHabits: List<Habit>,
        allLogs: List<HabitLog>,
        allMilestoneRewards: List<MilestoneReward>,
        periodStart: LocalDate,
        effectivePeriodEnd: LocalDate,
        pendingWindowDays: Int,
        language: String
    ): List<ReviewAwardItem> {
        if (effectivePeriodEnd.isBefore(periodStart)) return emptyList()

        val eligibleHabits = allHabits.filter { !it.isArchived || it.isCompletedGoal }
        if (eligibleHabits.isEmpty() && allMilestoneRewards.isEmpty()) return emptyList()

        val habitsById = allHabits.associateBy { it.id }
        val dayBeforeStart = periodStart.minusDays(1)
        val dayBeforeStartStr = dayBeforeStart.toString()
        val periodStartStr = periodStart.toString()
        val effectiveEndStr = effectivePeriodEnd.toString()

        val result = mutableListOf<ReviewAwardItem>()

        // 1. Global Completions Tiers
        val eligibleHabitIds = eligibleHabits.map { it.id }.toSet()
        val completedChrono = allLogs.filter { log ->
            if (log.habitId !in eligibleHabitIds) return@filter false
            val h = habitsById[log.habitId] ?: return@filter false
            !log.isPaused && log.date <= effectiveEndStr && isLogCompleted(h, log)
        }.sortedBy { it.date }

        val compBefore = totalCompletionsUpTo(eligibleHabits, allLogs, dayBeforeStart)
        val compAfter = totalCompletionsUpTo(eligibleHabits, allLogs, effectivePeriodEnd)
        val completionTiers = listOf(
            Triple(10, "COMMON", tr(language, "Erster Takt", "პირველი ნაბიჯი", "初显涟漪", "First Beat", "Premier rythme")),
            Triple(50, "COMMON", tr(language, "Stetige Welle", "ჩვევის რუტინა", "持续波动", "Steady Wave", "Onde constante")),
            Triple(200, "RARE", tr(language, "Frequenz-Mauer", "რკინის ნებისყოფა", "频率壁垒", "Frequency Wall", "Mur de fréquence")),
            Triple(500, "EPIC", tr(language, "Resonanz-Meister", "ცხოვრების ტრანსფორმაცია", "共鸣大师", "Resonance Master", "Maître de résonance")),
            Triple(1000, "LEGENDARY", tr(language, "Goldene Harmonie", "მიმდევრულობის ოსტატი", "黄金谐波", "Golden Harmony", "Harmonie dorée"))
        )
        completionTiers.forEach { (target, rarity, title) ->
            if (compBefore < target && compAfter >= target) {
                val approxDate = completedChrono.getOrNull(target - 1)?.date?.takeIf { it in periodStartStr..effectiveEndStr }
                result.add(
                    ReviewAwardItem(
                        id = "COMP_$target",
                        title = title,
                        subtitle = tr(
                            language,
                            "$target Abschlüsse insgesamt erreicht",
                            "მიღწეულია სულ $target დასრულება",
                            "累计达成 $target 次习惯打卡",
                            "Reached $target total completions",
                            "$target réussites atteintes au total"
                        ),
                        categoryLabel = tr(language, "Frequenz", "სიხშირე", "频率", "Frequency", "Fréquence"),
                        kind = ReviewAwardKind.COMPLETIONS,
                        rarityKey = rarity,
                        iconKey = "target",
                        unlockedDateStr = approxDate
                    )
                )
            }
        }

        // 2. Perfect Days Streak Tiers
        val activeBefore = eligibleHabits.filter { !habitStartDate(it).isAfter(dayBeforeStart) }
        val activeAtEnd = eligibleHabits.filter { !habitStartDate(it).isAfter(effectivePeriodEnd) }
        val perfBefore = if (activeBefore.isNotEmpty()) {
            StreakCalculator.calculate(
                habits = activeBefore,
                logs = allLogs.filter { it.date <= dayBeforeStartStr },
                targetDateStr = dayBeforeStartStr,
                pendingWindowDays = pendingWindowDays
            ).perfectDaysStreak
        } else 0
        val perfAfter = if (activeAtEnd.isNotEmpty()) {
            StreakCalculator.calculate(
                habits = activeAtEnd,
                logs = allLogs.filter { it.date <= effectiveEndStr },
                targetDateStr = effectiveEndStr,
                pendingWindowDays = pendingWindowDays
            ).perfectDaysStreak
        } else 0

        val perfectTiers = listOf(
            Triple(7, "COMMON", tr(language, "Wochen-Resonanz", "სრულყოფილი კვირა", "周度谐振", "Weekly Resonance", "Résonance hebdo")),
            Triple(30, "RARE", tr(language, "Monats-Frequenz", "სრულყოფილი თვე", "月度节律", "Monthly Frequency", "Fréquence mensuelle")),
            Triple(100, "EPIC", tr(language, "Hundert Takte", "100 სრულყოფილი დღე", "百日恒动", "Hundred Beats", "Cent mesures")),
            Triple(365, "LEGENDARY", tr(language, "Jahres-Zyklus", "იდეალური წელი", "年度闭环", "Yearly Cycle", "Cycle annuel")),
            Triple(1000, "LEGENDARY", tr(language, "Ewige Schwingung", "სრულყოფილება", "恒久共鸣", "Eternal Vibration", "Vibration éternelle"))
        )
        perfectTiers.forEach { (target, rarity, title) ->
            if (perfBefore < target && perfAfter >= target) {
                result.add(
                    ReviewAwardItem(
                        id = "PERF_$target",
                        title = title,
                        subtitle = tr(
                            language,
                            "$target perfekte Tage in Folge gemeistert",
                            "ზედიზედ $target სრულყოფილი დღე",
                            "连续达成 $target 个完美日",
                            "$target consecutive perfect days",
                            "$target jours parfaits consécutifs"
                        ),
                        categoryLabel = tr(language, "Präzision", "სიზუსტე", "精准度", "Precision", "Précision"),
                        kind = ReviewAwardKind.PERFECT_DAYS,
                        rarityKey = rarity,
                        iconKey = "fire_perfect"
                    )
                )
            }
        }

        // 3. Individual Habit Streak Tiers + 66-Day Anchor
        val streakTiers = listOf(
            Triple(7, "COMMON", tr(language, "Impuls", "იმპულსი", "初始脉冲", "Impulse", "Impulsion")),
            Triple(14, "COMMON", tr(language, "Welle", "ტალღა", "稳固波动", "Wave", "Vague")),
            Triple(30, "RARE", tr(language, "Resonanz", "რეზონანსი", "深度共鸣", "Resonance", "Résonance")),
            Triple(100, "EPIC", tr(language, "Harmonie", "ჰარმონია", "纯净谐波", "Harmony", "Harmonie")),
            Triple(365, "LEGENDARY", tr(language, "Zenit", "ზენიტი", "巅峰极点", "Zenith", "Zénith"))
        )
        var maxLongestBefore = 0
        var maxLongestAfter = 0
        var anchorHabit: Habit? = null

        val habitBeforeStreak = mutableMapOf<Int, Int>()
        val habitAfterStreak = mutableMapOf<Int, Int>()

        eligibleHabits.forEach { habit ->
            if (habitStartDate(habit).isAfter(effectivePeriodEnd)) return@forEach
            val before = habitLongestStreakUpTo(habit, allLogs, dayBeforeStart, pendingWindowDays)
            val after = habitLongestStreakUpTo(habit, allLogs, effectivePeriodEnd, pendingWindowDays)
            habitBeforeStreak[habit.id] = before
            habitAfterStreak[habit.id] = after

            if (before > maxLongestBefore) maxLongestBefore = before
            if (after > maxLongestAfter) {
                maxLongestAfter = after
                if (after >= 66) anchorHabit = habit
            }

            streakTiers.forEach { (target, rarity, tierLabel) ->
                if (before < target && after >= target) {
                    result.add(
                        ReviewAwardItem(
                            id = "STREAK_${habit.id}_$target",
                            title = "${habit.name}: $tierLabel",
                            subtitle = tr(
                                language,
                                "$target-Tage-Serie erreicht",
                                "$target-დღიანი სერია მიღწეულია",
                                "连续达成 $target 天",
                                "$target-day streak achieved",
                                "Série de $target jours atteinte"
                            ),
                            categoryLabel = tr(language, "Rhythmus", "რიტმი", "节奏", "Rhythm", "Rythme"),
                            kind = ReviewAwardKind.STREAK,
                            rarityKey = rarity,
                            iconKey = "fire",
                            habitColor = habit.color
                        )
                    )
                }
            }
        }

        if (maxLongestBefore < 66 && maxLongestAfter >= 66) {
            result.add(
                ReviewAwardItem(
                    id = "SIGNAL_ANCHOR_66",
                    title = tr(language, "66-Tage-Anker", "66-დღიანი ავტომატიზაცია", "66天行为自动化", "66-Day Anchor", "Ancre des 66 jours"),
                    subtitle = tr(
                        language,
                        "Automatismus-Schwelle bei „${anchorHabit?.name.orEmpty()}“ geknackt",
                        "66 დღიანი ზღვარი მიღწეულია",
                        "任意习惯突破 66 天自动化阈值",
                        "Reached the 66-day automaticity threshold",
                        "Seuil d'automatisation des 66 jours atteint"
                    ),
                    categoryLabel = tr(language, "Impuls", "იმპულსი", "信号脉冲", "Signal", "Impulsion"),
                    kind = ReviewAwardKind.SIGNAL,
                    rarityKey = "LEGENDARY",
                    iconKey = "calendar",
                    habitColor = anchorHabit?.color
                )
            )
        }

        // 4. First Habit & Comeback Signals
        val earliestStart = eligibleHabits.minByOrNull { habitStartDate(it) }
        if (earliestStart != null) {
            val sDate = habitStartDate(earliestStart)
            if (!sDate.isBefore(periodStart) && !sDate.isAfter(effectivePeriodEnd)) {
                result.add(
                    ReviewAwardItem(
                        id = "SIGNAL_FIRST_HABIT",
                        title = tr(language, "Erste Gewohnheit", "პირველი ჩვევა", "首个习惯", "First Habit", "Première habitude"),
                        subtitle = tr(
                            language,
                            "Mit „${earliestStart.name}“ den Grundstein gelegt",
                            "საფუძველი ჩაეყარა „${earliestStart.name}“-ით",
                            "创建了首个习惯「${earliestStart.name}」",
                            "Started your journey with '${earliestStart.name}'",
                            "Première pierre posée avec « ${earliestStart.name} »"
                        ),
                        categoryLabel = tr(language, "Impuls", "იმპულსი", "信号脉冲", "Signal", "Impulsion"),
                        kind = ReviewAwardKind.SIGNAL,
                        rarityKey = "COMMON",
                        iconKey = "plus",
                        habitColor = earliestStart.color,
                        unlockedDateStr = sDate.toString()
                    )
                )
            }
        }

        var hadComebackBefore = false
        var comebackDateInPeriod: String? = null
        val logsByHabit = completedChrono.groupBy { it.habitId }
        for ((_, hLogs) in logsByHabit) {
            val dates = hLogs.mapNotNull {
                try { LocalDate.parse(it.date) } catch (_: Exception) { null }
            }.distinct().sorted()
            for (i in 0 until dates.size - 1) {
                if (ChronoUnit.DAYS.between(dates[i], dates[i + 1]) == 2L) {
                    val bounceDate = dates[i + 1]
                    if (bounceDate.isBefore(periodStart)) {
                        hadComebackBefore = true
                    } else if (!bounceDate.isAfter(effectivePeriodEnd) && comebackDateInPeriod == null) {
                        comebackDateInPeriod = bounceDate.toString()
                    }
                }
            }
        }
        if (!hadComebackBefore && comebackDateInPeriod != null) {
            result.add(
                ReviewAwardItem(
                    id = "SIGNAL_COMEBACK",
                    title = tr(language, "Das Comeback", "დაბრუნება", "王者归来", "The Comeback", "Le retour"),
                    subtitle = tr(
                        language,
                        "Niemals zweimal verpasst – direkt am nächsten Tag zurückgeschlagen",
                        "ზედიზედ ორჯერ არ გამოგიტოვებიათ",
                        "牢记黄金法则：缺卡后次日立即回归",
                        "Never missed twice — bounced back the very next day",
                        "Rebond dès le lendemain après un écart"
                    ),
                    categoryLabel = tr(language, "Impuls", "იმპულსი", "信号脉冲", "Signal", "Impulsion"),
                    kind = ReviewAwardKind.SIGNAL,
                    rarityKey = "EPIC",
                    iconKey = "fire",
                    unlockedDateStr = comebackDateInPeriod
                )
            )
        }

        // 5. Mastered Finishable Goals & Personal Milestone Rewards
        val coveredGoalHabitIds = mutableSetOf<Int>()
        allMilestoneRewards.forEach { reward ->
            val habit = habitsById[reward.habitId] ?: return@forEach
            val unlockDateStr = if (reward.unlockedAt > 0L) {
                EffectiveDateHelper.epochMillisToEffectiveDateString(reward.unlockedAt)
            } else null

            val unlockedInPeriod = if (unlockDateStr != null) {
                unlockDateStr in periodStartStr..effectiveEndStr
            } else {
                when (reward.conditionType) {
                    "STREAK" -> {
                        val b = habitBeforeStreak[habit.id] ?: 0
                        val a = habitAfterStreak[habit.id] ?: 0
                        b < reward.conditionValue && a >= reward.conditionValue
                    }
                    "COMPLETIONS" -> {
                        val b = habitCompletionCountUpTo(habit, allLogs, dayBeforeStart)
                        val a = habitCompletionCountUpTo(habit, allLogs, effectivePeriodEnd)
                        b < reward.conditionValue && a >= reward.conditionValue
                    }
                    "GOAL_COMPLETE" -> {
                        val cDate = habitCompletedDate(habit)
                        cDate != null && !cDate.isBefore(periodStart) && !cDate.isAfter(effectivePeriodEnd)
                    }
                    else -> false
                }
            }

            if (unlockedInPeriod) {
                if (reward.conditionType == "GOAL_COMPLETE") {
                    coveredGoalHabitIds.add(habit.id)
                }
                result.add(
                    ReviewAwardItem(
                        id = "CUSTOM_${reward.id}",
                        title = reward.rewardText.ifBlank { habit.name },
                        subtitle = habit.name + (if (reward.description.isNotBlank()) " • ${reward.description}" else ""),
                        categoryLabel = tr(language, "Belohnung", "ჯილდო", "个人奖励", "Reward", "Récompense"),
                        kind = if (reward.conditionType == "GOAL_COMPLETE") ReviewAwardKind.PERSONAL_GOAL else ReviewAwardKind.MILESTONE_REWARD,
                        rarityKey = "CUSTOM",
                        iconKey = "gift",
                        habitColor = habit.color,
                        unlockedDateStr = unlockDateStr ?: habitCompletedDate(habit)?.toString(),
                        rewardText = reward.rewardText
                    )
                )
            }
        }

        eligibleHabits.filter { it.isFinishable && it.isCompletedGoal && it.id !in coveredGoalHabitIds }.forEach { habit ->
            val cDate = habitCompletedDate(habit)
            if (cDate != null && !cDate.isBefore(periodStart) && !cDate.isAfter(effectivePeriodEnd)) {
                result.add(
                    ReviewAwardItem(
                        id = "GOAL_HABIT_${habit.id}",
                        title = habit.name,
                        subtitle = tr(
                            language,
                            "Endziel zu 100% gemeistert",
                            "საბოლოო მიზანი სრულად მიღწეულია",
                            "已 100% 达成终点目标",
                            "End goal 100% mastered",
                            "Objectif final maîtrisé à 100 %"
                        ),
                        categoryLabel = tr(language, "Persönliches Ziel", "პირადი მიზანი", "个人目标", "Personal Goal", "Objectif"),
                        kind = ReviewAwardKind.PERSONAL_GOAL,
                        rarityKey = "CUSTOM",
                        iconKey = "target",
                        habitColor = habit.color,
                        unlockedDateStr = cDate.toString()
                    )
                )
            }
        }

        // Attach TROPHY_COUPLED reward texts to matching standard awards (mirroring AchievementEvaluator)
        val trophyCoupledRewards = allMilestoneRewards.filter { it.conditionType == "TROPHY_COUPLED" }
        val enrichedResult = if (trophyCoupledRewards.isEmpty()) {
            result
        } else {
            val streakTierIdByTarget = mapOf(
                7 to "WOOD",
                14 to "BRONZE",
                30 to "SILVER",
                100 to "GOLD",
                365 to "DIAMOND"
            )
            result.map { item ->
                val matchedReward = when {
                    item.id.startsWith("STREAK_") -> {
                        val parts = item.id.split("_")
                        val hId = parts.getOrNull(1)?.toIntOrNull()
                        val target = parts.getOrNull(2)?.toIntOrNull()
                        val tierId = target?.let { streakTierIdByTarget[it] }
                        if (tierId != null) {
                            trophyCoupledRewards.find { it.trophyId == tierId && it.habitId == hId }
                                ?: trophyCoupledRewards.find { it.trophyId == tierId }
                        } else null
                    }
                    item.kind == ReviewAwardKind.COMPLETIONS || item.kind == ReviewAwardKind.PERFECT_DAYS -> {
                        trophyCoupledRewards.find { it.trophyId == item.id }
                    }
                    else -> null
                }
                if (matchedReward != null && item.rewardText.isNullOrBlank()) {
                    item.copy(rewardText = matchedReward.rewardText)
                } else {
                    item
                }
            }
        }

        val rarityRank = mapOf(
            "CUSTOM" to 0,
            "LEGENDARY" to 1,
            "EPIC" to 2,
            "RARE" to 3,
            "COMMON" to 4
        )
        return enrichedResult.sortedWith(
            compareBy<ReviewAwardItem> { rarityRank[it.rarityKey] ?: 5 }
                .thenByDescending { it.unlockedDateStr ?: "" }
                .thenBy { it.title }
        )
    }
}
