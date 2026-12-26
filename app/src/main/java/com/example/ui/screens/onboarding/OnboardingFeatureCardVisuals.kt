package com.example.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.sin

internal enum class FeatureVisualKind {
    FREQUENCY,
    STATISTICS,
    STRATEGIES,
    REFLECTION,
    INSIGHTS,
    WIDGETS,
    TIMER
}

internal data class BentoFeatureSpec(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val kind: FeatureVisualKind
)

@Composable
internal fun BentoFeatureCard(
    spec: BentoFeatureSpec,
    language: String,
    palette: FrequencyPalette,
    modifier: Modifier = Modifier
) {
    val isEInk = palette.isEInk
    val displayAccent = when {
        !isEInk -> spec.accent
        spec.accent.luminance() > 0.58f -> Color(0xFFD97706)
        else -> lerp(spec.accent, Color(0xFF0F172A), 0.18f)
    }
    val cardShape = RoundedCornerShape(20.dp)
    val iconBadgeShape = RoundedCornerShape(11.dp)

    Box(
        modifier = modifier.frequencyCardSurface(
            palette = palette,
            shape = cardShape,
            accentTint = displayAccent,
            tintStrength = if (isEInk) 0.04f else 0.065f
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            displayAccent.copy(alpha = if (isEInk) 0.10f else 0.15f),
                            iconBadgeShape
                        )
                        .border(
                            width = 1.dp,
                            color = displayAccent.copy(alpha = if (isEInk) 0.45f else 0.30f),
                            shape = iconBadgeShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = null,
                        tint = displayAccent,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = spec.title,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            lineHeight = 20.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = spec.subtitle,
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        ),
                        color = palette.mutedMeta
                    )
                }
            }

            FeatureMiniVisual(
                kind = spec.kind,
                language = language,
                accent = displayAccent,
                palette = palette
            )
        }
    }
}

@Composable
private fun FeatureMiniVisual(
    kind: FeatureVisualKind,
    language: String,
    accent: Color,
    palette: FrequencyPalette
) {
    val isEInk = palette.isEInk
    val innerBg = if (isEInk) palette.cardBg else palette.elevatedBg.copy(alpha = 0.85f)
    val innerBorder = if (isEInk) palette.border else palette.borderSubtle
    val innerShape = RoundedCornerShape(13.dp)

    when (kind) {
        FeatureVisualKind.FREQUENCY -> {
            val pills = listOf(
                tr(language, "Täglich", "ყოველდღე", "每日", "Daily", "Quotidien"),
                tr(language, "Roll-Fenster", "მოქნილი", "滚动窗口", "Rolling", "Glissant"),
                tr(language, "Ruhetage", "დასვენება", "休息日", "Rest days", "Repos"),
                tr(language, "Tagstart", "დღის სტარტი", "日切换", "Day start", "Début jour")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pills.forEachIndexed { idx, label ->
                    val highlighted = idx == 0 || idx == 1
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (highlighted) accent.copy(alpha = if (isEInk) 0.12f else 0.14f) else innerBg,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (highlighted) accent.copy(alpha = if (isEInk) 0.55f else 0.35f) else innerBorder
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 10.sp,
                            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                            color = if (highlighted && !isEInk) accent else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        FeatureVisualKind.STATISTICS -> {
            Surface(
                shape = innerShape,
                color = innerBg,
                border = BorderStroke(1.dp, innerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val bars = listOf(0.26f, 0.40f, 0.33f, 0.58f, 0.70f, 0.54f, 0.86f, 0.92f, 0.78f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                    ) {
                        val count = bars.size
                        val gap = 6.dp.toPx()
                        val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(4f)
                        val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        bars.forEachIndexed { idx, frac ->
                            val h = (size.height * frac).coerceAtLeast(6.dp.toPx())
                            val x = idx * (barW + gap)
                            val y = size.height - h
                            val barColor = when {
                                isEInk -> if (idx >= 6) accent else palette.mutedMeta.copy(alpha = 0.45f)
                                idx < 3 -> palette.mutedMeta.copy(alpha = 0.35f)
                                idx < 6 -> PrimaryViolet.copy(alpha = 0.85f)
                                else -> Color(0xFF10B981)
                            }
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(x, y),
                                size = Size(barW, h),
                                cornerRadius = radius
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = tr(language, "Lokale Metriken", "ლოკალური მეტრიკა", "本地深度指标", "Deep On-Device Metrics", "Métriques locales"),
                            fontFamily = FrequencyBodyFontFamily,
                            fontSize = 10.sp,
                            color = palette.mutedMeta
                        )
                        Text(
                            text = tr(language, "Gesamtverlauf", "სრული ისტორია", "完整记录", "Full History", "Historique"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }
                }
            }
        }

        FeatureVisualKind.STRATEGIES -> {
            val chips = listOf(
                Triple(Icons.Default.Link, tr(language, "Habit Stacking", "სტეკინგი", "习惯叠加", "Habit Stacking", "Empilement"), accent),
                Triple(Icons.Default.AutoFixHigh, tr(language, "Min. Version", "მინ. ვერსია", "最小版本", "Min. Viable", "Min. viable"), Color(0xFF10B981)),
                Triple(Icons.Default.Psychology, tr(language, "„Warum“-Feld", "„რატომ“ ველი", "“初心”记录", "\"Why\" Field", "Champ «Pourquoi»"), HabitBlue),
                Triple(Icons.Default.CardGiftcard, tr(language, "Belohnungen", "ჯილდოები", "自定义奖励", "Custom Rewards", "Récompenses"), HabitOrange)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                chips.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pair.forEach { (chipIcon, label, tint) ->
                            val chipTint = if (isEInk) accent else tint
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = innerBg,
                                border = BorderStroke(1.dp, innerBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = chipIcon,
                                        contentDescription = null,
                                        tint = chipTint,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = label,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FeatureVisualKind.REFLECTION -> {
            Surface(
                shape = innerShape,
                color = innerBg,
                border = BorderStroke(1.dp, innerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FormatQuote,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "Monatsrückblick · Notizen · Zeitkapsel",
                            "თვის მიმოხილვა · ჩანაწერები · კაფსულა",
                            "月度回顾 · 每日笔记 · 时间胶囊",
                            "Monthly Review · Notes · Time Capsule",
                            "Bilan mensuel · Notes · Capsule"
                        ),
                        fontFamily = FrequencySerifFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.5.sp,
                        color = palette.mutedMeta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        FeatureVisualKind.INSIGHTS -> {
            Surface(
                shape = innerShape,
                color = innerBg,
                border = BorderStroke(1.dp, innerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(accent, CircleShape)
                        )
                        Text(
                            text = tr(language, "100% lokal auf dem Gerät", "100% მოწყობილობაზე", "纯本地趋势洞察", "100% on-device", "100% local"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                    Canvas(modifier = Modifier.width(64.dp).height(18.dp)) {
                        val pts = listOf(0.8f, 0.72f, 0.6f, 0.65f, 0.4f, 0.25f, 0.12f)
                        val p = Path()
                        pts.forEachIndexed { idx, yFrac ->
                            val x = size.width * (idx.toFloat() / (pts.size - 1))
                            val y = size.height * yFrac
                            if (idx == 0) p.moveTo(x, y) else p.lineTo(x, y)
                        }
                        drawPath(
                            path = p,
                            color = accent,
                            style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        FeatureVisualKind.WIDGETS -> {
            Surface(
                shape = innerShape,
                color = innerBg,
                border = BorderStroke(1.dp, innerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(accent.copy(alpha = if (isEInk) 0.16f else 0.22f), CircleShape)
                            .border(1.2.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = tr(language, "Direkt vom Homescreen abhaken", "პირდაპირ მთავარი ეკრანიდან", "直接在桌面完成打卡与浏览", "Check off right from homescreen", "Cochez depuis l'écran d'accueil"),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 11.sp,
                        color = palette.mutedMeta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        FeatureVisualKind.TIMER -> {
            Surface(
                shape = innerShape,
                color = innerBg,
                border = BorderStroke(1.dp, innerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(38.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = palette.border,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = accent,
                                startAngle = -90f,
                                sweepAngle = 250f,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "20:00",
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tr(language, "Ambient-Sounds & eigenes Audio", "ემბიენთ ხმები და აუდიო", "环境音与自定义音频", "Ambient Sounds & Custom Audio", "Sons ambiants & audio"),
                            fontFamily = FrequencyDisplayFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        ) {
                            val p = Path()
                            val steps = 36
                            for (i in 0..steps) {
                                val t = i.toFloat() / steps
                                val x = size.width * t
                                val envelope = sin(t * PI).toFloat()
                                val y = size.height * 0.5f + sin(t * PI * 6.0).toFloat() * (size.height * 0.4f) * envelope
                                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                            }
                            drawPath(
                                path = p,
                                brush = Brush.horizontalGradient(
                                    listOf(accent.copy(alpha = 0.25f), accent, accent.copy(alpha = 0.25f))
                                ),
                                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }
        }
    }
}
