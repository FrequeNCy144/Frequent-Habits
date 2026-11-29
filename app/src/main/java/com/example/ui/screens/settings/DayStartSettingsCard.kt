package com.example.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

private val DAY_START_PRESETS = listOf(0, 2, 4, 6)

@Composable
fun DayStartSettingsCard(
    language: String,
    viewModel: HabitsViewModel
) {
    val isEInk = LocalEInkMode.current
    val strokeWidth = if (isEInk) 1.5.dp else 1.dp
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    val accentTint = if (isEInk) Color(0xFF111115) else PrimaryViolet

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
                else -> Locale.US
            }
            LocalDate.parse(previewTodayDateStr).format(DateTimeFormatter.ofPattern("EEE, d. MMM", loc))
        } catch (_: Exception) {
            previewTodayDateStr
        }
    }

    val formattedCutoff = remember(previewHour) {
        String.format(Locale.US, "%02d:00", previewHour)
    }
    val formattedCutoffLabel = if (language == "de") "$formattedCutoff Uhr" else formattedCutoff

    val decreaseDesc = tr(language, "Stunde verringern", "საათის შემცირება", "减少一小时", "Decrease hour", "Diminuer l'heure")
    val increaseDesc = tr(language, "Stunde erhöhen", "საათის გაზრდა", "增加一小时", "Increase hour", "Augmenter l'heure")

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

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(strokeWidth, borderColor, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row: icon + title on left, crisp cutoff pill + info button on right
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
                        tint = accentTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = cardTitle,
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
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isOffsetActive && isEInk -> Color(0xFF111115)
                            isOffsetActive -> PrimaryViolet.copy(alpha = 0.14f)
                            else -> AppBg
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isOffsetActive && isEInk -> Color(0xFF111115)
                                isOffsetActive -> PrimaryViolet.copy(alpha = 0.45f)
                                else -> borderColor
                            }
                        )
                    ) {
                        Text(
                            text = formattedCutoffLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isOffsetActive && isEInk -> Color.White
                                isOffsetActive -> PrimaryViolet
                                else -> TextPrimary
                            },
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("day_start_value_label")
                        )
                    }

                    InfoIconButton(
                        title = infoTitle,
                        explanation = infoExplanation,
                        onClick = { _, _ -> showInfoDialog = true },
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
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Quick preset pills matching Settings FilterChip style
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DAY_START_PRESETS.forEach { presetHour ->
                    val selected = previewHour == presetHour
                    val presetText = String.format(Locale.US, "%02d:00", presetHour)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            selected && isEInk -> Color(0xFF111115)
                            selected -> PrimaryViolet.copy(alpha = 0.16f)
                            else -> AppBg
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else strokeWidth,
                            color = when {
                                selected -> accentTint
                                else -> borderColor
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isUpdating, role = Role.Button) {
                                requestHourChange(presetHour)
                            }
                            .testTag("day_start_preset_$presetHour")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = presetText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    selected && isEInk -> Color.White
                                    selected -> PrimaryViolet
                                    else -> TextPrimary
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fine control: accessible -/+ buttons flanking the Material 3 Slider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val canMinus = !isUpdating && dayStartHour > EffectiveDateHelper.MIN_HOUR
                DayStartStepButton(
                    icon = Icons.Default.Remove,
                    enabled = canMinus,
                    contentDesc = decreaseDesc,
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    onClick = { requestHourChange(dayStartHour - 1) },
                    modifier = Modifier.testTag("day_start_minus_btn")
                )

                Slider(
                    value = sliderHour,
                    onValueChange = { if (!isUpdating) sliderHour = it },
                    onValueChangeFinished = {
                        requestHourChange(sliderHour.roundToInt())
                    },
                    valueRange = EffectiveDateHelper.MIN_HOUR.toFloat()..EffectiveDateHelper.MAX_HOUR.toFloat(),
                    steps = (EffectiveDateHelper.MAX_HOUR - EffectiveDateHelper.MIN_HOUR) - 1,
                    enabled = !isUpdating,
                    colors = SliderDefaults.colors(
                        thumbColor = accentTint,
                        activeTrackColor = accentTint,
                        inactiveTrackColor = if (isEInk) Color(0xFFD6D6DC) else ProgressTrack,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("day_start_slider")
                )

                val canPlus = !isUpdating && dayStartHour < EffectiveDateHelper.MAX_HOUR
                DayStartStepButton(
                    icon = Icons.Default.Add,
                    enabled = canPlus,
                    contentDesc = increaseDesc,
                    strokeWidth = strokeWidth,
                    borderColor = borderColor,
                    onClick = { requestHourChange(dayStartHour + 1) },
                    modifier = Modifier.testTag("day_start_plus_btn")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Soft live preview strip matching BehaviorGameModeCard status pane
            Surface(
                color = if (isEInk) Color(0xFFF3F3F6) else PrimaryViolet.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                border = if (isEInk) BorderStroke(1.dp, Color(0xFF111115)) else null,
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
                        tint = accentTint,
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
                            style = MaterialTheme.typography.labelMedium,
                            color = accentTint,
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
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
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
            onDismiss = { showInfoDialog = false }
        )
    }

    val activePending = pendingChange
    if (activePending != null) {
        DayStartMigrationDialog(
            language = language,
            targetHour = activePending.first,
            impact = activePending.second,
            accentTint = accentTint,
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

@Composable
private fun DayStartStepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    contentDesc: String,
    strokeWidth: androidx.compose.ui.unit.Dp,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AppBg,
        border = BorderStroke(strokeWidth, if (enabled) borderColor else borderColor.copy(alpha = 0.45f)),
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = contentDesc }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.35f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

