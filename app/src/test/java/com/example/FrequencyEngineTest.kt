package com.example

import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.MilestoneReward
import com.example.data.PerfectDaysStats
import com.example.data.ProfileHabitStreak
import com.example.data.ProfileStats
import com.example.ui.screens.profile.FrequencyCategory
import com.example.ui.screens.profile.FrequencyEngine
import com.example.ui.screens.profile.FrequencyRarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FrequencyEngineTest {

    @Test
    fun testCompletionsTiersAndComingUp() {
        val habit = Habit(
            id = 1,
            name = "Meditation",
            frequency = "DAILY",
            color = "HabitBlue",
            icon = "meditation",
            targetValue = 1f
        )
        val logs = listOf(
            HabitLog(id = 1, habitId = 1, date = "2026-11-01", value = 1f, timestamp = 1730450000000L),
            HabitLog(id = 2, habitId = 1, date = "2026-11-02", value = 1f, timestamp = 1730536400000L),
            HabitLog(id = 3, habitId = 1, date = "2026-11-03", value = 1f, timestamp = 1730622800000L),
            HabitLog(id = 4, habitId = 1, date = "2026-11-04", value = 1f, timestamp = 1730709200000L),
            HabitLog(id = 5, habitId = 1, date = "2026-11-05", value = 1f, timestamp = 1730795600000L),
            HabitLog(id = 6, habitId = 1, date = "2026-11-06", value = 1f, timestamp = 1730882000000L),
            HabitLog(id = 7, habitId = 1, date = "2026-11-07", value = 1f, timestamp = 1730968400000L),
            HabitLog(id = 8, habitId = 1, date = "2026-11-08", value = 1f, timestamp = 1731054800000L),
            HabitLog(id = 9, habitId = 1, date = "2026-11-09", value = 1f, timestamp = 1731141200000L),
            HabitLog(id = 10, habitId = 1, date = "2026-11-10", value = 1f, timestamp = 1731227600000L)
        )
        val profileStats = ProfileStats(
            totalGlobalCompletions = 10,
            totalUnlockedCount = 1,
            totalPossibleCount = 10,
            habitStreaks = listOf(ProfileHabitStreak(habit = habit, longestStreak = 10, totalCompletions = 10))
        )
        val perfectDaysStats = PerfectDaysStats(
            perfectDaysStreak = 5,
            currentStreak = 5
        )

        val result = FrequencyEngine.evaluate(
            habits = listOf(habit),
            logs = logs,
            profileStats = profileStats,
            perfectDaysStats = perfectDaysStats,
            milestoneRewards = emptyList(),
            language = "de",
            todayDateString = "2026-11-10"
        )

        // Tier COMP_10 should be unlocked
        val comp10 = result.allAchievements.find { it.id == "COMP_10" }
        assertNotNull(comp10)
        assertTrue(comp10!!.isUnlocked)
        assertEquals(FrequencyRarity.COMMON, comp10.rarity)
        assertEquals(FrequencyCategory.COMPLETIONS, comp10.category)

        // COMP_50 should be locked
        val comp50 = result.allAchievements.find { it.id == "COMP_50" }
        assertNotNull(comp50)
        assertFalse(comp50!!.isUnlocked)

        // Check timeline has at least 1 item
        assertTrue(result.unlockedTimeline.isNotEmpty())
        assertEquals(result.ringsStats.totalUnlocked, result.unlockedTimeline.size)
    }

    @Test
    fun testCustomMilestoneRewardIntegration() {
        val habit = Habit(
            id = 10,
            name = "Reading",
            frequency = "DAILY",
            color = "HabitViolet",
            icon = "book",
            targetValue = 1f
        )
        val reward = MilestoneReward(
            id = 99,
            habitId = 10,
            rewardText = "Neues Buch kaufen",
            conditionType = "COMPLETIONS",
            conditionValue = 30,
            trophyId = "",
            unlockedAt = 1731227600000L,
            isRedeemed = false
        )

        val profileStats = ProfileStats(
            totalGlobalCompletions = 45,
            totalUnlockedCount = 2,
            totalPossibleCount = 20,
            habitStreaks = listOf(ProfileHabitStreak(habit = habit, longestStreak = 30, totalCompletions = 30))
        )
        val perfectDaysStats = PerfectDaysStats(perfectDaysStreak = 0, currentStreak = 0)

        val result = FrequencyEngine.evaluate(
            habits = listOf(habit),
            logs = emptyList(),
            profileStats = profileStats,
            perfectDaysStats = perfectDaysStats,
            milestoneRewards = listOf(reward),
            language = "de",
            todayDateString = "2026-11-10"
        )

        val customAchievement = result.allAchievements.find { it.id == "CUSTOM_99" }
        assertNotNull(customAchievement)
        assertTrue(customAchievement!!.isUnlocked)
        assertEquals(FrequencyRarity.CUSTOM, customAchievement.rarity)
        assertEquals(FrequencyCategory.CUSTOM, customAchievement.category)
        assertEquals("Neues Buch kaufen", customAchievement.title)

        // Should appear in timeline
        val timelineItem = result.unlockedTimeline.find { it.achievement.id == "CUSTOM_99" }
        assertNotNull(timelineItem)
        assertEquals(99, timelineItem!!.achievement.milestoneReward?.id)
        assertEquals(false, timelineItem.achievement.milestoneReward?.isRedeemed)
    }

    @Test
    fun testDualZoneHabitArchipelagoAndPersonalGoalEmbedding() {
        val habits = (1..8).map { idx ->
            Habit(
                id = idx,
                name = "Habit $idx",
                frequency = "DAILY",
                color = "HabitBlue",
                icon = "star",
                targetValue = 1f
            )
        }
        val streaks = habits.mapIndexed { i, h ->
            com.example.data.ProfileHabitStreak(habit = h, longestStreak = if (i == 0) 15 else 2, totalCompletions = 15)
        }
        val statsNoCustom = ProfileStats(
            totalGlobalCompletions = 25,
            totalUnlockedCount = 2,
            totalPossibleCount = 40,
            habitStreaks = streaks
        )
        val noCustomEval = FrequencyEngine.evaluate(
            habits = habits,
            logs = emptyList(),
            profileStats = statsNoCustom,
            perfectDaysStats = PerfectDaysStats(),
            milestoneRewards = emptyList(),
            language = "de",
            todayDateString = "2026-11-10"
        )
        val clustersWithoutCustom = com.example.ui.screens.profile.buildGalaxyClusters(
            allAchievements = noCustomEval.allAchievements,
            stats = noCustomEval.ringsStats,
            language = "de",
            isLightSurface = false
        )
        // 3 Inner System Galaxies (SIGNALS, PERFECT_DAYS, COMPLETIONS) + 8 Habit Mini-Galaxies
        assertEquals(11, clustersWithoutCustom.size)
        assertEquals(3, clustersWithoutCustom.count { !it.isHabitGalaxy && it.orbitTier == 0 })
        assertEquals(8, clustersWithoutCustom.count { it.isHabitGalaxy && it.habitId != null })

        val blueprint = com.example.ui.screens.profile.buildUniverseBlueprint(
            canvasSize = androidx.compose.ui.unit.IntSize(1080, 2200),
            density = 3f,
            clusters = clustersWithoutCustom
        )
        assertNotNull(blueprint)
        val habit1Galaxy = blueprint!!.galaxies.first { it.data.id == "HABIT_1" }
        assertEquals(5, habit1Galaxy.moons.size)
        assertTrue(habit1Galaxy.moons[0].achievement.isUnlocked)
        assertTrue(habit1Galaxy.moons[1].achievement.isUnlocked)
        assertFalse(habit1Galaxy.moons[2].achievement.isUnlocked)
        assertTrue(habit1Galaxy.moons[2].isNextMilestone)

        // Adding a personal milestone reward for Habit 1 embeds it right inside HABIT_1's mini-universe
        val reward = MilestoneReward(
            id = 5,
            habitId = 1,
            rewardText = "Konzert",
            conditionType = "STREAK",
            conditionValue = 30
        )
        val withCustomEval = FrequencyEngine.evaluate(
            habits = habits,
            logs = emptyList(),
            profileStats = statsNoCustom,
            perfectDaysStats = PerfectDaysStats(),
            milestoneRewards = listOf(reward),
            language = "de",
            todayDateString = "2026-11-10"
        )
        val clustersWithCustom = com.example.ui.screens.profile.buildGalaxyClusters(
            allAchievements = withCustomEval.allAchievements,
            stats = withCustomEval.ringsStats,
            language = "de",
            isLightSurface = false
        )
        assertEquals(11, clustersWithCustom.size)
        val habit1WithReward = clustersWithCustom.first { it.id == "HABIT_1" }
        assertEquals(6, habit1WithReward.nodes.size)
        assertTrue(habit1WithReward.nodes.any { it.id == "CUSTOM_5" && it.category == FrequencyCategory.CUSTOM })
    }

    @Test
    fun testDataSafeBackupUnlockWithFolderOrTimestamp() {
        assertFalse(
            com.example.data.BackupArchiveHelper.hasConfiguredOrCompletedBackup(
                backupFolderUri = "",
                lastBackupTime = null
            )
        )
        assertTrue(
            com.example.data.BackupArchiveHelper.hasConfiguredOrCompletedBackup(
                backupFolderUri = "content://com.android.externalstorage.documents/tree/primary%3ABackups",
                lastBackupTime = ""
            )
        )
        assertTrue(
            com.example.data.BackupArchiveHelper.hasConfiguredOrCompletedBackup(
                backupFolderUri = "",
                lastBackupTime = "2026-12-24 04:30"
            )
        )

        val lockedEval = FrequencyEngine.evaluate(
            habits = emptyList(),
            logs = emptyList(),
            profileStats = ProfileStats(),
            perfectDaysStats = PerfectDaysStats(),
            milestoneRewards = emptyList(),
            language = "de",
            todayDateString = "2026-12-24",
            hasBackup = false
        )
        assertFalse(lockedEval.allAchievements.first { it.id == "SIGNAL_BACKUP_SAFE" }.isUnlocked)

        val unlockedEval = FrequencyEngine.evaluate(
            habits = emptyList(),
            logs = emptyList(),
            profileStats = ProfileStats(),
            perfectDaysStats = PerfectDaysStats(),
            milestoneRewards = emptyList(),
            language = "de",
            todayDateString = "2026-12-24",
            hasBackup = true
        )
        assertTrue(unlockedEval.allAchievements.first { it.id == "SIGNAL_BACKUP_SAFE" }.isUnlocked)
    }
}
