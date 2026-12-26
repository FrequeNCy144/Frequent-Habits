package com.example.ui.share

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.tr
import com.example.ui.components.AppSegmentedButton
import com.example.ui.components.StandardSheetDragHandle
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileShareDialog(
    userName: String,
    profileImageUri: String,
    habits: List<Habit>,
    logs: List<HabitLog>,
    language: String,
    onDismiss: () -> Unit,
    accentColor: Color = PrimaryViolet,
    overallStrength: Int = -1,
    perfectDaysTotal: Int = -1,
    defaultDarkStyle: Boolean = true
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)
    val effectiveAccent = accentColor

    var selectedStyleIndex by remember(defaultDarkStyle) {
        mutableIntStateOf(if (defaultDarkStyle) 0 else 1)
    }

    val totalCompletions = remember(habits, logs) {
        logs.count { log ->
            val habit = habits.find { it.id == log.habitId }
            habit != null && com.example.data.isLogCompleted(habit, log)
        }
    }
    val totalCheckIns = remember(logs) {
        logs.count { !it.isPaused && it.value != 0f && it.value != -3f }
    }
    val activeHabitsCount = remember(habits) { habits.count { !it.isArchived } }
    val longestStreak = remember(habits, logs) {
        habits.maxOfOrNull { h ->
            com.example.data.HabitCalculationEngine.calculateStreak(h, logs).second
        } ?: 0
    }

    val bitmap = remember(
        userName,
        profileImageUri,
        totalCompletions,
        totalCheckIns,
        activeHabitsCount,
        longestStreak,
        effectiveAccent,
        language,
        overallStrength,
        perfectDaysTotal,
        selectedStyleIndex
    ) {
        renderProfileShareBitmap(
            context = context,
            userName = userName,
            profileImageUri = profileImageUri,
            totalCompletions = totalCompletions,
            totalCheckIns = totalCheckIns,
            activeHabits = activeHabitsCount,
            longestStreak = longestStreak,
            accentColor = effectiveAccent,
            language = language,
            overallStrength = overallStrength,
            perfectDaysTotal = perfectDaysTotal,
            cardStyleIndex = selectedStyleIndex
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardBg,
        contentColor = TextPrimary,
        shape = FrequencyShapes.SheetShape,
        dragHandle = { StandardSheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            palette.accent.copy(alpha = if (palette.isEInk) 0.12f else 0.16f),
                            CircleShape
                        )
                        .border(1.dp, palette.accent.copy(alpha = if (palette.isEInk) 0.75f else 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            language,
                            "Frequenz teilen",
                            "სიხშირის გაზიარება",
                            "分享频率",
                            "Share Frequency",
                            "Partager la fréquence"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FrequencyDisplayFontFamily,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            language,
                            "Statistik-Karte zum Teilen wählen",
                            "აირჩიეთ ბარათის სტილი გასაზიარებლად",
                            "选择要分享的统计卡片样式",
                            "Choose a card style to share",
                            "Choisir un style de carte à partager"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FrequencyBodyFontFamily,
                        color = palette.mutedMeta
                    )
                }
            }

            AppSegmentedButton(
                options = listOf(
                    tr(language, "Dunkel", "მუქი", "深色", "Dark", "Sombre"),
                    tr(language, "Hell", "ღია", "浅色", "Light", "Clair"),
                    tr(language, "Resonanz", "რეზონანსი", "共鸣", "Resonance", "Résonance")
                ),
                selectedIndex = selectedStyleIndex,
                onOptionSelected = { selectedStyleIndex = it },
                accentColor = accentColor,
                testTagPrefix = "share_card_style"
            )

            Surface(
                shape = FrequencyShapes.HeroCardShape,
                border = BorderStroke(
                    width = if (palette.isEInk) 1.5.dp else 1.dp,
                    color = palette.border
                ),
                color = palette.elevatedBg,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(1080f / 1350f)
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = tr(
                        language,
                        "Frequenz-Karten-Vorschau",
                        "ბარათის წინასწარი ნახვა",
                        "分享卡片预览",
                        "Frequency Share Card Preview",
                        "Aperçu de la carte"
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(FrequencyShapes.HeroCardShape)
                )
            }

            FrequencyPrimaryButton(
                text = tr(
                    language,
                    "Statistik-Karte teilen",
                    "ბარათის გაზიარება",
                    "分享统计卡片",
                    "Share Card",
                    "Partager la carte"
                ),
                onClick = {
                    val title = tr(
                        language,
                        "Meine Frequent Habits Frequenz",
                        "ჩემი Frequent Habits სიხშირე",
                        "我的 Frequent Habits 频率",
                        "My Frequent Habits Frequency",
                        "Ma fréquence Frequent Habits"
                    )
                    val summaryText = getSocialShareText(language)
                    shareBitmapImage(context, bitmap, title, summaryText)
                    onDismiss()
                },
                accentColor = accentColor,
                iconVector = Icons.Default.Share,
                minHeight = 52.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_share_profile_card"
            )
        }
    }
}
