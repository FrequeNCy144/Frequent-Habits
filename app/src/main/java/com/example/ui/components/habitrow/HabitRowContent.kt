package com.example.ui.components.habitrow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.tr
import com.example.getLocalizedUnit
import com.example.ui.HabitIconMapping
import com.example.ui.components.StreakFlameIcon
import com.example.ui.theme.*

@Composable
fun HabitRowContent(
    habit: Habit,
    currentValue: Float,
    isCompleted: Boolean,
    isFailed: Boolean,
    isPaused: Boolean,
    isSick: Boolean = false,
    isMinimalViable: Boolean,
    isWeeklyTargetReached: Boolean,
    weeklyLoggedCount: Int,
    weeklyTargetCount: Int,
    streak: Int,
    isNumerical: Boolean,
    habitColor: Color,
    checkboxScale: Float,
    isStackAuraActive: Boolean,
    stackTargetEffectProgress: Float,
    anchorCompleted: Boolean,
    totalAchievedValue: Float,
    language: String,
    modifier: Modifier = Modifier,
    isMonthlyTargetReached: Boolean = false,
    monthlyLoggedCount: Int = 0,
    monthlyTargetCount: Int = 0,
    isWeeklyNumeric: Boolean = false,
    weeklySum: Float = 0f,
    isMonthlyNumeric: Boolean = false,
    monthlySum: Float = 0f,
    isYearlyTargetReached: Boolean = false,
    yearlyLoggedCount: Int = 0,
    yearlyTargetCount: Int = 0,
    isYearlyNumeric: Boolean = false,
    yearlySum: Float = 0f,
    isCustomTargetReached: Boolean = false,
    customLoggedCount: Int = 0,
    customTargetCount: Int = 0,
    isCustomNumeric: Boolean = false,
    customSum: Float = 0f,
    isSwappedDay: Boolean = false,
    swapReplacedDate: String? = null,
    isSwappedOutDay: Boolean = false,
    swappedToDate: String? = null,
    isAutoDeferred: Boolean = false,
    isBonusDay: Boolean = false,
    isRest: Boolean = false,
    hasPendingPastDays: Boolean = false,
    carriedProgressOffset: Float = 0f,
    onPendingFlameClick: (() -> Unit)? = null
) {
    val isEInk = LocalEInkMode.current
    val isLightMode = !isEInk && AppBg.red > 0.5f
    val restBlue = if (isLightMode || isEInk) RestBlueLight else RestBlue
    val effectiveHabitColor = if (isSwappedOutDay) TextSecondary else habitColor
    val effectiveAccent = PrimaryViolet
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .graphicsLayer {
                    val popEnergy = if (isStackAuraActive && !isCompleted && !isFailed && !isPaused && !isRest && !isSwappedOutDay) {
                        0.12f * kotlin.math.sin(stackTargetEffectProgress * Math.PI.toFloat())
                    } else 0f
                    scaleX = checkboxScale * (1f + popEnergy)
                    scaleY = checkboxScale * (1f + popEnergy)
                }
                .background(
                    if (isSwappedOutDay) {
                        ProgressTrack.copy(alpha = 0.5f)
                    } else if (isStackAuraActive && !isCompleted && !isFailed && !isPaused && !isRest) {
                        effectiveAccent.copy(alpha = if (isEInk) 0.14f else (0.22f * stackTargetEffectProgress + 0.15f * (1f - stackTargetEffectProgress)))
                    } else {
                        effectiveHabitColor.copy(alpha = if (isEInk) 0.12f else 0.15f)
                    },
                    CircleShape
                )
                .border(
                    if (isStackAuraActive && !isCompleted && !isFailed && !isPaused && !isRest && !isSwappedOutDay) 1.5.dp else if (isEInk) 1.3.dp else 1.dp,
                    if (isSwappedOutDay) TextSecondary.copy(alpha = 0.45f)
                    else if (isStackAuraActive && !isCompleted && !isFailed && !isPaused && !isRest) effectiveAccent
                    else effectiveHabitColor.copy(alpha = if (isEInk) 0.85f else 0.5f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = HabitIconMapping.getIcon(habit.icon),
                contentDescription = habit.name,
                tint = if (isSwappedOutDay) TextSecondary.copy(alpha = 0.7f)
                else if (isStackAuraActive && !isCompleted && !isFailed && !isPaused && !isRest) effectiveAccent
                else effectiveHabitColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSwappedOutDay) TextSecondary else TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isSwappedDay || isBonusDay || isSwappedOutDay) {
                    com.example.ui.components.HabitScheduleExceptionBadge(
                        isBonusDay = isBonusDay,
                        isSwappedDay = isSwappedDay,
                        isSwappedOutDay = isSwappedOutDay,
                        isAutoDeferred = isAutoDeferred,
                        swapReplacedDate = swapReplacedDate,
                        language = language
                    )
                }
            }


            val subtitleText = if (isSwappedOutDay) {
                if (!swappedToDate.isNullOrBlank()) {
                    "➔ " + com.example.data.HabitScheduleExceptionHelper.formatShortDateWithWeekday(swappedToDate, language)
                } else {
                    tr(language, "Auf anderen Tag verschoben", "გადატანილია სხვა დღეს", "已移至其他日期", "Moved to another day", "Déplacé vers un autre jour")
                }
            } else if (isSick) {
                tr(language, "Krank", "ავად", "生病", "Sick", "Malade")
            } else if (isPaused) {
                tr(language, "Skipped", "გამოტოვებული", "已跳过", "Skipped", "Ignoré")
            } else if (habit.frequency == "TIMES_WEEKLY") {
                val mult = com.example.data.HabitSchedulePackageBHelper.parsePeriodicSpec(habit.specificDays).periodMultiplier
                val unitShort = if (language == "ru") "нед" else tr(language, "W", "კ", "周", "w", "s")
                val multTag = if (mult > 1) " · $mult$unitShort" else ""
                if (isWeeklyNumeric) {
                    val formattedSum = if (weeklySum % 1f == 0f) weeklySum.toInt().toString() else weeklySum.toString()
                    val targetVal = habit.targetValue
                    val formattedTarget = if (targetVal % 1f == 0f) targetVal.toInt().toString() else targetVal.toString()
                    val unitStr = if (habit.unit.isNotBlank()) " ${getLocalizedUnit(habit.unit, language)}" else ""
                    val limitPrefix = if (habit.isNegative) tr(language, "max. ", "მაქს. ", "最多 ", "max ", "max ") else ""
                    "$formattedSum / $limitPrefix$formattedTarget$unitStr$multTag"
                } else {
                    "$weeklyLoggedCount/$weeklyTargetCount$multTag"
                }
            } else if (habit.frequency == "TIMES_MONTHLY") {
                val mult = com.example.data.HabitSchedulePackageBHelper.parsePeriodicSpec(habit.specificDays).periodMultiplier
                val qShort = if (language == "ru") "кв" else tr(language, "Q", "კვ", "季", "Q", "T")
                val mShort = if (language == "ru") "мес" else tr(language, "M", "თ", "月", "m", "m")
                val multTag = when {
                    mult == 3 -> " · $qShort"
                    mult > 1 -> " · $mult$mShort"
                    else -> ""
                }
                if (isMonthlyNumeric) {
                    val formattedSum = if (monthlySum % 1f == 0f) monthlySum.toInt().toString() else monthlySum.toString()
                    val targetVal = habit.targetValue
                    val formattedTarget = if (targetVal % 1f == 0f) targetVal.toInt().toString() else targetVal.toString()
                    val unitStr = if (habit.unit.isNotBlank()) " ${getLocalizedUnit(habit.unit, language)}" else ""
                    val limitPrefix = if (habit.isNegative) tr(language, "max. ", "მაქს. ", "最多 ", "max ", "max ") else ""
                    "$formattedSum / $limitPrefix$formattedTarget$unitStr$multTag"
                } else {
                    "$monthlyLoggedCount/$monthlyTargetCount$multTag"
                }
            } else if (habit.frequency == "TIMES_YEARLY") {
                val mult = com.example.data.HabitSchedulePackageBHelper.parsePeriodicSpec(habit.specificDays).periodMultiplier
                val yShort = if (language == "ru") "г" else tr(language, "J", "წ", "年", "y", "a")
                val multTag = if (mult > 1) " · $mult$yShort" else ""
                if (isYearlyNumeric) {
                    val formattedSum = if (yearlySum % 1f == 0f) yearlySum.toInt().toString() else yearlySum.toString()
                    val targetVal = habit.targetValue
                    val formattedTarget = if (targetVal % 1f == 0f) targetVal.toInt().toString() else targetVal.toString()
                    val unitStr = if (habit.unit.isNotBlank()) " ${getLocalizedUnit(habit.unit, language)}" else ""
                    val limitPrefix = if (habit.isNegative) tr(language, "max. ", "მაქს. ", "最多 ", "max ", "max ") else ""
                    "$formattedSum / $limitPrefix$formattedTarget$unitStr$multTag"
                } else {
                    "$yearlyLoggedCount/$yearlyTargetCount$multTag"
                }
            } else if (habit.frequency == com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
                val cSpec = com.example.data.HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                val unitShort = com.example.data.HabitSchedulePatternHelper.formatIntervalUnitLabel(cSpec.periodUnit, cSpec.periodAmount, language, short = true)
                val periodTag = " · ${cSpec.periodAmount}$unitShort"
                if (isCustomNumeric) {
                    val formattedSum = if (customSum % 1f == 0f) customSum.toInt().toString() else customSum.toString()
                    val targetVal = habit.targetValue
                    val formattedTarget = if (targetVal % 1f == 0f) targetVal.toInt().toString() else targetVal.toString()
                    val unitStr = if (habit.unit.isNotBlank()) " ${getLocalizedUnit(habit.unit, language)}" else ""
                    val limitPrefix = if (habit.isNegative) tr(language, "max. ", "მაქს. ", "最多 ", "max ", "max ") else ""
                    "$formattedSum / $limitPrefix$formattedTarget$unitStr$periodTag"
                } else {
                    "$customLoggedCount/$customTargetCount$periodTag"
                }
            } else if (isNumerical) {
                val displayValue = when {
                    currentValue == -1f || currentValue == -2f || currentValue == -3f -> 0f
                    isFailed && !habit.isNegative -> 0f
                    else -> currentValue.coerceAtLeast(0f) + carriedProgressOffset
                }
                val formattedVal = if (displayValue % 1f == 0f) displayValue.toInt().toString() else displayValue.toString()
                val targetVal = if (isMinimalViable && habit.minimalViableValue != null) habit.minimalViableValue else habit.targetValue
                val formattedTarget = if (targetVal % 1f == 0f) targetVal.toInt().toString() else targetVal.toString()
                val unitStr = if (habit.unit.isNotBlank()) " ${getLocalizedUnit(habit.unit, language)}" else ""
                val suffix = if (isMinimalViable) " (Min)" else ""
                val limitPrefix = if (habit.isNegative) tr(language, "max. ", "მაქს. ", "最多 ", "max ", "max ") else ""
                "$formattedVal / $limitPrefix$formattedTarget$unitStr$suffix"
            } else {
                if (isCompleted) {
                    if (isMinimalViable) {
                        if (habit.minimalViableText.isNotBlank()) {
                            "⚡ " + habit.minimalViableText
                        } else {
                            "⚡ Min"
                        }
                    } else ""
                } else if (isFailed) {
                    tr(language, "Fehlgeschlagen", "ვერ მოხერხდა", "未达成", "Failed", "Échoué")
                } else if (anchorCompleted && isStackAuraActive) {
                    tr(language, "Perfektes Momentum!", "შესანიშნავი იმპულსი!", "完美势头！", "Perfect Momentum!", "Élan parfait !")
                } else {
                    if (isMinimalViable) {
                        if (habit.minimalViableText.isNotBlank()) {
                            "⚡ " + habit.minimalViableText
                        } else {
                            "⚡ Min"
                        }
                    } else ""
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (hasPendingPastDays && onPendingFlameClick != null) {
                                Modifier
                                    .clickable(onClick = onPendingFlameClick)
                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                            } else Modifier
                        )
                        .testTag("habit_streak_badge_${habit.id}")
                ) {
                    StreakFlameIcon(
                        streak = streak,
                        hasPendingPastDays = hasPendingPastDays,
                        isPerfectDay = false,
                        contentDescription = "Habit Streak",
                        size = 16.dp
                    )
                    Text(
                        text = "$streak",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }

                if (subtitleText.isNotBlank()) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                }

                if (subtitleText.isNotBlank()) {
                    Text(
                        text = subtitleText,
                        style = if (isNumerical && !isPaused) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
                        fontWeight = if ((isNumerical || isMinimalViable) && !isPaused) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isSwappedOutDay -> TextSecondary
                            isSick -> if (isLightMode || isEInk) Color(0xFF0F766E) else HabitTeal
                            isPaused -> HabitOrange
                            isCompleted -> if (isLightMode || isEInk) Color(0xFF047857) else SuccessGreen
                            isFailed -> FailedRed
                            isRest -> restBlue
                            (habit.frequency == "TIMES_WEEKLY" && isWeeklyTargetReached) ||
                                (habit.frequency == "TIMES_MONTHLY" && isMonthlyTargetReached) ||
                                (habit.frequency == "TIMES_YEARLY" && isYearlyTargetReached) ||
                                (habit.frequency == com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM && isCustomTargetReached) -> if (isLightMode || isEInk) Color(0xFF047857) else SuccessGreen
                            anchorCompleted && isStackAuraActive -> HabitOrange
                            isMinimalViable -> PrimaryViolet
                            else -> if (isNumerical) habitColor else TextSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (habit.isFinishable && habit.totalTargetValue != null && habit.totalTargetValue > 0f) {
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val totalTarget = habit.totalTargetValue
                    val fraction = (totalAchievedValue / totalTarget).coerceIn(0f, 1f)
                    val pct = (fraction * 100).toInt()
                    val formattedCurrent = if (totalAchievedValue % 1f == 0f) totalAchievedValue.toInt().toString() else totalAchievedValue.toString()
                    val formattedTarget = if (totalTarget % 1f == 0f) totalTarget.toInt().toString() else totalTarget.toString()
                    val unitStr = if (habit.unit.isNotBlank()) " ${getLocalizedUnit(habit.unit, language)}" else if (!isNumerical) " " + tr(language, "Tage", "დღე", "天", "days", "jours") else ""

                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .width(52.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (isLightMode || isEInk) Color(0xFFD97706) else HabitYellow,
                        trackColor = ProgressTrack
                    )
                    val labelText = if (habit.challengeMode == "STREAK") {
                        "🔥 $formattedCurrent/$formattedTarget$unitStr ($pct%)"
                    } else if (habit.challengeMode == "SUCCESS_RATE") {
                        "$formattedCurrent/$formattedTarget$unitStr (min. ${habit.challengeSuccessRate}%)"
                    } else {
                        "$formattedCurrent/$formattedTarget$unitStr ($pct%)"
                    }
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLightMode || isEInk) Color(0xFFB45309) else HabitYellow.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
