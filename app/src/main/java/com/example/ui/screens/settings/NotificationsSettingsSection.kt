package com.example.ui.screens.settings

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tr
import com.example.ui.*
import com.example.ui.theme.*

@Composable
private fun frequencyNotificationSwitchColors(
    palette: FrequencyPalette,
    effectiveAccent: Color,
    onAccentColor: Color
): SwitchColors = frequencySwitchColors(effectiveAccent)

fun LazyListScope.notificationsSettingsSection(
    language: String,
    reviewNotificationsEnabled: Boolean,
    insightNotificationsEnabled: Boolean,
    monthlyReviewEnabled: Boolean,
    yearlyReviewEnabled: Boolean,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: (String) -> Unit
) {
    // Card 1: Master Benachrichtigungen
    item {
        val palette = rememberFrequencyPalette(accentColor)
        val effectiveAccent = accentColor
        val iconTint = palette.accentLuminous
        val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
        val switchColors = frequencyNotificationSwitchColors(palette, effectiveAccent, onAccentColor)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Notifications",
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.padding(end = 8.dp)) {
                            Text(
                                text = tr(language, "Gewohnheits-Erinnerungen", "ჩვევების შეხსენებები", "习惯提醒推送", "Habit Reminders Push"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tr(language, "Tägliche Push-Erinnerungen für deine aktiven Gewohnheiten", "ყოველდღიური push შეხსენებები", "日常习惯每日推送提醒", "Daily push reminders for your habits"),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta
                            )
                        }
                    }
                    Switch(
                        checked = reviewNotificationsEnabled && hasNotificationPermission,
                        onCheckedChange = { isChecked ->
                            if (isChecked) {
                                if (Build.VERSION.SDK_INT >= 33 && !hasNotificationPermission) {
                                    onRequestNotificationPermission("habits")
                                } else {
                                    viewModel.setReviewNotificationsEnabled(true)
                                }
                            } else {
                                viewModel.setReviewNotificationsEnabled(false)
                            }
                        },
                        colors = switchColors
                    )
                }
            }
        }
    }

    // Card 2: Smart Insights Push & Catch-Up Hinweise
    item {
        val catchUpInsightsEnabled = viewModel.catchUpInsightsEnabled.collectAsStateWithLifecycle().value
        val palette = rememberFrequencyPalette(accentColor)
        val effectiveAccent = accentColor
        val iconTint = palette.accentLuminous
        val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
        val switchColors = frequencyNotificationSwitchColors(palette, effectiveAccent, onAccentColor)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Insights",
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.padding(end = 8.dp)) {
                            Text(
                                text = tr(language, "Smart Insights Push", "ჭკვიანი ანალიტიკის Push", "智能洞察推送", "Smart Insights Push", "Smart Insights Push"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tr(
                                    language,
                                    "Push-Benachrichtigungen mit Erkenntnissen & Nachtrage-Hinweisen",
                                    "რეგულარული push შეტყობინებები მთავარი ანალიტიკით",
                                    "定期推送关键行为洞察与补录提醒",
                                    "Push notifications with behavioral insights & catch-up reminders",
                                    "Notifications push avec aperçus et rappels de rattrapage"
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta
                            )
                        }
                    }
                    Switch(
                        checked = insightNotificationsEnabled && hasNotificationPermission,
                        onCheckedChange = { isChecked ->
                            if (isChecked) {
                                if (Build.VERSION.SDK_INT >= 33 && !hasNotificationPermission) {
                                    onRequestNotificationPermission("insights")
                                } else {
                                    viewModel.setInsightNotificationsEnabled(true)
                                }
                            } else {
                                viewModel.setInsightNotificationsEnabled(false)
                            }
                        },
                        colors = switchColors
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = palette.borderSubtle)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = tr(
                                language,
                                "Nachtrage-Hinweise (In-App & Push)",
                                "შევსების მინიშნებები (In-App & Push)",
                                "待补录提醒（应用内及推送）",
                                "Catch-Up Reminders (In-App & Push)",
                                "Rappels de rattrapage (In-App et Push)"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(
                                language,
                                "Ausschalten, um keine Erinnerungen an offene Tage zu erhalten",
                                "გამორთეთ ღია დღეების შეხსენებების შესაწყვეტად",
                                "关闭后不再提醒补录过往未完成习惯",
                                "Turn off to stop reminders for open past days",
                                "Désactiver pour ne plus rappeler les jours ouverts"
                            ),
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta
                        )
                    }
                    Switch(
                        checked = catchUpInsightsEnabled,
                        onCheckedChange = { viewModel.setCatchUpInsightsEnabled(it) },
                        modifier = Modifier.testTag("toggle_notif_catch_up_insights"),
                        colors = switchColors
                    )
                }
            }
        }
    }

    // Card 3: Monatsrückblick
    item {
        val palette = rememberFrequencyPalette(accentColor)
        val effectiveAccent = accentColor
        val iconTint = palette.accentLuminous
        val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
        val switchColors = frequencyNotificationSwitchColors(palette, effectiveAccent, onAccentColor)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarViewMonth,
                            contentDescription = "Monthly",
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.padding(end = 8.dp)) {
                            Text(
                                text = tr(language, "Monatsrückblick (In-App & Push)", "თვის მიმოხილვა", "月度回顾", "Monthly Review (In-App & Push)"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tr(language, "Aktiviert den Monatsrückblick in der App sowie Push-Erinnerung", "ყოველთვიური სტატისტიკა და შეხსენება", "启用应用内月度回顾与推送提醒", "Enables monthly review in app & push reminder"),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta
                            )
                        }
                    }
                    Switch(
                        checked = monthlyReviewEnabled,
                        onCheckedChange = { viewModel.setMonthlyReviewEnabled(it) },
                        colors = switchColors
                    )
                }
            }
        }
    }

    // Card 4: Jahresrückblick
    item {
        val palette = rememberFrequencyPalette(accentColor)
        val effectiveAccent = accentColor
        val iconTint = palette.accentLuminous
        val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
        val switchColors = frequencyNotificationSwitchColors(palette, effectiveAccent, onAccentColor)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Yearly",
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.padding(end = 8.dp)) {
                            Text(
                                text = tr(language, "Jahresrückblick (In-App & Push)", "წლის მიმოხილვა", "年度回顾", "Yearly Review (In-App & Push)"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tr(language, "Aktiviert den großen Jahresrückblick in der App sowie Push-Erinnerung", "წლის შეჯამება და შეხსენება", "启用应用内年度回顾与推送提醒", "Enables year in review in app & push reminder"),
                                fontFamily = FrequencyBodyFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedMeta
                            )
                        }
                    }
                    Switch(
                        checked = yearlyReviewEnabled,
                        onCheckedChange = { viewModel.setYearlyReviewEnabled(it) },
                        colors = switchColors
                    )
                }
            }
        }
    }
}
