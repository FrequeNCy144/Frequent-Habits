package com.example.ui.screens.settings

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Habit
import com.example.getLocalizedUnit
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.*
import com.example.ui.components.ModernBackButton
import com.example.ui.deleteHabit
import com.example.ui.theme.*
import com.example.ui.unarchiveHabit

@Composable
fun ArchivedHabitsSubpage(
    language: String,
    viewModel: HabitsViewModel,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    BackHandler(enabled = true) {
        onDismiss()
    }
    val archivedHabits by viewModel.archivedHabits.collectAsStateWithLifecycle()
    var showDeleteConfirmInArchive by remember { mutableStateOf<Habit?>(null) }

    val palette = rememberFrequencyPalette(accentColor)
    val isEInk = palette.isEInk
    val density = LocalDensity.current
    val topSafePadding = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()
    val headerScrimRampPx = with(density) { 28.dp.toPx() }.coerceAtLeast(1f)
    val listState = rememberLazyListState()
    val headerScrimAlpha by remember(listState, headerScrimRampPx) {
        derivedStateOf {
            when {
                listState.firstVisibleItemIndex > 0 -> 1f
                listState.firstVisibleItemScrollOffset > 0 ->
                    (listState.firstVisibleItemScrollOffset / headerScrimRampPx).coerceIn(0f, 1f)
                else -> 0f
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .frequencyTopScrollFade(
                    listState = listState,
                    topSafePadding = topSafePadding,
                    isEInk = isEInk,
                    extraFade = 68.dp
                )
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                top = topSafePadding + 84.dp,
                bottom = 32.dp
            )
        ) {
            // Description
            item {
                Text(
                    text = tr(
                        language,
                        "Archivierte Gewohnheiten sind pausiert und werden nicht im Dashboard oder in Statistiken angezeigt. Du kannst sie jederzeit wieder aktivieren.",
                        "დაარქივებული ჩვევები დაპაუზებულია და არ ჩანს მთავარ ეკრანზე ან სტატისტიკაში. შეგიძლიათ ნებისმიერ დროს გაააქტიუროთ.",
                        "已归档的习惯处于暂停状态，不会显示在主页或统计中。您可以随时重新激活。",
                        "Archived habits are paused and do not appear in the dashboard or statistics. You can reactivate them at any time.",
                        "Les habitudes archivées sont en pause et n'apparaissent plus dans le tableau de bord ni les statistiques. Vous pouvez les réactiver à tout moment."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedMeta,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp, end = 4.dp)
                )
            }

            if (archivedHabits.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frequencyCardSurface(
                                palette = palette,
                                shape = FrequencyShapes.HeroCardShape
                            )
                            .padding(horizontal = 24.dp, vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tr(language, "Keine archivierten Gewohnheiten.", "არქივირებული ჩვევები არ არის.", "暂无已归档习惯。", "No archived habits.", "Aucune habitude archivée."),
                            fontFamily = FrequencyDisplayFontFamily,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.mutedMeta,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(archivedHabits, key = { it.id }) { habit ->
                    val habitColor = remember(habit.color) { HabitIconMapping.getColor(habit.color) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .frequencyCardSurface(
                                palette = palette,
                                shape = FrequencyShapes.CardShape
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                val displayHabitColor = if (isEInk && habitColor.luminance() > 0.58f) {
                                    androidx.compose.ui.graphics.lerp(habitColor, Color(0xFF0F172A), 0.25f)
                                } else habitColor
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            color = displayHabitColor.copy(alpha = 0.16f),
                                            shape = CircleShape
                                        )
                                        .border(
                                            width = if (isEInk) 1.25.dp else 1.dp,
                                            color = displayHabitColor.copy(alpha = if (isEInk) 0.70f else 0.35f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = HabitIconMapping.getIcon(habit.icon),
                                        contentDescription = null,
                                        tint = displayHabitColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = habit.name,
                                        fontFamily = FrequencyDisplayFontFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = formatHabitMetaSubtitle(habit, language),
                                        fontFamily = FrequencyBodyFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedMeta
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Reaktivieren Button
                                IconButton(
                                    onClick = {
                                        viewModel.unarchiveHabit(habit)
                                        Toast.makeText(
                                            context,
                                            tr(language, "${habit.name} reaktiviert", "${habit.name} ხელახლა გააქტიურებულია", "已重新启用 ${habit.name}", "${habit.name} reactivated", "${habit.name} réactivée"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(40.dp)
                                        .background(palette.elevatedBg, CircleShape)
                                        .border(1.dp, palette.border, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Restore",
                                        tint = if (isEInk) Color(0xFF047857) else SuccessGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Löschen Button
                                IconButton(
                                    onClick = { showDeleteConfirmInArchive = habit },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(40.dp)
                                        .background(palette.elevatedBg, CircleShape)
                                        .border(1.dp, palette.border, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Frequency Header Overlay with smooth scroll scrim
        val effectiveScrimAlpha = if (isEInk) 1f else headerScrimAlpha
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.canvasBg.copy(alpha = 0.96f * effectiveScrimAlpha),
                            palette.canvasBg.copy(alpha = 0.84f * effectiveScrimAlpha),
                            palette.canvasBg.copy(alpha = 0.38f * effectiveScrimAlpha),
                            Color.Transparent
                        )
                    )
                )
                .align(Alignment.TopCenter)
                .padding(start = 16.dp, top = topSafePadding + 20.dp, end = 16.dp, bottom = 14.dp)
        ) {
            FrequencySubpageHeader(
                title = tr(language, "Archiv", "არქივი", "归档", "Archive", "Archive"),
                accentColor = accentColor,
                leadingContent = {
                    ModernBackButton(
                        onClick = { onDismiss() },
                        testTag = "archive_back_button",
                        accentColor = accentColor
                    )
                }
            )
        }
    }

    if (showDeleteConfirmInArchive != null) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showDeleteConfirmInArchive = null }) {
            FrequencyDialogSurface(
                accentColor = accentColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr(language, "Gewohnheit endgültig löschen?", "სამუდამოდ წაშალოთ ჩვევა?", "永久删除习惯？", "Delete Habit Permanently?", "Supprimer définitivement l'habitude ?"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    val hName = showDeleteConfirmInArchive?.name ?: ""
                    Text(
                        text = tr(
                            language,
                            "Möchtest du '$hName' wirklich unwiderruflich löschen? Alle Verlaufsdaten gehen verloren.",
                            "დარწმუნებული ხართ, რომ გსურთ სამუდამოდ წაშალოთ \"$hName\"? ყველა თვალთვალის ისტორია დაიკარგება.",
                            "确定要永久删除“$hName”吗？所有历史数据都将丢失。",
                            "Are you sure you want to delete '$hName' permanently? All tracking history will be lost.",
                            "Voulez-vous vraiment supprimer définitivement « $hName » ? Tout l'historique sera perdu."
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedMeta
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FrequencyDialogButtons(
                        dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        confirmText = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                        onDismiss = { showDeleteConfirmInArchive = null },
                        onConfirm = {
                            val h = showDeleteConfirmInArchive!!
                            viewModel.deleteHabit(h)
                            showDeleteConfirmInArchive = null
                            Toast.makeText(
                                context,
                                tr(language, "Gewohnheit gelöscht", "ჩვევა წაშლილია", "习惯已删除", "Habit deleted", "Habitude supprimée"),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        accentColor = accentColor,
                        confirmContainerColor = ErrorRed
                    )
                }
            }
        }
    }
}

internal fun formatHabitMetaSubtitle(habit: Habit, language: String): String {
    val isNumerical = habit.type == "NUMBER" || habit.type == "NUMERICAL" || (habit.targetValue > 1f && habit.type != "BINARY")
    val directionLabel = if (habit.isNegative) {
        tr(language, "Abgewöhnen", "მავნე ჩვევა", "戒除", "Quit", "Arrêter")
    } else {
        tr(language, "Aufbauen", "ჩვევის ჩამოყალიბება", "养成", "Build", "Construire")
    }
    val trackingLabel = if (isNumerical) {
        val targetStr = if (habit.targetValue % 1f == 0f) habit.targetValue.toInt().toString() else habit.targetValue.toString()
        val unitStr = getLocalizedUnit(habit.unit, language)
        val targetWithUnit = if (unitStr.isNotEmpty()) "$targetStr $unitStr" else targetStr
        if (habit.isNegative) {
            tr(language, "max. $targetWithUnit", "მაქს. $targetWithUnit", "最多 $targetWithUnit", "max. $targetWithUnit", "max. $targetWithUnit")
        } else {
            targetWithUnit
        }
    } else {
        if (habit.isNegative) {
            tr(language, "Vermeiden", "თავის არიდება", "避免", "Avoid", "Éviter")
        } else {
            tr(language, "Abhaken", "მონიშვნა", "打卡", "Check-off", "À cocher")
        }
    }
    return "$directionLabel · $trackingLabel"
}

