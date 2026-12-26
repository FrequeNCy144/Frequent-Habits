package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun HabitBottomNavigation(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    onAddClick: () -> Unit,
    language: String,
    redeemableRewardsCount: Int = 0
) {
    val items = listOf(
        Triple("TODAY", tr(language, "Heute", "დღეს", "今天", "Today", "Aujourd'hui"), R.drawable.ic_calendar),
        Triple("STATS", tr(language, "Statistik", "სტატისტიკა", "统计", "Stats", "Stats"), R.drawable.ic_bar_chart),
        Triple("PROFILE", tr(language, "Erfolge", "მიღწევები", "成就", "Awards", "Succès"), R.drawable.ic_trophy)
    )

    val palette = rememberFrequencyPalette(PrimaryViolet)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, bottom = 8.dp, top = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = palette.navBg,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(if (palette.isEInk) 1.5.dp else 1.dp, palette.navBorder),
            shadowElevation = if (palette.isEInk) 0.dp else 10.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (tabKey, label, icon) ->
                    val isSelected = selectedTab == tabKey
                    val activeFill = palette.accent
                    val activeRim = if (palette.isEInk) {
                        palette.navActiveBorder
                    } else {
                        lerp(activeFill, Color.White, 0.25f).copy(alpha = 0.45f)
                    }
                    val activeFg = if (activeFill.luminance() > 0.58f) Color.Black else Color.White
                    val unselectedFg = if (palette.isEInk) TextPrimary else TextPrimary.copy(alpha = 0.80f)
                    val navAnimSpec = if (palette.isEInk) snap<Color>() else tween(220)
                    val navBgColor by animateColorAsState(
                        targetValue = if (isSelected) activeFill else Color.Transparent,
                        animationSpec = navAnimSpec,
                        label = "navBg"
                    )
                    val navBorderColor by animateColorAsState(
                        targetValue = if (isSelected) activeRim else Color.Transparent,
                        animationSpec = navAnimSpec,
                        label = "navBorder"
                    )
                    val navContentColor by animateColorAsState(
                        targetValue = if (isSelected) activeFg else unselectedFg,
                        animationSpec = navAnimSpec,
                        label = "navContent"
                    )

                    Row(
                        modifier = Modifier
                            .testTag("nav_${tabKey.lowercase()}")
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(navBgColor)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = if (palette.isEInk) 1.5.dp else 1.dp,
                                        color = navBorderColor,
                                        shape = RoundedCornerShape(17.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onTabSelected(tabKey) }
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                painter = painterResource(id = icon),
                                contentDescription = label,
                                tint = navContentColor,
                                modifier = Modifier.size(19.dp)
                            )
                            if (tabKey == "PROFILE" && redeemableRewardsCount > 0 && !isSelected) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 3.dp, y = (-2).dp)
                                        .size(7.dp)
                                        .background(HabitStreakFlame, androidx.compose.foundation.shape.CircleShape)
                                )
                            }
                        }
                        Text(
                            text = label,
                            color = navContentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}
