package com.example.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun CalendarDayCell(
    dayNum: String,
    status: String,
    habitColor: Color,
    modifier: Modifier = Modifier,
    isPastDate: Boolean = false,
    onCellClick: (() -> Unit)? = null
) {
    val palette = rememberFrequencyPalette()
    val isEInk = palette.isEInk
    val isLightSurface = !palette.isDark
    val isRest = status == "REST"
    val isPastPending = status == "PENDING" && isPastDate
    val isTodayPending = status == "PENDING" && !isPastDate
    val pastPendingAmber = if (isLightSurface) Color(0xFFD97706) else Color(0xFFFACC15)
    val restBlue = if (isLightSurface) RestBlueLight else RestBlue

    val bgColor = when {
        status == "SUCCESS" -> SuccessGreen
        status == "REST" -> restBlue.copy(alpha = if (isEInk) 0.12f else 0.18f)
        status == "FAILED" -> ErrorRed
        isPastPending -> pastPendingAmber.copy(alpha = if (isLightSurface) 0.18f else 0.22f)
        isTodayPending -> palette.elevatedBg
        status == "PAUSED" -> Color(0xFFF97316)
        else -> if (isEInk) palette.cardBg else palette.elevatedBg.copy(alpha = 0.72f)
    }
    val textColor = when {
        status == "SUCCESS" || status == "FAILED" || status == "PAUSED" -> Color.White
        status == "REST" -> restBlue
        isPastPending -> if (isLightSurface) Color(0xFF92400E) else Color(0xFFFDE047)
        isTodayPending -> TextPrimary
        else -> if (status == "INACTIVE") palette.mutedMeta.copy(alpha = 0.45f) else TextPrimary
    }

    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor)
            .then(
                when {
                    isRest -> Modifier.border(1.5.dp, restBlue, RoundedCornerShape(9.dp))
                    isPastPending -> Modifier.border(1.6.dp, pastPendingAmber, RoundedCornerShape(9.dp))
                    isTodayPending -> Modifier.border(1.dp, palette.border, RoundedCornerShape(9.dp))
                    isEInk && status == "INACTIVE" -> Modifier.border(0.75.dp, palette.borderSubtle, RoundedCornerShape(9.dp))
                    else -> Modifier
                }
            )
            .then(if (onCellClick != null) Modifier.clickable { onCellClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dayNum,
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}
