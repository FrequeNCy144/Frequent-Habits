package com.example.ui.components.colorpicker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.tr
import com.example.ui.components.AppTextField
import com.example.ui.dialogs.ExplanationDialog
import com.example.ui.theme.*

@Composable
fun CustomColorPickerDialog(
    initialColor: Color,
    language: String,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit,
    onColorSelected: (String) -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val hsv = remember(initialColor) {
        val array = FloatArray(3)
        android.graphics.Color.colorToHSV(initialColor.toArgb(), array)
        array
    }

    var currentHue by remember { mutableFloatStateOf(if (hsv[0].isNaN()) 0f else hsv[0]) }
    var currentSat by remember { mutableFloatStateOf(if (hsv[1] < 0.02f) 0.85f else hsv[1]) }
    var currentVal by remember { mutableFloatStateOf(if (hsv[2] < 0.02f) 0.95f else hsv[2]) }
    var currentAlpha by remember { mutableFloatStateOf(initialColor.alpha) }

    val baseColor = remember(currentHue, currentSat, currentVal) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(currentHue, currentSat, currentVal)))
    }
    val currentColor = remember(baseColor, currentAlpha) {
        baseColor.copy(alpha = currentAlpha)
    }

    val currentHex = remember(currentColor, currentAlpha) {
        if (currentAlpha >= 0.995f) {
            String.format("#%06X", (0xFFFFFF and currentColor.toArgb()))
        } else {
            String.format("#%08X", currentColor.toArgb())
        }
    }

    var hexText by remember(currentHex) { mutableStateOf(currentHex) }
    var selectedSlotIndex by remember { mutableStateOf<Int?>(null) }
    var showSlotInfoDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("habit_prefs", android.content.Context.MODE_PRIVATE) }

    var savedSlots by remember {
        val savedStr = sharedPrefs.getString("user_saved_color_slots", "") ?: ""
        val list = savedStr.split(";").filter { it.isNotBlank() }
        val initial = List(6) { i -> if (i < list.size) list[i] else "" }
        mutableStateOf(initial)
    }

    fun saveSlotColor(index: Int, hex: String) {
        val newList = savedSlots.toMutableList()
        newList[index] = hex
        savedSlots = newList
        sharedPrefs.edit().putString("user_saved_color_slots", newList.joinToString(";")).apply()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            shape = FrequencyShapes.DialogShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(
                            language,
                            "Individuelle Farbe",
                            "ინდივიდუალური ფერი",
                            "自定义颜色",
                            "Custom Color",
                            "Couleur personnalisée"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    FrequencyIconButton(
                        onClick = onDismiss,
                        size = 40.dp,
                        accentColor = accentColor
                    ) { tint ->
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = tr(language, "Schließen", "დახურვა", "关闭", "Close", "Fermer"),
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = palette.borderSubtle)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ColorRingPicker(
                        hue = currentHue,
                        onHueChanged = { currentHue = it },
                        centerColor = currentColor,
                        hexText = currentHex,
                        modifier = Modifier.size(180.dp)
                    )

                    val satGradient = remember(currentHue, currentVal) {
                        Brush.horizontalGradient(
                            listOf(
                                Color(android.graphics.Color.HSVToColor(floatArrayOf(currentHue, 0f, currentVal))),
                                Color(android.graphics.Color.HSVToColor(floatArrayOf(currentHue, 1f, currentVal)))
                            )
                        )
                    }
                    ColorSlider(
                        label = tr(language, "Sättigung", "გაჯერებულობა", "饱和度", "Saturation", "Saturation"),
                        value = currentSat,
                        onValueChange = { currentSat = it },
                        valueRange = 0f..1f,
                        gradient = satGradient,
                        valueText = "${(currentSat * 100).toInt()}%",
                        accentColor = accentColor
                    )

                    val valGradient = remember(currentHue, currentSat) {
                        Brush.horizontalGradient(
                            listOf(
                                Color.Black,
                                Color(android.graphics.Color.HSVToColor(floatArrayOf(currentHue, currentSat, 1f)))
                            )
                        )
                    }
                    ColorSlider(
                        label = tr(language, "Helligkeit", "სიკაშკაშე", "亮度", "Brightness", "Luminosité"),
                        value = currentVal,
                        onValueChange = { currentVal = it },
                        valueRange = 0f..1f,
                        gradient = valGradient,
                        valueText = "${(currentVal * 100).toInt()}%",
                        accentColor = accentColor
                    )

                    val alphaGradient = remember(baseColor) {
                        Brush.horizontalGradient(
                            listOf(
                                baseColor.copy(alpha = 0.1f),
                                baseColor.copy(alpha = 1f)
                            )
                        )
                    }
                    ColorSlider(
                        label = tr(language, "Deckkraft", "გამჭვირვალობა", "不透明度", "Opacity", "Opacité"),
                        value = currentAlpha,
                        onValueChange = { currentAlpha = it },
                        valueRange = 0.1f..1f,
                        gradient = alphaGradient,
                        valueText = "${(currentAlpha * 100).toInt()}%",
                        accentColor = accentColor
                    )

                    SavedColorSlotsRow(
                        savedSlots = savedSlots,
                        currentHex = currentHex,
                        selectedSlotIndex = selectedSlotIndex,
                        language = language,
                        accentColor = accentColor,
                        onSelectSlot = { index, hex ->
                            selectedSlotIndex = index
                            try {
                                val c = Color(android.graphics.Color.parseColor(hex))
                                val arr = FloatArray(3)
                                android.graphics.Color.colorToHSV(c.toArgb(), arr)
                                currentHue = if (arr[0].isNaN()) 0f else arr[0]
                                currentSat = arr[1]
                                currentVal = arr[2]
                                currentAlpha = c.alpha
                            } catch (_: Exception) {}
                        },
                        onSaveSlot = { index, hex ->
                            saveSlotColor(index, hex)
                            selectedSlotIndex = index
                        },
                        onDeleteSlot = { index ->
                            saveSlotColor(index, "")
                            selectedSlotIndex = null
                        },
                        onShowInfo = { showSlotInfoDialog = true }
                    )

                    AppTextField(
                        value = hexText,
                        onValueChange = { input ->
                            hexText = input
                            val clean = if (input.startsWith("#")) input else "#$input"
                            if (clean.length == 7) {
                                try {
                                    val c = Color(android.graphics.Color.parseColor(clean))
                                    val arr = FloatArray(3)
                                    android.graphics.Color.colorToHSV(c.toArgb(), arr)
                                    currentHue = if (arr[0].isNaN()) 0f else arr[0]
                                    currentSat = arr[1]
                                    currentVal = arr[2]
                                    currentAlpha = 1f
                                } catch (_: Exception) {}
                            } else if (clean.length == 9) {
                                try {
                                    val c = Color(android.graphics.Color.parseColor(clean))
                                    val arr = FloatArray(3)
                                    android.graphics.Color.colorToHSV(c.toArgb(), arr)
                                    currentHue = if (arr[0].isNaN()) 0f else arr[0]
                                    currentSat = arr[1]
                                    currentVal = arr[2]
                                    currentAlpha = c.alpha
                                } catch (_: Exception) {}
                            }
                        },
                        labelText = tr(
                            language,
                            "HEX-Code (#RRGGBB oder #AARRGGBB)",
                            "HEX კოდი (#RRGGBB ან #AARRGGBB)",
                            "HEX 颜色代码 (#RRGGBB 或 #AARRGGBB)",
                            "HEX Code (#RRGGBB or #AARRGGBB)",
                            "Code HEX (#RRGGBB ou #AARRGGBB)"
                        ),
                        placeholderText = "#8B5CF6",
                        accentColor = accentColor,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Farbe wählen", "ფერის არჩევა", "选择颜色", "Select Color", "Choisir la couleur"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        onColorSelected(currentHex)
                        onDismiss()
                    },
                    accentColor = accentColor
                )
            }
        }
    }

    if (showSlotInfoDialog) {
        val slotHelpText = listOf(
            tr(
                language,
                "• Speichern: Tippe auf einen leeren Slot (+), um die aktuelle Farbe zu sichern.",
                "• შენახვა: შეეხეთ ცარიელ სლოტს (+) მიმდინარე ფერის შესანახად.",
                "• 保存：点击空白槽位 (+) 保存当前颜色。",
                "• Save: Tap an empty slot (+) to store the current color.",
                "• Enregistrer : appuyez sur un emplacement vide (+) pour enregistrer la couleur."
            ),
            tr(
                language,
                "• Verwenden: Tippe auf einen belegten Slot, um die Farbe in den Picker zu laden.",
                "• გამოყენება: შეეხეთ დაკავებულ სლოტს ფერის ჩასატვირთად.",
                "• 使用：点击已有颜色的槽位即可加载到选色器。",
                "• Use: Tap an occupied slot to load its color into the picker.",
                "• Utiliser : appuyez sur un emplacement occupé pour charger sa couleur."
            ),
            tr(
                language,
                "• Ersetzen: Tippe auf einen Slot und nutze den 'Ersetzen'-Button (oder halte den Slot gedrückt), um ihn mit der aktuellen Farbe zu überschreiben.",
                "• ჩანაცვლება: აირჩიეთ სლოტი და დააჭირეთ 'ჩანაცვლებას' (ან დიდხანს დააჭირეთ სლოტს).",
                "• 替换：点击槽位后使用“替换”按钮（或长按槽位）覆盖为当前颜色。",
                "• Replace: Tap a slot and use the 'Replace' button (or long-press the slot) to overwrite it with the current color.",
                "• Remplacer : sélectionnez un emplacement et appuyez sur « Remplacer » (ou appui long) pour l'écraser."
            ),
            tr(
                language,
                "• Löschen: Wähle einen belegten Slot aus und tippe auf 'Löschen', um ihn wieder freizugeben.",
                "• წაშლა: აირჩიეთ სლოტი და დააჭირეთ 'წაშლას' გასასუფთავებად.",
                "• 删除：选中已有颜色的槽位并点击“删除”即可清空。",
                "• Delete: Select an occupied slot and tap 'Delete' to clear it.",
                "• Supprimer : sélectionnez un emplacement et appuyez sur « Supprimer » pour le vider."
            )
        ).joinToString("\n\n")

        ExplanationDialog(
            title = tr(language, "Farb-Slots Hilfe", "ფერის სლოტების დახმარება", "颜色槽位帮助", "Color Slots Help", "Aide emplacements couleur"),
            explanation = slotHelpText,
            language = language,
            accentColor = accentColor,
            onDismiss = { showSlotInfoDialog = false }
        )
    }
}
