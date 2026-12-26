package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FrequencyPreset
import com.example.data.PendingWindowPreferences
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.components.InfoIconButton
import com.example.ui.dialogs.ExplanationDialog
import com.example.ui.setPendingWindowDays
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun PendingWindowSettingsCard(
    language: String,
    accentColor: Color = PrimaryViolet,
    viewModel: HabitsViewModel
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val onAccent = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) lerp(effectiveAccent, Color.Black, 0.35f) else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val iconTint = palette.accentLuminous

    val windowDays by viewModel.pendingWindowDays.collectAsStateWithLifecycle()
    val disciplineSettings by viewModel.disciplineSettings.collectAsStateWithLifecycle()
    var sliderDays by remember(windowDays) { mutableFloatStateOf(windowDays.toFloat()) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var pendingWindowTarget by remember { mutableStateOf<Int?>(null) }

    val previewDays = sliderDays.roundToInt()
        .coerceIn(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.MAX_WINDOW_DAYS)

    val cardTitle = tr(
        language,
        "Nachtrage-Zeitfenster",
        "შევსების ფანჯარა",
        "补录缓冲窗口",
        "Catch-Up Window",
        "Fenêtre de rattrapage"
    )
    val infoTitle = tr(
        language,
        "Gleitendes Nachtrage-Zeitfenster",
        "მოქნილი შევსების ფანჯარა",
        "滚动待完成补录窗口",
        "Rolling Catch-Up Window",
        "Fenêtre glissante de rattrapage"
    )
    val infoExplanation = tr(
        language,
        "Bestimmt, wie viele Tage (inkl. heute) offene Gewohnheiten noch nachtragbar bleiben, bevor sie automatisch als gescheitert gelten.\n\n• 7 Tage (Standard): Heute plus die letzten 6 Tage bleiben offen.\n• Offene Tage pausieren deine Serie (gestrichelte Flamme), ohne sie zu unterbrechen.\n• 1 Tag: Klassischer Modus — nicht abgehakte Tage scheitern direkt nach Tageswechsel.",
        "განსაზღვრავს, რამდენი დღის განმავლობაში (დღევანდელის ჩათვლით) რჩება შეუსრულებელი ჩვევები ღია, სანამ გაცდენილად ჩაითვლება.\n\n• 7 დღე (სტანდარტული): დღეს და ბოლო 6 დღე.\n• ღია დღეები აჩერებს სერიას გაწყვეტის გარეშე.",
        "设置未打卡习惯可保持「待补录」状态的天数（含今天），超期后才自动判定为未达成。\n\n• 7天（默认）：今天及过去6天保持待补录。\n• 待补录天数会暂停连胜（虚线火焰）而不会直接清零。",
        "Controls how many days (including today) unlogged habits stay open for catch-up before automatically turning missed.\n\n• 7 days (default): Today plus the last 6 days stay open.\n• Open days pause your streak (dashed flame) without breaking it.\n• 1 day: Strict midnight mode — unlogged days turn missed immediately at day roll-over.",
        "Définit combien de jours (aujourd'hui inclus) les habitudes non saisies restent ouvertes avant d'être marquées comme échouées.\n\n• 7 jours (défaut) : aujourd'hui plus les 6 derniers jours.\n• Les jours ouverts suspendent la série (flamme en pointillés) sans la casser."
    )

    val valuePillLabel = tr(
        language,
        if (previewDays == 1) "1 Tag" else "$previewDays Tage",
        "$previewDays დღე",
        "$previewDays 天",
        if (previewDays == 1) "1 Day" else "$previewDays Days",
        if (previewDays == 1) "1 Jour" else "$previewDays Jours"
    )

    val pastDaysCount = (previewDays - 1).coerceAtLeast(0)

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = cardTitle,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val isNonDefault = previewDays != PendingWindowPreferences.DEFAULT_WINDOW_DAYS
                    Surface(
                        shape = FrequencyShapes.ChipShape,
                        color = if (isNonDefault) effectiveAccent else palette.elevatedBg,
                        border = BorderStroke(
                            width = if (isEInk) 1.25.dp else 1.dp,
                            color = if (isNonDefault) selectedRim else palette.border
                        )
                    ) {
                        Text(
                            text = valuePillLabel,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isNonDefault) onAccent else TextPrimary,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("pending_window_value_label")
                        )
                    }

                    InfoIconButton(
                        title = infoTitle,
                        explanation = infoExplanation,
                        onClick = { _, _ -> showInfoDialog = true },
                        accentColor = effectiveAccent,
                        modifier = Modifier.testTag("pending_window_info_btn")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = tr(
                    language,
                    "Wie lange vergessene Einträge offen bleiben, bevor sie als gescheitert zählen.",
                    "რამდენ ხანს რჩება გამოტოვებული ჩანაწერები ღია, სანამ ჩავარდნილად ჩაითვლება.",
                    "忘记打卡的记录在自动判定为未达成前可保留待补录的天数。",
                    "How long unlogged habits stay open before turning missed automatically.",
                    "Durée pendant laquelle les habitudes non saisies restent ouvertes avant d'échouer."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )

            Spacer(modifier = Modifier.height(10.dp))

            FrequencySlider(
                value = sliderDays,
                onValueChange = { sliderDays = it },
                onValueChangeFinished = {
                    val target = sliderDays.roundToInt()
                        .coerceIn(PendingWindowPreferences.MIN_WINDOW_DAYS, PendingWindowPreferences.MAX_WINDOW_DAYS)
                    sliderDays = target.toFloat()
                    if (target != windowDays) {
                        if (disciplineSettings.resolvedPreset != FrequencyPreset.CUSTOM) {
                            pendingWindowTarget = target
                        } else {
                            viewModel.setPendingWindowDays(target)
                        }
                    }
                },
                valueRange = PendingWindowPreferences.MIN_WINDOW_DAYS.toFloat()..PendingWindowPreferences.MAX_WINDOW_DAYS.toFloat(),
                steps = (PendingWindowPreferences.MAX_WINDOW_DAYS - PendingWindowPreferences.MIN_WINDOW_DAYS) - 1,
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth(),
                testTag = "pending_window_slider"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "1 Tag", "1 დღე", "1天", "1d", "1j"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta
                )
                Text(
                    text = tr(language, "15 Tage", "15 დღე", "15天", "15d", "15j"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta
                )
                Text(
                    text = tr(language, "30 Tage", "30 დღე", "30天", "30d", "30j"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedMeta
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = palette.elevatedBg,
                shape = FrequencyShapes.ControlShape,
                border = BorderStroke(
                    if (isEInk) 1.25.dp else 1.dp,
                    palette.border
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (pastDaysCount == 0) {
                            tr(
                                language,
                                "Nur heute offen (kein Rückstau)",
                                "მხოლოდ დღეს ღია",
                                "仅今天待办（零点即结算）",
                                "Only today stays open (strict midnight)",
                                "Seul aujourd'hui reste ouvert"
                            )
                        } else {
                            tr(
                                language,
                                "Heute + letzte $pastDaysCount Tage nachtragbar",
                                "დღეს + ბოლო $pastDaysCount დღე ღიაა",
                                "今天 + 过去 $pastDaysCount 天可补录",
                                "Today + past $pastDaysCount days open",
                                "Aujourd'hui + $pastDaysCount jours passés"
                            )
                        },
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }

    pendingWindowTarget?.let { target ->
        PresetBreakConfirmDialog(
            currentPresetName = disciplineSettings.displayPresetName(),
            settingLabel = cardTitle,
            language = language,
            accentColor = accentColor,
            onDismiss = {
                sliderDays = windowDays.toFloat()
                pendingWindowTarget = null
            },
            onConfirm = {
                pendingWindowTarget = null
                viewModel.setPendingWindowDays(target)
            }
        )
    }

    if (showInfoDialog) {
        ExplanationDialog(
            title = infoTitle,
            explanation = infoExplanation,
            language = language,
            accentColor = accentColor,
            onDismiss = { showInfoDialog = false }
        )
    }
}
