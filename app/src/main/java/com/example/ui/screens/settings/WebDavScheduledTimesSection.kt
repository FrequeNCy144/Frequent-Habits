package com.example.ui.screens.settings

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tr
import com.example.ui.theme.AppBorder
import com.example.ui.theme.LocalEInkMode
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.ProgressTrack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebDavScheduledTimesSection(
    lang: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    times: List<Pair<Int, Int>>,
    onTimesChange: (List<Pair<Int, Int>>) -> Unit,
    switchColors: SwitchColors
) {
    val context = LocalContext.current
    val isEInk = LocalEInkMode.current
    val borderCol = if (isEInk) Color(0xFF111115) else AppBorder

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = tr(
                        lang,
                        "Feste Sync-Uhrzeiten",
                        "ფიქსირებული სინქრონიზაციის დრო",
                        "固定每日同步时间",
                        "Fixed sync times",
                        "Heures de synchro fixes"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = tr(
                        lang,
                        "Synchronisiert täglich zu festen Uhrzeiten (holt verpasste Zeiten automatisch nach).",
                        "სინქრონიზდება ყოველდღე მითითებულ დროს.",
                        "每天按设定时间定时同步（若离线或休眠，联网亮屏后自动补同步）。",
                        "Syncs daily at fixed times (catches up automatically if sleeping or offline).",
                        "Synchronise chaque jour à heure fixe (rattrapage auto si hors ligne)."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onEnabledChange,
                colors = switchColors,
                modifier = Modifier.testTag("scheduled_sync_enabled_switch")
            )
        }

        if (enabled) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                times.forEach { (hour, minute) ->
                    val label = String.format(Locale.US, "%02d:%02d", hour, minute)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isEInk) Color.White else ProgressTrack,
                        border = BorderStroke(1.dp, PrimaryViolet.copy(alpha = 0.55f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 10.dp, end = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = PrimaryViolet,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clickable {
                                        TimePickerDialog(
                                            context,
                                            { _, newH, newM ->
                                                val updated = (times.filterNot { it.first == hour && it.second == minute } + (newH to newM))
                                                    .distinct()
                                                    .sortedWith(compareBy({ it.first }, { it.second }))
                                                onTimesChange(updated)
                                            },
                                            hour,
                                            minute,
                                            DateFormat.is24HourFormat(context)
                                        ).show()
                                    }
                                    .padding(vertical = 10.dp)
                            )
                            IconButton(
                                onClick = {
                                    onTimesChange(times.filterNot { it.first == hour && it.second == minute })
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("remove_sync_time_$label")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = tr(lang, "Entfernen", "წაშლა", "移除", "Remove", "Supprimer"),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val defaultHour = if (times.none { it.first == 12 }) 12 else 18
                        TimePickerDialog(
                            context,
                            { _, newH, newM ->
                                val updated = (times + (newH to newM))
                                    .distinct()
                                    .sortedWith(compareBy({ it.first }, { it.second }))
                                onTimesChange(updated)
                            },
                            defaultHour,
                            0,
                            DateFormat.is24HourFormat(context)
                        ).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, borderCol),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_scheduled_sync_time_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = PrimaryViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(lang, "Uhrzeit hinzufügen", "დროის დამატება", "添加时间", "Add time", "Ajouter heure"),
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (times.isEmpty()) {
                Text(
                    text = tr(
                        lang,
                        "Füge mindestens eine Uhrzeit hinzu, damit der tägliche Zeitplan aktiv wird.",
                        "დაამატეთ მინიმუმ ერთი დრო.",
                        "请至少添加一个时间以启用每日定时同步。",
                        "Add at least one time to activate the daily schedule.",
                        "Ajoutez au moins une heure pour activer la planification."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
