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
    highlightMinimalViablePrompt: Boolean = true,
    isWhyRequired: Boolean = false,
    whyError: Boolean = false,
    onShowInfoDialog: (String, String) -> Unit
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Motivation "Why"
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "Dein „Warum“ (Motivation)", "შენი „რატომ“", "你的动机", "Your 'Why' (Motivation)", "Votre motivation"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = if (whyError) ErrorRed else if (isWhyRequired) TextPrimary else palette.mutedMeta,
                fontWeight = FontWeight.SemiBold
            )
            if (isWhyRequired) {
                Surface(
                    shape = FrequencyShapes.ChipShape,
                    color = if (whyError) ErrorRed.copy(alpha = 0.14f) else effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f),
                    border = BorderStroke(1.dp, if (whyError) ErrorRed.copy(alpha = 0.65f) else effectiveAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = tr(language, "Pflicht", "სავალდებულო", "必填", "Required", "Requis"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (whyError) ErrorRed else palette.accentLuminous,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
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
                onClick = onShowInfoDialog,
                accentColor = effectiveAccent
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
            accentColor = if (whyError) ErrorRed else effectiveAccent
        )
        if (whyError) {
            Text(
                text = tr(
                    language,
                    "Bitte trage dein „Warum“ ein, um diese Gewohnheit zu erstellen.",
                    "გთხოვთ შეავსოთ „რატომ“.",
                    "请填写你的动机（“为什么”）以创建习惯。",
                    "Please enter your 'Why' to create this habit.",
                    "Veuillez renseigner votre « Pourquoi » pour créer cette habitude."
                ),
                fontFamily = FrequencyBodyFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = ErrorRed
            )
        }

        // Minimal Viable Rule
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "Notfall-Regel (Minimalversion)", "მინიმალური ვერსია", "最小可行版本", "Minimal Viable Rule", "Règle minimale"),
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = if (highlightMinimalViablePrompt) TextPrimary else palette.mutedMeta,
                fontWeight = FontWeight.SemiBold
            )
            if (highlightMinimalViablePrompt) {
                Surface(
                    shape = FrequencyShapes.ChipShape,
                    color = effectiveAccent.copy(alpha = if (isEInk) 0.12f else 0.16f),
                    border = BorderStroke(1.dp, effectiveAccent.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = tr(language, "Empfohlen", "რეკომენდებული", "推荐", "Suggested", "Recommandé"),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentLuminous,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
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
                onClick = onShowInfoDialog,
                accentColor = effectiveAccent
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
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val borderColor = if (isEInk) palette.border else palette.borderSubtle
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
                fontFamily = FrequencyDisplayFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = palette.mutedMeta,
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
                onClick = onShowInfoDialog,
                accentColor = effectiveAccent
            )
        }

        if (selectedStackedHabit != null) {
            Surface(
                shape = FrequencyShapes.ControlShape,
                color = palette.elevatedBg,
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
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = palette.accentLuminous,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onSelectStackedHabit(null) }) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = palette.mutedMeta, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Surface(
            onClick = { showSelectDialog = true },
            shape = FrequencyShapes.ControlShape,
            color = palette.inputBg,
            border = BorderStroke(if (isEInk) 1.25.dp else 1.dp, palette.border),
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
                    Icon(Icons.Default.Search, contentDescription = null, tint = palette.mutedMeta, modifier = Modifier.size(18.dp))
                    Text(
                        text = selectedStackedHabit?.name ?: tr(
                            language,
                            "Anker-Gewohnheit wählen...",
                            "აირჩიეთ ანკერი ჩვევა...",
                            "选择锚点习惯...",
                            "Choose anchor habit...",
                            "Choisir une habitude d'ancrage..."
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (selectedStackedHabit != null) TextPrimary else palette.mutedMeta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = palette.mutedMeta)
            }
        }
    }
}
