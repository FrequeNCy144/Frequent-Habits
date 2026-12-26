package com.example.ui.screens.profile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import java.util.Random
import kotlin.math.cos
import kotlin.math.sin

internal data class GalaxyClusterData(
    val id: String,
    val category: FrequencyCategory,
    val label: String,
    val unlockedCount: Int,
    val totalCount: Int,
    val accentColor: Color,
    val orbitIndex: Int,
    val orbitTier: Int = 0, // 0 = Inner System Core, 1+ = Outer Habit Archipelago
    val isHabitGalaxy: Boolean = false,
    val habitId: Int? = null,
    val nodes: List<FrequencyAchievement>
)

internal data class MoonTemplate(
    val achievement: FrequencyAchievement,
    val galaxyIndex: Int,
    val subRingIndex: Int,
    val subOrbitRadiusPx: Float,
    val baseAngleRad: Double,
    val angularSpeedFactor: Double,
    val parentMoonLocalIndex: Int, // -1 means linked directly to Galaxy Core
    val isNextMilestone: Boolean,
    val galaxyColor: Color,
    val nodeColor: Color,
    val shortBadgeLabel: String
)

internal data class HabitBranchTemplate(
    val habitName: String,
    val color: Color,
    val tipMoonLocalIndex: Int,
    val longestStreak: Int = 0
)

internal data class GalaxyTemplate(
    val data: GalaxyClusterData,
    val orbitRadius: Float,
    val baseOrbitAngleRad: Double,
    val coreRadiusPx: Float,
    val subRingRadiiPx: List<Float>,
    val outerMoonRadiusPx: Float,
    val moons: List<MoonTemplate>,
    val branches: List<HabitBranchTemplate>
)

internal data class UniverseBlueprint(
    val universeCenter: Offset,
    val canvasSize: IntSize,
    val galaxies: List<GalaxyTemplate>
)

internal class LiveMoonNode(
    val template: MoonTemplate
) {
    var mx: Float = 0f
    var my: Float = 0f
    var angleRad: Double = template.baseAngleRad
}

internal class LiveGalaxyNode(
    val template: GalaxyTemplate,
    val moons: List<LiveMoonNode>
) {
    var cx: Float = 0f
    var cy: Float = 0f
    var orbitAngleRad: Double = template.baseOrbitAngleRad
}

internal class LiveUniverseBuffer(
    val blueprint: UniverseBlueprint
) {
    val universeCenter: Offset = blueprint.universeCenter
    val galaxies: List<LiveGalaxyNode> = blueprint.galaxies.map { gTemplate ->
        LiveGalaxyNode(
            template = gTemplate,
            moons = gTemplate.moons.map { LiveMoonNode(it) }
        )
    }
    val allMoons: List<LiveMoonNode> = galaxies.flatMap { it.moons }
    val moonByAchievementId: Map<String, LiveMoonNode> = allMoons.associateBy { it.template.achievement.id }

    private var lastMacroPhase = Float.NaN
    private var lastMoonPhase = Float.NaN

    init {
        updateInPlace(0f, 0f)
    }

    fun updateInPlace(macroOrbitPhaseRad: Float, moonOrbitPhaseRad: Float) {
        if (macroOrbitPhaseRad == lastMacroPhase && moonOrbitPhaseRad == lastMoonPhase) return
        lastMacroPhase = macroOrbitPhaseRad
        lastMoonPhase = moonOrbitPhaseRad

        for (gIdx in galaxies.indices) {
            val g = galaxies[gIdx]
            val gt = g.template
            val tierSpeedFactor = when (gt.data.orbitTier) {
                0 -> 1.0
                1 -> 0.55
                else -> 0.36
            }
            val gAngle = gt.baseOrbitAngleRad + macroOrbitPhaseRad.toDouble() * tierSpeedFactor
            val gx = universeCenter.x + (gt.orbitRadius * cos(gAngle)).toFloat()
            val gy = universeCenter.y + (gt.orbitRadius * sin(gAngle)).toFloat()
            g.cx = gx
            g.cy = gy
            g.orbitAngleRad = gAngle

            val moons = g.moons
            for (mIdx in moons.indices) {
                val m = moons[mIdx]
                val mt = m.template
                val mAngle = mt.baseAngleRad + moonOrbitPhaseRad.toDouble() * mt.angularSpeedFactor
                m.mx = gx + (mt.subOrbitRadiusPx * cos(mAngle)).toFloat()
                m.my = gy + (mt.subOrbitRadiusPx * sin(mAngle)).toFloat()
                m.angleRad = mAngle
            }
        }
    }
}

internal data class StarFieldParticle(
    val xNorm: Float,
    val yNorm: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val tier: Int, // 0 = dust, 1 = medium star, 2 = bright hero twinkling star
    val twinklePhase: Float,
    val colorTint: Color
)

internal data class GalacticWisp(
    val xNorm: Float,
    val yNorm: Float,
    val widthNorm: Float,
    val heightNorm: Float,
    val rotationDeg: Float,
    val tintColor: Color,
    val alpha: Float
)

internal fun generateStarField(count: Int = 280): List<StarFieldParticle> {
    val rng = Random(4242L)
    val tints = listOf(
        Color(0xFFFFFFFF),
        Color(0xFFE0F2FE),
        Color(0xFFFEF3C7),
        Color(0xFFEDE9FE)
    )
    return List(count) { idx ->
        val tier = when {
            idx < 22 -> 2
            idx < 96 -> 1
            else -> 0
        }
        val radius = when (tier) {
            2 -> 1.65f + rng.nextFloat() * 0.85f
            1 -> 0.95f + rng.nextFloat() * 0.65f
            else -> 0.50f + rng.nextFloat() * 0.55f
        }
        val alpha = when (tier) {
            2 -> 0.62f + rng.nextFloat() * 0.30f
            1 -> 0.34f + rng.nextFloat() * 0.34f
            else -> 0.14f + rng.nextFloat() * 0.22f
        }
        StarFieldParticle(
            xNorm = -3.6f + rng.nextFloat() * 8.2f,
            yNorm = -3.6f + rng.nextFloat() * 8.2f,
            radiusDp = radius,
            baseAlpha = alpha,
            tier = tier,
            twinklePhase = rng.nextFloat() * 6.28318f,
            colorTint = tints[idx % tints.size]
        )
    }
}

internal fun generateNebulaField(): List<GalacticWisp> {
    val rng = Random(9173L)
    val nebulaColors = listOf(
        Color(0xFF1E1B4B),
        Color(0xFF312E81),
        Color(0xFF2E1065),
        Color(0xFF172554),
        Color(0xFF1E293B)
    )
    return List(14) { i ->
        GalacticWisp(
            xNorm = -2.2f + rng.nextFloat() * 5.4f,
            yNorm = -2.2f + rng.nextFloat() * 5.4f,
            widthNorm = 1.55f + rng.nextFloat() * 1.15f,
            heightNorm = 1.0f + rng.nextFloat() * 0.85f,
            rotationDeg = -45f + rng.nextFloat() * 90f,
            tintColor = nebulaColors[i % nebulaColors.size],
            alpha = 0.025f + rng.nextFloat() * 0.024f
        )
    }
}
