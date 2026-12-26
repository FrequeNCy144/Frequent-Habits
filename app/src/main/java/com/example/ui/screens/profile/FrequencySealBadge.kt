package com.example.ui.screens.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.HabitIconMapping
import com.example.ui.theme.rememberFrequencyPalette
import com.frequent.habits.R
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FrequencySealBadge(
    rarity: FrequencyRarity,
    iconKey: String,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    habitColor: String? = null,
    progressFraction: Float? = null // if non-null, draws an active progress arc around the seal!
) {
    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    val isDark = palette.isDark
    val customHabitColor = remember(habitColor) {
        if (!habitColor.isNullOrBlank()) HabitIconMapping.getColor(habitColor) else null
    }

    val (primaryColor, secondaryColor, coreColor) = remember(rarity, customHabitColor, isEInk, isDark, palette) {
        if (customHabitColor != null && rarity == FrequencyRarity.CUSTOM) {
            val core = if (isDark) lerp(Color(0xFF0A0F1E), customHabitColor, 0.22f) else lerp(Color.White, customHabitColor, 0.12f)
            Triple(customHabitColor, customHabitColor.copy(alpha = 0.65f), core)
        } else {
            val (p, s, darkCore) = when (rarity) {
                FrequencyRarity.COMMON -> Triple(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0B132B))
                FrequencyRarity.RARE -> Triple(Color(0xFF22D3EE), Color(0xFF0891B2), Color(0xFF082F49))
                FrequencyRarity.EPIC -> Triple(Color(0xFFA855F7), Color(0xFF6366F1), Color(0xFF1E1035))
                FrequencyRarity.LEGENDARY -> Triple(Color(0xFFFBBF24), Color(0xFFF59E0B), Color(0xFF2E1A04))
                FrequencyRarity.CUSTOM -> Triple(Color(0xFF10B981), Color(0xFF8B5CF6), Color(0xFF06281E))
            }
            val lightCore = lerp(Color.White, p, 0.12f)
            val resolvedPrimary = when {
                !isDark && rarity == FrequencyRarity.LEGENDARY -> Color(0xFFD97706)
                !isDark && rarity == FrequencyRarity.COMMON -> Color(0xFF0284C7)
                !isDark && rarity == FrequencyRarity.RARE -> Color(0xFF0891B2)
                else -> p
            }
            Triple(resolvedPrimary, s, if (isDark) darkCore else lightCore)
        }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = w / 2f * 0.90f
            val densityVal = density

            val strokeFine = Stroke(width = 1.2f * densityVal)
            val strokeRing = Stroke(width = 2.0f * densityVal)
            val strokeGroove = Stroke(width = 0.8f * densityVal)

            if (isEInk) {
                // Color E-Ink Crisp Paper Mode (flat fill, crisp colored stroke when unlocked, muted gray when locked)
                drawCircle(
                    color = if (isUnlocked) coreColor else Color(0xFFF3F4F6),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = if (isUnlocked) primaryColor else Color(0xFF9CA3AF),
                    radius = radius,
                    center = center,
                    style = if (isUnlocked) strokeRing else strokeFine
                )
                drawCircle(
                    color = if (isUnlocked) primaryColor.copy(alpha = 0.50f) else Color(0xFFD1D5DB),
                    radius = radius * 0.76f,
                    center = center,
                    style = if (isUnlocked) strokeFine else strokeGroove
                )
                if (!isUnlocked && progressFraction != null && progressFraction > 0f) {
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progressFraction,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 2.8f * densityVal, cap = StrokeCap.Round)
                    )
                }
                return@Canvas
            }

            // Dark/Light Modern Canvas Seal
            if (!isUnlocked) {
                // Locked state: clearly grayed-out recessed medallion
                val lockedFill = if (isDark) Color(0xFF141824) else Color(0xFFE5E7EB)
                val lockedRim = palette.mutedMeta.copy(alpha = if (isDark) 0.28f else 0.36f)
                val lockedGroove = palette.mutedMeta.copy(alpha = if (isDark) 0.16f else 0.22f)
                drawCircle(
                    color = lockedFill,
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = lockedRim,
                    radius = radius,
                    center = center,
                    style = strokeFine
                )
                drawCircle(
                    color = lockedGroove,
                    radius = radius * 0.74f,
                    center = center,
                    style = strokeGroove
                )
                // Fine radial ticks around rim
                for (i in 0 until 12) {
                    val angle = i * 30.0
                    val rad = Math.toRadians(angle)
                    val p1 = Offset(center.x + (radius * 0.82f * cos(rad)).toFloat(), center.y + (radius * 0.82f * sin(rad)).toFloat())
                    val p2 = Offset(center.x + (radius * 0.96f * cos(rad)).toFloat(), center.y + (radius * 0.96f * sin(rad)).toFloat())
                    drawLine(
                        color = palette.mutedMeta.copy(alpha = 0.25f),
                        start = p1,
                        end = p2,
                        strokeWidth = 1f * densityVal
                    )
                }

                // If coming up, draw the glowing partial progress arc!
                if (progressFraction != null && progressFraction > 0f) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(secondaryColor, primaryColor)),
                        startAngle = -90f,
                        sweepAngle = 360f * progressFraction,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 2.5f * densityVal, cap = StrokeCap.Round)
                    )
                }
                return@Canvas
            }

            // UNLOCKED STATE: Glowing metallic frequency seal!
            // 1. Subtle outer halo
            drawCircle(
                color = primaryColor.copy(alpha = if (isDark) 0.22f else 0.14f),
                radius = radius * 1.08f,
                center = center
            )

            // 2. Core fill
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = if (isDark) 0.28f else 0.18f), coreColor),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // 3. Rim gradient border
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(primaryColor, secondaryColor, primaryColor),
                    center = center
                ),
                radius = radius,
                center = center,
                style = strokeRing
            )

            // 4. Precision concentric inner ring
            drawCircle(
                color = primaryColor.copy(alpha = 0.45f),
                radius = radius * 0.76f,
                center = center,
                style = strokeFine
            )

            // 5. Radial frequency notches around circumference
            val tickCount = if (rarity == FrequencyRarity.LEGENDARY) 24 else 12
            val step = 360.0 / tickCount
            for (i in 0 until tickCount) {
                val rad = Math.toRadians(i * step)
                val p1 = Offset(center.x + (radius * 0.80f * cos(rad)).toFloat(), center.y + (radius * 0.80f * sin(rad)).toFloat())
                val p2 = Offset(center.x + (radius * 0.92f * cos(rad)).toFloat(), center.y + (radius * 0.92f * sin(rad)).toFloat())
                drawLine(
                    color = primaryColor.copy(alpha = if (i % 2 == 0) 0.65f else 0.35f),
                    start = p1,
                    end = p2,
                    strokeWidth = (if (i % 2 == 0) 1.2f else 0.8f) * densityVal
                )
            }
        }

        // Inner Icon
        val iconSize = size * 0.44f
        val iconTint = when {
            isUnlocked -> primaryColor
            isEInk -> Color(0xFF6B7280)
            else -> palette.mutedMeta.copy(alpha = 0.55f)
        }

        when (iconKey) {
            "fire" -> Icon(
                painter = painterResource(id = R.drawable.ic_streak_habit_active),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "fire_perfect" -> Icon(
                painter = painterResource(id = R.drawable.ic_streak_perfect_active),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "target" -> Icon(
                painter = painterResource(id = R.drawable.ic_target),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "calendar" -> Icon(
                painter = painterResource(id = R.drawable.ic_calendar),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "sun" -> Icon(
                painter = painterResource(id = R.drawable.ic_sun),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "moon" -> Icon(
                painter = painterResource(id = R.drawable.ic_moon),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "gift" -> Icon(
                painter = painterResource(id = R.drawable.ic_gift),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "anchor" -> Icon(
                painter = painterResource(id = R.drawable.ic_bolt),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "star" -> Icon(
                painter = painterResource(id = R.drawable.ic_star),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "trophy" -> Icon(
                painter = painterResource(id = R.drawable.ic_trophy),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "sparkle" -> Icon(
                painter = painterResource(id = R.drawable.ic_sparkle),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "timer" -> Icon(
                painter = painterResource(id = R.drawable.ic_timer),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "backup" -> Icon(
                painter = painterResource(id = R.drawable.ic_backup),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "folder" -> Icon(
                painter = painterResource(id = R.drawable.ic_folder),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            "plus" -> Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
            else -> Icon(
                painter = painterResource(id = R.drawable.ic_info),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
