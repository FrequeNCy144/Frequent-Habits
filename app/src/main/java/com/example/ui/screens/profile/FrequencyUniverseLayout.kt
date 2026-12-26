package com.example.ui.screens.profile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.example.tr
import com.example.ui.HabitIconMapping
import kotlin.math.PI

internal fun resolveTargetGalaxyId(achievement: FrequencyAchievement): String {
    val hId = achievement.habitId
    return if (hId != null && (achievement.category == FrequencyCategory.STREAKS || achievement.category == FrequencyCategory.CUSTOM)) {
        "HABIT_$hId"
    } else if (achievement.category == FrequencyCategory.CUSTOM) {
        "SYS_SIGNALS"
    } else {
        "SYS_${achievement.category.name}"
    }
}

internal fun buildGalaxyClusters(
    allAchievements: List<FrequencyAchievement>,
    stats: FrequencyRingsStats,
    language: String,
    isLightSurface: Boolean
): List<GalaxyClusterData> {
    val impulseColor = if (isLightSurface) Color(0xFFD97706) else Color(0xFFF59E0B)
    val perfectColor = if (isLightSurface) Color(0xFF9333EA) else Color(0xFFA855F7)
    val totalColor = if (isLightSurface) Color(0xFF4F46E5) else Color(0xFF6366F1)
    val streakColor = if (isLightSurface) Color(0xFF0284C7) else Color(0xFF38BDF8)

    val orphanCustomNodes = allAchievements.filter { it.category == FrequencyCategory.CUSTOM && it.habitId == null }
    val signalNodes = allAchievements.filter { it.category == FrequencyCategory.SIGNALS } + orphanCustomNodes
    val perfectNodes = allAchievements.filter { it.category == FrequencyCategory.PERFECT_DAYS }
    val completionNodes = allAchievements.filter { it.category == FrequencyCategory.COMPLETIONS }

    val result = mutableListOf<GalaxyClusterData>()

    // 1. INNER SYSTEM CORE (orbitTier = 0): Global System Achievements
    result.add(
        GalaxyClusterData(
            id = "SYS_SIGNALS",
            category = FrequencyCategory.SIGNALS,
            label = tr(language, "Impulse", "იმპულსები", "脉冲", "Impulses", "Impulsions"),
            unlockedCount = signalNodes.count { it.isUnlocked },
            totalCount = signalNodes.size,
            accentColor = impulseColor,
            orbitIndex = 0,
            orbitTier = 0,
            isHabitGalaxy = false,
            nodes = signalNodes
        )
    )
    result.add(
        GalaxyClusterData(
            id = "SYS_PERFECT_DAYS",
            category = FrequencyCategory.PERFECT_DAYS,
            label = tr(language, "Perfekt", "სრულყოფილი", "完美日", "Perfect", "Parfait"),
            unlockedCount = stats.perfectDaysUnlocked,
            totalCount = stats.perfectDaysPossible,
            accentColor = perfectColor,
            orbitIndex = 1,
            orbitTier = 0,
            isHabitGalaxy = false,
            nodes = perfectNodes
        )
    )
    result.add(
        GalaxyClusterData(
            id = "SYS_COMPLETIONS",
            category = FrequencyCategory.COMPLETIONS,
            label = tr(language, "Abschlüsse", "შესრულ.", "打卡", "Completions", "Réussites"),
            unlockedCount = stats.completionsUnlocked,
            totalCount = stats.completionsPossible,
            accentColor = totalColor,
            orbitIndex = 2,
            orbitTier = 0,
            isHabitGalaxy = false,
            nodes = completionNodes
        )
    )

    // 2. OUTER HABIT ARCHIPELAGO (orbitTier = 1+): One dedicated Mini-System per Habit
    val habitNodesMap = linkedMapOf<Int, MutableList<FrequencyAchievement>>()
    allAchievements.forEach { ach ->
        val hId = ach.habitId
        if (hId != null && (ach.category == FrequencyCategory.STREAKS || ach.category == FrequencyCategory.CUSTOM)) {
            habitNodesMap.getOrPut(hId) { mutableListOf() }.add(ach)
        }
    }

    var habitOrder = 0
    habitNodesMap.forEach { (hId, hNodes) ->
        val habitName = hNodes.firstNotNullOfOrNull { it.habitName?.takeIf { n -> n.isNotBlank() } }
            ?: tr(language, "Gewohnheit", "ჩვევა", "习惯", "Habit", "Habitude")
        val habitColor = hNodes.firstNotNullOfOrNull { ach ->
            ach.habitColor?.takeIf { it.isNotBlank() }?.let { HabitIconMapping.getColor(it) }
        } ?: streakColor
        val tier = if (habitOrder < 12) 1 else 2

        result.add(
            GalaxyClusterData(
                id = "HABIT_$hId",
                category = FrequencyCategory.STREAKS,
                label = habitName,
                unlockedCount = hNodes.count { it.isUnlocked },
                totalCount = hNodes.size,
                accentColor = habitColor,
                orbitIndex = 3 + habitOrder,
                orbitTier = tier,
                isHabitGalaxy = true,
                habitId = hId,
                nodes = hNodes
            )
        )
        habitOrder++
    }

    return result
}

internal fun buildUniverseBlueprint(
    canvasSize: IntSize,
    density: Float,
    clusters: List<GalaxyClusterData>
): UniverseBlueprint? {
    if (canvasSize.width <= 0 || canvasSize.height <= 0 || clusters.isEmpty()) return null
    val w = canvasSize.width.toFloat()
    val h = canvasSize.height.toFloat()
    val center = Offset(w / 2f, h / 2f)
    val minDim = minOf(w, h)

    val systemClusters = clusters.filter { !it.isHabitGalaxy }
    val tier1Habits = clusters.filter { it.isHabitGalaxy && it.orbitTier == 1 }
    val tier2Habits = clusters.filter { it.isHabitGalaxy && it.orbitTier >= 2 }

    // Inner System Core: symmetric spacing so all 3 global galaxies sit cleanly around the Central Sun
    val innerOrbitR = maxOf(136f * density, minDim * 0.35f)
    val innerAngles = when (systemClusters.size) {
        3 -> listOf(-90.0, 30.0, 150.0)
        else -> systemClusters.indices.map { -90.0 + (360.0 * it / systemClusters.size.coerceAtLeast(1)) }
    }

    val galaxyTemplates = mutableListOf<GalaxyTemplate>()

    systemClusters.forEachIndexed { idx, cluster ->
        val angleRad = Math.toRadians(innerAngles[idx])
        val coreR = 17.5f * density
        val template = when (cluster.category) {
            FrequencyCategory.PERFECT_DAYS, FrequencyCategory.COMPLETIONS -> buildChainGalaxyTemplate(
                cluster = cluster,
                galaxyIdx = galaxyTemplates.size,
                orbitR = innerOrbitR,
                orbitAngleRad = angleRad,
                coreRadiusPx = coreR,
                density = density
            )
            else -> buildRingGalaxyTemplate(
                cluster = cluster,
                galaxyIdx = galaxyTemplates.size,
                orbitR = innerOrbitR,
                orbitAngleRad = angleRad,
                coreRadiusPx = coreR,
                density = density
            )
        }
        galaxyTemplates.add(template)
    }

    // Outer Habit Archipelago Ring 1: guaranteed clearance outside Inner System moons + generous chord per habit
    val minOuterBaseR = maxOf(innerOrbitR + 205f * density, minDim * 0.88f)
    val chordPerHabit = 205f * density
    val ring1OrbitR = if (tier1Habits.isNotEmpty()) {
        maxOf(minOuterBaseR, (tier1Habits.size * chordPerHabit) / (2.0 * PI).toFloat())
    } else minOuterBaseR

    tier1Habits.forEachIndexed { idx, cluster ->
        val angleRad = -PI / 2.0 + (2.0 * PI * idx / tier1Habits.size.coerceAtLeast(1)) + 0.22
        galaxyTemplates.add(
            buildHabitMiniSystemTemplate(
                cluster = cluster,
                galaxyIdx = galaxyTemplates.size,
                orbitR = ring1OrbitR,
                orbitAngleRad = angleRad,
                coreRadiusPx = 15.5f * density,
                density = density
            )
        )
    }

    // Extended Archipelago Ring 2 when user tracks > 12 habits
    if (tier2Habits.isNotEmpty()) {
        val ring2OrbitR = maxOf(
            ring1OrbitR + 220f * density,
            (tier2Habits.size * chordPerHabit) / (2.0 * PI).toFloat()
        )
        tier2Habits.forEachIndexed { idx, cluster ->
            val angleRad = -PI / 2.0 + (2.0 * PI * idx / tier2Habits.size.coerceAtLeast(1)) + 0.45
            galaxyTemplates.add(
                buildHabitMiniSystemTemplate(
                    cluster = cluster,
                    galaxyIdx = galaxyTemplates.size,
                    orbitR = ring2OrbitR,
                    orbitAngleRad = angleRad,
                    coreRadiusPx = 15.5f * density,
                    density = density
                )
            )
        }
    }

    return UniverseBlueprint(
        universeCenter = center,
        canvasSize = canvasSize,
        galaxies = galaxyTemplates
    )
}

private fun buildHabitMiniSystemTemplate(
    cluster: GalaxyClusterData,
    galaxyIdx: Int,
    orbitR: Float,
    orbitAngleRad: Double,
    coreRadiusPx: Float,
    density: Float
): GalaxyTemplate {
    val streakNodes = cluster.nodes
        .filter { it.category == FrequencyCategory.STREAKS }
        .sortedBy { it.targetValue }
    val customNodes = cluster.nodes.filter { it.category == FrequencyCategory.CUSTOM }

    val moons = mutableListOf<MoonTemplate>()
    val subRadii = mutableListOf<Float>()

    // Ascending progression arc (7d -> 14d -> 30d -> 100d -> 365d)
    val streakStartR = 32f * density
    val streakStepR = 9.5f * density
    var prevLocalIdx = -1
    var foundNextStreak = false

    streakNodes.forEachIndexed { idx, ach ->
        val r = streakStartR + idx * streakStepR
        subRadii.add(r)
        val angle = -PI * 0.72 + idx * (1.36 * PI / streakNodes.size.coerceAtLeast(1).toDouble())
        val isNext = !ach.isUnlocked && !foundNextStreak
        if (isNext) foundNextStreak = true

        val badge = if (isNext && ach.currentValue > 0) {
            "${ach.currentValue}/${ach.targetValue}d"
        } else {
            "${ach.targetValue}d"
        }

        val localIdx = moons.size
        moons.add(
            MoonTemplate(
                achievement = ach,
                galaxyIndex = galaxyIdx,
                subRingIndex = idx,
                subOrbitRadiusPx = r,
                baseAngleRad = angle,
                angularSpeedFactor = 0.28,
                parentMoonLocalIndex = prevLocalIdx,
                isNextMilestone = isNext,
                galaxyColor = cluster.accentColor,
                nodeColor = cluster.accentColor,
                shortBadgeLabel = badge
            )
        )
        prevLocalIdx = localIdx
    }

    // Personal Goals & Milestone Rewards attached to this habit orbit cleanly on the outer reward arc
    if (customNodes.isNotEmpty()) {
        val rewardR = (streakStartR + (streakNodes.size.coerceAtLeast(3)) * streakStepR + 10f * density)
        subRadii.add(rewardR)
        val rewardBaseAngle = PI * 0.48
        val span = if (customNodes.size == 1) 0.0 else minOf(0.85 * PI, customNodes.size * 0.42)
        customNodes.forEachIndexed { cIdx, ach ->
            val offsetAngle = if (customNodes.size == 1) 0.0 else (-span / 2.0 + span * cIdx / (customNodes.size - 1))
            val rewardColor = if (ach.isUnlocked) Color(0xFFF59E0B) else Color(0xFF10B981)
            moons.add(
                MoonTemplate(
                    achievement = ach,
                    galaxyIndex = galaxyIdx,
                    subRingIndex = streakNodes.size + cIdx,
                    subOrbitRadiusPx = rewardR,
                    baseAngleRad = rewardBaseAngle + offsetAngle,
                    angularSpeedFactor = -0.22,
                    parentMoonLocalIndex = -1,
                    isNextMilestone = !ach.isUnlocked && ach.currentValue > 0,
                    galaxyColor = cluster.accentColor,
                    nodeColor = rewardColor,
                    shortBadgeLabel = ach.title
                )
            )
        }
    }

    val outerR = subRadii.maxOrNull() ?: (coreRadiusPx * 2.4f)
    return GalaxyTemplate(
        data = cluster,
        orbitRadius = orbitR,
        baseOrbitAngleRad = orbitAngleRad,
        coreRadiusPx = coreRadiusPx,
        subRingRadiiPx = listOfNotNull(subRadii.minOrNull(), outerR).distinct(),
        outerMoonRadiusPx = outerR,
        moons = moons,
        branches = emptyList()
    )
}

private fun buildChainGalaxyTemplate(
    cluster: GalaxyClusterData,
    galaxyIdx: Int,
    orbitR: Float,
    orbitAngleRad: Double,
    coreRadiusPx: Float,
    density: Float
): GalaxyTemplate {
    val sortedNodes = cluster.nodes.sortedBy { it.targetValue }
    val moons = mutableListOf<MoonTemplate>()
    val count = sortedNodes.size.coerceAtLeast(1)
    val startR = 36f * density
    val stepR = 9.5f * density
    val usedRadii = mutableListOf<Float>()

    var prevLocalIdx = -1
    var foundNext = false
    sortedNodes.forEachIndexed { idx, ach ->
        val r = startR + idx * stepR
        usedRadii.add(r)
        val angle = -PI / 2.0 + (2.0 * PI * idx / count) * 0.84 + galaxyIdx * 0.4
        val isNext = !ach.isUnlocked && !foundNext
        if (isNext) foundNext = true

        val localIdx = moons.size
        moons.add(
            MoonTemplate(
                achievement = ach,
                galaxyIndex = galaxyIdx,
                subRingIndex = idx,
                subOrbitRadiusPx = r,
                baseAngleRad = angle,
                angularSpeedFactor = 0.45,
                parentMoonLocalIndex = prevLocalIdx,
                isNextMilestone = isNext,
                galaxyColor = cluster.accentColor,
                nodeColor = cluster.accentColor,
                shortBadgeLabel = if (isNext && ach.currentValue > 0) {
                    "${ach.currentValue}/${ach.targetValue}"
                } else {
                    ach.targetValue.toString()
                }
            )
        )
        prevLocalIdx = localIdx
    }

    return GalaxyTemplate(
        data = cluster,
        orbitRadius = orbitR,
        baseOrbitAngleRad = orbitAngleRad,
        coreRadiusPx = coreRadiusPx,
        subRingRadiiPx = listOf(startR, usedRadii.lastOrNull() ?: startR),
        outerMoonRadiusPx = usedRadii.lastOrNull() ?: (coreRadiusPx * 2.2f),
        moons = moons,
        branches = emptyList()
    )
}

private fun buildRingGalaxyTemplate(
    cluster: GalaxyClusterData,
    galaxyIdx: Int,
    orbitR: Float,
    orbitAngleRad: Double,
    coreRadiusPx: Float,
    density: Float
): GalaxyTemplate {
    val moonNodes = cluster.nodes
    val ringCapacities = listOf(7, 13, 18)
    val ringBaseRadii = listOf(38f * density, 60f * density, 82f * density)

    val subRingRadii = mutableListOf<Float>()
    val moons = mutableListOf<MoonTemplate>()
    var cursor = 0
    var subRingIdx = 0
    while (cursor < moonNodes.size && subRingIdx < ringCapacities.size) {
        val cap = ringCapacities[subRingIdx]
        val remaining = moonNodes.size - cursor
        val sliceCount = if (subRingIdx == ringCapacities.lastIndex) remaining else minOf(cap, remaining)
        val subRadius = ringBaseRadii[subRingIdx]
        subRingRadii.add(subRadius)

        val subPhase = -PI / 2.0 + subRingIdx * 0.55 + galaxyIdx * 0.35
        val speedFactor = (0.85 - subRingIdx * 0.22) * (if (subRingIdx % 2 == 0) 1.0 else -0.75)

        for (i in 0 until sliceCount) {
            val ach = moonNodes[cursor + i]
            val mAngle = subPhase + (2.0 * PI * i / sliceCount)
            val resolvedHabitColor = ach.habitColor?.takeIf { it.isNotBlank() }?.let { HabitIconMapping.getColor(it) }
            val moonColor = resolvedHabitColor ?: cluster.accentColor
            moons.add(
                MoonTemplate(
                    achievement = ach,
                    galaxyIndex = galaxyIdx,
                    subRingIndex = subRingIdx,
                    subOrbitRadiusPx = subRadius,
                    baseAngleRad = mAngle,
                    angularSpeedFactor = speedFactor,
                    parentMoonLocalIndex = -1,
                    isNextMilestone = !ach.isUnlocked && ach.currentValue > 0,
                    galaxyColor = cluster.accentColor,
                    nodeColor = moonColor,
                    shortBadgeLabel = if (!ach.isUnlocked && ach.isSecret) "???" else ach.title
                )
            )
        }
        cursor += sliceCount
        subRingIdx++
    }

    return GalaxyTemplate(
        data = cluster,
        orbitRadius = orbitR,
        baseOrbitAngleRad = orbitAngleRad,
        coreRadiusPx = coreRadiusPx,
        subRingRadiiPx = subRingRadii,
        outerMoonRadiusPx = subRingRadii.lastOrNull() ?: (coreRadiusPx * 2.2f),
        moons = moons,
        branches = emptyList()
    )
}
