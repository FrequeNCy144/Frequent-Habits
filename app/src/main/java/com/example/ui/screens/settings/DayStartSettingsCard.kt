package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NightsStay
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
import com.example.data.EffectiveDateHelper
import com.example.tr
import com.example.ui.DayStartChangeImpact
import com.example.ui.HabitsViewModel
import com.example.ui.applyDayStartHour
import com.example.ui.components.InfoIconButton
import com.example.ui.dialogs.ExplanationDialog
import com.example.ui.previewDayStartHourChange
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DayStartSettingsCard(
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

    val dayStartHour by viewModel.dayStartHour.collectAsStateWithLifecycle()
    val todayDateStr by viewModel.todayDateString.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    var sliderHour by remember(dayStartHour) { mutableFloatStateOf(dayStartHour.toFloat()) }
    var isUpdating by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var pendingChange by remember { mutableStateOf<Pair<Int, DayStartChangeImpact>?>(null) }

    val previewHour = sliderHour.roundToInt()
        .coerceIn(EffectiveDateHelper.MIN_HOUR, EffectiveDateHelper.MAX_HOUR)

    fun requestHourChange(newHour: Int) {
        val clamped = newHour.coerceIn(EffectiveDateHelper.MIN_HOUR, EffectiveDateHelper.MAX_HOUR)
        sliderHour = clamped.toFloat()
        if (isUpdating || clamped == dayStartHour) return
        isUpdating = true
        coroutineScope.launch {
            try {
                val impact = viewModel.previewDayStartHourChange(clamped)
                if (impact.isBackwardJump && (impact.affectedLogsAndNotesCount > 0 || impact.affectedHabitsCount > 0)) {
                    pendingChange = clamped to impact
                    isUpdating = false
                } else {
                    viewModel.applyDayStartHour(
                        newHour = clamped,
                        migrateAfterMidnightEntries = false,
                        onCompleted = { isUpdating = false }
                    )
                }
            } catch (_: Throwable) {
                sliderHour = dayStartHour.toFloat()
                isUpdating = false
            }
        }
    }

    val previewTodayDateStr = remember(previewHour, todayDateStr) {
        if (previewHour == dayStartHour) {
            todayDateStr
        } else {
            EffectiveDateHelper.computeEffectiveDateForHour(previewHour).toString()
        }
    }

    val formattedPreviewDate = remember(previewTodayDateStr, language) {
        try {
            val loc = when (language) {
                "de" -> Locale.GERMANY
                "zh" -> Locale.SIMPLIFIED_CHINESE
                "fr" -> Locale.FRANCE
                "ru" -> Locale.forLanguageTag("ru")
                else -> Locale.US
            }
            val pat = if (language == "ru") "EEE, d MMM" else "EEE, d. MMM"
            LocalDate.parse(previewTodayDateStr).format(DateTimeFormatter.ofPattern(pat, loc))
        } catch (_: Exception) {
            previewTodayDateStr
        }
    }

    val formattedCutoff = remember(previewHour) {
        String.format(Locale.US, "%02d:00", previewHour)
    }
    val formattedCutoffLabel = if (language == "de") "$formattedCutoff Uhr" else formattedCutoff

    val cardTitle = tr(
        language,
        "Tagesbeginn",
        "დღის დასაწყისი",
        "每日起始时间",
        "Day Start",
        "Début de journée"
    )
    val infoTitle = tr(
        language,
        "Tagesbeginn (Nachteulen-Modus)",
        "დღის დასაწყისი (ღამის რეჟიმი)",
        "每日起始时间（夜猫子模式）",
        "Day Start (Night Owl Mode)",
        "Début de journée (Mode couche-tard)"
    )
    val infoExplanation = dayStartInfoExplanation(language)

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
                        imageVector = Icons.Default.NightsStay,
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
                    val isOffsetActive = previewHour > 0
                    Surface(
                        shape = FrequencyShapes.ChipShape,
                        color = if (isOffsetActive) effectiveAccent else palette.elevatedBg,
                        border = BorderStroke(
                            width = if (isEInk) 1.25.dp else 1.dp,
                            color = if (isOffsetActive) selectedRim else palette.border
                        )
                    ) {
                        Text(
                            text = formattedCutoffLabel,
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isOffsetActive) onAccent else TextPrimary,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("day_start_value_label")
                        )
                    }

                    InfoIconButton(
                        title = infoTitle,
                        explanation = infoExplanation,
                        onClick = { _, _ -> showInfoDialog = true },
                        accentColor = effectiveAccent,
                        modifier = Modifier.testTag("day_start_info_btn")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = tr(
                    language,
                    "Verschiebe den Tageswechsel für späte Abende zwischen 00:00 und 16:00 Uhr.",
                    "გადაწიეთ დღის შეცვლის დრო 00:00-დან 16:00-მდე გვიანი საღამოებისთვის.",
                    "为熬夜作息将新习惯日切换时间延后（00:00–16:00）。",
                    "Shift when a new habit day begins for late nights (00:00–16:00).",
                    "Décalez le début de votre journée d'habitudes entre 00:00 et 16:00."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedMeta
            )

            Spacer(modifier = Modifier.height(10.dp))

            FrequencySlider(
                value = sliderHour,
                onValueChange = { if (!isUpdating) sliderHour = it },
                onValueChangeFinished = {
                    requestHourChange(sliderHour.roundToInt())
                },
                valueRange = EffectiveDateHelper.MIN_HOUR.toFloat()..EffectiveDateHelper.MAX_HOUR.toFloat(),
                steps = (EffectiveDateHelper.MAX_HOUR - EffectiveDateHelper.MIN_HOUR) - 1,
                enabled = !isUpdating,
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth(),
                testTag = "day_start_slider"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "00:00", fontFamily = FrequencyDisplayFontFamily, style = MaterialTheme.typography.labelSmall, color = palette.mutedMeta)
                Text(text = "08:00", fontFamily = FrequencyDisplayFontFamily, style = MaterialTheme.typography.labelSmall, color = palette.mutedMeta)
                Text(text = "16:00", fontFamily = FrequencyDisplayFontFamily, style = MaterialTheme.typography.labelSmall, color = palette.mutedMeta)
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(
                                language,
                                "Aktiver Habit-Tag: $formattedPreviewDate",
                                "აქტიური დღე: $formattedPreviewDate",
                                "当前习惯日：$formattedPreviewDate",
                                "Active habit day: $formattedPreviewDate",
                                "Jour actif : $formattedPreviewDate"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = iconTint,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val prevMinuteEnd = String.format(Locale.US, "%02d:59", (previewHour - 1).coerceAtLeast(0))
                        Text(
                            text = if (previewHour > 0) {
                                tr(
                                    language,
                                    "00:00–$prevMinuteEnd Uhr zählen noch zum Vortag.",
                                    "00:00–$prevMinuteEnd ჩანაწერები კვლავ წინა დღეს ჩაითვლება.",
                                    "00:00–$prevMinuteEnd 之间的打卡仍计入前一天。",
                                    "00:00–$prevMinuteEnd still counts toward the previous day.",
                                    "00:00–$prevMinuteEnd compte encore pour la veille."
                                )
                            } else {
                                tr(
                                    language,
                                    "Standard: Jeder neue Tag startet um Mitternacht.",
                                    "სტანდარტი: ყოველი ახალი დღე იწყება შუაღამეს.",
                                    "默认设置：每天在零点准时切换到新的一天。",
                                    "Default: Each new habit day starts at midnight.",
                                    "Par défaut : chaque nouvelle journée commence à minuit."
                                )
                            },
                            fontFamily = FrequencyBodyFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedMeta,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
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

    val activePending = pendingChange
    if (activePending != null) {
        DayStartMigrationDialog(
            language = language,
            targetHour = activePending.first,
            impact = activePending.second,
            accentTint = effectiveAccent,
            accentColor = accentColor,
            onDismiss = {
                pendingChange = null
                sliderHour = dayStartHour.toFloat()
            },
            onKeepTimeOnly = {
                val targetHour = activePending.first
                pendingChange = null
                isUpdating = true
                viewModel.applyDayStartHour(
                    newHour = targetHour,
                    migrateAfterMidnightEntries = false,
                    onCompleted = { isUpdating = false }
                )
            },
            onMoveAndApply = {
                val targetHour = activePending.first
                pendingChange = null
                isUpdating = true
                viewModel.applyDayStartHour(
                    newHour = targetHour,
                    migrateAfterMidnightEntries = true,
                    onCompleted = { isUpdating = false }
                )
            }
        )
    }
}
