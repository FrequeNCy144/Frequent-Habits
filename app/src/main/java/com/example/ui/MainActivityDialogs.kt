package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.tr
import com.example.ui.theme.FrequencyBodyFontFamily
import com.example.ui.theme.FrequencyDialogButtons
import com.example.ui.theme.FrequencyDialogSurface
import com.example.ui.theme.FrequencyDisplayFontFamily
import com.example.ui.theme.HabitOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StorySlotLockedDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onNavigateToSettings: () -> Unit,
    accentColor: Color,
    activeCount: Int,
    unlockedStorySlots: Int,
    language: String,
    targetSuccessRate: Int = 85
) {
    if (!show) return

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier.fillMaxWidth()
        ) { palette ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = palette.accentLuminous,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "🔒 Slot gesperrt (Story-Modus)",
                            "🔒 სლოტი დაბლოკილია (ისტორია)",
                            "🔒 槽位已锁定（剧情模式）",
                            "🔒 Slot Locked (Story Mode)",
                            "🔒 Emplacement verrouillé (Histoire)"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = tr(
                        language,
                        "Im Story-Modus kannst du erst eine weitere Gewohnheit erstellen, wenn du deinen nächsten Slot freigeschaltet hast:\n\n• Absolviere 30 Tage mit ≥ $targetSuccessRate% Erfolgsquote\n• Aktuell: $activeCount / $unlockedStorySlots Slot belegt\n\nDu kannst in den Einstellungen auch dauerhaft in das 'Freie Spiel' wechseln.",
                        "ისტორიის რეჟიმში შემდეგი ჩვევის დასამატებლად გახსენით ახალი სლოტი:\n\n• გაიარეთ 30 დღე ≥ $targetSuccessRate% წარმატებით\n• ახლა: $activeCount / $unlockedStorySlots სლოტი\n\nპარამეტრებში შეგიძლიათ სამუდამოდ გადართოთ „თავისუფალ თამაშზე“.",
                        "在剧情模式下，解锁下一个槽位后才能创建新习惯：\n\n• 连续完成 30 天且成功率 ≥ $targetSuccessRate%\n• 当前：$activeCount / $unlockedStorySlots 个槽位已使用\n\n您也可以在设置中永久切换为「自由模式」。",
                        "In Story Mode, you can only create another habit once you unlock your next slot:\n\n• Complete 30 days with ≥ $targetSuccessRate% success rate\n• Currently: $activeCount / $unlockedStorySlots slot filled\n\nYou can also permanently switch to 'Free Play' in settings.",
                        "En mode Histoire, vous ne pouvez créer une nouvelle habitude qu'après avoir débloqué l'emplacement suivant :\n\n• Terminez 30 jours avec ≥ $targetSuccessRate % de réussite\n• Actuellement : $activeCount / $unlockedStorySlots utilisé(s)\n\nVous pouvez aussi passer définitivement en « Jeu libre » dans les paramètres."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FrequencyBodyFontFamily,
                    color = TextSecondary
                )

                FrequencyDialogButtons(
                    dismissText = tr(language, "Verstanden", "გასაგებია", "知道了", "Got it", "Compris"),
                    confirmText = tr(language, "Einstellungen", "პარამეტრები", "设置", "Settings", "Paramètres"),
                    onDismiss = onDismiss,
                    onConfirm = onNavigateToSettings,
                    accentColor = accentColor
                )
            }
        }
    }
}

@Composable
fun TooManyHabitsWarningDialog(
    show: Boolean,
    activeCount: Int,
    threshold: Int = 5,
    accentColor: Color,
    language: String,
    onDismiss: () -> Unit,
    onContinue: (dontShowAgain: Boolean) -> Unit
) {
    if (!show) return

    var dontShowAgain by remember(show) { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        FrequencyDialogSurface(
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("too_many_habits_warning_dialog")
        ) { palette ->
            val warnTint = if (palette.isEInk) TextPrimary else HabitOrange
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = warnTint,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = tr(
                            language,
                            "Viele Gewohnheiten auf einmal",
                            "ბევრი ჩვევა ერთდროულად",
                            "同时进行的习惯较多",
                            "Lots of Habits at Once",
                            "Beaucoup d'habitudes à la fois"
                        ),
                        fontFamily = FrequencyDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = tr(
                        language,
                        "Du hast bereits $activeCount aktive Gewohnheiten (Empfehlung deines Profils: max. $threshold). Es ist deutlich wahrscheinlicher, dass neue Routinen halten, wenn du nicht zu viele gleichzeitig aufbaust.\n\nStelle am besten erst sicher, dass deine bisherigen Gewohnheiten zuverlässig sitzen, bevor du eine weitere hinzufügst.",
                        "უკვე გაქვთ $activeCount აქტიური ჩვევა (პროფილის რეკომენდაცია: მაქს. $threshold). ჯერ დარწმუნდით, რომ არსებული ჩვევები სტაბილურად სრულდება.",
                        "你已经有 $activeCount 个进行中的习惯了（当前模式建议上限：$threshold）。同时培养太多习惯容易分散精力，建议先确保已有习惯稳定坚持下来，再添加新的。",
                        "You already have $activeCount active habits (profile recommendation: max $threshold). Building too many at once makes them much harder to keep up.\n\nMake sure your current habits are solidly established before adding another one.",
                        "Vous avez déjà $activeCount habitudes actives (recommandation du profil : max $threshold). Il est plus facile de tenir sur la durée en consolidant d'abord vos habitudes actuelles avant d'en ajouter une nouvelle."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FrequencyBodyFontFamily,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { dontShowAgain = !dontShowAgain }
                        .padding(horizontal = 4.dp)
                        .testTag("too_many_habits_dont_show_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = palette.accent,
                            checkmarkColor = Color.White,
                            uncheckedColor = palette.mutedMeta
                        ),
                        modifier = Modifier.testTag("too_many_habits_dont_show_checkbox")
                    )
                    Text(
                        text = tr(
                            language,
                            "Nicht mehr anzeigen",
                            "აღარ აჩვენო",
                            "不再显示",
                            "Don't show again",
                            "Ne plus afficher"
                        ),
                        fontFamily = FrequencyBodyFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }

                FrequencyDialogButtons(
                    dismissText = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                    confirmText = tr(language, "Trotzdem erstellen", "მაინც შექმნა", "仍要创建", "Create anyway", "Créer quand même"),
                    onDismiss = onDismiss,
                    onConfirm = { onContinue(dontShowAgain) },
                    accentColor = accentColor
                )
            }
        }
    }
}
