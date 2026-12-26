package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun TodayReorderBannerCard(
    language: String,
    onCancel: () -> Unit,
    onDone: () -> Unit,
    accentColor: Color = PrimaryViolet
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val dangerFg = FailedRed
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.CardShape,
                accentTint = accentColor,
                tintStrength = 0.08f
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = null,
                    tint = palette.accentLuminous,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tr(language, "Reihenfolge anpassen", "ჩვევების გადაკვეთა", "调整习惯排序", "Reorder Habits"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FrequencySecondaryButton(
                    text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel"),
                    onClick = onCancel,
                    accentColor = accentColor,
                    iconVector = Icons.Default.Close,
                    iconTint = dangerFg,
                    textColor = dangerFg,
                    containerColor = if (isEInk) palette.cardBg else palette.failedBg,
                    borderColor = if (isEInk) FailedRed else FailedRed.copy(alpha = 0.55f),
                    minHeight = 40.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    fontSize = 13.sp
                )

                FrequencyPrimaryButton(
                    text = tr(language, "Fertig", "შესრულებულია", "完成", "Done"),
                    onClick = onDone,
                    accentColor = accentColor,
                    iconVector = Icons.Default.Check,
                    minHeight = 40.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun TodayEmptyStateCard(
    language: String
) {
    val palette = rememberTodayFrequencyPalette(PrimaryViolet)
    val isEInk = LocalEInkMode.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .heightIn(min = 240.dp)
            .then(
                if (!isEInk) {
                    Modifier.drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.14f),
                                    palette.accent.copy(alpha = 0.04f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.minDimension * 0.72f
                            ),
                            radius = size.minDimension * 0.72f,
                            center = center
                        )
                    }
                } else Modifier
            )
            .padding(vertical = 36.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val ringColor = palette.accentLuminous
                    drawCircle(
                        color = ringColor.copy(alpha = if (isEInk) 0.28f else 0.11f),
                        radius = size.minDimension * 0.49f,
                        style = Stroke(width = if (isEInk) 1.2.dp.toPx() else 1.dp.toPx())
                    )
                    drawCircle(
                        color = ringColor.copy(alpha = if (isEInk) 0.42f else 0.20f),
                        radius = size.minDimension * 0.37f,
                        style = Stroke(width = if (isEInk) 1.2.dp.toPx() else 1.dp.toPx())
                    )
                    if (!isEInk) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = 0.24f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.minDimension * 0.42f
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(
                            color = if (isEInk) Color.White else palette.elevatedBg,
                            shape = CircleShape
                        )
                        .border(
                            width = if (isEInk) 1.4.dp else 1.dp,
                            color = palette.accent.copy(alpha = if (isEInk) 0.72f else 0.45f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.SelfImprovement,
                        contentDescription = "No habits",
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = tr(
                    language,
                    "Noch keine Frequenzen aktiv",
                    "ჯერ არ არის ჩვევები.",
                    "尚未创建习惯",
                    "No frequencies yet",
                    "Aucune fréquence active"
                ),
                fontFamily = FrequencySerifFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 19.sp,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tr(
                    language,
                    "Tippe oben rechts auf +, um deine erste Gewohnheit anzulegen.",
                    "შეეხეთ „+“-ს ზემოთ ჩვევის დასამატებლად ნებისმიერ დროს.",
                    "点击右上角的 + 添加你的第一个习惯。",
                    "Tap + above to start your first habit.",
                    "Appuyez sur + en haut pour créer votre première habitude."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.mutedMeta,
                textAlign = TextAlign.Center
            )
        }
    }
}
