package com.example.ui.screens.today

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.Habit
import com.example.tr
import com.example.ui.HabitsViewModel
import com.example.ui.archiveHabit
import com.example.ui.deleteHabit
import com.example.ui.theme.*

@Composable
fun TodayDeleteConfirmDialog(
    habit: Habit,
    viewModel: HabitsViewModel,
    language: String,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = rememberFrequencyPalette(accentColor)

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr(language, "Habit löschen?", "წაშალოთ ჩვევა?", "删除习惯？", "Delete Habit?", "Supprimer l'habitude ?"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = tr(
                        language,
                        "Möchtest du diese Gewohnheit wirklich unwiderruflich löschen?",
                        "დარწმუნებული ხართ, რომ გსურთ სამუდამოდ წაშალოთ ეს ჩვევა?",
                        "确定要永久删除该习惯吗？",
                        "Are you sure you want to delete this habit permanently?",
                        "Voulez-vous vraiment supprimer cette habitude définitivement ?"
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedMeta
                )
                Spacer(modifier = Modifier.height(4.dp))
                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Löschen", "წაშლა", "删除", "Delete", "Supprimer"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        viewModel.deleteHabit(habit)
                        onDismiss()
                        Toast.makeText(
                            context,
                            tr(language, "Gewohnheit gelöscht", "ჩვევა წაშლილია", "习惯已删除", "Habit deleted", "Habitude supprimée"),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    accentColor = accentColor,
                    confirmContainerColor = FailedRed
                )
            }
        }
    }
}

@Composable
fun TodayArchiveConfirmDialog(
    habit: Habit,
    viewModel: HabitsViewModel,
    language: String,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) { palette ->
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr(language, "Gewohnheit archivieren?", "არქივის ჩვევა?", "归档习惯？", "Archive Habit?", "Archiver l'habitude ?"),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = tr(
                        language,
                        "Möchtest du diese Gewohnheit archivieren? Sie wird vom Dashboard und den Statistiken ausgeblendet, kann aber in den Einstellungen jederzeit wieder reaktiviert werden.",
                        "გსურთ დაარქივოთ ეს ჩვევა? ის დამალული იქნება საინფორმაციო დაფისა და სტატისტიკისგან, მაგრამ მისი ხელახალი გააქტიურება ნებისმიერ დროს შესაძლებელია პარამეტრებში.",
                        "确定要归档此习惯吗？归档后将从总览和统计中隐藏，但随时可在设置中重新启用。",
                        "Do you want to archive this habit? It will be hidden from the dashboard and stats, but can be reactivated at any time in settings.",
                        "Voulez-vous archiver cette habitude ? Elle sera masquée du tableau de bord et des statistiques, mais réactivable à tout moment."
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedMeta
                )
                Spacer(modifier = Modifier.height(4.dp))
                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Archivieren", "არქივი", "归档", "Archive", "Archiver"),
                    onDismiss = onDismiss,
                    onConfirm = {
                        viewModel.archiveHabit(habit)
                        onDismiss()
                        Toast.makeText(
                            context,
                            tr(language, "Gewohnheit archiviert", "ჩვევა დაარქივებულია", "习惯已归档", "Habit archived", "Habitude archivée"),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    accentColor = accentColor,
                    confirmContainerColor = HabitOrange
                )
            }
        }
    }
}

@Composable
fun TodaySaskiaUnlockDialog(
    language: String,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val heartColor = Color(0xFFE91E63)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .frequencyCardSurface(
                    palette = palette,
                    shape = FrequencyShapes.DialogShape,
                    accentTint = heartColor,
                    tintStrength = 0.06f,
                    borderColor = if (palette.isEInk) heartColor else palette.accent.copy(alpha = 0.5f),
                    borderWidth = if (palette.isEInk) 1.5.dp else 1.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            heartColor.copy(alpha = if (palette.isEInk) 0.12f else 0.16f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Heart",
                        tint = heartColor,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "„An Saskia – danke, dass du an meiner Seite bist, heute und an jedem weiteren Tag.“",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FrequencySerifFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                FrequencyPrimaryButton(
                    text = tr(language, "Schließen ❤️", "დახურეთ ❤️", "关闭 ❤️", "Close ❤️", "Fermer ❤️"),
                    onClick = onDismiss,
                    accentColor = accentColor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
