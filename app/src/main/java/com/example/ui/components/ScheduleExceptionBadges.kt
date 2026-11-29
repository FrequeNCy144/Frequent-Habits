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
    language: String,
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val isDark = !isEInk && AppBg.luminance() < 0.5f
    val label = when {
        isBonusDay -> "★ " + tr(language, "Bonus", "ბონუსი", "奖励", "Bonus", "Bonus")
        isSwappedDay -> "⇄ " + tr(language, "Tausch", "გაცვლა", "调换", "Swapped", "Échangé")
        else -> return
    }
    val tint = if (isBonusDay) HabitYellow else HabitTeal
    val textColor = when {
        isEInk -> Color(0xFF111115)
        isBonusDay && !isDark -> Color(0xFF92400E)
        isSwappedDay && !isDark -> Color(0xFF0F766E)
        else -> tint
    }
    Surface(
        color = if (isEInk) Color.White else tint.copy(alpha = 0.16f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else tint.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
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
    onRemoveException: () -> Unit
) {
    Surface(
        onClick = onRemoveException,
        shape = RoundedCornerShape(16.dp),
        color = HabitTeal.copy(alpha = 0.12f),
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
                    .background(HabitTeal.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Undo,
                    contentDescription = null,
                    tint = HabitTeal,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBonusDay) {
                        tr(language, "Bonus-Tag entfernen", "ბონუს დღის წაშლა", "取消今日奖励日", "Remove Bonus Day", "Retirer le jour bonus")
                    } else {
                        tr(language, "Tag-Tausch rückgängig", "გაცვლის გაუქმება", "撤销日期调换", "Undo Day Swap", "Annuler l'échange")
                    },
                    style = MaterialTheme.typography.titleMedium,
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
                    color = TextSecondary
                )
            }
        }
    }
}
