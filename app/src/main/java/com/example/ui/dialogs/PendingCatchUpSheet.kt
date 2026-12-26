package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.tr
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingCatchUpSheet(
    summary: PendingCatchUpSummary,
    allLogs: List<HabitLog>,
    language: String,
    accentColor: Color,
    initialFilterHabitId: Int? = null,
    initialFilterFolder: HabitFolder? = null,
    todayDateString: String = EffectiveDateHelper.todayString(),
    pauseCreditState: PauseCreditState = PauseCreditState(),
    onDismiss: () -> Unit,
    onComplete: (PendingCatchUpEntry) -> Unit,
    onFail: (PendingCatchUpEntry) -> Unit,
    onPause: (PendingCatchUpEntry) -> Unit = {},
    onRest: (PendingCatchUpEntry) -> Unit = {},
    onLogNumeric: (PendingCatchUpEntry, Float) -> Unit,
    onNavigateToDate: ((String) -> Unit)? = null
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val isLightMode = !isEInk && !palette.isDark
    val effectiveAccent = palette.accent
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val selectedRim = if (isEInk) palette.accentLuminous else lerp(effectiveAccent, Color.White, 0.25f).copy(alpha = 0.45f)
    val amberTint = if (isEInk || isLightMode) Color(0xFFD97706) else Color(0xFFFACC15)

    var filterHabitId by remember(initialFilterHabitId, initialFilterFolder?.id) { mutableStateOf(initialFilterHabitId) }
    var filterFolderId by remember(initialFilterHabitId, initialFilterFolder?.id) {
        mutableStateOf(if (initialFilterHabitId == null) initialFilterFolder?.id else null)
    }
    var numericInputTarget by remember { mutableStateOf<PendingCatchUpEntry?>(null) }

    val initialHabitName = remember(initialFilterHabitId, summary.pastEntries) {
        initialFilterHabitId?.let { id ->
            summary.pastEntries.firstOrNull { it.habit.id == id }?.habit?.name
        }
    }

    val displayedEntries = remember(summary.pastEntries, filterHabitId, filterFolderId) {
        val hId = filterHabitId
        val fId = filterFolderId
        when {
            hId != null -> summary.pastEntries.filter { it.habit.id == hId }
            fId != null -> summary.pastEntries.filter { it.habit.folderId == fId }
            else -> summary.pastEntries
        }
    }

    val groupedEntries = remember(displayedEntries) {
        displayedEntries.groupBy { it.dateStr }.entries.toList()
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardBg,
        contentColor = TextPrimary,
        shape = FrequencyShapes.SheetShape,
        dragHandle = { StandardSheetDragHandle() },
        modifier = Modifier.testTag("pending_catch_up_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            amberTint.copy(alpha = if (isEInk) 0.12f else 0.16f),
                            CircleShape
                        )
                        .border(
                            width = if (isEInk) 1.4.dp else 1.dp,
                            color = amberTint.copy(alpha = if (isEInk) 0.90f else 0.42f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = amberTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            language,
                            "Offene Tage nachtragen",
                            "ღია დღეების შევსება",
                            "补录待完成天数",
                            "Catch Up Open Days",
                            "Rattraper les jours ouverts"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr(
                            language,
                            "${displayedEntries.size} offen",
                            "${displayedEntries.size} ღია",
                            "共 ${displayedEntries.size} 项待补录",
                            "${displayedEntries.size} open",
                            "${displayedEntries.size} ouvert(s)"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FrequencyBodyFontFamily,
                        color = palette.mutedMeta
                    )
                }
            }

            if (initialFilterHabitId != null || initialFilterFolder != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (initialFilterHabitId != null) {
                        val isHabitSelected = filterHabitId == initialFilterHabitId
                        Surface(
                            shape = FrequencyShapes.ChipShape,
                            color = if (isHabitSelected) effectiveAccent else palette.elevatedBg,
                            border = BorderStroke(
                                width = if (isHabitSelected || isEInk) 1.5.dp else 1.dp,
                                color = if (isHabitSelected) selectedRim else palette.border
                            ),
                            modifier = Modifier
                                .clip(FrequencyShapes.ChipShape)
                                .clickable {
                                    filterHabitId = initialFilterHabitId
                                    filterFolderId = null
                                }
                                .testTag("catch_up_filter_habit")
                        ) {
                            Text(
                                text = initialHabitName ?: tr(language, "Dieses Habit", "ეს ჩვევა", "仅此习惯", "This habit", "Cette habitude"),
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isHabitSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isHabitSelected) onAccentColor else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                    if (initialFilterFolder != null) {
                        val isFolderSelected = filterFolderId == initialFilterFolder.id && filterHabitId == null
                        Surface(
                            shape = FrequencyShapes.ChipShape,
                            color = if (isFolderSelected) effectiveAccent else palette.elevatedBg,
                            border = BorderStroke(
                                width = if (isFolderSelected || isEInk) 1.5.dp else 1.dp,
                                color = if (isFolderSelected) selectedRim else palette.border
                            ),
                            modifier = Modifier
                                .clip(FrequencyShapes.ChipShape)
                                .clickable {
                                    filterHabitId = null
                                    filterFolderId = initialFilterFolder.id
                                }
                                .testTag("catch_up_filter_folder")
                        ) {
                            Text(
                                text = initialFilterFolder.name,
                                fontFamily = FrequencyDisplayFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isFolderSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isFolderSelected) onAccentColor else TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                    val isAllSelected = filterHabitId == null && filterFolderId == null
                    Surface(
                        shape = FrequencyShapes.ChipShape,
                        color = if (isAllSelected) effectiveAccent else palette.elevatedBg,
                        border = BorderStroke(
                            width = if (isAllSelected || isEInk) 1.5.dp else 1.dp,
                            color = if (isAllSelected) selectedRim else palette.border
                        ),
                        modifier = Modifier
                            .clip(FrequencyShapes.ChipShape)
                            .clickable {
                                filterHabitId = null
                                filterFolderId = null
                            }
                            .testTag("catch_up_filter_all")
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Alle (${summary.pastPendingCount})",
                                "ყველა (${summary.pastPendingCount})",
                                "全部 (${summary.pastPendingCount})",
                                "All (${summary.pastPendingCount})",
                                "Tout (${summary.pastPendingCount})"
                            ),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isAllSelected) onAccentColor else TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (displayedEntries.isEmpty()) {
                val successColor = if (isEInk) Color(0xFF047857) else SuccessGreen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .frequencyCardSurface(
                            palette = palette,
                            shape = FrequencyShapes.HeroCardShape,
                            accentTint = successColor,
                            tintStrength = 0.08f,
                            borderColor = successColor.copy(alpha = if (isEInk) 0.85f else 0.40f)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = successColor,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = tr(
                                language,
                                "Alles nachgetragen!",
                                "ყველაფერი შევსებულია!",
                                "已全部补录完成！",
                                "All caught up!",
                                "Tout est à jour !"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            } else {
                val today = remember(todayDateString) {
                    try { LocalDate.parse(todayDateString) } catch (_: Exception) { EffectiveDateHelper.today() }
                }
                val windowDays = PendingWindowPreferences.currentWindowDays()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    groupedEntries.forEach { (dateStr, dayEntries) ->
                        item(key = "header_$dateStr") {
                            CatchUpDateHeader(
                                dateStr = dateStr,
                                count = dayEntries.size,
                                today = today,
                                windowDays = windowDays,
                                language = language,
                                amberTint = amberTint,
                                palette = palette,
                                entries = dayEntries,
                                onNavigateToDate = if (onNavigateToDate != null) {
                                    { targetDate ->
                                        onDismiss()
                                        onNavigateToDate(targetDate)
                                    }
                                } else null
                            )
                        }
                        items(
                            items = dayEntries,
                            key = { "${it.habit.id}_${it.dateStr}" }
                        ) { entry ->
                            val canPauseEntry = pauseCreditState.canPauseHabit(entry.dateStr, entry.habit.id)
                            CatchUpEntryRow(
                                entry = entry,
                                language = language,
                                palette = palette,
                                canPause = canPauseEntry,
                                onComplete = { onComplete(entry) },
                                onRest = { onRest(entry) },
                                onPause = { onPause(entry) },
                                onFail = { onFail(entry) },
                                onOpenNumericInput = { numericInputTarget = entry },
                                onQuickAddStep = { stepVal ->
                                    val next = (entry.currentValue.coerceAtLeast(0f) + stepVal).coerceAtLeast(0f)
                                    onLogNumeric(entry, next)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val activeNumericEntry = numericInputTarget
    if (activeNumericEntry != null) {
        CatchUpNumericInputDialog(
            entry = activeNumericEntry,
            language = language,
            accentColor = effectiveAccent,
            onDismiss = { numericInputTarget = null },
            onSave = { value ->
                onLogNumeric(activeNumericEntry, value)
                numericInputTarget = null
            }
        )
    }
}
