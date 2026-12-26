package com.example.data

object AchievementEvaluator {
    fun calculateUnlockedAchievementsList(
        stats: com.example.data.ProfileStats,
        lang: String,
        rewards: List<MilestoneReward> = emptyList()
    ): List<com.example.data.UnlockedAchievementInfo> {
        val list = mutableListOf<com.example.data.UnlockedAchievementInfo>()

        // Helper to find reward text
        fun getRewardText(trophyId: String, habitId: Int? = null): String? {
            return rewards.find { it.conditionType == "TROPHY_COUPLED" && it.trophyId == trophyId && (habitId == null || it.habitId == habitId) }?.rewardText
        }

        // Global Completions
        val totalGlobalCompletions = stats.totalGlobalCompletions
        if (totalGlobalCompletions >= 10) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "COMP_10",
                type = "COMPLETIONS",
                tier = "COMP_10",
                title = com.example.tr(lang, "Erster Schritt", "პირველი ნაბიჯი", "第一步", "First Step", "Premier pas"),
                description = com.example.tr(lang, "Trage insgesamt 10 Erledigungen ein.", "ჩაწერეთ სულ 10 შესრულება.", "记录累计 10 次完成。", "Log a total of 10 completions across all habits.", "Enregistrez un total de 10 réussites.")
            ))
        }
        if (totalGlobalCompletions >= 50) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "COMP_50",
                type = "COMPLETIONS",
                tier = "COMP_50",
                title = com.example.tr(lang, "Gewohnheits-Routine", "ჩვევის რუტინა", "习惯养成", "Habit Routine", "Routine d'habitude"),
                description = com.example.tr(lang, "Trage insgesamt 50 Erledigungen ein.", "ჩაწერეთ სულ 50 შესრულება.", "记录累计 50 次完成。", "Log a total of 50 completions across all habits.", "Enregistrez un total de 50 réussites.")
            ))
        }
        if (totalGlobalCompletions >= 200) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "COMP_200",
                type = "COMPLETIONS",
                tier = "COMP_200",
                title = com.example.tr(lang, "Eiserner Wille", "რკინის ნებისყოფა", "钢铁意志", "Iron Will", "Volonté de fer"),
                description = com.example.tr(lang, "Trage insgesamt 200 Erledigungen ein.", "ჩაწერეთ სულ 200 შესრულება.", "记录累计 200 次完成。", "Log a total of 200 completions across all habits.", "Enregistrez un total de 200 réussites.")
            ))
        }
        if (totalGlobalCompletions >= 500) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "COMP_500",
                type = "COMPLETIONS",
                tier = "COMP_500",
                title = com.example.tr(lang, "Lebensstil-Transformation", "ცხოვრების ტრანსფორმაცია", "生活蜕变", "Lifestyle Transformation", "Transformation de vie"),
                description = com.example.tr(lang, "Trage insgesamt 500 Erledigungen ein.", "ჩაწერეთ სულ 500 შესრულება.", "记录累计 500 次完成。", "Log a total of 500 completions across all habits.", "Enregistrez un total de 500 réussites.")
            ))
        }
        if (totalGlobalCompletions >= 1000) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "COMP_1000",
                type = "COMPLETIONS",
                tier = "COMP_1000",
                title = com.example.tr(lang, "Meister der Beständigkeit", "მიმდევრულობის ოსტატი", "坚持大师", "Master of Consistency", "Maître de la constance"),
                description = com.example.tr(lang, "Trage insgesamt 1000 Erledigungen ein.", "ჩაწერეთ სულ 1000 შესრულება.", "记录累计 1000 次完成。", "Log a total of 1000 completions across all habits.", "Enregistrez un total de 1000 réussites.")
            ))
        }

        // Perfect Days
        val perfectDaysStreak = stats.perfectDaysStreak
        if (perfectDaysStreak >= 7) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "PERF_7",
                type = "PERFECT_DAYS",
                tier = "PERF_7",
                title = com.example.tr(lang, "Perfekte Woche", "სრულყოფილი კვირა", "完美周", "Perfect Week", "Semaine parfaite"),
                description = com.example.tr(lang, "Erreiche eine Serie von 7 perfekten Tagen am Stück.", "მიაღწიეთ 7 სრულყოფილი დღის სერიას.", "连续达成 7 个完美天。", "Achieve a streak of 7 consecutive perfect days.", "Atteignez 7 jours parfaits consécutifs.")
            ))
        }
        if (perfectDaysStreak >= 30) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "PERF_30",
                type = "PERFECT_DAYS",
                tier = "PERF_30",
                title = com.example.tr(lang, "Perfekter Monat", "სრულყოფილი თვე", "完美月", "Perfect Month", "Mois parfait"),
                description = com.example.tr(lang, "Erreiche eine Serie von 30 perfekten Tagen am Stück.", "მიაღწიეთ 30 სრულყოფილი დღის სერიას.", "连续达成 30 个完美天。", "Achieve a streak of 30 consecutive perfect days.", "Atteignez 30 jours parfaits consécutifs.")
            ))
        }
        if (perfectDaysStreak >= 100) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "PERF_100",
                type = "PERFECT_DAYS",
                tier = "PERF_100",
                title = com.example.tr(lang, "100 perfekte Tage", "100 სრულყოფილი დღე", "100完美天", "100 Perfect Days", "100 jours parfaits"),
                description = com.example.tr(lang, "Erreiche eine Serie von 100 perfekten Tagen am Stück.", "მიაღწიეთ 100 სრულყოფილი დღის სერიას.", "连续达成 100 个完美天。", "Achieve a streak of 100 consecutive perfect days.", "Atteignez 100 jours parfaits consécutifs.")
            ))
        }
        if (perfectDaysStreak >= 365) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "PERF_365",
                type = "PERFECT_DAYS",
                tier = "PERF_365",
                title = com.example.tr(lang, "Perfektes Jahr", "იდეალური წელი", "完美年", "Perfect Year", "Année parfaite"),
                description = com.example.tr(lang, "Erreiche eine Serie von 365 perfekten Tagen am Stück.", "მიაღწიეთ 365 სრულყოფილი დღის სერიას.", "连续达成 365 个完美天。", "Achieve a streak of 365 consecutive perfect days.", "Atteignez 365 jours parfaits consécutifs.")
            ))
        }
        if (perfectDaysStreak >= 1000) {
            list.add(com.example.data.UnlockedAchievementInfo(
                id = "PERF_1000",
                type = "PERFECT_DAYS",
                tier = "PERF_1000",
                title = com.example.tr(lang, "Perfektion", "სრულყოფილება", "完美极致", "Perfection", "Perfection"),
                description = com.example.tr(lang, "Erreiche eine Serie von 1000 perfekten Tagen am Stück.", "მიაღწიეთ 1000 სრულყოფილი დღის სერიას.", "连续达成 1000 个完美天。", "Achieve a streak of 1000 consecutive perfect days.", "Atteignez 1000 jours parfaits consécutifs.")
            ))
        }

        // Individual Habit Streaks
        stats.habitStreaks.forEach { streakInfo ->
            val habit = streakInfo.habit
            val streak = streakInfo.longestStreak
            if (streak >= 7) {
                list.add(com.example.data.UnlockedAchievementInfo(
                    id = "STREAK_${habit.id}_7",
                    type = "STREAK",
                    tier = "WOOD",
                    title = com.example.tr(lang, "${habit.name}: Holz-Streak", "${habit.name}: ხის სერია", "${habit.name}：木质连续", "${habit.name}: Wood Streak", "${habit.name} : Série Bois"),
                    description = com.example.tr(lang, "7 Tage Serie erreicht!", "7 დღის სერია მიღწეულია!", "达成 7 天连续！", "Reached a 7-day streak!", "Série de 7 jours atteinte !"),
                    habitName = habit.name,
                    habitColor = habit.color,
                    habitIcon = habit.icon
                ))
            }
            if (streak >= 14) {
                list.add(com.example.data.UnlockedAchievementInfo(
                    id = "STREAK_${habit.id}_14",
                    type = "STREAK",
                    tier = "BRONZE",
                    title = com.example.tr(lang, "${habit.name}: Bronze-Streak", "${habit.name}: ბრინჯაოს სერია", "${habit.name}：青铜连续", "${habit.name}: Bronze Streak", "${habit.name} : Série Bronze"),
                    description = com.example.tr(lang, "14 Tage Serie erreicht!", "14 დღის სერია მიღწეულია!", "达成 14 天连续！", "Reached a 14-day streak!", "Série de 14 jours atteinte !"),
                    habitName = habit.name,
                    habitColor = habit.color,
                    habitIcon = habit.icon
                ))
            }
            if (streak >= 30) {
                list.add(com.example.data.UnlockedAchievementInfo(
                    id = "STREAK_${habit.id}_30",
                    type = "STREAK",
                    tier = "SILVER",
                    title = com.example.tr(lang, "${habit.name}: Silber-Streak", "${habit.name}: ვერცხლის სერია", "${habit.name}：白银连续", "${habit.name}: Silver Streak", "${habit.name} : Série Argent"),
                    description = com.example.tr(lang, "30 Tage Serie erreicht!", "30 დღის სერია მიღწეულია!", "达成 30 天连续！", "Reached a 30-day streak!", "Série de 30 jours atteinte !"),
                    habitName = habit.name,
                    habitColor = habit.color,
                    habitIcon = habit.icon
                ))
            }
            if (streak >= 100) {
                list.add(com.example.data.UnlockedAchievementInfo(
                    id = "STREAK_${habit.id}_100",
                    type = "STREAK",
                    tier = "GOLD",
                    title = com.example.tr(lang, "${habit.name}: Gold-Streak", "${habit.name}: ოქროს სერია", "${habit.name}：黄金连续", "${habit.name}: Gold Streak", "${habit.name} : Série Or"),
                    description = com.example.tr(lang, "100 Tage Serie erreicht!", "100 დღის სერია მიღწეულია!", "达成 100 天连续！", "Reached a 100-day streak!", "Série de 100 jours atteinte !"),
                    habitName = habit.name,
                    habitColor = habit.color,
                    habitIcon = habit.icon
                ))
            }
            if (streak >= 365) {
                list.add(com.example.data.UnlockedAchievementInfo(
                    id = "STREAK_${habit.id}_365",
                    type = "STREAK",
                    tier = "DIAMOND",
                    title = com.example.tr(lang, "${habit.name}: Diamant-Streak", "${habit.name}: ბრილიანტის სერია", "${habit.name}：钻石连续", "${habit.name}: Diamond Streak", "${habit.name} : Série Diamant"),
                    description = com.example.tr(lang, "365 Tage Serie erreicht!", "365 დღის სერია მიღწეულია!", "达成 365 天连续！", "Reached a 365-day streak!", "Série de 365 jours atteinte !"),
                    habitName = habit.name,
                    habitColor = habit.color,
                    habitIcon = habit.icon
                ))
            }
        }

        // Apply reward text and milestoneRewardId to standard achievements
        val finalList = list.map { ach ->
            val habitId = if (ach.id.startsWith("STREAK_")) ach.id.split("_")[1].toIntOrNull() else null
            val matchingReward = rewards.find { it.conditionType == "TROPHY_COUPLED" && it.trophyId == ach.tier && (habitId == null || it.habitId == habitId) }
            ach.copy(
                rewardText = matchingReward?.rewardText,
                rewardDescription = matchingReward?.description,
                milestoneRewardId = matchingReward?.id
            )
        }.toMutableList()

        // Add custom milestone rewards as virtual achievements
        val customMilestones = rewards.filter { it.conditionType == "STREAK" || it.conditionType == "COMPLETIONS" || it.conditionType == "GOAL_COMPLETE" }
        customMilestones.forEach { reward ->
            val habitStat = stats.habitStreaks.find { it.habit.id == reward.habitId }
            if (habitStat != null) {
                val isReached = when (reward.conditionType) {
                    "STREAK" -> habitStat.longestStreak >= reward.conditionValue
                    "COMPLETIONS" -> habitStat.totalCompletions >= reward.conditionValue
                    "GOAL_COMPLETE" -> habitStat.habit.isCompletedGoal || reward.unlockedAt > 0L
                    else -> false
                }
                
                if (isReached) {
                    finalList.add(com.example.data.UnlockedAchievementInfo(
                        id = "CUSTOM_${reward.id}",
                        type = "CUSTOM_MILESTONE",
                        tier = "CUSTOM",
                        title = com.example.tr(lang, "${habitStat.habit.name}: Meilenstein erreicht", "${habitStat.habit.name}: ეტაპი მიღწეულია", "${habitStat.habit.name}：达成里程碑", "${habitStat.habit.name}: Milestone Reached", "${habitStat.habit.name} : Palier atteint"),
                        description = com.example.tr(lang, "Belohnung freigeschaltet!", "ჯილდო განბლოკილია!", "奖励已解锁！", "Reward unlocked!", "Récompense débloquée !"),
                        habitName = habitStat.habit.name,
                        habitColor = habitStat.habit.color,
                        habitIcon = habitStat.habit.icon,
                        rewardText = reward.rewardText,
                        rewardDescription = reward.description,
                        milestoneRewardId = reward.id
                    ))
                }
            }
        }

        return finalList
    }
}
