package com.example.ui.screens.createhabit

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.components.AppTextField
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
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor
    val borderColor = if (nameError) FailedRed else if (isEInk) Color(0xFF111115) else palette.border

    Box(
        modifier = modifier
            .fillMaxWidth()
            .frequencyCardSurface(
                palette = palette,
                shape = FrequencyShapes.HeroCardShape,
                borderColor = borderColor
            )
            .testTag("habit_identity_hero_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Line 1: Name der Gewohnheit (Full-width)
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
                            fontFamily = FrequencyBodyFontFamily,
                            color = FailedRed,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                focusRequester = nameFocusRequester,
                testTag = "habit_name_input"
            )

            // Line 2: Beschreibung / Notiz (Full-width)
            AppTextField(
                value = description,
                onValueChange = onDescriptionChange,
                labelText = tr(
                    language,
                    "Beschreibung / Notiz (optional)",
                    "აღწერა / შენიშვნა (არჩევითი)",
                    "说明 / 备注（可选）",
                    "Description / Note (optional)",
                    "Description / Note (optionnel)"
                ),
                placeholderText = tr(
                    language,
                    "z. B. Wann, warum oder worauf du achten möchtest...",
                    "მაგ. მოკლე აღწერა ან დეტალი...",
                    "例如：为什么、何时执行或小细节...",
                    "e.g. Why it matters, when, or extra details...",
                    "ex. Pourquoi, quand ou petits détails..."
                ),
                accentColor = effectiveAccent,
                testTag = "habit_description_input",
                singleLine = false,
                minLines = 1,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_description),
                        contentDescription = null,
                        tint = if (description.isNotBlank()) {
                            palette.accentLuminous
                        } else {
                            palette.mutedMeta.copy(alpha = 0.8f)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }
}
