package com.example.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.theme.*

@Composable
fun ObsidianSyncOptionsSection(
    language: String,
    isSyncFrontmatter: Boolean,
    onSyncFrontmatterChange: (Boolean) -> Unit,
    isSyncChecklist: Boolean,
    onSyncChecklistChange: (Boolean) -> Unit,
    isSyncIndividual: Boolean,
    onSyncIndividualChange: (Boolean) -> Unit,
    totalHabitsCount: Int,
    selectedHabitsCount: Int,
    accentColor: Color = PrimaryViolet,
    onOpenHabitSelection: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val effectiveAccent = accentColor
    val iconTint = palette.accentLuminous
    val onAccentColor = if (effectiveAccent.luminance() > 0.58f) Color.Black else Color.White
    val switchColors = frequencySwitchColors(effectiveAccent)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = tr(
                language,
                "Inhalt der Notiz",
                "ჩანაწერის შინაარსი",
                "笔记同步内容",
                "Note Content",
                "Contenu des notes"
            ),
            fontFamily = FrequencyDisplayFontFamily,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        ObsidianToggleRow(
            title = tr(language, "YAML-Frontmatter (Properties)", "YAML-Frontmatter", "YAML 头部属性 (Frontmatter)", "YAML Frontmatter (Properties)", "Frontmatter YAML"),
            subtitle = tr(language, "Für Dataview, Chart Builder & Tracker", "Dataview-სთვის და დიაგრამებისთვის", "供 Dataview 与 Charts 插件查询绘制", "For Dataview, Charts & Tracker", "Pour Dataview et graphiques"),
            mutedMetaColor = palette.mutedMeta,
            checked = isSyncFrontmatter,
            onCheckedChange = onSyncFrontmatterChange,
            switchColors = switchColors
        )

        AnimatedVisibility(visible = isSyncFrontmatter) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(color = palette.borderSubtle)
                ObsidianToggleRow(
                    title = tr(language, "Einzelwerte im Frontmatter", "ცალკეული მნიშვნელობები", "在 Frontmatter 中写入单个习惯", "Individual Habits in Frontmatter", "Valeurs individuelles dans le frontmatter"),
                    subtitle = tr(language, "Eigene Felder je Gewohnheit (z.B. habit_wasser: 2500)", "საკუთარი ველები დიაგრამებისთვის", "单独的属性字段，方便绘制图表", "Separate properties per habit (e.g. habit_water: 2500)", "Propriétés distinctes par habitude"),
                    mutedMetaColor = palette.mutedMeta,
                    checked = isSyncIndividual,
                    onCheckedChange = onSyncIndividualChange,
                    switchColors = switchColors
                )
            }
        }

        HorizontalDivider(color = palette.borderSubtle)

        ObsidianToggleRow(
            title = tr(language, "Markdown-Checkliste im Text", "Markdown საკონტროლო სია", "正文 Markdown 待办清单", "Markdown Checklist in Note", "Liste de contrôle Markdown"),
            subtitle = tr(language, "Fügt die erledigten Gewohnheiten als Liste in die Notiz ein", "დავალებების სია ტექსტში", "在笔记正文中插入待办清单", "Inserts completed habits as a checklist in the note body", "Ajoute la liste de tâches dans le corps de la note"),
            mutedMetaColor = palette.mutedMeta,
            checked = isSyncChecklist,
            onCheckedChange = onSyncChecklistChange,
            switchColors = switchColors
        )

        val selectionLabel = if (selectedHabitsCount == 0 || selectedHabitsCount >= totalHabitsCount) {
            tr(language, "Alle Gewohnheiten ($totalHabitsCount)", "ყველა ($totalHabitsCount)", "所有习惯 ($totalHabitsCount)", "All Habits ($totalHabitsCount)", "Toutes les habitudes ($totalHabitsCount)")
        } else {
            tr(
                language,
                "$selectedHabitsCount von $totalHabitsCount ausgewählt",
                "$selectedHabitsCount / $totalHabitsCount არჩეულია",
                "已选 $selectedHabitsCount / $totalHabitsCount 个",
                "$selectedHabitsCount of $totalHabitsCount selected",
                "$selectedHabitsCount sur $totalHabitsCount sélectionnées"
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(FrequencyShapes.ControlShape)
                .background(palette.inputBg)
                .border(1.dp, palette.border, FrequencyShapes.ControlShape)
                .clickable(onClick = onOpenHabitSelection)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("obsidian_select_habits_row")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Checklist,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = tr(language, "Zu synchronisierende Gewohnheiten", "ჩვევები სინქრონიზაციისთვის", "同步习惯范围", "Habits to Sync", "Habitudes à synchroniser"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedMeta
                    )
                    Text(
                        text = selectionLabel,
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = iconTint
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = palette.mutedMeta,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ObsidianToggleRow(
    title: String,
    subtitle: String,
    mutedMetaColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchColors: SwitchColors
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = mutedMetaColor
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = switchColors
        )
    }
}
