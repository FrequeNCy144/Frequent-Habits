package com.example.ui.screens.reorder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val folderColor = remember(folder.color) { HabitIconMapping.getColor(folder.color) }
    val displayFolderColor = when {
        !isEInk -> folderColor
        folderColor.luminance() > 0.62f -> Color(0xFFD97706)
        else -> lerp(folderColor, Color(0xFF0F172A), 0.18f)
    }
    var isExpanded by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape,
                borderColor = if (isEInk) displayFolderColor else folderColor.copy(alpha = 0.42f)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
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
                        .background(
                            folderColor.copy(alpha = if (isEInk) 0.12f else 0.18f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_folder),
                        contentDescription = null,
                        tint = displayFolderColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        fontFamily = FrequencyDisplayFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${habits.size} " + if (habits.size == 1) {
                            tr(language, "Gewohnheit", "ჩვევა", "习惯", "habit", "habitude")
                        } else {
                            tr(language, "Gewohnheiten", "ჩვევები", "习惯", "habits", "habitudes")
                        },
                        fontFamily = FrequencyBodyFontFamily,
                        fontSize = 12.sp,
                        color = palette.mutedMeta
                    )
                }

                // Folder Move Buttons
                IconButton(
                    onClick = onMoveFolderUp,
                    enabled = !isFirst,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_move_folder_up_${folder.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = tr(language, "Ordner nach oben", "საქაღალდის აწევა", "上移文件夹", "Move folder up", "Monter le dossier"),
                        tint = if (!isFirst) displayFolderColor else palette.mutedMeta.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onMoveFolderDown,
                    enabled = !isLast,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_move_folder_down_${folder.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = tr(language, "Ordner nach unten", "საქაღალდის ჩამოწევა", "下移文件夹", "Move folder down", "Descendre le dossier"),
                        tint = if (!isLast) displayFolderColor else palette.mutedMeta.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = palette.mutedMeta,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = if (isEInk) EnterTransition.None else fadeIn(animationSpec = tween(150)),
                exit = if (isEInk) ExitTransition.None else fadeOut(animationSpec = tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(
                        color = if (isEInk) palette.border else palette.borderSubtle,
                        thickness = 1.dp
                    )

                    if (habits.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tr(
                                    language,
                                    "Keine Gewohnheiten in diesem Ordner",
                                    "ამ საქაღალდეში ჩვევები არ არის",
                                    "此文件夹内无习惯",
                                    "No habits in this folder",
                                    "Aucune habitude dans ce dossier"
                                ),
                                fontFamily = FrequencyBodyFontFamily,
                                fontSize = 12.5.sp,
                                color = palette.mutedMeta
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
    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val habitColor = remember(habit.color) { HabitIconMapping.getColor(habit.color) }
    val displayHabitColor = when {
        !isEInk -> habitColor
        habitColor.luminance() > 0.62f -> Color(0xFFD97706)
        else -> lerp(habitColor, Color(0xFF0F172A), 0.18f)
    }

    Surface(
        shape = FrequencyShapes.ControlShape,
        color = if (isNested) palette.elevatedBg.copy(alpha = 0.72f) else palette.elevatedBg,
        border = BorderStroke(
            width = if (isEInk) 1.dp else 0.9.dp,
            color = if (isEInk) palette.border else palette.borderSubtle
        ),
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
                    .background(
                        habitColor.copy(alpha = if (isEInk) 0.12f else 0.18f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = HabitIconMapping.getIcon(habit.icon),
                    contentDescription = null,
                    tint = displayHabitColor,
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
                    fontFamily = FrequencyDisplayFontFamily,
                    fontSize = 15.sp,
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
                            text = "🔗 " + tr(language, "Gestapelt", "დაჯაჭვული", "堆叠", "Stacked", "Empilé"),
                            fontFamily = FrequencyDisplayFontFamily,
                            color = palette.accentLuminous,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }

                    val freqText = com.example.data.HabitSchedulePatternHelper.formatFrequencyLabel(habit, language)
                    Text(
                        text = freqText,
                        fontFamily = FrequencyBodyFontFamily,
                        color = palette.mutedMeta,
                        fontSize = 11.sp
                    )
                }
            }

            // Move Up Button
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_move_up_${habit.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = tr(language, "Nach oben", "აწევა", "上移", "Move up", "Monter"),
                    tint = if (canMoveUp) TextPrimary else palette.mutedMeta.copy(alpha = 0.25f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Move Down Button
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_move_down_${habit.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = tr(language, "Nach unten", "ჩამოწევა", "下移", "Move down", "Descendre"),
                    tint = if (canMoveDown) TextPrimary else palette.mutedMeta.copy(alpha = 0.25f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
