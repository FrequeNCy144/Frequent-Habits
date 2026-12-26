package com.example.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.tr
import com.example.ui.DayStartChangeImpact
import com.example.ui.theme.FrequencyBodyFontFamily
import com.example.ui.theme.FrequencyDialogSurface
import com.example.ui.theme.FrequencyDisplayFontFamily
import com.example.ui.theme.FrequencyPrimaryButton
import com.example.ui.theme.FrequencySecondaryButton
import com.example.ui.theme.FrequencyTextButton
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.rememberFrequencyPalette
import java.util.Locale

@Composable
internal fun DayStartMigrationDialog(
    language: String,
    targetHour: Int,
    impact: DayStartChangeImpact,
    accentTint: Color,
    accentColor: Color = PrimaryViolet,
    onDismiss: () -> Unit,
    onKeepTimeOnly: () -> Unit,
    onMoveAndApply: () -> Unit
) {
    val palette = rememberFrequencyPalette(accentColor)
    val keepActionTint = palette.accentLuminous

    val totalLogs = impact.affectedLogsAndNotesCount
    val totalHabits = impact.affectedHabitsCount
    val formattedTarget = String.format(Locale.US, "%02d:00", targetHour)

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
                    text = tr(
                        language,
                        "Einträge nach Mitternacht gefunden",
                        "ნაპოვნია ჩანაწერები შუაღამის შემდეგ",
                        "检测到午夜后的记录",
                        "Entries Found After Midnight",
                        "Entrées trouvées après minuit"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = tr(
                        language,
                        "Für ${impact.oldTodayStr} gibt es bereits $totalLogs Einträge/Notizen und $totalHabits gestartete Gewohnheiten. Mit Tagesbeginn $formattedTarget Uhr wechselt 'Heute' zurück auf ${impact.newTodayStr}.\n\nMöchtest du diese Einträge auf ${impact.newTodayStr} mitnehmen?",
                        "${impact.oldTodayStr}-ისთვის უკვე არსებობს $totalLogs ჩანაწერი და $totalHabits დაწყებული ჩვევა. დღის დასაწყისის $formattedTarget-ზე შეცვლით 'დღეს' გადაინაცვლებს ${impact.newTodayStr}-ზე.\n\nგსურთ ამ ჩანაწერების გადატანა ${impact.newTodayStr}-ზე?",
                        "${impact.oldTodayStr} 已有 $totalLogs 条记录/笔记以及 $totalHabits 个新建习惯。将起始时间设为 $formattedTarget 后，“今天”将切回 ${impact.newTodayStr}。\n\n是否将这些记录迁移至 ${impact.newTodayStr}？",
                        "There are already $totalLogs entries/notes and $totalHabits newly started habits on ${impact.oldTodayStr}. Setting day start to $formattedTarget moves 'Today' back to ${impact.newTodayStr}.\n\nMove these entries to ${impact.newTodayStr}?",
                        "Il existe déjà $totalLogs entrées/notes et $totalHabits habitudes créées le ${impact.oldTodayStr}. En passant à $formattedTarget, 'Aujourd'hui' revient au ${impact.newTodayStr}.\n\nDéplacer ces entrées vers le ${impact.newTodayStr} ?"
                    ),
                    fontFamily = FrequencyBodyFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedMeta
                )

                Spacer(modifier = Modifier.height(4.dp))

                FrequencyPrimaryButton(
                    text = tr(
                        language,
                        "Verschieben & ändern",
                        "გადატანა და შეცვლა",
                        "迁移并更改",
                        "Move & Change",
                        "Déplacer et appliquer"
                    ),
                    onClick = onMoveAndApply,
                    accentColor = accentColor,
                    containerColor = accentTint,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "day_start_migrate_confirm_btn"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FrequencyTextButton(
                        text = tr(language, "Abbrechen", "გაუქმება", "取消", "Cancel", "Annuler"),
                        onClick = onDismiss,
                        accentColor = accentColor,
                        color = palette.mutedMeta,
                        modifier = Modifier.weight(0.9f),
                        testTag = "day_start_cancel_btn"
                    )
                    FrequencySecondaryButton(
                        text = tr(
                            language,
                            "Nur Uhrzeit ändern",
                            "მხოლოდ დროის შეცვა",
                            "仅更改时间",
                            "Change Time Only",
                            "Heure uniquement"
                        ),
                        onClick = onKeepTimeOnly,
                        accentColor = accentColor,
                        textColor = keepActionTint,
                        minHeight = 44.dp,
                        modifier = Modifier.weight(1.3f),
                        testTag = "day_start_keep_confirm_btn"
                    )
                }
            }
        }
    }
}

internal fun dayStartInfoExplanation(language: String): String = tr(
    language,
    "🌙 Was bewirkt der Tagesbeginn?\n" +
        "Standardmäßig beginnt ein neuer Tag um 00:00 Uhr. Wenn du regelmäßig erst spät in der Nacht schläfst (z. B. um 2 oder 3 Uhr), kannst du den Tageswechsel auf eine Uhrzeit zwischen 00:00 und 16:00 Uhr verschieben.\n\n" +
        "⏱️ Beispiel mit 04:00 Uhr:\n" +
        "• Check-offs zwischen 00:00 und 03:59 Uhr zählen noch zum vorherigen Kalendertag.\n" +
        "• Erst um 04:00 Uhr springen Übersicht, Streaks, Heatmap, Widget und Obsidian-Export auf den neuen Tag um.\n\n" +
        "🔄 Bestehende Einträge nach Mitternacht:\n" +
        "Wenn du den Tagesbeginn nach Mitternacht nach hinten verschiebst und am bisherigen „Heute“-Datum bereits Abhak-Einträge, Notizen oder neu erstellte Gewohnheiten existieren, fragt die App nach, ob diese sauber auf das zurückgestellte Datum verschoben werden sollen.\n\n" +
        "🔔 Erinnerungen:\n" +
        "Geplante Benachrichtigungen und Erinnerungen orientieren sich weiterhin normal an deiner echten System-Uhrzeit.",
    "🌙 რას აკეთებს დღის დასაწყისი?\n" +
        "სტანდარტულად ახალი დღე იწყება 00:00 საათზე. თუ გვიან იძინებთ, შეგიძლიათ დღის შეცვლის დრო 00:00-დან 16:00-მდე გადაწიოთ.\n\n" +
        "⏱️ მაგალითი (04:00):\n" +
        "• 00:00-დან 03:59-მდე მონიშვნები წინა დღეს ჩაითვლება.\n" +
        "• ზუსტად 04:00-ზე აპი, სთრიქები და ვიჯეტი გადავა ახალ დღეზე.\n\n" +
        "🔄 უკვე არსებული ჩანაწერები:\n" +
        "თუ შუაღამის შემდეგ დროს გადაწევთ და უკვე გაქვთ ჩანაწერები, აპი შემოგთავაზებთ მათ უსაფრთხოდ გადატანას წინა დღეზე.",
    "🌙 每日起始时间有什么作用？\n" +
        "默认情况下，新的一天从 00:00 开始。如果你经常熬夜或在凌晨休息，可将日期切换时间推迟到 00:00 至 16:00 之间。\n\n" +
        "⏱️ 以 04:00 为例：\n" +
        "• 00:00 到 03:59 之间的打卡仍会计入前一天。\n" +
        "• 到了 04:00 时，习惯列表、连胜天数、热力图、桌面小组件与 Obsidian 导出才会切换到新的一天。\n\n" +
        "🔄 午夜后已有记录的迁移：\n" +
        "如果在午夜后调高起始时间且当天已有打卡、笔记或新建习惯，应用会自动询问是否将这些记录迁移到回退后的日期，避免进度丢失。\n\n" +
        "🔔 提醒通知：\n" +
        "所有定时提醒仍按设备真实系统时间正常触发。",
    "🌙 What does Day Start do?\n" +
        "By default, a new habit day starts at midnight (00:00). If you regularly stay up late (e.g. until 2 or 3 AM), you can delay the daily rollover to any hour between 00:00 and 16:00.\n\n" +
        "⏱️ Example set to 04:00:\n" +
        "• Any completions between 00:00 and 03:59 still count toward the previous calendar date.\n" +
        "• At 04:00, your Today list, streaks, heatmaps, widgets, and Obsidian export automatically roll over to the new day.\n\n" +
        "🔄 Existing entries after midnight:\n" +
        "If you push the rollover hour forward after midnight while completions, notes, or newly started habits already exist on that date, the app will ask whether to move them onto the shifted day so nothing is lost.\n\n" +
        "🔔 Reminders:\n" +
        "Scheduled reminder alarms continue to trigger at your real wall-clock time.",
    "🌙 À quoi sert le début de journée ?\n" +
        "Par défaut, une nouvelle journée commence à minuit (00:00). Si vous vous couchez tard, vous pouvez décaler le changement de jour entre 00:00 et 16:00.\n\n" +
        "⏱️ Exemple réglé sur 04:00 :\n" +
        "• Les validations entre 00:00 et 03:59 comptent encore pour la veille.\n" +
        "• À 04:00, la liste du jour, les séries, les graphiques, le widget et l'export Obsidian basculent vers le nouveau jour.\n\n" +
        "🔄 Entrées existantes après minuit :\n" +
        "Si des validations, notes ou nouvelles habitudes existent déjà après minuit lors du réglage, l'application vous proposera de les déplacer sur le jour actif.\n\n" +
        "🔔 Rappels :\n" +
        "Les notifications programmées continuent de suivre l'heure réelle de votre appareil."
)
