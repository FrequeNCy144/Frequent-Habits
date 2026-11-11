package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info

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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = if (isNegative) {
                    tr(
                        language,
                        "Mindestens $intervalDays Tage Pause dazwischen einhalten",
                        "მინიმუმ $intervalDays დღის ინტერვალი",
                        "两次之间至少保持 $intervalDays 天间隔",
                        "Keep at least $intervalDays days break in between"
                    )
                } else {
                    tr(language, "Alle ", "ყოველ ", "每 ", "Every ") + "$intervalDays " + tr(language, "Tage wiederholen", "დღეში ერთხელ", "天执行一次", "days")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Slider(
                value = intervalDays.toFloat(),
                onValueChange = { onIntervalDaysChange(it.toInt()) },
                valueRange = 2f..30f,
                steps = 27,
                colors = SliderDefaults.colors(
                    thumbColor = if (isNegative) HabitOrange else SuccessGreen,
                    activeTrackColor = if (isNegative) HabitOrange else SuccessGreen,
                    inactiveTrackColor = ProgressTrack
                )
            )
        }

        // Modus: Flexibel vs. Starrer Rhythmus (Alternate)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ProgressTrack,
            border = BorderStroke(
                width = if (hasIntervalRhythmError && isFlexibleInterval == null) 1.5.dp else 1.dp,
                color = if (hasIntervalRhythmError && isFlexibleInterval == null) FailedRed else AppBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(language, "Rhythmus-Verhalten:", "რიტმის რეჟიმი:", "节奏模式：", "Rhythm Behavior:"),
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
                                    "Rhythm Behavior: Flexible vs. Alternate"
                                ),
                                tr(
                                    language,
                                    "• Flexibel: Der Countdown startet jedes Mal neu ab dem Tag deiner letzten Absolvierung. (Ideal für Habits wie 'Pflanzen gießen' oder 'Autowäsche' – wenn du es 2 Tage später machst, verschiebt sich die nächste Fälligkeit automatisch weiter).\n\n" +
                                    "• Starr (Alternate): Der Rhythmus bleibt strikt im festen Kalender-Takt verankert (z. B. alle 3 Tage ab Startdatum), unabhängig davon, wann du das Habit tatsächlich absolvierst.",
                                    "• Flexible: The interval countdown resets from the day of your last actual completion.\n\n• Alternate: The schedule remains strictly anchored to fixed calendar intervals (e.g. every 3rd day from start date).",
                                    "• 灵活：倒计时在您每次实际完成该习惯后自动重置。（适合如‘给植物浇水’或‘洗车’——即使延迟2天完成，下一次的到期日也会随之自动顺延）。\n\n• 固定交替：从起始日期开始严格按固定时间轴推算（例如每3天一次），无论您实际何时标记完成，下一个固定节点都不变。",
                                    "• Flexible: The interval countdown resets each time from the day of your last completion. (Ideal for habits like 'Water plants' or 'Car wash' – if completed 2 days late, the next due date automatically shifts forward).\n\n" +
                                    "• Alternate (Fixed): The schedule stays strictly anchored to fixed calendar intervals (e.g. every 3rd day from start date), regardless of when you complete it."
                                )
                            )
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = TextSecondary.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                AppSegmentedButton(
                    options = listOf(
                        tr(language, "Flexibel", "მოქნილი", "灵活", "Flexible"),
                        tr(language, "Starr", "ფიქსირებული", "固定交替", "Alternate")
                    ),
                    selectedIndex = when (isFlexibleInterval) {
                        true -> 0
                        false -> 1
                        else -> -1
                    },
                    onOptionSelected = { index -> onIsFlexibleIntervalChange(index == 0) },
                    accentColor = activeColor,
                    testTagPrefix = "interval_mode"
                )

                if (hasIntervalRhythmError && isFlexibleInterval == null) {
                    Text(
                        text = tr(
                            language,
                            "Bitte wähle ein Rhythmus-Verhalten aus",
                            "გთხოვთ აირჩიოთ რიტმის რეჟიმი",
                            "请选择节奏模式",
                            "Please select a rhythm behavior"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = FailedRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
