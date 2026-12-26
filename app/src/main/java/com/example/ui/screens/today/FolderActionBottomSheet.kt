package com.example.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HabitFolder
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderActionBottomSheet(
    folder: HabitFolder,
    language: String,
    hasMinimalViableConfig: Boolean = false,
    isMinimalViableActive: Boolean = false,
    onToggleMinimalViable: (() -> Unit)? = null,
    onEditFolder: () -> Unit,
    onReorder: (() -> Unit)? = null,
    onDeleteFolder: () -> Unit,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val rawFolderColor = HabitIconMapping.getColor(folder.color)
    val folderColor = if (isEInk && rawFolderColor.red * 0.3f + rawFolderColor.green * 0.59f + rawFolderColor.blue * 0.11f > 0.62f) {
        androidx.compose.ui.graphics.lerp(rawFolderColor, Color.Black, 0.32f)
    } else rawFolderColor
    val effectiveDanger = FailedRed
    val cardBorder = BorderStroke(if (isEInk) 1.5.dp else 1.dp, palette.border)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.cardBg,
        shape = FrequencyShapes.SheetShape,
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            rawFolderColor.copy(alpha = if (isEInk) 0.14f else 0.2f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = HabitIconMapping.getIcon(folder.icon),
                        contentDescription = folder.name,
                        tint = folderColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(language, "Ordner", "საქაღალდე", "文件夹", "Folder", "Dossier"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = folderColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HorizontalDivider(color = palette.borderSubtle)

            if (hasMinimalViableConfig && onToggleMinimalViable != null) {
                Surface(
                    onClick = onToggleMinimalViable,
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = when {
                        isMinimalViableActive -> palette.accent.copy(alpha = if (isEInk) 0.14f else 0.2f)
                        else -> palette.accent.copy(alpha = if (isEInk) 0.08f else 0.1f)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("btn_toggle_minimal_viable_folder")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    when {
                                        isMinimalViableActive -> palette.accent.copy(alpha = if (isEInk) 0.22f else 0.35f)
                                        else -> palette.accent.copy(alpha = if (isEInk) 0.14f else 0.2f)
                                    },
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = palette.accentLuminous,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMinimalViableActive) {
                                    tr(language, "Minimal Viable Version deaktivieren", "მინიმალური ვერსიის გაუქმება", "停用最小可行版本", "Deactivate Minimal Viable Version", "Désactiver la version minimale")
                                } else {
                                    tr(language, "Minimal Viable Version aktivieren", "მინიმალური ვერსიის გააქტიურება", "启用最小可行版本", "Activate Minimal Viable Version", "Activer la version minimale")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isMinimalViableActive) {
                                    tr(language, "Vollen Zielwert für alle Gewohnheiten im Ordner wiederherstellen", "სრული მიზნის აღდგენა საქაღალდის ჩვევებისთვის", "为此文件夹内的所有习惯恢复完整目标值", "Restore full target value for habits in this folder", "Rétablir l'objectif complet pour les habitudes de ce dossier")
                                } else {
                                    tr(language, "Einstiegshürde für alle Gewohnheiten im Ordner senken", "საქაღალდის ჩვევების მინიმალურ მიზნამდე შემცირება", "为此文件夹内的所有习惯降低至最小可行版本", "Lower effort to minimum viable version for habits in folder", "Réduire l'effort à la version minimale pour ce dossier")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FrequencyBodyFontFamily,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = onEditFolder,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = rawFolderColor.copy(alpha = if (isEInk) 0.08f else 0.08f),
                modifier = Modifier.fillMaxWidth().testTag("btn_edit_folder")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(rawFolderColor.copy(alpha = if (isEInk) 0.14f else 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = folderColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Ordner bearbeiten", "საქაღალდის რედაქტირება", "编辑文件夹", "Edit Folder", "Modifier le dossier"),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Name, Icon oder Farbe dieses Ordners anpassen", "სახელის, ხატულას ან ფერის შეცვლა", "更改此文件夹的名称、图标或颜色", "Change name, icon, or color of this folder", "Modifier le nom, l'icône ou la couleur de ce dossier"),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FrequencyBodyFontFamily,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextPrimary.copy(alpha = 0.65f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (onReorder != null) {
                Surface(
                    onClick = onReorder,
                    shape = FrequencyShapes.CardShape,
                    border = cardBorder,
                    color = if (isEInk) palette.cardBg else palette.elevatedBg,
                    modifier = Modifier.fillMaxWidth().testTag("btn_reorder_folder_action")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(if (isEInk) palette.elevatedBg else TextSecondary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapVert,
                                contentDescription = "Reorder",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(language, "Reihenfolge anpassen", "თანმიმდევრობის შეცვლა", "调整排序", "Reorder Habits", "Réorganiser"),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FrequencyDisplayFontFamily,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = tr(language, "Gewohnheiten und Ordner verschieben", "ჩვევების და საქაღალდეების გადაადგილება", "上下移动自定义习惯与文件夹顺序", "Move habits and folders", "Déplacer les habitudes et dossiers"),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FrequencyBodyFontFamily,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TextPrimary.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = onDeleteFolder,
                shape = FrequencyShapes.CardShape,
                border = cardBorder,
                color = FailedRed.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth().testTag("btn_delete_folder")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(FailedRed.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = effectiveDanger,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Ordner löschen", "საქაღალდის წაშლა", "删除文件夹", "Delete Folder", "Supprimer le dossier"),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FrequencyDisplayFontFamily,
                            color = effectiveDanger,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Ordner löschen (Gewohnheiten bleiben erhalten)", "მხოლოდ საქაღალდის წაშლა", "仅删除该文件夹 (其中的习惯将被移出文件夹)", "Delete folder only (habits inside will be kept outside)", "Supprimer uniquement le dossier (les habitudes sont conservées)"),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FrequencyBodyFontFamily,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = effectiveDanger.copy(alpha = 0.78f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
