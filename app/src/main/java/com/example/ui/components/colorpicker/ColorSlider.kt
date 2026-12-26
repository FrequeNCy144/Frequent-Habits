package com.example.ui.components.colorpicker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FrequencyBodyFontFamily
import com.example.ui.theme.FrequencyDisplayFontFamily
import com.example.ui.theme.FrequencySliderThumb
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.rememberFrequencyPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    gradient: Brush,
    valueText: String,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedMeta,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = valueText,
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(gradient)
                    .border(
                        width = if (palette.isEInk) 1.25.dp else 1.dp,
                        color = palette.border,
                        shape = CircleShape
                    )
            )
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                thumb = {
                    FrequencySliderThumb(palette = palette)
                },
                track = {
                    Spacer(modifier = Modifier.fillMaxWidth().height(12.dp))
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
