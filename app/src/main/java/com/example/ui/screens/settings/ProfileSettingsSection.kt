package com.example.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.components.AppTextField
import com.example.ui.theme.*

fun LazyListScope.profileSettingsSection(
    language: String,
    userName: String,
    accentColor: Color = PrimaryViolet,
    onNameChange: (String) -> Unit
) {
    // SUBPAGE 1: NAME & BEGRÜSSUNG (strictly local, no account/profile bloat)
    item {
        val palette = rememberFrequencyPalette(accentColor)
        val iconTint = palette.accentLuminous

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.HeroCardShape
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "Dein Name",
                            "შენი სახელი",
                            "你的昵称",
                            "Your Name",
                            "Votre nom"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                AppTextField(
                    value = userName,
                    onValueChange = onNameChange,
                    placeholderText = tr(
                        language,
                        "Optionalen Namen eingeben...",
                        "შეიყვანე სახელი (არასავალდებულო)...",
                        "输入昵称（可选）...",
                        "Enter optional name...",
                        "Saisir un nom optionnel..."
                    ),
                    accentColor = accentColor,
                    singleLine = true,
                    testTag = "settings_username_input"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = tr(
                        language,
                        "Optional für persönliche Begrüßungen in den Insights und auf deiner Teilen-Karte. Wird ausschließlich lokal auf deinem Gerät gespeichert.",
                        "გამოიყენება პირადი მისალმებისთვის და გაზიარების ბარათზე. ინახება მხოლოდ შენს მოწყობილობაზე.",
                        "可选，用于洞察问候语和分享卡片。仅保存在你的本地设备上。",
                        "Optional for personal greetings in insights and on your share card. Stored strictly locally on your device.",
                        "Optionnel pour les salutations personnalisées et votre carte de partage. Stocké uniquement sur votre appareil."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedMeta
                )
            }
        }
    }
}