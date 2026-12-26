package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun StreakFlameIcon(
    streak: Int,
    hasPendingPastDays: Boolean,
    isPerfectDay: Boolean = false,
    contentDescription: String? = null,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val iconRes = when {
        isPerfectDay && hasPendingPastDays -> R.drawable.ic_streak_perfect_pending
        isPerfectDay -> R.drawable.ic_streak_perfect_active
        hasPendingPastDays -> R.drawable.ic_streak_habit_pending
        else -> R.drawable.ic_streak_habit_active
    }

    val activeColor = HabitStreakFlame
    val tint = when {
        streak > 0 || hasPendingPastDays -> activeColor
        else -> TextSecondary.copy(alpha = 0.4f)
    }

    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}
