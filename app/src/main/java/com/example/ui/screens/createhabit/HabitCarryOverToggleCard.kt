package com.example.ui.screens.createhabit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
fun HabitCarryOverToggleCard(
    language: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    activeColor: Color,
    onShowInfoDialog: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = rememberFrequencyPalette(activeColor)
    val isEInk = palette.isEInk
    val effectiveAccent = activeColor

    Surface(
        shape = FrequencyShapes.ControlShape,
        color = palette.elevatedBg,
        border = BorderStroke(
            width = if (isEInk && enabled) 1.5.dp else 1.dp,
            color = if (enabled) effectiveAccent.copy(alpha = if (isEInk) 0.78f else 0.45f) else palette.border
        ),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onEnabledChange(!enabled) }
            .testTag("carry_over_toggle_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tr(
                        language,
                        "Offen bleiben bis erledigt (Übertrag)",
                        "გადატანა შესრულებამდე",
                        "未完成前顺延至今日",
                        "Roll over until done (Carry-over)",
                        "Reporter jusqu'à validation"
                    ),
                    fontFamily = FrequencyDisplayFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                InfoIconButton(
                    title = tr(
                        language,
                        "Übertrag bis zum nächsten Termin",
                        "გადატანა შემდეგ ვადამდე",
                        "顺延至下次预定日",
                        "Carry-Over Until Next Due Date",
                        "Report jusqu'à la prochaine échéance"
                    ),
                    explanation = tr(
                        language,
                        "Wenn ein fälliges Datum verpasst wird, wandert die Aufgabe automatisch auf Heute mit – ohne Zwischen-Fehltage und ohne den festen Rhythmus zu verschieben.\n\n" +
                            "• Erledigst du sie nachträglich: Der nächste reguläre Termin bleibt fest an seinem Datum.\n" +
                            "• Erreicht der Kalender vorher den nächsten festen Termin: Der alte Termin wird rückwirkend als verpasst gewertet und der neue Termin wird aktiv.\n" +
                            "• Bei Aktiv/Pause-Zyklen: Gilt für den letzten Aktiv-Tag beim Übergang in die Ruhephase (aufeinanderfolgende Aktiv-Tage stapeln sich nicht).",
                        "თუ გეგმიური დღე გამოტოვებულია, დავალება ავტომატურად გადმოვა დღევანდელ დღეზე შემდეგ ფიქსირებულ თარიღამდე.\n\n" +
                            "• მოგვიანებით შესრულებისას მომდევნო რიტმი უცვლელი რჩება.\n" +
                            "• თუ მომდევნო ვადა დადგა, ძველი გამოტოვებულად ჩაითვლება და ახალი გააქტიურდება.\n" +
                            "• აქტიური/პაუზის ციკლებში: გადატანა მოქმედებს ბოლო აქტიური დღიდან დასვენების დღეებზე.",
                        "若错过了预定日期，该任务会自动顺延到今天（中间天数不显示为失败），且不改变原定的固定周期。\n\n" +
                            "• 若你在下一期前补签完成：下次预定日期保持固定不变。\n" +
                            "• 若在完成前已到下一预定日：旧日期记为未完成，新的预定日自动激活。\n" +
                            "• 活跃/休息循环：仅从最后一个活跃日顺延至休息日（连续活跃日不会叠加）。",
                        "If you miss a scheduled date, the habit rolls forward onto Today without cluttering intermediate days—while keeping your fixed cadence intact.\n\n" +
                            "• Completing late: Your next regular due date stays fixed.\n" +
                            "• Next due date arrives first: The old date is recorded as missed and the new cycle begins.\n" +
                            "• Active/Rest cycles: Applies from the last active day into rest days (consecutive active days do not stack).",
                        "Si une échéance est manquée, l'habitude suit aujourd'hui sans encombrer les jours intermédiaires, tout en gardant le rythme fixe.\n\n" +
                            "• Validée en retard : la prochaine échéance reste fixe.\n" +
                            "• Prochaine échéance atteinte avant : l'ancienne passe en manquée et la nouvelle démarre.\n" +
                            "• Cycles Actif/Repos : s'applique du dernier jour actif vers les jours de repos (sans cumul entre jours actifs)."
                    ),
                    onClick = onShowInfoDialog,
                    accentColor = effectiveAccent
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = enabled,
                onCheckedChange = onEnabledChange,
                modifier = Modifier.testTag("carry_over_switch"),
                colors = frequencySwitchColors(effectiveAccent)
            )
        }
    }
}
