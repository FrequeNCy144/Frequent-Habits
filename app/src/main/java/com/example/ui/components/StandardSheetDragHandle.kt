package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.rememberFrequencyPalette

@Composable
fun StandardSheetDragHandle(color: Color = Color.Unspecified) {
    val palette = rememberFrequencyPalette(PrimaryViolet)
    val resolvedColor = when {
        color != Color.Unspecified -> color
        palette.isEInk -> Color(0xFF111115)
        else -> palette.mutedMeta.copy(alpha = 0.45f)
    }
    Box(
        modifier = Modifier
            .padding(top = 14.dp, bottom = 10.dp)
            .width(34.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(resolvedColor)
    )
}
