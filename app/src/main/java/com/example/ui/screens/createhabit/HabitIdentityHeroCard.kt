package com.example.ui.screens.createhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.HabitIconMapping
import com.example.ui.components.AppSegmentedButtonWithIcons
import com.example.ui.components.AppTextField
import com.example.ui.components.ColorPaletteSelector
import com.example.ui.theme.*
import com.frequent.habits.R

@Composable
fun HabitIdentityHeroCard(
    language: String,
    name: String,
    onNameChange: (String) -> Unit,
    nameError: Boolean,
    onNameErrorChange: (Boolean) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    nameFocusRequester: FocusRequester,
    selectedColor: String,
    onColorSelect: (String) -> Unit,
    selectedIcon: String,
    onIconSelect: (String) -> Unit,
    iconSearchQuery: String,
    onIconSearchQueryChange: (String) -> Unit,
    activeColor: Color,
    filteredIcons: List<Pair<String, Int>>,
    isNegative: Boolean,
    onNegativeChange: (Boolean) -> Unit,
    isEditMode: Boolean = false,
    hasDirectionChanged: Boolean = false,
    onShowInfoDialog: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val isEInk = LocalEInkMode.current
    val effectiveAccent = if (isEInk) Color(0xFF111115) else activeColor
    val borderColor = if (isEInk) Color(0xFF111115) else if (nameError) FailedRed else AppBorder
    var showIconPicker by remember { mutableStateOf(false) }
    var showDescription by remember { mutableStateOf(description.isNotBlank()) }

    if (showIconPicker) {
        HabitIconPickerDialog(
            language = language,
            selectedIcon = selectedIcon,
            iconSearchQuery = iconSearchQuery,
            onIconSearchQueryChange = onIconSearchQueryChange,
            filteredIcons = filteredIcons,
            activeColor = activeColor,
            onIconSelect = onIconSelect,
            onDismiss = { showIconPicker = false }
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = AppCard),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (isEInk) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("habit_identity_hero_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Row 1: Tappable Icon Circle + Name Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(56.dp)
                ) {
                    Surface(
                        onClick = { showIconPicker = true },
                        shape = CircleShape,
                        color = if (isEInk) AppCard else activeColor.copy(alpha = 0.16f),
                        border = BorderStroke(if (isEInk) 1.5.dp else 1.5.dp, effectiveAccent),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("btn_toggle_icon_picker")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = HabitIconMapping.getIcon(selectedIcon),
                                contentDescription = tr(language, "Symbol wählen", "აირჩიეთ სიმბოლო", "选择图标", "Choose icon", "Choisir une icône"),
                                tint = if (isEInk) TextPrimary else activeColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Subtle edit badge so users know the icon is clickable
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.BottomEnd)
                            .background(effectiveAccent, CircleShape)
                            .border(1.5.dp, AppCard, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AppTextField(
                        value = name,
                        onValueChange = {
                            onNameChange(it)
                            if (it.isNotBlank()) onNameErrorChange(false)
                        },
                        placeholderText = tr(
                            language,
                            "z. B. 20 Min. lesen oder Joggen",
                            "მაგ. 20 წთ კითხვა",
                            "例如：阅读 20 分钟或跑步",
                            "e.g. Read 20 min or Jog",
                            "ex. Lire 20 min ou Courir"
                        ),
                        labelText = tr(
                            language,
                            "Name der Gewohnheit",
                            "ჩვევის სახელი",
                            "习惯名称",
                            "Habit Name",
                            "Nom de l'habitude"
                        ),
                        accentColor = effectiveAccent,
                        isError = nameError,
                        supportingText = if (nameError) {
                            {
                                Text(
                                    text = tr(
                                        language,
                                        "Bitte gib einen Namen ein",
                                        "გთხოვთ შეიყვანოთ სახელი",
                                        "请输入名称",
                                        "Please enter a name",
                                        "Veuillez saisir un nom"
                                    ),
                                    color = FailedRed,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        } else null,
                        modifier = Modifier.fillMaxWidth(),
                        focusRequester = nameFocusRequester,
                        testTag = "habit_name_input"
                    )
                }
            }

            // Optional Note toggle or expanded text field
            if (!showDescription) {
                Surface(
                    onClick = { showDescription = true },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isEInk) AppCard else ProgressTrack.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, if (isEInk) Color(0xFF111115) else AppBorder.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("btn_add_note_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = if (isEInk) TextPrimary else activeColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tr(
                                language,
                                "Notiz hinzufügen (optional)",
                                "შენიშვნის დამატება",
                                "添加备注（可选）",
                                "Add note (optional)",
                                "Ajouter une note (optionnel)"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showDescription) {
                AppTextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    placeholderText = tr(
                        language,
                        "Kurze Beschreibung oder Notiz...",
                        "მოკლე აღწერა...",
                        "简短说明或备注...",
                        "Short description or note...",
                        "Brève description ou note..."
                    ),
                    accentColor = effectiveAccent,
                    testTag = "habit_description_input",
                    singleLine = false,
                    maxLines = 3,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_description),
                            contentDescription = null,
                            tint = if (description.isNotBlank()) effectiveAccent else TextSecondary.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            HorizontalDivider(
                color = if (isEInk) Color(0xFF111115).copy(alpha = 0.35f) else AppBorder.copy(alpha = 0.6f),
                thickness = 1.dp
            )

            // Colors
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr(language, "Farbe", "ფერი", "颜色", "Color", "Couleur"),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                ColorPaletteSelector(
                    selectedColorKey = selectedColor,
                    onColorSelected = onColorSelect,
                    language = language
                )
            }

            HorizontalDivider(
                color = if (isEInk) Color(0xFF111115).copy(alpha = 0.35f) else AppBorder.copy(alpha = 0.6f),
                thickness = 1.dp
            )

            // Direction: Build vs Quit
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tr(language, "Richtung", "მიმართულება", "习惯方向", "Direction", "Direction"),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = {
                                onShowInfoDialog(
                                    tr(language, "Gewohnheits-Richtung", "მიზნის მიმართულება", "目标方向", "Habit Direction", "Direction de l'habitude"),
                                    tr(
                                        language,
                                        "• Aufbauen: Positive Gewohnheiten entwickeln (z. B. Lesen, Sport, Wasser trinken).\n\n• Abgewöhnen: Laster reduzieren oder stoppen (z. B. Rauchen, Zucker, Social Media).",
                                        "• აშენება: დადებითი ჩვევების განვითარება.\n\n• თავის დანებება: არასასურველი ჩვევების შემცირება ან შეწყვეტა.",
                                        "• 养成：培养积极的好习惯。\n\n• 戒除：减少或戒掉坏习惯。",
                                        "• Build: Develop positive habits (e.g. reading, exercise, water).\n\n• Quit: Reduce or break unwanted habits (e.g. smoking, sugar).",
                                        "• Construire : développer de bonnes habitudes.\n\n• Arrêter : réduire ou cesser une mauvaise habitude."
                                    )
                                )
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = tr(language, "Info", "ინფო", "说明", "Info", "Info"),
                                tint = TextSecondary.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    if (isEditMode && hasDirectionChanged) {
                        val warnColor = if (isEInk) TextPrimary else Color(0xFFFF9800)
                        Surface(
                            color = if (isEInk) AppCard else warnColor.copy(alpha = 0.14f),
                            border = if (isEInk) BorderStroke(1.dp, Color(0xFF111115)) else null,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tr(language, "Statistik neu berechnet", "სტატისტიკა განახლდება", "将重算统计", "Recalculates stats", "Recalcul des stats"),
                                style = MaterialTheme.typography.labelSmall,
                                color = warnColor,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                AppSegmentedButtonWithIcons(
                    options = listOf(
                        tr(language, "Aufbauen", "აშენება", "养成", "Build", "Construire") to R.drawable.ic_arrow_upward,
                        tr(language, "Abgewöhnen", "თავის დანებება", "戒除", "Quit", "Arrêter") to R.drawable.ic_arrow_downward
                    ),
                    selectedIndex = if (isNegative) 1 else 0,
                    onOptionSelected = { index -> onNegativeChange(index == 1) },
                    accentColor = effectiveAccent,
                    testTagPrefix = "goal_segment"
                )
            }
        }
    }
}
