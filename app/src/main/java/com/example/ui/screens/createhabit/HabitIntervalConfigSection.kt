package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.theme.*

@Composable
fun HabitIntervalConfigSection(
    language: String,
    intervalDays: Int,
    onIntervalDaysChange: (Int) -> Unit,
    isFlexibleInterval: Boolean?,
    onIsFlexibleIntervalChange: (Boolean) -> Unit,
    hasIntervalRhythmError: Boolean = false,
    activeColor: Color,
    isNegative: Boolean,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> }
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val sliderAccent = if (isEInk) Color(0xFF111115) else if (isNegative) HabitOrange else activeColor
    val containerColor = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.55f)
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    val trackInactive = if (isEInk) Color(0xFFD4D4D8) else ProgressTrack

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Interval Slider Card (matches HabitPeriodicTargetCard)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            border = BorderStroke(if (isEInk) 1.2.dp else 1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isNegative) {
                            tr(
                                language,
                                "Mindestpause zwischen Vorfällen",
                                "მინიმალური ინტერვალი",
                                "两次之间最少间隔",
                                "Minimum break between",
                                "Pause minimale entre"
                            )
                        } else {
                            tr(
                                language,
                                "Wiederholungs-Intervall",
                                "განმეორების ინტერვალი",
                                "重复间隔天数",
                                "Repeat interval",
                                "Intervalle de répétition"
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = sliderAccent.copy(alpha = if (isEInk) 0.1f else 0.14f),
                        border = BorderStroke(1.dp, sliderAccent.copy(alpha = if (isEInk) 1f else 0.35f))
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Alle $intervalDays T.",
                                "ყოველ $intervalDays დღ.",
                                "每 $intervalDays 天",
                                "Every $intervalDays d",
                                "Tous les $intervalDays j"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = sliderAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Slider(
                    value = intervalDays.toFloat(),
                    onValueChange = { onIntervalDaysChange(it.toInt().coerceIn(2, 30)) },
                    valueRange = 2f..30f,
                    steps = 27,
                    colors = SliderDefaults.colors(
                        thumbColor = sliderAccent,
                        activeTrackColor = sliderAccent,
                        inactiveTrackColor = trackInactive
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2. Rhythm Behavior Card (matches HabitPeriodicConfigSection)
        val rhythmBorderColor = when {
            hasIntervalRhythmError && isFlexibleInterval == null -> FailedRed
            isEInk -> Color(0xFF111115)
            else -> AppBorder
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppCard, RoundedCornerShape(16.dp))
                .border(
                    width = if ((hasIntervalRhythmError && isFlexibleInterval == null) || isEInk) 1.5.dp else 1.dp,
                    color = rhythmBorderColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(
                        language,
                        "Rhythmus-Verhalten:",
                        "რიტმის რეჟიმი:",
                        "节奏模式：",
                        "Rhythm Behavior:",
                        "Comportement du rythme :"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (hasIntervalRhythmError && isFlexibleInterval == null) FailedRed else TextPrimary
                )

                IconButton(
                    onClick = {
                        onShowInfoDialog(
                            tr(
                                language,
                                "Rhythmus-Verhalten: Flexibel vs. Starr",
                                "რიტმის რეჟიმი: მოქნილი vs ფიქსირებული",
                                "节奏模式：灵活 vs 固定交替",
                                "Rhythm Behavior: Flexible vs. Alternate",
                                "Comportement du rythme : Flexible vs Fixe"
                            ),
                            tr(
                                language,
                                "• Flexibel: Der Countdown startet jedes Mal neu ab dem Tag deiner letzten Absolvierung. (Ideal für Habits wie 'Pflanzen gießen' oder 'Autowäsche' – wenn du es 2 Tage später machst, verschiebt sich die nächste Fälligkeit automatisch weiter).\n\n" +
                                    "• Starr (Alternate): Der Rhythmus bleibt strikt im festen Kalender-Takt verankert (z. B. alle 3 Tage ab Startdatum), unabhängig davon, wann du das Habit tatsächlich absolvierst.",
                                "• მოქნილი: ათვლა იწყება ყოველი ბოლო შესრულების დღიდან.\n\n• ფიქსირებული: გრაფიკი მიბმულია საწყის თარიღზე (მაგ. ყოველ მე-3 დღეს).",
                                "• 灵活：倒计时在您每次实际完成该习惯后自动重置。（适合如‘给植物浇水’或‘洗车’——即使延迟2天完成，下一次的到期日也会随之自动顺延）。\n\n• 固定交替：从起始日期开始严格按固定时间轴推算（例如每3天一次），无论您实际何时标记完成，下一个固定节点都不变。",
                                "• Flexible: The interval countdown resets each time from the day of your last completion. (Ideal for habits like 'Water plants' or 'Car wash' – if completed 2 days late, the next due date automatically shifts forward).\n\n" +
                                    "• Alternate (Fixed): The schedule stays strictly anchored to fixed calendar intervals (e.g. every 3rd day from start date), regardless of when you complete it.",
                                "• Flexible : le compte à rebours repart à zéro après chaque validation (idéal pour arroser les plantes ou laver la voiture).\n\n• Fixe (Alterné) : le rythme reste strictement calé sur le calendrier à partir de la date de début."
                            )
                        )
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = tr(language, "Info", "ინფო", "说明", "Info", "Info"),
                        tint = TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AppSegmentedButton(
                options = listOf(
                    tr(language, "Flexibel", "მოქნილი", "灵活", "Flexible", "Flexible"),
                    tr(language, "Starr", "ფიქსირებული", "固定交替", "Alternate", "Fixe")
                ),
                selectedIndex = when (isFlexibleInterval) {
                    true -> 0
                    false -> 1
                    else -> -1
                },
                onOptionSelected = { index -> onIsFlexibleIntervalChange(index == 0) },
                accentColor = effectiveAccent,
                testTagPrefix = "interval_mode"
            )

            if (hasIntervalRhythmError && isFlexibleInterval == null) {
                Text(
                    text = tr(
                        language,
                        "Bitte wähle ein Rhythmus-Verhalten aus",
                        "გთხოვთ აირჩიოთ რიტმის რეჟიმი",
                        "请选择节奏模式",
                        "Please select a rhythm behavior",
                        "Veuillez choisir un comportement"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = FailedRed,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
