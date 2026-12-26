package com.example.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun OverallReviewBannerCard(
    currentYear: Int,
    language: String,
    accentColor: Color,
    onStartReview: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val bannerFg = if (isEInk) TextPrimary else Color.White

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FrequencyShapes.HeroCardShape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isEInk) {
                        Modifier.background(androidx.compose.ui.graphics.lerp(palette.cardBg, accentColor, 0.08f), shape = FrequencyShapes.HeroCardShape)
                    } else {
                        Modifier.background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    accentColor,
                                    accentColor.copy(alpha = 0.86f),
                                    accentColor.copy(alpha = 0.72f)
                                )
                            ),
                            shape = FrequencyShapes.HeroCardShape
                        )
                    }
                )
                .border(
                    if (isEInk) 1.5.dp else 1.dp,
                    if (isEInk) accentColor.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.28f),
                    FrequencyShapes.HeroCardShape
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (isEInk) accentColor.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "✨ " + tr(
                                    language,
                                    "RÜCKBLICK $currentYear",
                                    "$currentYear მიმოხილვა",
                                    "$currentYear 年度回顾",
                                    "$currentYear REVIEW",
                                    "BILAN $currentYear"
                                ),
                                fontFamily = FrequencyDisplayFontFamily,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.75.sp,
                                color = bannerFg,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr(
                            language,
                            "Dein Jahresrückblick $currentYear",
                            "თქვენი $currentYear ამბავი",
                            "你的 $currentYear 年度故事",
                            "Your $currentYear Story",
                            "Votre bilan $currentYear"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 19.sp,
                        letterSpacing = (-0.3).sp,
                        color = bannerFg,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tr(
                            language,
                            "Highlights, Statistiken & Star-Gewohnheiten entdecken",
                            "აღმოაჩინეთ თქვენი მაჩვენებლები, სტატისტიკა და ვარსკვლავების ჩვევები",
                            "探索你的高光时刻、数据统计与明星习惯",
                            "Discover your highlights, stats & star habits",
                            "Découvrez vos temps forts, stats et habitudes phares"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp,
                        color = if (isEInk) palette.mutedMeta else Color.White.copy(alpha = 0.88f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val bannerBtnContainer = if (isEInk) accentColor else Color.White
                val bannerBtnFg = if (isEInk) {
                    if (accentColor.luminance() > 0.58f) Color.Black else Color.White
                } else {
                    if (Color.White.luminance() > 0.58f && accentColor.luminance() > 0.58f) Color.Black else accentColor
                }
                FrequencyPrimaryButton(
                    text = tr(language, "Starten", "თამაში", "开始体验", "Play", "Lancer"),
                    onClick = onStartReview,
                    accentColor = accentColor,
                    iconVector = Icons.Default.PlayArrow,
                    containerColor = bannerBtnContainer,
                    contentColor = bannerBtnFg,
                    minHeight = 44.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}
