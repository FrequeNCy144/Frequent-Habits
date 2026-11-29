package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitFolder
import com.example.tr
import com.example.ui.components.AppTextField
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
internal fun HabitMindsetSectionBody(
    language: String,
    activeColor: Color,
    isNumeric: Boolean,
    unit: String,
    motivationWhy: String,
    onMotivationWhyChange: (String) -> Unit,
    minimalViableRule: String,
    onMinimalViableRuleChange: (String) -> Unit,
    onShowInfoDialog: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Motivation "Why"
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "Dein „Warum“ (Motivation)", "შენი „რატომ“", "你的动机", "Your 'Why' (Motivation)", "Votre motivation"),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
            InfoIconButton(
                title = tr(language, "Dein „Warum“", "შენი „რატომ“", "你的“为什么”", "Your 'Why'", "Votre motivation"),
                explanation = tr(
                    language,
                    "Dein persönlicher Grund wird dir in der App und bei Motivations-Erinnerungen angezeigt, um dir durch schwächere Tage zu helfen.",
                    "თქვენი პირადი მოტივაცია გეხმარებათ რთულ დღეებში.",
                    "记录你的深层原因，应用会在需要时为你提供动力提醒。",
                    "Your personal reason helps keep you grounded on tough days and powers motivational reminders.",
                    "Votre raison personnelle vous aide à rester motivé dans les moments difficiles."
                ),
                onClick = onShowInfoDialog
            )
        }

        AppTextField(
            value = motivationWhy,
            onValueChange = onMotivationWhyChange,
            placeholderText = tr(
                language,
                "z. B. Ich möchte mich fitter und wacher fühlen...",
                "მაგ. მინდა მეტი ენერგია მქონდეს...",
                "例如：我想感觉更充沛有活力...",
                "e.g. I want more energy and focus...",
                "ex. Je veux me sentir plus en forme..."
            ),
            singleLine = false,
            maxLines = 3,
            accentColor = effectiveAccent
        )

        // Minimal Viable Rule
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "Notfall-Regel (Minimalversion)", "მინიმალური ვერსია", "最小可行版本", "Minimal Viable Rule", "Règle minimale"),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
            InfoIconButton(
                title = tr(language, "Minimal Viable Version", "მინიმალური ვერსია", "最小可行版本", "Minimal Viable Version", "Version minimale"),
                explanation = tr(
                    language,
                    "Die kleinste machbare Version für stressige Tage (z. B. nur 1 Seite lesen oder 1 Minute). Schützt deinen Streak ohne Überforderung.",
                    "უმცირესი ვერსია დატვირთული დღეებისთვის (მაგ. 1 გვერდი).",
                    "忙碌日子的极简底线版本（如只读 1 页或 1 分钟），帮你稳住连续记录。",
                    "The smallest doable version on busy days (e.g. just 1 page or 1 minute) so you keep your momentum alive.",
                    "La plus petite version possible les jours chargés (ex. 1 page ou 1 minute)."
                ),
                onClick = onShowInfoDialog
            )
        }

        AppTextField(
            value = minimalViableRule,
            onValueChange = onMinimalViableRuleChange,
            placeholderText = if (isNumeric) {
                if (unit.isNotBlank()) "1 $unit" else "1"
            } else {
                tr(language, "z. B. Nur 1 Seite lesen / 2 Min.", "მაგ. 1 გვერდი / 2 წთ", "例如：只读 1 页 / 2 分钟", "e.g. Just 1 page / 2 min", "ex. Juste 1 page / 2 min")
            },
            keyboardOptions = if (isNumeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
            singleLine = true,
            accentColor = effectiveAccent
        )
    }
}

@Composable
internal fun HabitStackingSectionBody(
    language: String,
    activeColor: Color,
    selectedStackedHabit: Habit?,
    onSelectStackedHabit: (Habit?) -> Unit,
    activeHabits: List<Habit>,
    allFolders: List<HabitFolder>,
    onShowInfoDialog: (String, String) -> Unit
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else AppBorder
    var showSelectDialog by remember { mutableStateOf(false) }

    if (showSelectDialog) {
        HabitStackingSelectionDialog(
            language = language,
            activeHabits = activeHabits,
            allFolders = allFolders,
            selectedStackedHabit = selectedStackedHabit,
            accentColor = effectiveAccent,
            onSelectStackedHabit = { habit ->
                onSelectStackedHabit(habit)
                showSelectDialog = false
            },
            onDismiss = { showSelectDialog = false }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "Nach welcher Gewohnheit ausführen?", "რომელი ჩვევის შემდეგ?", "紧随哪个现有习惯？", "Trigger after which habit?", "Après quelle habitude ?"),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
            InfoIconButton(
                title = tr(language, "Habit Stacking", "ჩვევების დაწყობა", "习惯叠加", "Habit Stacking", "Empilement d'habitudes"),
                explanation = tr(
                    language,
                    "Verknüpfe diese neue Gewohnheit direkt mit einer bestehenden Routine: „Nachdem ich [Anker] erledigt habe, starte ich sofort [Neue Gewohnheit].“",
                    "დააკავშირეთ ახალი ჩვევა უკვე არსებულ რუტინასთან.",
                    "将新习惯绑定在稳定的旧习惯之后，借助自动触发轻松坚持！",
                    "Attach this habit to an existing daily anchor: 'After I finish [Anchor], I will immediately start [New Habit].'",
                    "Reliez cette habitude à une routine déjà acquise pour créer un déclencheur automatique."
                ),
                onClick = onShowInfoDialog
            )
        }

        if (selectedStackedHabit != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ProgressTrack.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr(
                            language,
                            "„Nachdem ich „${selectedStackedHabit.name}“ erledigt habe…“",
                            "„${selectedStackedHabit.name}-ის შემდეგ…“",
                            "“完成『${selectedStackedHabit.name}』后立即执行…”",
                            "\"After '${selectedStackedHabit.name}'...\"",
                            "« Après '${selectedStackedHabit.name}'… »"
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = effectiveAccent,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onSelectStackedHabit(null) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Surface(
            onClick = { showSelectDialog = true },
            shape = RoundedCornerShape(12.dp),
            color = ProgressTrack.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Text(
                        text = selectedStackedHabit?.name ?: tr(
                            language,
                            "Anker-Gewohnheit wählen...",
                            "აირჩიეთ ანკერი ჩვევა...",
                            "选择锚点习惯...",
                            "Choose anchor habit...",
                            "Choisir une habitude d'ancrage..."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selectedStackedHabit != null) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextSecondary)
            }
        }
    }
}
