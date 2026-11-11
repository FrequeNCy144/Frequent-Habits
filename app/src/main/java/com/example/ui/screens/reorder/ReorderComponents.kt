package com.example.ui.screens.reorder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun ReorderFolderCard(
    folder: HabitFolder,
    habits: List<Habit>,
    isFirst: Boolean,
    isLast: Boolean,
    accentColor: Color,
    language: String,
    onMoveFolderUp: () -> Unit,
    onMoveFolderDown: () -> Unit,
    onMoveHabitUp: (Int) -> Unit,
    onMoveHabitDown: (Int) -> Unit
) {
    val folderColor = remember(folder.color) { HabitIconMapping.getColor(folder.color) }
    var isExpanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AppCard),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(folderColor.copy(alpha = 0.35f)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Folder Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(folderColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_folder),
                        contentDescription = null,
                        tint = folderColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${habits.size} " + if (habits.size == 1) {
                            tr(language, "Gewohnheit", "ჩვევა", "习惯", "habit")
                        } else {
                            tr(language, "Gewohnheiten", "ჩვევები", "习惯", "habits")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                // Folder Move Buttons
                IconButton(
                    onClick = onMoveFolderUp,
                    enabled = !isFirst,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("btn_move_folder_up_${folder.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Move Folder Up",
                        tint = if (!isFirst) folderColor else TextSecondary.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onMoveFolderDown,
                    enabled = !isLast,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("btn_move_folder_down_${folder.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Move Folder Down",
                        tint = if (!isLast) folderColor else TextSecondary.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(animationSpec = tween(150)),
                exit = fadeOut(animationSpec = tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = AppBorder.copy(alpha = 0.5f), thickness = 1.dp)

                    if (habits.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tr(language, "Keine Gewohnheiten in diesem Ordner", "ამ საქაღალდეში ჩვევები არ არის", "此文件夹内无习惯", "No habits in this folder"),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        habits.forEachIndexed { hIndex, habit ->
                            val isHabitFirst = hIndex == 0
                            val isHabitLast = hIndex == habits.size - 1
                            ReorderHabitRow(
                                habit = habit,
                                canMoveUp = !isHabitFirst,
                                canMoveDown = !isHabitLast,
                                language = language,
                                accentColor = accentColor,
                                isNested = true,
                                onMoveUp = { onMoveHabitUp(habit.id) },
                                onMoveDown = { onMoveHabitDown(habit.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReorderHabitRow(
    habit: Habit,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    language: String,
    accentColor: Color,
    isNested: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val habitColor = remember(habit.color) { HabitIconMapping.getColor(habit.color) }
    val iconRes = remember(habit.icon) { HabitIconMapping.getIconDrawableId(habit.icon) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isNested) ProgressTrack.copy(alpha = 0.6f) else ProgressTrack,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reorder_row_${habit.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Habit Icon
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(habitColor.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = habitColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Habit Details (Non-clickable in reorder mode)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (habit.stackedOnHabitId != null) {
                        Text(
                            text = "🔗 " + tr(language, "Gestapelt", "დაჯაჭვული", "堆叠", "Stacked"),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontSize = 11.sp
                        )
                    }

                    val freqText = when (habit.frequency) {
                        "DAILY", "EVERYDAY" -> tr(language, "Täglich", "ყოველდღე", "每日", "Daily")
                        "SPECIFIC", "SPECIFIC_DAYS" -> {
                            val raw = habit.specificDays
                            when {
                                raw.startsWith("month:") -> tr(language, "Monatstage", "თვის დღეები", "每月日期", "Month Days")
                                raw.startsWith("year:") -> tr(language, "Jahrestage", "წლის დღეები", "每年日期", "Year Dates")
                                else -> tr(language, "Wochentage", "კვირის დღეები", "周几", "Weekdays")
                            }
                        }
                        "TIMES_WEEKLY" -> tr(language, "Wöchentlich", "კვირაში", "每周", "Weekly")
                        "TIMES_MONTHLY" -> tr(language, "Monatlich", "თვეში", "每月", "Monthly")
                        "TIMES_YEARLY" -> tr(language, "Jährlich", "წლიური", "每年", "Yearly")
                        "INTERVAL" -> {
                            val raw = habit.specificDays
                            val daysPart = if (raw.contains(":")) raw.substringBefore(":") else raw
                            val days = daysPart.toIntOrNull() ?: 2
                            tr(language, "Alle $days Tage", "ყოველ $days დღეში", "每 $days 天", "Every $days days")
                        }
                        else -> habit.frequency
                    }
                    Text(
                        text = freqText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Move Up Button
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("btn_move_up_${habit.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Move Up",
                    tint = if (canMoveUp) TextPrimary else TextSecondary.copy(alpha = 0.25f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Move Down Button
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("btn_move_down_${habit.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Move Down",
                    tint = if (canMoveDown) TextPrimary else TextSecondary.copy(alpha = 0.25f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
