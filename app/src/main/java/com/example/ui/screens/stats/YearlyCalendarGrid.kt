package com.example.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun CalendarDayCell(
    dayNum: String,
    status: String,
    habitColor: Color,
    modifier: Modifier = Modifier,
    onCellClick: (() -> Unit)? = null
) {
    val isEInk = LocalEInkMode.current
    val isRest = status == "REST"
    val bgColor = if (isEInk) {
        when (status) {
            "SUCCESS" -> Color(0xFF111115)
            "REST" -> AppCard
            "FAILED" -> Color(0xFF3F3F46)
            "PENDING" -> Color(0xFFE4E4E7)
            "PAUSED" -> Color(0xFFA1A1AA)
            else -> AppCard
        }
    } else {
        when (status) {
            "SUCCESS" -> SuccessGreen
            "REST" -> SuccessGreen.copy(alpha = 0.14f)
            "FAILED" -> ErrorRed
            "PENDING" -> Color(0xFFFACC15)
            "PAUSED" -> Color(0xFFF97316)
            else -> ProgressTrack.copy(alpha = 0.35f)
        }
    }
    val textColor = if (isEInk) {
        when (status) {
            "SUCCESS", "FAILED" -> Color.White
            "REST", "PENDING", "PAUSED" -> Color(0xFF111115)
            else -> if (status == "INACTIVE") TextSecondary.copy(alpha = 0.45f) else TextPrimary
        }
    } else {
        when (status) {
            "SUCCESS", "FAILED", "PAUSED" -> Color.White
            "REST" -> SuccessGreen
            "PENDING" -> Color(0xFF111115)
            else -> if (status == "INACTIVE") TextSecondary.copy(alpha = 0.45f) else TextPrimary
        }
    }

    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .then(
                when {
                    isRest -> Modifier.border(
                        1.5.dp,
                        if (isEInk) Color(0xFF111115) else SuccessGreen,
                        RoundedCornerShape(8.dp)
                    )
                    isEInk && status in listOf("SUCCESS", "FAILED", "PENDING", "PAUSED") -> Modifier.border(
                        1.dp,
                        Color(0xFF111115),
                        RoundedCornerShape(8.dp)
                    )
                    else -> Modifier
                }
            )
            .then(if (onCellClick != null) Modifier.clickable { onCellClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dayNum,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
        if (isRest) {
            Icon(
                painter = painterResource(id = R.drawable.ic_moon),
                contentDescription = "Rest day",
                tint = if (isEInk) TextPrimary else SuccessGreen,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(8.dp)
            )
        }
    }
}
