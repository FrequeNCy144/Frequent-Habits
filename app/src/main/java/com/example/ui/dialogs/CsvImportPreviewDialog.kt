package com.example.ui.dialogs
import com.frequent.habits.R

import androidx.compose.ui.res.painterResource

import com.example.ui.components.*

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CsvImportPreview
import com.example.data.ImportedHabitData
import com.example.tr
import com.example.ui.theme.*

@Composable
internal fun CsvImportPreviewDialog(
    preview: CsvImportPreview?,
    isAnalyzing: Boolean,
    language: String,
    accentColor: Color = PrimaryViolet,
    onUpdateHabit: (Int, ImportedHabitData) -> Unit = { _, _ -> },
    onConfirm: (replaceExisting: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isAnalyzing && preview == null) return
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .padding(16.dp)
        ) { palette ->
            val effectiveAccent = palette.accentLuminous
            if (isAnalyzing) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = effectiveAccent, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = tr(language, "Analysiere CSV / ZIP / DB Datei...", "მიმდინარეობს ფაილის ანალიზი...", "正在分析 CSV / ZIP / DB 文件...", "Analyzing CSV / ZIP / DB file...", "Analyse du fichier CSV / ZIP / DB..."),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (preview != null) {
                var replaceExisting by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Surface(
                        color = palette.accent.copy(alpha = if (palette.isEInk) 0.12f else 0.14f),
                        shape = FrequencyShapes.PillShape,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = if (palette.isEInk) 0.65f else 0.35f))
                    ) {
                        Text(
                            text = tr(language, "IMPORT ANALYSE", "იმპორტის ანალიზი", "导入分析", "IMPORT ANALYSIS", "ANALYSE D'IMPORT"),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            fontFamily = FrequencyDisplayFontFamily,
                            color = effectiveAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = tr(language, "Gewohnheiten importieren", "ჩვევების იმპორტი", "导入习惯", "Import Habits", "Importer les habitudes"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${tr(language, "Quelle", "წყარო", "来源", "Source", "Source")}: ${preview.sourceName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyBodyFontFamily,
                        color = effectiveAccent,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (preview.errorMessage != null) {
                        // Error Card
                        Surface(
                            color = ErrorRed.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(painter = painterResource(id = R.drawable.ic_error_outline), contentDescription = null, tint = ErrorRed, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = preview.errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ErrorRed
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = palette.elevatedBg,
                                shape = FrequencyShapes.CardShape,
                                border = BorderStroke(1.dp, palette.borderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = tr(language, "Gewohnheiten", "ჩვევები", "习惯", "Habits", "Habitudes"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${preview.habits.size}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = effectiveAccent
                                    )
                                }
                            }

                            Surface(
                                color = palette.elevatedBg,
                                shape = FrequencyShapes.CardShape,
                                border = BorderStroke(1.dp, palette.borderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = tr(language, "Einträge", "ჩანაწერები", "记录", "Logs", "Journaux"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${preview.totalLogsCount}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (palette.isEInk) Color(0xFF047857) else SuccessGreen
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            color = palette.elevatedBg,
                            shape = FrequencyShapes.ControlShape,
                            border = BorderStroke(1.dp, palette.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${tr(language, "Zeitraum", "პერიოდი", "时间范围", "Period", "Période")}: ${preview.dateRange}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Gefundene Gewohnheiten:", "გამოვლენილი ჩვევები:", "识别出的习惯：", "Detected Habits:", "Habitudes détectées :"),
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(language, "Tippen zum Anpassen", "დააჭირეთ რედაქტირებისთვის", "点击可编辑目标", "Tap to edit goals", "Appuyer pour éditer"),
                                style = MaterialTheme.typography.labelSmall,
                                color = effectiveAccent
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // List of Preview Habits (max height container)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 210.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            preview.habits.forEachIndexed { index, habit ->
                                val targetSummary = if (habit.type == "NUMBER") {
                                    val tStr = if (habit.targetValue % 1f == 0f) habit.targetValue.toInt().toString() else habit.targetValue.toString()
                                    val prefix = if (habit.isNegative) "≤ " else ""
                                    "$prefix$tStr ${habit.unit}".trim()
                                } else {
                                    if (habit.isNegative) tr(language, "Abgewöhnen", "თავის დანებება", "戒除", "Quit", "Arrêter")
                                    else tr(language, "Ja/Nein", "დიახ/არა", "是/否", "Yes/No", "Oui/Non")
                                }
                                val freqCount = habit.specificDays.substringBefore(":").toIntOrNull()
                                val freqSummary = when (habit.frequency) {
                                    "TIMES_WEEKLY" -> tr(language, "${freqCount ?: 3}×/Woche", "${freqCount ?: 3}×/კვ", "每周${freqCount ?: 3}次", "${freqCount ?: 3}×/wk", "${freqCount ?: 3}×/sem")
                                    "TIMES_MONTHLY" -> tr(language, "${freqCount ?: 12}×/Monat", "${freqCount ?: 12}×/თვე", "每月${freqCount ?: 12}次", "${freqCount ?: 12}×/mo", "${freqCount ?: 12}×/mois")
                                    "INTERVAL" -> com.example.data.HabitSchedulePatternHelper.formatIntervalSummary(
                                        com.example.data.HabitSchedulePatternHelper.parseIntervalSpec(habit.specificDays),
                                        language,
                                        short = true
                                    )
                                    else -> tr(language, "Täglich", "ყოველდღე", "每天", "Daily", "Quotidien")
                                }
                                Surface(
                                    color = palette.elevatedBg,
                                    shape = FrequencyShapes.ControlShape,
                                    border = BorderStroke(1.dp, palette.borderSubtle),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(FrequencyShapes.ControlShape)
                                        .clickable { editingIndex = index }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .background(effectiveAccent, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = habit.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontFamily = FrequencyDisplayFontFamily,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "$targetSummary • $freqSummary • ${habit.logs.size}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = tr(language, "Bearbeiten", "რედაქტირება", "编辑", "Edit", "Modifier"),
                                            tint = effectiveAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = tr(language, "Import-Modus:", "იმპორტის რეჟიმი:", "导入模式：", "Import Mode:", "Mode d'import :"),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(FrequencyShapes.ControlShape)
                                .background(palette.elevatedBg)
                                .border(1.dp, if (!replaceExisting) palette.accent else palette.borderSubtle, FrequencyShapes.ControlShape)
                                .clickable { replaceExisting = false }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !replaceExisting,
                                onClick = { replaceExisting = false },
                                colors = RadioButtonDefaults.colors(selectedColor = effectiveAccent)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = tr(language, "Zusammenführen (Empfohlen)", "შერწყმა (რეკომენდირებულია)", "合并追加（推荐）", "Merge (Recommended)", "Fusionner (Recommandé)"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tr(language, "Fügt neue Daten zu bestehenden hinzu.", "ამატებს ახალ ჩანაწერებს მიმდინარე ჩვევებთან ერთად.", "将新数据与现有习惯及打卡记录合并。", "Adds new entries alongside current habits.", "Ajoute les nouvelles données aux habitudes actuelles."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(FrequencyShapes.ControlShape)
                                .background(palette.elevatedBg)
                                .border(1.dp, if (replaceExisting) ErrorRed else palette.borderSubtle, FrequencyShapes.ControlShape)
                                .clickable { replaceExisting = true }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = replaceExisting,
                                onClick = { replaceExisting = true },
                                colors = RadioButtonDefaults.colors(selectedColor = ErrorRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = tr(language, "Bestehende ersetzen", "არსებულის ჩანაცვლება", "覆盖替换现有数据", "Replace existing", "Remplacer l'existant"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = FrequencyDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = ErrorRed
                                )
                                Text(
                                    text = tr(language, "Löscht aktuelle Gewohnheiten und überschreibt diese.", "ასუფთავებს არსებულ მონაცემებს და ანაცვლებს იმპორტით.", "清除当前所有数据并完全替换为导入的数据。", "Clears existing data and replaces with import.", "Efface les données actuelles et les remplace."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FrequencySecondaryButton(
                            text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                            onClick = onDismiss,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f),
                            testTag = "csv_import_cancel_button"
                        )

                        if (preview.errorMessage == null && preview.habits.isNotEmpty()) {
                            FrequencyPrimaryButton(
                                text = tr(language, "Importieren", "იმპორტი", "导入", "Import", "Importer"),
                                onClick = { onConfirm(replaceExisting) },
                                accentColor = accentColor,
                                iconPainter = painterResource(id = R.drawable.ic_upload_file),
                                modifier = Modifier.weight(1.2f),
                                testTag = "csv_import_confirm_button"
                            )
                        }
                    }
                }
            }
        }
    }

    val currentEditIdx = editingIndex
    val habitToEdit = if (currentEditIdx != null && preview != null) preview.habits.getOrNull(currentEditIdx) else null
    if (habitToEdit != null && currentEditIdx != null) {
        CsvImportHabitEditDialog(
            habit = habitToEdit,
            language = language,
            accentColor = accentColor,
            onSave = { updated ->
                onUpdateHabit(currentEditIdx, updated)
                editingIndex = null
            },
            onDismiss = { editingIndex = null }
        )
    }
}
