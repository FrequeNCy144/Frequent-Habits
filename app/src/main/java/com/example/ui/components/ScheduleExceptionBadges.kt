package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun HabitScheduleExceptionBadge(
    isBonusDay: Boolean,
    isSwappedDay: Boolean,
    isSwappedOutDay: Boolean = false,
    isAutoDeferred: Boolean = false,
    swapReplacedDate: String? = null,
    language: String,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    val isDark = palette.isDark
    val label = when {
        isSwappedOutDay -> "⇄ " + tr(language, "Verschoben", "გადატანილი", "已调出", "Moved", "Déplacé")
        isBonusDay -> "★ " + tr(language, "Bonus", "ბონუსი", "奖励", "Bonus", "Bonus")
        isSwappedDay && isAutoDeferred && !swapReplacedDate.isNullOrBlank() -> {
            val fromDate = com.example.data.HabitScheduleExceptionHelper.formatShortDateWithWeekday(swapReplacedDate, language)
            "⇄ " + tr(language, "Von", "დან", "自", "From", "Depuis") + " $fromDate"
        }
        isSwappedDay -> "⇄ " + tr(language, "Tausch", "გაცვლა", "调换", "Swapped", "Échangé")
        else -> return
    }
    val tint = when {
        isSwappedOutDay -> palette.mutedMeta
        isBonusDay -> HabitYellow
        else -> HabitTeal
    }
    val textColor = when {
        isSwappedOutDay -> palette.mutedMeta
        isBonusDay && (!isDark || isEInk) -> Color(0xFF92400E)
        isSwappedDay && (!isDark || isEInk) -> Color(0xFF0F766E)
        else -> tint
    }
    val bgColor = when {
        isEInk -> Color.White
        isSwappedOutDay -> palette.elevatedBg
        else -> tint.copy(alpha = 0.16f)
    }
    val borderCol = when {
        isSwappedOutDay -> palette.border
        isEInk -> textColor
        else -> tint.copy(alpha = 0.45f)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, borderCol),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FrequencyDisplayFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun HabitActionExceptionButton(
    language: String,
    isBonusDay: Boolean,
    isSwappedOutDay: Boolean = false,
    onRemoveException: () -> Unit
) {
    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    val effectiveTeal = if (isEInk) Color(0xFF0F766E) else HabitTeal
    val effectiveYellow = if (isEInk) Color(0xFFD97706) else HabitYellow
    val iconTint = if (isBonusDay) effectiveYellow else effectiveTeal
    Surface(
        onClick = onRemoveException,
        shape = FrequencyShapes.CardShape,
        border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, iconTint.copy(alpha = if (isEInk) 0.78f else 0.45f)),
        color = if (isEInk) palette.cardBg else palette.elevatedBg,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("btn_remove_habit_exception_action")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconTint.copy(alpha = if (isEInk) 0.12f else 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Undo,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        isSwappedOutDay -> tr(language, "Verschiebung rückgängig", "გადატანის გაუქმება", "撤销日期调换", "Undo Move", "Annuler le déplacement")
                        isBonusDay -> tr(language, "Bonus-Tag entfernen", "ბონუს დღის წაშლა", "取消今日奖励日", "Remove Bonus Day", "Retirer le jour bonus")
                        else -> tr(language, "Tag-Tausch rückgängig", "გაცვლის გაუქმება", "撤销日期调换", "Undo Day Swap", "Annuler l'échange")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FrequencyDisplayFontFamily,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = tr(
                        language,
                        "Gewohnheit zurück auf regulären Rhythmus setzen",
                        "ჩვეულებრივ გრაფიკზე დაბრუნება",
                        "恢复原定规律计划",
                        "Restore regular schedule",
                        "Revenir au rythme normal"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FrequencyBodyFontFamily,
                    color = TextSecondary
                )
            }
        }
    }
}
