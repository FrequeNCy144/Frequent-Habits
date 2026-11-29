package com.example.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PerfectDaysStats
import com.example.tr
import com.example.ui.components.InfoIconButton
import com.example.ui.theme.*

@Composable
fun OverallPerfectDaysCard(
    perfectDaysStats: PerfectDaysStats,
    language: String,
    accentColor: Color = PrimaryViolet,
    onInfoClick: (String, String) -> Unit
) {
    val currentStreakExplanation = tr(
        language,
        "Aufeinanderfolgende Tage bis heute, an denen alle fälligen Gewohnheiten zu 100% erfüllt waren.\n\nBei Wochen-, Monats- & Jahreszielen bleiben erreichbare Puffer-Tage neutral; sobald das Periodenziel erreicht ist, zählen übrige Ruhetage (Mond) als erfüllt. Pausierte Tage werden neutral übersprungen.",
        "ზედიზედ დღეები დღემდე, როცა ყველა დაგეგმილი ჩვევა 100%-ით შესრულდა.\n\nკვირის/თვის/წლის მიზნებში ბუფერული დღეები ნეიტრალურია, მიზნის მიღწევის შემდეგ კი დასვენების დღეები (მთვარე) შესრულებულად ითვლება.",
        "截至今天为止，连续完成全部到期习惯（100%）的天数。\n\n周期习惯（每周/每月/每年）的缓冲日中性跳过；达标后，休息日（月亮）视同已满足。暂停日也不中断连胜。",
        "Consecutive days up to today where 100% of scheduled habits were satisfied.\n\nFor weekly/monthly/yearly goals, reachable buffer days stay neutral; once the goal is reached, remaining rest days (moon) count as fulfilled. Paused days skip neutrally.",
        "Jours consécutifs jusqu'à aujourd'hui avec 100 % des habitudes satisfaites.\n\nPour les objectifs périodiques, les jours tampons restent neutres et les jours de repos (lune) comptent comme validés une fois l'objectif atteint."
    )

    val longestStreakExplanation = tr(
        language,
        "Deine historische Bestleistung an aufeinanderfolgenden perfekten Tagen (inkl. erfüllter Ruhetage nach erreichtem Wochen-/Periodenziel und neutraler Pausentage).",
        "თქვენი ისტორიული რეკორდი ზედიზედ სრულყოფილ დღეებში (შესრულებული პერიოდის დასვენების დღეებისა და პაუზების გათვალისწინებით).",
        "历史上连续达成完美日的最长纪录（周期达标后的休息日视同满足，暂停日中性跳过）。",
        "Your all-time highest record of consecutive perfect days (including fulfilled rest days once periodic goals are met, with paused days skipped neutrally).",
        "Votre record historique de jours parfaits consécutifs (incluant les jours de repos validés après objectif atteint et les jours en pause ignorés)."
    )

    val currentDaysText = "${perfectDaysStats.currentStreak} " + tr(
        language,
        if (perfectDaysStats.currentStreak == 1) "Tag" else "Tage",
        "დღე",
        "天",
        if (perfectDaysStats.currentStreak == 1) "Day" else "Days",
        if (perfectDaysStats.currentStreak == 1) "Jour" else "Jours"
    )

    val longestDaysText = "${perfectDaysStats.perfectDaysStreak} " + tr(
        language,
        if (perfectDaysStats.perfectDaysStreak == 1) "Tag" else "Tage",
        "დღე",
        "天",
        if (perfectDaysStats.perfectDaysStreak == 1) "Day" else "Days",
        if (perfectDaysStats.perfectDaysStreak == 1) "Jour" else "Jours"
    )

    val isEInk = LocalEInkMode.current

    // Row of 2 streak cards (Aktuelle Serie & Beste Serie) matching HabitDetailScreen design
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Current streak card (Flame)
        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .weight(1f)
                .border(
                    if (isEInk) 1.5.dp else 1.2.dp,
                    if (isEInk) Color(0xFF111115) else AppBorder,
                    RoundedCornerShape(20.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    InfoIconButton(
                        title = tr(language, "Aktuelle Serie", "მიმდინარე სერია", "当前连续", "Current Streak", "Série actuelle"),
                        explanation = currentStreakExplanation,
                        onClick = { t, e -> onInfoClick(t, e) }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(if (isEInk) Color(0xFF111115).copy(alpha = 0.08f) else ProgressTrack.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Current streak",
                            tint = when {
                                isEInk && perfectDaysStats.currentStreak > 0 -> Color(0xFF111115)
                                isEInk -> Color(0xFF71717A)
                                perfectDaysStats.currentStreak > 0 -> PerfectStreakFlame
                                else -> TextSecondary.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = tr(language, "Aktuelle Serie", "მიმდინარე სერია", "当前连续", "Current streak", "Série actuelle"),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = currentDaysText,
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 22.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Best streak card (Trophy)
        Card(
            colors = CardDefaults.cardColors(containerColor = AppCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .weight(1f)
                .border(
                    if (isEInk) 1.5.dp else 1.2.dp,
                    if (isEInk) Color(0xFF111115) else AppBorder,
                    RoundedCornerShape(20.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    InfoIconButton(
                        title = tr(language, "Beste Serie", "საუკეთესო სერია", "最佳连续", "Best Streak", "Meilleure série"),
                        explanation = longestStreakExplanation,
                        onClick = { t, e -> onInfoClick(t, e) }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(if (isEInk) Color(0xFF111115).copy(alpha = 0.08f) else ProgressTrack.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Best streak",
                            tint = when {
                                isEInk && perfectDaysStats.perfectDaysStreak > 0 -> Color(0xFF111115)
                                isEInk -> Color(0xFF71717A)
                                perfectDaysStats.perfectDaysStreak > 0 -> PerfectStreakFlame
                                else -> TextSecondary.copy(alpha = 0.4f)
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = tr(language, "Beste Serie", "საუკეთესო სერია", "最佳连续", "Best streak", "Meilleure série"),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = longestDaysText,
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 22.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
