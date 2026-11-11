package com.example.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    onDismiss: () -> Unit
) {
    val folderColor = HabitIconMapping.getColor(folder.color)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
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
            // Header with Folder Icon, Color badge & Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(folderColor.copy(alpha = 0.2f), CircleShape),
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
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(language, "Ordner", "საქაღალდე", "文件夹", "Folder"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = folderColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HorizontalDivider(color = AppBorder)

            // Minimal Viable Version (MVV) Action for Folder
            if (hasMinimalViableConfig && onToggleMinimalViable != null) {
                Surface(
                    onClick = onToggleMinimalViable,
                    shape = RoundedCornerShape(16.dp),
                    color = if (isMinimalViableActive) PrimaryViolet.copy(alpha = 0.2f) else PrimaryViolet.copy(alpha = 0.1f),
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
                                    if (isMinimalViableActive) PrimaryViolet.copy(alpha = 0.35f) else PrimaryViolet.copy(alpha = 0.2f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = PrimaryViolet,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMinimalViableActive) {
                                    tr(language, "Minimal Viable Version deaktivieren", "მინიმალური ვერსიის გაუქმება", "停用最小可行版本", "Deactivate Minimal Viable Version")
                                } else {
                                    tr(language, "Minimal Viable Version aktivieren", "მინიმალური ვერსიის გააქტიურება", "启用最小可行版本", "Activate Minimal Viable Version")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isMinimalViableActive) {
                                    tr(language, "Vollen Zielwert für alle Gewohnheiten im Ordner wiederherstellen", "სრული მიზნის აღდგენა საქაღალდის ჩვევებისთვის", "为此文件夹内的所有习惯恢复完整目标值", "Restore full target value for habits in this folder")
                                } else {
                                    tr(language, "Einstiegshürde für alle Gewohnheiten im Ordner senken", "საქაღალდის ჩვევების მინიმალურ მიზნამდე შემცირება", "为此文件夹内的所有习惯降低至最小可行版本", "Lower effort to minimum viable version for habits in folder")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Bearbeiten Action
            Surface(
                onClick = {
                    onEditFolder()
                },
                shape = RoundedCornerShape(16.dp),
                color = folderColor.copy(alpha = 0.08f),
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
                            .background(folderColor.copy(alpha = 0.15f), CircleShape),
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
                            text = tr(language, "Ordner bearbeiten", "საქაღალდის რედაქტირება", "编辑文件夹", "Edit Folder"),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Name, Icon oder Farbe dieses Ordners anpassen", "სახელის, ხატულას ან ფერის შეცვლა", "更改此文件夹的名称、图标或颜色", "Change name, icon, or color of this folder"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Reihenfolge anpassen Action
            if (onReorder != null) {
                Surface(
                    onClick = onReorder,
                    shape = RoundedCornerShape(16.dp),
                    color = ProgressTrack,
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
                                .background(TextSecondary.copy(alpha = 0.15f), CircleShape),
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
                                text = tr(language, "Reihenfolge anpassen", "თანმიმდევრობის შეცვლა", "调整排序", "Reorder Habits"),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = tr(language, "Gewohnheiten und Ordner verschieben", "ჩვევების და საქაღალდეების გადაადგილება", "上下移动自定义习惯与文件夹顺序", "Move habits and folders"),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Löschen Action
            Surface(
                onClick = {
                    onDeleteFolder()
                },
                shape = RoundedCornerShape(16.dp),
                color = ErrorRed.copy(alpha = 0.08f),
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
                            .background(ErrorRed.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ErrorRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Ordner löschen", "საქაღალდის წაშლა", "删除文件夹", "Delete Folder"),
                            style = MaterialTheme.typography.titleMedium,
                            color = ErrorRed,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr(language, "Ordner löschen (Gewohnheiten bleiben erhalten)", "მხოლოდ საქაღალდის წაშლა", "仅删除该文件夹 (其中的习惯将被移出文件夹)", "Delete folder only (habits inside will be kept outside)"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
