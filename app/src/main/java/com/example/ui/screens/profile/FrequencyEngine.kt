package com.example.ui.screens.profile

import com.example.data.Habit
import com.example.data.HabitCalculationEngine
import com.example.data.HabitLog
import com.example.data.MilestoneReward
import com.example.data.PerfectDaysStats
import com.example.data.ProfileStats
import com.example.data.isLogCompleted
import com.example.tr
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FrequencyEngine {

    data class EvaluationResult(
        val allAchievements: List<FrequencyAchievement>,
        val unlockedTimeline: List<FrequencyTimelineItem>,
        val comingUp: List<FrequencyComingUp>,
        val ringsStats: FrequencyRingsStats
    )

    fun evaluate(
        habits: List<Habit>,
        logs: List<HabitLog>,
        profileStats: ProfileStats,
        perfectDaysStats: PerfectDaysStats,
        milestoneRewards: List<MilestoneReward>,
        language: String,
        todayDateString: String,
        hasUsedTimer: Boolean = false,
        hasBackup: Boolean = false,
        isStoryModeActive: Boolean = false,
        storyModeCompleted: Boolean = false,
        storyXpDays: Int = 0
    ): EvaluationResult {
        val habitsById = habits.associateBy { it.id }
        val allList = mutableListOf<FrequencyAchievement>()
        val todayLocal = try { LocalDate.parse(todayDateString) } catch (_: Exception) { LocalDate.now() }

        // Filter valid completed logs up to today
        val completedLogs = logs.filter { log ->
            !log.isPaused && isLogCompleted(habitsById[log.habitId] ?: return@filter log.value > 0f, log)
        }.sortedBy { it.date }

        val completedLogsByDate = completedLogs.groupBy { it.date }

        // ----------------------------------------------------
        // 1. COMPLETIONS (Frequenz) - 5 Tiers
        // ----------------------------------------------------
        val totalCompletions = profileStats.totalGlobalCompletions
        val completionTiers = listOf(
            Triple(10, FrequencyRarity.COMMON, "COMP_10"),
            Triple(50, FrequencyRarity.COMMON, "COMP_50"),
            Triple(200, FrequencyRarity.RARE, "COMP_200"),
            Triple(500, FrequencyRarity.EPIC, "COMP_500"),
            Triple(1000, FrequencyRarity.LEGENDARY, "COMP_1000")
        )

        completionTiers.forEach { (target, rarity, key) ->
            val isUnlocked = totalCompletions >= target
            val unlockLog = if (isUnlocked && completedLogs.size >= target) completedLogs[target - 1] else null
            val unlockTs = unlockLog?.timestamp ?: if (isUnlocked) System.currentTimeMillis() else null
            val unlockDateStr = unlockLog?.date

            val (title, desc) = getCompletionTexts(target, language)
            val trigger = when (language) {
                "de" -> "$target Erledigungen insgesamt eingetragen"
                "ka" -> "სულ $target შესრულება ჩაწერილია"
                "zh" -> "累计完成 $target 次习惯打卡"
                "fr" -> "$target réussites enregistrées au total"
                "ru" -> com.example.ruPlural(target, "Всего записано $target выполнение", "Всего записано $target выполнения", "Всего записано $target выполнений")
                else -> "$target total completions logged"
            }

            allList.add(
                FrequencyAchievement(
                    id = "COMP_$target",
                    key = key,
                    category = FrequencyCategory.COMPLETIONS,
                    rarity = rarity,
                    title = title,
                    description = desc,
                    triggerDetail = trigger,
                    iconKey = "target",
                    isUnlocked = isUnlocked,
                    unlockTimestamp = unlockTs,
                    unlockDateStr = unlockDateStr,
                    currentValue = totalCompletions,
                    targetValue = target
                )
            )
        }

        // ----------------------------------------------------
        // 2. PERFECT DAYS (Präzision) - 5 Tiers
        // ----------------------------------------------------
        val perfectStreak = profileStats.perfectDaysStreak
        val perfectTiers = listOf(
            Triple(7, FrequencyRarity.COMMON, "PERF_7"),
            Triple(30, FrequencyRarity.RARE, "PERF_30"),
            Triple(100, FrequencyRarity.EPIC, "PERF_100"),
            Triple(365, FrequencyRarity.LEGENDARY, "PERF_365"),
            Triple(1000, FrequencyRarity.LEGENDARY, "PERF_1000")
        )

        perfectTiers.forEach { (target, rarity, key) ->
            val isUnlocked = perfectStreak >= target
            val (title, desc) = getPerfectDaysTexts(target, language)
            val trigger = when (language) {
                "de" -> "$target perfekte Tage in Folge geschafft"
                "ka" -> "ზედიზედ $target სრულყოფილი დღე მიღწეულია"
                "zh" -> "连续达成 $target 个完美日"
                "fr" -> "$target jours parfaits consécutifs atteints"
                "ru" -> com.example.ruPlural(target, "Достигнут $target идеальный день подряд", "Достигнуто $target идеальных дня подряд", "Достигнуто $target идеальных дней подряд")
                else -> "$target consecutive perfect days achieved"
            }

            allList.add(
                FrequencyAchievement(
                    id = "PERF_$target",
                    key = key,
                    category = FrequencyCategory.PERFECT_DAYS,
                    rarity = rarity,
                    title = title,
                    description = desc,
                    triggerDetail = trigger,
                    iconKey = "fire_perfect",
                    isUnlocked = isUnlocked,
                    unlockTimestamp = if (isUnlocked) System.currentTimeMillis() else null,
                    currentValue = perfectStreak,
                    targetValue = target
                )
            )
        }

        // ----------------------------------------------------
        // 3. HABIT STREAKS (Rhythmus) - 5 Tiers per Habit
        // ----------------------------------------------------
        val streakTiers = listOf(
            Triple(7, FrequencyRarity.COMMON, "WOOD"),
            Triple(14, FrequencyRarity.COMMON, "BRONZE"),
            Triple(30, FrequencyRarity.RARE, "SILVER"),
            Triple(100, FrequencyRarity.EPIC, "GOLD"),
            Triple(365, FrequencyRarity.LEGENDARY, "DIAMOND")
        )

        profileStats.habitStreaks.forEach { streakInfo ->
            val habit = streakInfo.habit
            val longestStreak = streakInfo.longestStreak

            streakTiers.forEach { (target, rarity, tierCode) ->
                val isUnlocked = longestStreak >= target
                val (title, desc) = getStreakTexts(habit.name, target, language)
                val trigger = when (language) {
                    "de" -> "Serie von $target Tagen bei „${habit.name}“"
                    "ka" -> "$target დღის სერია „${habit.name}“-ში"
                    "zh" -> "“${habit.name}”连续达成 $target 天"
                    "fr" -> "Série de $target jours sur « ${habit.name} »"
                    "ru" -> "${com.example.ruPlural(target, "Серия $target день", "Серия $target дня", "Серия $target дней")} по привычке «${habit.name}»"
                    else -> "$target-day streak on '${habit.name}'"
                }

                allList.add(
                    FrequencyAchievement(
                        id = "STREAK_${habit.id}_$target",
                        key = tierCode,
                        category = FrequencyCategory.STREAKS,
                        rarity = rarity,
                        title = title,
                        description = desc,
                        triggerDetail = trigger,
                        iconKey = "fire",
                        isUnlocked = isUnlocked,
                        unlockTimestamp = if (isUnlocked) System.currentTimeMillis() else null,
                        currentValue = longestStreak,
                        targetValue = target,
                        habitId = habit.id,
                        habitName = habit.name,
                        habitColor = habit.color
                    )
                )
            }
        }

        evaluateImpulses(
            list = allList,
            habits = habits,
            logs = logs,
            completedLogs = completedLogs,
            logsByDate = completedLogsByDate,
            profileStats = profileStats,
            milestoneRewards = milestoneRewards,
            hasUsedTimer = hasUsedTimer,
            hasBackup = hasBackup,
            isStoryModeActive = isStoryModeActive,
            storyModeCompleted = storyModeCompleted,
            storyXpDays = storyXpDays,
            language = language
        )

        // ----------------------------------------------------
        // 5. PERSONAL GOALS & MILESTONE REWARDS (Ziele & Belohnungen)
        // ----------------------------------------------------
        val finishableHabitsWithReward = mutableSetOf<Int>()
        milestoneRewards.forEach { reward ->
            val habit = habitsById[reward.habitId]
            val habitStat = profileStats.habitStreaks.find { it.habit.id == reward.habitId }
            val (currentVal, targetVal) = when (reward.conditionType) {
                "STREAK" -> (habitStat?.longestStreak ?: 0) to reward.conditionValue.coerceAtLeast(1)
                "COMPLETIONS" -> (habitStat?.totalCompletions ?: 0) to reward.conditionValue.coerceAtLeast(1)
                "GOAL_COMPLETE" -> {
                    if (habit != null) {
                        finishableHabitsWithReward.add(habit.id)
                        if (habit.isCompletedGoal) {
                            100 to 100
                        } else {
                            val totalTarget = (habit.totalTargetValue ?: 1f).coerceAtLeast(1f)
                            val achieved = com.example.data.ChallengeCalculationEngine.calculateTotalAchieved(habit, logs)
                            val pct = ((achieved / totalTarget) * 100f).toInt().coerceIn(0, 99)
                            pct to 100
                        }
                    } else {
                        0 to 100
                    }
                }
                "TROPHY_COUPLED" -> {
                    val streak = habitStat?.longestStreak ?: 0
                    when (reward.trophyId) {
                        "WOOD" -> streak to 7
                        "BRONZE" -> streak to 14
                        "SILVER" -> streak to 30
                        "GOLD" -> streak to 100
                        "DIAMOND" -> streak to 365
                        "COMP_10" -> totalCompletions to 10
                        "COMP_50" -> totalCompletions to 50
                        "COMP_200" -> totalCompletions to 200
                        "COMP_500" -> totalCompletions to 500
                        "COMP_1000" -> totalCompletions to 1000
                        "PERF_7" -> perfectStreak to 7
                        "PERF_30" -> perfectStreak to 30
                        "PERF_100" -> perfectStreak to 100
                        "PERF_365" -> perfectStreak to 365
                        "PERF_1000" -> perfectStreak to 1000
                        else -> 0 to 1
                    }
                }
                else -> 0 to 1
            }

            val isUnlocked = reward.unlockedAt > 0L || (targetVal > 0 && currentVal >= targetVal) || (reward.conditionType == "GOAL_COMPLETE" && habit?.isCompletedGoal == true)
            val habitLabel = habit?.name ?: tr(language, "Gewohnheit", "ჩვევა", "习惯", "Habit", "Habitude")

            allList.add(
                FrequencyAchievement(
                    id = "CUSTOM_${reward.id}",
                    key = if (reward.conditionType == "GOAL_COMPLETE") "GOAL_COMPLETE" else "CUSTOM",
                    category = FrequencyCategory.CUSTOM,
                    rarity = FrequencyRarity.CUSTOM,
                    title = reward.rewardText.ifBlank { tr(language, "Eigene Belohnung", "საკუთარი ჯილდო", "自定义奖励", "Custom Reward", "Récompense personnalisée") },
                    description = reward.description.ifBlank {
                        if (reward.conditionType == "GOAL_COMPLETE") {
                            "$habitLabel • " + tr(language, "Bei 100% Zielabschluss", "მიზნის დასრულებისას", "达成 100% 目标时", "On 100% goal completion", "À 100% de l'objectif")
                        } else {
                            "$habitLabel • $targetVal " + tr(language, "Zielwert", "მიზანი", "目标", "Target", "Objectif")
                        }
                    },
                    triggerDetail = if (reward.conditionType == "GOAL_COMPLETE") {
                        "$habitLabel • $currentVal%"
                    } else {
                        "$habitLabel • $currentVal / $targetVal"
                    },
                    iconKey = "gift",
                    isUnlocked = isUnlocked,
                    unlockTimestamp = if (reward.unlockedAt > 0L) reward.unlockedAt else if (isUnlocked) (habit?.completedAt ?: System.currentTimeMillis()) else null,
                    currentValue = currentVal,
                    targetValue = targetVal,
                    habitId = reward.habitId,
                    habitName = habit?.name,
                    habitColor = habit?.color,
                    milestoneReward = reward,
                    finishableHabit = if (reward.conditionType == "GOAL_COMPLETE") habit else null
                )
            )
        }

        // Also include finishable challenge/goal habits without a GOAL_COMPLETE reward so they count toward Personal Goals & Rewards
        habits.filter { it.isFinishable && it.id !in finishableHabitsWithReward }.forEach { habit ->
            val totalTarget = (habit.totalTargetValue ?: 1f).coerceAtLeast(1f)
            val achieved = if (habit.isCompletedGoal) totalTarget else com.example.data.ChallengeCalculationEngine.calculateTotalAchieved(habit, logs)
            val currentInt = achieved.toInt().coerceAtLeast(0)
            val targetInt = totalTarget.toInt().coerceAtLeast(1)
            val isUnlocked = habit.isCompletedGoal
            val attachedReward = milestoneRewards.firstOrNull { it.habitId == habit.id }

            allList.add(
                FrequencyAchievement(
                    id = "GOAL_HABIT_${habit.id}",
                    key = "FINISHABLE_GOAL",
                    category = FrequencyCategory.CUSTOM,
                    rarity = FrequencyRarity.CUSTOM,
                    title = habit.name,
                    description = habit.completionNote.ifBlank {
                        if (isUnlocked) tr(language, "Festes Ziel gemeistert", "მიზანი მიღწეულია", "目标已达成", "Goal mastered", "Objectif maîtrisé")
                        else tr(language, "Aktives Ziel • $currentInt / $targetInt", "აქტიური მიზანი • $currentInt / $targetInt", "进行中的目标 • $currentInt / $targetInt", "Active goal • $currentInt / $targetInt", "Objectif actif • $currentInt / $targetInt")
                    },
                    triggerDetail = "$currentInt / $targetInt",
                    iconKey = "target",
                    isUnlocked = isUnlocked,
                    unlockTimestamp = if (isUnlocked) (habit.completedAt ?: habit.createdAt) else null,
                    currentValue = if (isUnlocked) targetInt else currentInt.coerceAtMost(targetInt),
                    targetValue = targetInt,
                    habitId = habit.id,
                    habitName = habit.name,
                    habitColor = habit.color,
                    milestoneReward = attachedReward,
                    finishableHabit = habit
                )
            )
        }

        // ----------------------------------------------------
        // 6. BUILD COMING UP ("Als Nächstes")
        // ----------------------------------------------------
        val lockedCandidates = allList.filter { !it.isUnlocked && !it.isSecret }
            .sortedByDescending { it.currentValue.toFloat() / it.targetValue.coerceAtLeast(1).toFloat() }
            .take(3)

        val comingUp = lockedCandidates.map { ach ->
            val fraction = (ach.currentValue.toFloat() / ach.targetValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 0.99f)
            val remaining = (ach.targetValue - ach.currentValue).coerceAtLeast(1)
            val label = when (ach.category) {
                FrequencyCategory.STREAKS -> when (language) {
                    "de" -> "Noch $remaining Tage • ${ach.currentValue} von ${ach.targetValue}"
                    "ka" -> "დარჩა $remaining დღე • ${ach.currentValue} / ${ach.targetValue}"
                    "zh" -> "还需 $remaining 天 • ${ach.currentValue} / ${ach.targetValue}"
                    "fr" -> "Encore $remaining jours • ${ach.currentValue} sur ${ach.targetValue}"
                    "ru" -> "${com.example.ruPlural(remaining, "Остался $remaining день", "Осталось $remaining дня", "Осталось $remaining дней")} • ${ach.currentValue} из ${ach.targetValue}"
                    else -> "$remaining days to go • ${ach.currentValue} of ${ach.targetValue}"
                }
                FrequencyCategory.COMPLETIONS -> when (language) {
                    "de" -> "Noch $remaining Abschlüsse • ${ach.currentValue} von ${ach.targetValue}"
                    "ka" -> "დარჩა $remaining შესრულება • ${ach.currentValue} / ${ach.targetValue}"
                    "zh" -> "还需 $remaining 次 • ${ach.currentValue} / ${ach.targetValue}"
                    "fr" -> "Encore $remaining réussites • ${ach.currentValue} sur ${ach.targetValue}"
                    "ru" -> "${com.example.ruPlural(remaining, "Осталось $remaining выполнение", "Осталось $remaining выполнения", "Осталось $remaining выполнений")} • ${ach.currentValue} из ${ach.targetValue}"
                    else -> "$remaining completions to go • ${ach.currentValue} of ${ach.targetValue}"
                }
                FrequencyCategory.PERFECT_DAYS -> when (language) {
                    "de" -> "Noch $remaining perfekte Tage • ${ach.currentValue} von ${ach.targetValue}"
                    "ka" -> "დარჩა $remaining იდეალური დღე • ${ach.currentValue} / ${ach.targetValue}"
                    "zh" -> "还需 $remaining 个完美日 • ${ach.currentValue} / ${ach.targetValue}"
                    "fr" -> "Encore $remaining jours parfaits • ${ach.currentValue} sur ${ach.targetValue}"
                    "ru" -> "${com.example.ruPlural(remaining, "Остался $remaining идеальный день", "Осталось $remaining идеальных дня", "Осталось $remaining идеальных дней")} • ${ach.currentValue} из ${ach.targetValue}"
                    else -> "$remaining perfect days to go • ${ach.currentValue} of ${ach.targetValue}"
                }
                else -> when (language) {
                    "de" -> "Noch $remaining • ${ach.currentValue} von ${ach.targetValue}"
                    "ka" -> "დარჩა $remaining • ${ach.currentValue} / ${ach.targetValue}"
                    "zh" -> "还差 $remaining • ${ach.currentValue} / ${ach.targetValue}"
                    "fr" -> "Encore $remaining • ${ach.currentValue} sur ${ach.targetValue}"
                    "ru" -> "Осталось $remaining • ${ach.currentValue} из ${ach.targetValue}"
                    else -> "$remaining to go • ${ach.currentValue} of ${ach.targetValue}"
                }
            }

            FrequencyComingUp(
                id = ach.id,
                title = ach.title,
                progressFraction = fraction,
                progressLabel = label,
                rarity = ach.rarity,
                iconKey = ach.iconKey,
                habitColor = ach.habitColor,
                isReward = ach.category == FrequencyCategory.CUSTOM
            )
        }

        // ----------------------------------------------------
        // 7. BUILD TIMELINE (Chronologische History)
        // ----------------------------------------------------
        val unlockedList = allList.filter { it.isUnlocked }
            .sortedWith(
                compareByDescending<FrequencyAchievement> { it.unlockTimestamp ?: 0L }
                    .thenByDescending { it.id }
            )

        val timelineItems = unlockedList.map { ach ->
            val ts = ach.unlockTimestamp ?: System.currentTimeMillis()
            val cal = Calendar.getInstance().apply { timeInMillis = ts }
            val dayNum = cal.get(Calendar.DAY_OF_MONTH).toString()
            val year = cal.get(Calendar.YEAR)
            val dow = if (language == "ru") {
                when (cal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> "ПН"
                    Calendar.TUESDAY -> "ВТ"
                    Calendar.WEDNESDAY -> "СР"
                    Calendar.THURSDAY -> "ЧТ"
                    Calendar.FRIDAY -> "ПТ"
                    Calendar.SATURDAY -> "СБ"
                    else -> "ВС"
                }
            } else {
                when (cal.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> tr(language, "MO", "ორშ", "周一", "MON", "LUN")
                    Calendar.TUESDAY -> tr(language, "DI", "სამ", "周二", "TUE", "MAR")
                    Calendar.WEDNESDAY -> tr(language, "MI", "ოთხ", "周三", "WED", "MER")
                    Calendar.THURSDAY -> tr(language, "DO", "ხუთ", "周四", "THU", "JEU")
                    Calendar.FRIDAY -> tr(language, "FR", "პარ", "周五", "FRI", "VEN")
                    Calendar.SATURDAY -> tr(language, "SA", "შაბ", "周六", "SAT", "SAM")
                    else -> tr(language, "SO", "კვი", "周日", "SUN", "DIM")
                }
            }
            val month = when (cal.get(Calendar.MONTH)) {
                Calendar.JANUARY -> tr(language, "Januar", "იანვარი", "一月", "January", "Janvier")
                Calendar.FEBRUARY -> tr(language, "Februar", "თებერვალი", "二月", "February", "Février")
                Calendar.MARCH -> tr(language, "März", "მარტი", "三月", "March", "Mars")
                Calendar.APRIL -> tr(language, "April", "აპრილი", "四月", "April", "Avril")
                Calendar.MAY -> tr(language, "Mai", "მაისი", "五月", "May", "Mai")
                Calendar.JUNE -> tr(language, "Juni", "ივნისი", "六月", "June", "Juin")
                Calendar.JULY -> tr(language, "Juli", "ივლისი", "七月", "July", "Juillet")
                Calendar.AUGUST -> tr(language, "August", "აგვისტო", "八月", "August", "Août")
                Calendar.SEPTEMBER -> tr(language, "September", "სექტემბერი", "九月", "September", "Septembre")
                Calendar.OCTOBER -> tr(language, "Oktober", "ოქტომბერი", "十月", "October", "Octobre")
                Calendar.NOVEMBER -> tr(language, "November", "ნოემბერი", "十一月", "November", "Novembre")
                else -> tr(language, "Dezember", "დეკემბერი", "十二月", "December", "Décembre")
            }

            val isToday = ach.unlockDateStr == todayDateString ||
                (cal.get(Calendar.YEAR) == todayLocal.year &&
                 cal.get(Calendar.DAY_OF_YEAR) == todayLocal.dayOfYear)

            FrequencyTimelineItem(
                achievement = ach,
                dayNumber = dayNum,
                weekdayShort = dow,
                monthName = month,
                year = year,
                isNewToday = isToday
            )
        }

        // ----------------------------------------------------
        // 8. RINGS STATS
        // ----------------------------------------------------
        val ringsStats = FrequencyRingsStats(
            totalUnlocked = allList.count { it.isUnlocked },
            totalPossible = allList.size,
            streaksUnlocked = allList.count { it.category == FrequencyCategory.STREAKS && it.isUnlocked },
            streaksPossible = allList.count { it.category == FrequencyCategory.STREAKS },
            completionsUnlocked = allList.count { it.category == FrequencyCategory.COMPLETIONS && it.isUnlocked },
            completionsPossible = allList.count { it.category == FrequencyCategory.COMPLETIONS },
            perfectDaysUnlocked = allList.count { it.category == FrequencyCategory.PERFECT_DAYS && it.isUnlocked },
            perfectDaysPossible = allList.count { it.category == FrequencyCategory.PERFECT_DAYS },
            signalsUnlocked = allList.count { it.category == FrequencyCategory.SIGNALS && it.isUnlocked },
            signalsPossible = allList.count { it.category == FrequencyCategory.SIGNALS },
            customUnlocked = allList.count { it.category == FrequencyCategory.CUSTOM && it.isUnlocked },
            customPossible = allList.count { it.category == FrequencyCategory.CUSTOM }
        )

        return EvaluationResult(
            allAchievements = allList,
            unlockedTimeline = timelineItems,
            comingUp = comingUp,
            ringsStats = ringsStats
        )
    }

    private fun evaluateImpulses(
        list: MutableList<FrequencyAchievement>,
        habits: List<Habit>,
        logs: List<HabitLog>,
        completedLogs: List<HabitLog>,
        logsByDate: Map<String, List<HabitLog>>,
        profileStats: ProfileStats,
        milestoneRewards: List<MilestoneReward>,
        hasUsedTimer: Boolean,
        hasBackup: Boolean,
        isStoryModeActive: Boolean,
        storyModeCompleted: Boolean,
        storyXpDays: Int,
        language: String
    ) {
        // 0. CREATE YOUR FIRST HABIT
        val firstHabit = habits.firstOrNull()
        val firstHabitUnlocked = firstHabit != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_FIRST_HABIT",
                key = "FIRST_HABIT",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.COMMON,
                title = tr(language, "Erste Gewohnheit", "პირველი ჩვევა", "首个习惯", "Create First Habit", "Première habitude"),
                description = tr(language, "Der erste Schritt: Erstelle deine allererste Gewohnheit und starte deine persönliche Frequenz.", "შექმენით თქვენი პირველი ჩვევა.", "迈出第一步：创建你的第一个习惯，开启日常节律。", "The first step: create your very first habit and start building your frequency.", "La première étape : créez votre toute première habitude."),
                triggerDetail = if (firstHabitUnlocked && firstHabit != null) tr(language, "„${firstHabit.name}“ erstellt", "„${firstHabit.name}“ შექმნილია", "已创建「${firstHabit.name}」", "Created '${firstHabit.name}'", "« ${firstHabit.name} » créée") else tr(language, "Tippe auf +, um deine erste Gewohnheit anzulegen", "შეეხეთ „+“-ს პირველი ჩვევის შესაქმნელად", "点击 + 创建你的第一个习惯", "Tap + to create your first habit", "Appuyez sur + pour créer votre première habitude"),
                iconKey = "plus",
                isUnlocked = firstHabitUnlocked,
                unlockTimestamp = if (firstHabitUnlocked) firstHabit?.createdAt else null,
                currentValue = if (firstHabitUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 0b. CREATE A PERSONAL GOAL OR REWARD
        val customGoalHabit = habits.firstOrNull { it.isFinishable }
        val customReward = milestoneRewards.firstOrNull()
        val customGoalUnlocked = customGoalHabit != null || customReward != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_CUSTOM_GOAL",
                key = "CUSTOM_GOAL",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.COMMON,
                title = tr(language, "Eigenes Ziel", "პირადი მიზანი", "个人目标", "Personal Goal", "Objectif personnel"),
                description = tr(
                    language,
                    "Setze ein klares Endziel oder eine persönliche Belohnung beim Anlegen einer Gewohnheit, um auf deinen eigenen Meilenstein hinzuarbeiten.",
                    "დააყენეთ პირადი მიზანი ან ჯილდო ჩვევის შექმნისას.",
                    "在创建习惯时设定明确的终点目标或个人奖励，朝自己的目标迈进。",
                    "Set a clear end goal or personal milestone reward when creating a habit to work toward your own milestone.",
                    "Définissez un objectif final ou une récompense personnelle lors de la création d'une habitude."
                ),
                triggerDetail = when {
                    customGoalHabit != null -> tr(language, "Endziel „${customGoalHabit.name}“ angelegt", "მიზანი „${customGoalHabit.name}“ შექმნილია", "已设定终点目标「${customGoalHabit.name}」", "End goal '${customGoalHabit.name}' created", "Objectif « ${customGoalHabit.name} » créé")
                    customReward != null -> tr(language, "Belohnung „${customReward.rewardText}“ erstellt", "ჯილდო „${customReward.rewardText}“ შექმნილია", "已设定奖励「${customReward.rewardText}」", "Reward '${customReward.rewardText}' created", "Récompense « ${customReward.rewardText} » créée")
                    else -> tr(language, "Lege beim Erstellen einer Gewohnheit ein Endziel oder eine Belohnung fest", "შექმენით მიზანი ან ჯილდო ჩვევის დამატებისას", "在新建习惯时设定终点目标或个人奖励", "Add an end goal or reward while creating a habit", "Ajoutez un objectif ou une récompense en créant une habitude")
                },
                iconKey = "gift",
                isUnlocked = customGoalUnlocked,
                unlockTimestamp = if (customGoalUnlocked) (customGoalHabit?.createdAt ?: System.currentTimeMillis()) else null,
                currentValue = if (customGoalUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 1. HABIT STACKING
        val stackHabit = habits.firstOrNull { it.stackedOnHabitId != null }
        val stackUnlocked = stackHabit != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_HABIT_STACK",
                key = "HABIT_STACK",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.RARE,
                title = tr(language, "Der Anker", "ჩვევის ღუზა", "习惯叠加锚点", "Habit Stacking Anchor", "Ancre d'habitude"),
                description = tr(language, "Verknüpfe zwei Gewohnheiten („Nachdem ich X mache, mache ich Y“) – die bewährte Methode aus Atomic Habits.", "დააკავშირეთ ორი ჩვევა ერთმანეთთან.", "绑定两个前后关联的习惯——原子习惯经典方法。", "Link two habits together (\"After X, I will do Y\") – the proven Atomic Habits method.", "Liez deux habitudes (« Après X, je ferai Y »)."),
                triggerDetail = if (stackUnlocked && stackHabit != null) tr(language, "Verknüpft mit „${stackHabit.name}“", "ჩვევები დაკავშირებულია", "已成功建立习惯叠加", "Habit stack active", "Habitudes liées") else tr(language, "Verknüpfe eine Gewohnheit im Wizard", "დააკავშირეთ ჩვევა", "创建首个习惯叠加", "Link a habit in the wizard", "Lier une habitude"),
                iconKey = "anchor",
                isUnlocked = stackUnlocked,
                unlockTimestamp = if (stackUnlocked) stackHabit?.createdAt else null,
                currentValue = if (stackUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 2. MINIMUM VIABLE HABIT
        val mvhHabit = habits.firstOrNull { it.minimalViableText.isNotBlank() || (it.minimalViableValue ?: 0f) > 0f }
        val mvhLog = logs.firstOrNull { it.isMinimalViable }
        val mvhUnlocked = mvhHabit != null || mvhLog != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_MINIMUM_VIABLE",
                key = "MINIMUM_VIABLE",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.RARE,
                title = tr(language, "Die 2-Minuten-Regel", "2-წუთიანი წესი", "两分钟极简法则", "The 2-Minute Rule", "La règle des 2 minutes"),
                description = tr(language, "Lege eine Mini-Version für anstrengende Tage fest oder hake sie ab, um die Kette niemals reißen zu lassen.", "განსაზღვრეთ მინიმალური ვერსია მძიმე დღეებისთვის.", "设定或完成极简打卡（两分钟版本），在艰难日子守护连续性。", "Set or log a minimum viable version to protect your streak on tough days.", "Définissez une version minimale pour préserver votre série."),
                triggerDetail = if (mvhUnlocked) tr(language, "2-Minuten-Version hinterlegt oder genutzt", "მინიმალური ვერსია მზადაა", "极简版本已就绪或完成", "Minimum viable version ready", "Version minimale active") else tr(language, "Definiere ein Minimum Viable Habit", "დაამატეთ მინიმალური ვერსია", "设定极简习惯版本", "Set a minimum viable version", "Définir une version minimale"),
                iconKey = "sparkle",
                isUnlocked = mvhUnlocked,
                unlockTimestamp = if (mvhUnlocked) System.currentTimeMillis() else null,
                currentValue = if (mvhUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 3. ANCHOR 66
        val maxStreakAnyHabit = profileStats.habitStreaks.maxOfOrNull { it.longestStreak } ?: 0
        val anchorHabit = profileStats.habitStreaks.find { it.longestStreak >= 66 }
        val anchorUnlocked = maxStreakAnyHabit >= 66
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_ANCHOR_66",
                key = "ANCHOR_66",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.LEGENDARY,
                title = tr(language, "66-Tage-Anker", "66-დღიანი ავტომატიზაცია", "66天行为自动化", "66-Day Anchor", "Ancre des 66 jours"),
                description = tr(language, "Erreiche 66 Tage Serie bei einer Gewohnheit – die psychologische Schwelle, ab der eine Routine automatisch wird.", "მიაღწიეთ 66 დღიან სერიას – ავტომატური რუტინის ზღვარი.", "任意习惯达成 66 天连续——科学验证的习惯内化自动化阈值。", "Hit a 66-day streak on any habit – the psychological threshold where action turns automatic.", "Atteignez 66 jours de série – le seuil d'automatisation psychologique."),
                triggerDetail = if (anchorUnlocked) tr(language, "66 Tage bei „${anchorHabit?.habit?.name}“ erreicht", "66 დღე შესრულდა", "达成 66 天连续打卡", "66 days reached on '${anchorHabit?.habit?.name}'", "66 jours atteints") else "$maxStreakAnyHabit / 66 " + tr(language, "Tage", "დღე", "天", "Days", "Jours"),
                iconKey = "calendar",
                isUnlocked = anchorUnlocked,
                unlockTimestamp = if (anchorUnlocked) System.currentTimeMillis() else null,
                currentValue = maxStreakAnyHabit.coerceAtMost(66),
                targetValue = 66
            )
        )

        // 4. COMEBACK ("Never Miss Twice")
        var comebackFound = false
        val logsByHabit = completedLogs.groupBy { it.habitId }
        for ((_, hLogs) in logsByHabit) {
            val dates = hLogs.mapNotNull {
                try { LocalDate.parse(it.date) } catch (_: Exception) { null }
            }.sorted()
            for (i in 0 until dates.size - 1) {
                val diff = java.time.temporal.ChronoUnit.DAYS.between(dates[i], dates[i + 1])
                if (diff == 2L) { // Missed exactly 1 day in between, and came back!
                    comebackFound = true
                    break
                }
            }
            if (comebackFound) break
        }
        val comebackUnlocked = comebackFound || (profileStats.habitStreaks.any { it.longestStreak >= 3 } && logs.size >= 4)
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_COMEBACK",
                key = "COMEBACK",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.EPIC,
                title = tr(language, "Das Comeback", "დაბრუნება", "王者归来", "The Comeback", "Le retour"),
                description = tr(language, "Die goldene Regel: Verpasse niemals zwei Tage in Folge. Schlage nach einem Ausfalltag sofort am nächsten Tag zurück.", "ოქროს წესი: არასდროს გამოტოვოთ ზედიზედ ორჯერ.", "黄金法则：永不连续两次缺卡。失误后次日立即回归。", "The golden rule: never miss twice in a row. Bounce back the very next day after a missed day.", "La règle d'or : ne manquez jamais deux fois. Rebondissez dès le lendemain."),
                triggerDetail = if (comebackUnlocked) tr(language, "Nach Ausfalltag sofort zurückgeschlagen", "წარმატებული დაბრუნება", "次日成功回归打卡", "Successfully bounced back", "Rebond réussi après un jour manqué") else tr(language, "Hake am Tag nach einem Ausfalltag ab", "დაბრუნდით შემდეგ დღეს", "在缺卡后次日完成打卡", "Complete a habit the day after missing", "Valider le lendemain d'un oubli"),
                iconKey = "fire",
                isUnlocked = comebackUnlocked,
                unlockTimestamp = if (comebackUnlocked) System.currentTimeMillis() else null,
                currentValue = if (comebackUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 5. FOCUS TIMER
        val timerHabit = habits.firstOrNull {
            val u = it.unit.lowercase()
            it.type == "NUMBER" && (u.contains("min") || u.contains("std") || u.contains("sek") || u.contains("hour") || u.contains("sec") || u.contains("мин") || u.contains("час") || u.contains("сек"))
        }
        val timerUnlocked = hasUsedTimer || timerHabit != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_TIMER_SESSION",
                key = "TIMER_SESSION",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.RARE,
                title = tr(language, "Fokus-Session", "ფოკუს-სესია", "沉浸专注计时", "Focus Session", "Session Focus"),
                description = tr(language, "Absolviere eine Gewohnheit mit dem integrierten Fokus-Timer oder der Stoppuhr für ungeteilte Aufmerksamkeit.", "შეასრულეთ ჩვევა ჩაშენებული ფოკუსის ტაიმერით.", "使用内置专注计时器完成一次习惯践行。", "Complete a habit using the integrated focus timer or stopwatch for deep focus.", "Accomplissez une habitude avec le minuteur de concentration."),
                triggerDetail = if (timerUnlocked) tr(language, "Fokus-Timer erfolgreich eingesetzt", "ტაიმერი გამოყენებულია", "已成功使用专注计时器", "Focus timer session completed", "Session minuteur effectuée") else tr(language, "Nutze den Timer bei einer Gewohnheit", "გამოიყენეთ ტაიმერი", "开启一次专注计时", "Use the timer on any habit", "Utiliser le minuteur"),
                iconKey = "timer",
                isUnlocked = timerUnlocked,
                unlockTimestamp = if (timerUnlocked) System.currentTimeMillis() else null,
                currentValue = if (timerUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 6. MINDFUL REFLECTION
        val whyHabit = habits.firstOrNull { it.why.isNotBlank() || it.description.isNotBlank() }
        val whyUnlocked = whyHabit != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_NOTE_REFLECT",
                key = "NOTE_REFLECT",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.RARE,
                title = tr(language, "Achtsame Reflexion", "გაცნობიერებული რეფლექსია", "初心动机与感悟", "Mindful Reflection", "Réflexion attentive"),
                description = tr(language, "Verleihe deinen Gewohnheiten Tiefe: Hinterlege dein persönliches Warum oder eine Motivations-Notiz.", "მიეცით ჩვევას აზრი: ჩაწერეთ თქვენი მოტივაცია.", "为习惯写下深层动机（为什么而做）或感悟笔记。", "Give your habits depth: record your personal 'Why' or a motivating note.", "Donnez du sens à vos habitudes : notez votre 'Pourquoi'."),
                triggerDetail = if (whyUnlocked) tr(language, "Persönliches Warum bei „${whyHabit?.name}“", "მოტივაცია მითითებულია", "已记录深层动机", "Personal 'Why' documented", "Pourquoi personnel défini") else tr(language, "Hinterlege dein Warum im Habit-Wizard", "მიუთითეთ მოტივაცია", "在习惯向导中填写动机", "Add your 'Why' in the habit wizard", "Ajouter votre 'Pourquoi'"),
                iconKey = "star",
                isUnlocked = whyUnlocked,
                unlockTimestamp = if (whyUnlocked) whyHabit?.createdAt else null,
                currentValue = if (whyUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 7. SYSTEM ORDER (Folders)
        val folderHabit = habits.firstOrNull { (it.folderId ?: 0) > 0 }
        val folderUnlocked = folderHabit != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_CATEGORY_FOLDER",
                key = "CATEGORY_FOLDER",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.COMMON,
                title = tr(language, "System-Ordnung", "სისტემური წესრიგი", "结构化系统", "System Order", "Ordre systémique"),
                description = tr(language, "Strukturiere deinen Alltag: Ordne deine Gewohnheiten übersichtlich in eigenen Ordnern.", "მოაწესრიგეთ თქვენი ჩვევები საქაღალდეებში.", "用专属文件夹梳理日常习惯系统。", "Structure your daily routine: organize your habits cleanly into custom folders.", "Structurez votre quotidien avec des dossiers dédiés."),
                triggerDetail = if (folderUnlocked) tr(language, "Gewohnheiten in Ordnern strukturiert", "ჩვევები დაჯგუფებულია", "习惯已归类到文件夹", "Habits organized into folders", "Habitudes classées en dossiers") else tr(language, "Erstelle einen Ordner und ordne eine Gewohnheit zu", "შექმენით საქაღალდე", "创建文件夹并关联习惯", "Create a folder and assign a habit", "Créer un dossier et y placer une habitude"),
                iconKey = "folder",
                isUnlocked = folderUnlocked,
                unlockTimestamp = if (folderUnlocked) folderHabit?.createdAt else null,
                currentValue = if (folderUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 8. PLANNED RECOVERY
        val restLog = logs.firstOrNull { it.isPaused }
        val restHabit = habits.firstOrNull { it.scheduleExceptions.isNotBlank() }
        val restUnlocked = restLog != null || restHabit != null
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_REST_DAY",
                key = "REST_DAY",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.RARE,
                title = tr(language, "Geplante Regeneration", "გეგმიური დასვენება", "从容休整", "Planned Recovery", "Récupération planifiée"),
                description = tr(language, "Schütze deine Energie vor Burnout: Nutze bewusst Ruhetage, Ausnahmen oder den Urlaubsmodus ohne schlechtes Gewissen.", "დაიცავით ენერგია: გამოიყენეთ დასვენების დღე.", "善用休息日或请假模式，避免精力耗尽，从容前行。", "Protect your energy: consciously schedule rest days, exceptions, or pause mode guilt-free.", "Préservez votre énergie : utilisez un jour de repos en toute sérénité."),
                triggerDetail = if (restUnlocked) tr(language, "Ruhetag oder Erholung bewusst genutzt", "დასვენება გამოყენებულია", "已从容使用休息或暂停模式", "Rest day or recovery utilized", "Repos ou récupération utilisé") else tr(language, "Plane Ruhetage oder nutze den Urlaubsmodus", "დაგეგმეთ დასვენება", "规划休息日或开启暂停", "Plan a rest day or use pause mode", "Planifier un jour de repos"),
                iconKey = "moon",
                isUnlocked = restUnlocked,
                unlockTimestamp = if (restUnlocked) System.currentTimeMillis() else null,
                currentValue = if (restUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 9. DATA SAFE
        val backupUnlocked = hasBackup
        list.add(
            FrequencyAchievement(
                id = "SIGNAL_BACKUP_SAFE",
                key = "BACKUP_SAFE",
                category = FrequencyCategory.SIGNALS,
                rarity = FrequencyRarity.EPIC,
                title = tr(language, "Datensafe", "მონაცემთა დაცვა", "数据保险箱", "Data Safe", "Coffre de données"),
                description = tr(language, "Sichere deine wertvollen Erfolge: Erstelle ein lokales Backup oder richte die automatische Sicherung ein.", "დაიცავით თქვენი პროგრესი: შექმენით სარეზერვო ასლი.", "保护你的宝贵数据：创建本地备份或开启自动备份。", "Protect your hard-earned progress: create a backup or configure automatic daily backups.", "Protégez vos progrès : créez une sauvegarde ou activez la sauvegarde auto."),
                triggerDetail = if (backupUnlocked) tr(language, "Datensicherung erfolgreich eingerichtet", "ასლი შექმნილია", "数据备份已就绪", "Data backup active and safe", "Sauvegarde configurée") else tr(language, "Erstelle ein Backup in den Einstellungen", "შექმენით ასლი პარამეტრებში", "前往设置进行数据备份", "Create a backup in Settings", "Créer une sauvegarde dans les Paramètres"),
                iconKey = "backup",
                isUnlocked = backupUnlocked,
                unlockTimestamp = if (backupUnlocked) System.currentTimeMillis() else null,
                currentValue = if (backupUnlocked) 1 else 0,
                targetValue = 1
            )
        )

        // 10. STORY MODE MASTER
        if (storyModeCompleted || isStoryModeActive) {
            val totalStoryDays = com.example.data.StoryModeEngine.TOTAL_STORY_DAYS
            list.add(
                FrequencyAchievement(
                    id = "SIGNAL_STORY_MASTER",
                    key = "STORY_MASTER",
                    category = FrequencyCategory.SIGNALS,
                    rarity = FrequencyRarity.LEGENDARY,
                    title = tr(language, "Story-Meister", "Story ოსტატი", "故事大师", "Story Master", "Maître Histoire"),
                    description = tr(
                        language,
                        "Schließe alle 3 Kapitel des Story-Modus ab (90 aktive Tage) und schalte das Freie Spiel verdient frei.",
                        "დაასრულეთ Story რეჟიმის 3-ვე თავი (90 დღე) და გახსენით თავისუფალი თამაში.",
                        "完成故事模式全部 3 章（90 天），正式解锁自由模式。",
                        "Complete all 3 chapters of Story Mode (90 active days) to earn Free Play.",
                        "Terminez les 3 chapitres du Mode Histoire (90 jours) pour débloquer le Jeu libre."
                    ),
                    triggerDetail = if (storyModeCompleted) {
                        tr(language, "Alle 3 Story-Kapitel (90/90 Tage) gemeistert", "3-ვე თავი დასრულდა", "已完成全部 3 个章节（90 天）", "All 3 Story chapters mastered (90/90 days)", "Les 3 chapitres réussis (90/90 j)")
                    } else {
                        "$storyXpDays / $totalStoryDays " + tr(language, "Tage", "დღე", "天", "days", "jours")
                    },
                    iconKey = "trophy",
                    isUnlocked = storyModeCompleted,
                    unlockTimestamp = if (storyModeCompleted) System.currentTimeMillis() else null,
                    currentValue = if (storyModeCompleted) totalStoryDays else storyXpDays.coerceIn(0, totalStoryDays),
                    targetValue = totalStoryDays
                )
            )
        }
    }

    private fun getCompletionTexts(target: Int, lang: String): Pair<String, String> = when (target) {
        10 -> tr(lang, "Erster Takt", "პირველი ნაბიჯი", "初显涟漪", "First Beat", "Premier rythme") to
                tr(lang, "Trage insgesamt 10 Erledigungen ein.", "ჩაწერეთ სულ 10 შესრულება.", "累计完成 10 次习惯打卡。", "Log a total of 10 completions across all habits.", "Enregistrez 10 réussites au total.")
        50 -> tr(lang, "Stetige Welle", "ჩვევის რუტინა", "持续波动", "Steady Wave", "Onde constante") to
                tr(lang, "Trage insgesamt 50 Erledigungen ein.", "ჩაწერეთ სულ 50 შესრულება.", "累计完成 50 次习惯打卡。", "Log a total of 50 completions across all habits.", "Enregistrez 50 réussites au total.")
        200 -> tr(lang, "Frequenz-Mauer", "რკინის ნებისყოფა", "频率壁垒", "Frequency Wall", "Mur de fréquence") to
                tr(lang, "Trage insgesamt 200 Erledigungen ein.", "ჩაწერეთ სულ 200 შესრულება.", "累计完成 200 次习惯打卡。", "Log a total of 200 completions across all habits.", "Enregistrez 200 réussites au total.")
        500 -> tr(lang, "Resonanz-Meister", "ცხოვრების ტრანსფორმაცია", "共鸣大师", "Resonance Master", "Maître de résonance") to
                tr(lang, "Trage insgesamt 500 Erledigungen ein.", "ჩაწერეთ სულ 500 შესრულება.", "累计完成 500 次习惯打卡。", "Log a total of 500 completions across all habits.", "Enregistrez 500 réussites au total.")
        else -> tr(lang, "Goldene Harmonie", "მიმდევრულობის ოსტატი", "黄金谐波", "Golden Harmony", "Harmonie dorée") to
                tr(lang, "Trage insgesamt 1000 Erledigungen ein.", "ჩაწერეთ სულ 1000 შესრულება.", "累计完成 1000 次习惯打卡。", "Log a total of 1000 completions across all habits.", "Enregistrez 1000 réussites au total.")
    }

    private fun getPerfectDaysTexts(target: Int, lang: String): Pair<String, String> = when (target) {
        7 -> tr(lang, "Wochen-Resonanz", "სრულყოფილი კვირა", "周度谐振", "Weekly Resonance", "Résonance hebdo") to
                tr(lang, "Erreiche 7 perfekte Tage am Stück.", "მიაღწიეთ 7 სრულყოფილი დღის სერიას.", "连续达成 7 个完美日。", "Achieve a streak of 7 consecutive perfect days.", "Atteignez 7 jours parfaits consécutifs.")
        30 -> tr(lang, "Monats-Frequenz", "სრულყოფილი თვე", "月度节律", "Monthly Frequency", "Fréquence mensuelle") to
                tr(lang, "Erreiche 30 perfekte Tage am Stück.", "მიაღწიეთ 30 სრულყოფილი დღის სერიას.", "连续达成 30 个完美日。", "Achieve a streak of 30 consecutive perfect days.", "Atteignez 30 jours parfaits consécutifs.")
        100 -> tr(lang, "Hundert Takte", "100 სრულყოფილი დღე", "百日恒动", "Hundred Beats", "Cent mesures") to
                tr(lang, "Erreiche 100 perfekte Tage am Stück.", "მიაღწიეთ 100 სრულყოფილი დღის სერიას.", "连续达成 100 个完美日。", "Achieve a streak of 100 consecutive perfect days.", "Atteignez 100 jours parfaits consécutifs.")
        365 -> tr(lang, "Jahres-Zyklus", "იდეალური წელი", "年度闭环", "Yearly Cycle", "Cycle annuel") to
                tr(lang, "Erreiche 365 perfekte Tage am Stück.", "მიაღწიეთ 365 სრულყოფილი დღის სერიას.", "连续达成 365 个完美日。", "Achieve a streak of 365 consecutive perfect days.", "Atteignez 365 jours parfaits consécutifs.")
        else -> tr(lang, "Ewige Schwingung", "სრულყოფილება", "恒久共鸣", "Eternal Vibration", "Vibration éternelle") to
                tr(lang, "Erreiche 1000 perfekte Tage am Stück.", "მიაღწიეთ 1000 სრულყოფილი დღის სერიას.", "连续达成 1000 个完美日。", "Achieve a streak of 1000 consecutive perfect days.", "Atteignez 1000 jours parfaits consécutifs.")
    }

    private fun getStreakTexts(habitName: String, target: Int, lang: String): Pair<String, String> = when (target) {
        7 -> tr(lang, "$habitName: Impuls", "$habitName: იმპულსი", "$habitName：初始脉冲", "$habitName: Impulse", "$habitName : Impulsion") to
                tr(lang, "7 Tage Serie erreicht!", "7 დღის სერია მიღწეულია!", "达成 7 天连续！", "Reached a 7-day streak!", "Série de 7 jours atteinte !")
        14 -> tr(lang, "$habitName: Welle", "$habitName: ტალღა", "$habitName：稳固波动", "$habitName: Wave", "$habitName : Vague") to
                tr(lang, "14 Tage Serie erreicht!", "14 დღის სერია მიღწეულია!", "达成 14 天连续！", "Reached a 14-day streak!", "Série de 14 jours atteinte !")
        30 -> tr(lang, "$habitName: Resonanz", "$habitName: რეზონანსი", "$habitName：深度共鸣", "$habitName: Resonance", "$habitName : Résonance") to
                tr(lang, "30 Tage Serie erreicht!", "30 დღის სერია მიღწეულია!", "达成 30 天连续！", "Reached a 30-day streak!", "Série de 30 jours atteinte !")
        100 -> tr(lang, "$habitName: Harmonie", "$habitName: ჰარმონია", "$habitName：纯净谐波", "$habitName: Harmony", "$habitName : Harmonie") to
                tr(lang, "100 Tage Serie erreicht!", "100 დღის სერია მიღწეულია!", "达成 100 天连续！", "Reached a 100-day streak!", "Série de 100 jours atteinte !")
        else -> tr(lang, "$habitName: Zenit", "$habitName: ზენიტი", "$habitName：巅峰极点", "$habitName: Zenith", "$habitName : Zénith") to
                tr(lang, "365 Tage Serie erreicht!", "365 დღის სერია მიღწეულია!", "达成 365 天连续！", "Reached a 365-day streak!", "Série de 365 jours atteinte !")
    }
}
