package com.example.ui.screens.habitdetail

import com.example.data.Habit
import com.example.data.HabitSchedulePackageCHelper
import com.example.data.HabitSchedulePatternHelper
import com.example.data.IntervalSpec
import com.example.data.PeriodicStreakCalculator
import com.example.data.getApproxPeriodicWindowDays
import com.example.data.getPeriodicMultiplier
import com.example.data.getPeriodicTargetCount
import com.example.data.isCalendarPeriodicMode
import com.example.tr

object StreakExplanationHelper {

    fun buildCurrentStreakExplanation(habit: Habit, language: String): String {
        val activeModeSummary = buildActiveHabitRule(habit, language, isLongest = false)
        val allModesGuide = buildAllModesGuide(language)
        return "$activeModeSummary\n\n$allModesGuide"
    }

    fun buildLongestStreakExplanation(habit: Habit, language: String): String {
        val activeModeSummary = buildActiveHabitRule(habit, language, isLongest = true)
        val allModesGuide = buildAllModesGuide(language)
        return "$activeModeSummary\n\n$allModesGuide"
    }

    private fun buildActiveHabitRule(habit: Habit, language: String, isLongest: Boolean): String {
        val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
        if (isPeriodic) {
            val isCalendar = habit.isCalendarPeriodicMode()
            val mult = habit.getPeriodicMultiplier().coerceAtLeast(1)
            val defaultTarget = when (habit.frequency) {
                "TIMES_WEEKLY" -> 3
                "TIMES_MONTHLY" -> 15
                HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> 5
                else -> 50
            }
            val periodicCount = habit.getPeriodicTargetCount(defaultTarget)
            val targetLabel = if (habit.type == "NUMBER" && habit.isAggregateSum) {
                val vStr = if (habit.targetValue % 1f == 0f) habit.targetValue.toInt().toString() else habit.targetValue.toString()
                if (habit.unit.isNotBlank()) "$vStr ${habit.unit}" else vStr
            } else {
                "${periodicCount}x"
            }
            val customSpec = if (habit.frequency == HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM) {
                HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
            } else null
            return if (isCalendar) {
                val calUnitDe = when (habit.frequency) {
                    "TIMES_WEEKLY" -> if (mult == 1) "Kalenderwoche (Mo–So)" else "$mult-Wochen-Block"
                    "TIMES_MONTHLY" -> when {
                        mult == 1 -> "Kalendermonat"
                        mult == 3 -> "Quartal (3 Mon.)"
                        else -> "$mult-Monats-Block"
                    }
                    HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> "${customSpec!!.periodAmount}-${HabitSchedulePatternHelper.formatIntervalUnitLabel(customSpec.periodUnit, customSpec.periodAmount, "de")}-Block"
                    else -> if (mult == 1) "Kalenderjahr" else "$mult-Jahres-Block"
                }
                val calUnitEn = when (habit.frequency) {
                    "TIMES_WEEKLY" -> if (mult == 1) "calendar week (Mon–Sun)" else "$mult-week block"
                    "TIMES_MONTHLY" -> when {
                        mult == 1 -> "calendar month"
                        mult == 3 -> "quarter (3 months)"
                        else -> "$mult-month block"
                    }
                    HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> "${customSpec!!.periodAmount}-${HabitSchedulePatternHelper.formatIntervalUnitLabel(customSpec.periodUnit, customSpec.periodAmount, "en")} block"
                    else -> if (mult == 1) "calendar year" else "$mult-year block"
                }
                val calUnitKa = when (habit.frequency) {
                    "TIMES_WEEKLY" -> if (mult == 1) "კალენდარულ კვირაში" else "$mult კვირაში"
                    "TIMES_MONTHLY" -> if (mult == 1) "კალენდარულ თვეში" else "$mult თვეში"
                    HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> "${customSpec!!.periodAmount} ${HabitSchedulePatternHelper.formatIntervalUnitLabel(customSpec.periodUnit, customSpec.periodAmount, "ka")}"
                    else -> if (mult == 1) "კალენდარულ წელში" else "$mult წელში"
                }
                val calUnitZh = when (habit.frequency) {
                    "TIMES_WEEKLY" -> if (mult == 1) "自然周（周一至周日）" else "${mult}周周期"
                    "TIMES_MONTHLY" -> when {
                        mult == 1 -> "自然月"
                        mult == 3 -> "季度（3个月）"
                        else -> "${mult}个月周期"
                    }
                    HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> "${customSpec!!.periodAmount}${HabitSchedulePatternHelper.formatIntervalUnitLabel(customSpec.periodUnit, customSpec.periodAmount, "zh")}周期"
                    else -> if (mult == 1) "自然年" else "${mult}年周期"
                }
                val calUnitFr = when (habit.frequency) {
                    "TIMES_WEEKLY" -> if (mult == 1) "semaine calendaire (lun–dim)" else "bloc de $mult semaines"
                    "TIMES_MONTHLY" -> when {
                        mult == 1 -> "mois calendaire"
                        mult == 3 -> "trimestre (3 mois)"
                        else -> "bloc de $mult mois"
                    }
                    HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> "bloc de ${customSpec!!.periodAmount} ${HabitSchedulePatternHelper.formatIntervalUnitLabel(customSpec.periodUnit, customSpec.periodAmount, "fr")}"
                    else -> if (mult == 1) "année calendaire" else "bloc de $mult ans"
                }
                if (isLongest) {
                    tr(
                        language,
                        "Aktiver Modus – Kalender-Ziel ($targetLabel pro $calUnitDe):\nDeine längste Serie aus aufeinanderfolgenden aktiven Tagen über alle erfolgreich erfüllten Kalender-Zeiträume hinweg.",
                        "აქტიური რეჟიმი – კალენდარული მიზანი ($targetLabel $calUnitKa):\nთქვენი ყველაზე გრძელი სერია ყველა წარმატებული კალენდარული პერიოდის აქტიური დღეებიდან.",
                        "当前模式——日历周期目标（每$calUnitZh $targetLabel）：\n你所有成功达标的日历周期内连续有效天数的历史最高纪录。",
                        "Active mode – Calendar target ($targetLabel per $calUnitEn):\nYour all-time record of consecutive active days across successfully completed calendar periods.",
                        "Mode actif – Objectif calendaire ($targetLabel par $calUnitFr) :\nVotre record absolu de jours actifs consécutifs sur les périodes calendaires réussies."
                    )
                } else {
                    tr(
                        language,
                        "Aktiver Modus – Kalender-Ziel ($targetLabel pro $calUnitDe):\nAlle aktiven Tage jedes erreichten Zeitraums zählen zur Serie. Solange dein Ziel im laufenden Zeitraum noch erreichbar ist, bleibt die bisherige Serie erhalten.",
                        "აქტიური რეჟიმი – კალენდარული მიზანი ($targetLabel $calUnitKa):\nთითოეული შესრულებული პერიოდის ყველა აქტიური დღე ემატება სერიას. სანამ მიმდინარე პერიოდის მიზანი მიღწევადია, სერია არ წყდება.",
                        "当前模式——日历周期目标（每$calUnitZh $targetLabel）：\n每个达标周期内的所有有效天数都会计入连续天数；只要当前周期仍有机会达成，原有连续记录就会保留。",
                        "Active mode – Calendar target ($targetLabel per $calUnitEn):\nEvery active day of each completed period counts toward your streak. As long as the current period is still reachable, your existing streak stays intact.",
                        "Mode actif – Objectif calendaire ($targetLabel par $calUnitFr) :\nTous les jours actifs de chaque période réussie comptent. Tant que la période en cours reste atteignable, votre série est préservée."
                    )
                }
            } else {
                val rollDays = habit.getApproxPeriodicWindowDays().toInt().coerceAtLeast(1)
                if (isLongest) {
                    tr(
                        language,
                        "Aktiver Modus – Rollierend ($targetLabel in $rollDays Tagen):\nDeine längste Serie aus aufeinanderfolgenden Tagen, an denen dein gleitendes $rollDays-Tage-Fenster durchgehend erfüllt war.",
                        "აქტიური რეჟიმი – მცოცავი ფანჯარა ($targetLabel ბოლო $rollDays დღეში):\nზედიზედ დღეების ისტორიული რეკორდი, როცა $rollDays-დღიანი მიზანი სრულდებოდა.",
                        "当前模式——滚动周期目标（每${rollDays}天内 $targetLabel）：\n连续保持过去${rollDays}天滚动目标均处于达标状态的历史最长天数。",
                        "Active mode – Rolling window ($targetLabel in $rollDays days):\nYour historical record of consecutive days where your rolling $rollDays-day window stayed continuously fulfilled.",
                        "Mode actif – Fenêtre glissante ($targetLabel sur $rollDays jours) :\nVotre record historique de jours consécutifs où votre objectif glissant sur $rollDays jours est resté atteint."
                    )
                } else {
                    tr(
                        language,
                        "Aktiver Modus – Rollierend ($targetLabel in $rollDays Tagen):\nZählt jeden Tag in Folge +1, an dem innerhalb der jeweils letzten $rollDays Tage das Ziel erreicht ist.",
                        "აქტიური რეჟიმი – მცოცავი ფანჯარა ($targetLabel ბოლო $rollDays დღეში):\nითვლის ყოველ ზედიზედ დღეს +1-ით, როდესაც ბოლო $rollDays დღის განმავლობაში მიზანი შესრულებულია.",
                        "当前模式——滚动周期目标（每${rollDays}天内 $targetLabel）：\n只要截至当天的最近${rollDays}天窗口满足目标，连续天数就会每天+1。",
                        "Active mode – Rolling window ($targetLabel in $rollDays days):\nCounts +1 for each consecutive day on which the trailing $rollDays-day window meets your target.",
                        "Mode actif – Fenêtre glissante ($targetLabel sur $rollDays jours) :\nAjoute +1 pour chaque jour consécutif où la fenêtre des $rollDays derniers jours atteint l'objectif."
                    )
                }
            }
        }

        val carryNote = if (HabitSchedulePackageCHelper.isCarryOverHabit(habit)) {
            "\n\n" + tr(
                language,
                "Offen bleiben (Carry-Over): Unerledigte Termine rutschen mit „⇄“ auf heute, bis du sie abhakst oder der nächste feste Termin erreicht wird.",
                "ღიად დარჩენა: შეუსრულებელი დავალებები ინაცვლებს „⇄“ დღევანდელ დღეზე შემდეგ ვადამდე.",
                "顺延规则：未完成的任务将带“⇄”自动顺延至今天，直到完成或下一个固定日程到来。",
                "Carry-over active: Overdue tasks roll onto today with ⇄ until completed or the next fixed date arrives.",
                "Report actif : Les tâches en retard glissent avec ⇄ sur aujourd'hui jusqu'à validation ou prochaine échéance."
            )
        } else ""

        if (habit.frequency == "INTERVAL") {
            return when (val spec = HabitSchedulePatternHelper.parseIntervalSpec(habit.specificDays)) {
                is IntervalSpec.ActiveRest -> tr(
                    language,
                    "Aktiver Modus – Aktiv/Pause-Zyklus (${spec.activeDays} aktiv · ${spec.restDays} Pause):\nJeder abgeschlossene aktive Tag zählt +1. Die jeweils ${spec.restDays} Pausentage danach werden neutral übersprungen und brechen die Serie nicht.",
                    "აქტიური რეჟიმი – აქტიური/დასვენების ციკლი (${spec.activeDays} აქტ. · ${spec.restDays} დასვ.):\nთითოეული შესრულებული აქტიური დღე ითვლის +1-ს. დასვენების დღეები ნეიტრალურად გამოიტოვება.",
                    "当前模式——激活/休息循环（连续${spec.activeDays}天 · 休息${spec.restDays}天）：\n每个已完成的激活日计+1；之后的休息日会自动跳过，不会中断你的连续记录。",
                    "Active mode – Active/Rest cycle (${spec.activeDays} active · ${spec.restDays} rest):\nEach completed active day counts +1. Your ${spec.restDays} rest day(s) in each cycle are skipped neutrally without breaking your streak.",
                    "Mode actif – Cycle Actif/Repos (${spec.activeDays} actif · ${spec.restDays} repos) :\nChaque jour actif validé compte +1. Vos ${spec.restDays} jour(s) de repos sont ignorés sans casser la série."
                ) + carryNote
                is IntervalSpec.Every -> {
                    val label = HabitSchedulePatternHelper.formatIntervalSummary(spec, language, short = false)
                    if (!spec.isFlexible) {
                        tr(
                            language,
                            "Aktiver Modus – Festes Intervall ($label):\nJeder fällige Intervall-Termin zählt +1. Ruhetage dazwischen werden übersprungen und unterbrechen die Serie nicht.",
                            "აქტიური რეჟიმი – ფიქსირებული ინტერვალი ($label):\nთითოეული დაგეგმილი დღე ითვლის +1-ს. შუალედური დასვენების დღეები არ წყვეტს სერიას.",
                            "当前模式——固定间隔（$label）：\n每次按计划到期的间隔日成功完成均计+1，中间的休息日会自动跳过，不会中断连续记录。",
                            "Active mode – Fixed interval ($label):\nEach scheduled interval day counts +1. Rest days in between are skipped without breaking your streak.",
                            "Mode actif – Intervalle fixe ($label) :\nChaque jour d'échéance compte +1. Les jours de repos intermédiaires sont ignorés sans casser la série."
                        ) + carryNote
                    } else {
                        tr(
                            language,
                            "Aktiver Modus – Flexibles Intervall ($label nach Abschluss):\nJeder fällige Termin zählt +1. Nach Erledigung startet der nächste Abstand neu; verspätete Termine rutschen als „⇄“ mit, ohne die Serie abzubrechen, solange du abhakst.",
                            "აქტიური რეჟიმი – მოქნილი ინტერვალი ($label დასრულებიდან):\nყოველი ვადაგასვლელი დღის შესრულება ითვლის +1-ს. დაგვიანებული დღეები ინაცვლებს „⇄“ ნიშნით სერიის გაწყვეტის გარეშე.",
                            "当前模式——弹性间隔（完成后 $label）：\n每次到期完成计+1；完成后下一次将从完成日起顺延。逾期未做的任务会带“⇄”自动顺延到今天，不中断连胜。",
                            "Active mode – Flexible interval ($label after completion):\nEach due completion counts +1. Once completed, the next interval resets from that day; overdue occurrences roll forward with ⇄ without breaking your streak.",
                            "Mode actif – Intervalle flexible ($label après validation) :\nChaque échéance validée compte +1. Les tâches en retard glissent avec ⇄ jusqu'à validation sans casser la série."
                        )
                    }
                }
            }
        }

        if (habit.frequency == "SPECIFIC" || habit.frequency == "SPECIFIC_DAYS") {
            return tr(
                language,
                "Aktiver Modus – Bestimmte Tage:\nJeder erfolgreich abgeschlossene geplante Tag zählt +1. Nicht ausgewählte Ruhetage werden übersprungen und unterbrechen deine Serie nicht.",
                "აქტიური რეჟიმი – კონკრეტული დღეები:\nთითოეული დაგეგმილი დღის შესრულება ითვლის +1-ს. არააქტიური დღეები გამოტოვებულია და სერიას არ არღვევს.",
                "当前模式——指定日期：\n每个按计划安排的日期完成后计+1；未安排的休息日会自动跳过，不会中断你的连续记录。",
                "Active mode – Specific days:\nEach completed scheduled day counts +1. Unscheduled rest days are skipped without breaking your streak.",
                "Mode actif – Jours spécifiques :\nChaque jour planifié accompli compte +1. Les jours de repos non planifiés sont ignorés sans interrompre la série."
            ) + carryNote
        }

        // Default: DAILY
        return if (habit.isNegative) {
            tr(
                language,
                "Aktiver Modus – Täglich (Abgewöhnen):\nJeder bewusst bestätigte Tag in Folge innerhalb deines Limits zählt +1. Ein heute noch offener Tag unterbricht die Serie nicht.",
                "აქტიური რეჟიმი – ყოველდღიური (უარის თქმა):\nლიმიტის ფარგლებში დადასტურებული ყოველი ზედიზედ დღე ითვლის +1-ს.",
                "当前模式——每日（戒除/控制类）：\n连续每天手动确认保持在限制范围内即计+1；当天未确认前不会中断昨天的记录。",
                "Active mode – Daily (Quit / Limit):\nEach consciously confirmed day in a row within your limit adds +1. An unlogged pending today does not break yesterday's streak.",
                "Mode actif – Quotidien (À éviter) :\nChaque jour consécutif confirmé dans votre limite compte +1. Le jour en cours en attente ne casse pas la série d'hier."
            )
        } else {
            tr(
                language,
                "Aktiver Modus – Täglich:\nJeder abgeschlossene Tag in Folge zählt +1. Solange der heutige Tag noch offen ist, bleibt deine Serie von gestern bestehen.",
                "აქტიური რეჟიმი – ყოველდღიური:\nყოველი ზედიზედ დასრულებული დღე ითვლის +1-ს. სანამ დღევანდელი დღე ღიაა, გუშინდელი სერია შენარჩუნებულია.",
                "当前模式——每日习惯：\n连续每天完成即计+1；当天尚未到午夜且未标记失败时，昨天的连续记录会继续保留。",
                "Active mode – Daily:\nEach consecutive completed day counts +1. Today stays pending without breaking yesterday's streak until the day ends.",
                "Mode actif – Quotidien :\nChaque jour accompli consécutif compte +1. Le jour en cours reste en attente sans casser la série d'hier."
            )
        }
    }

    fun buildAllModesGuide(language: String): String {
        return tr(
            language,
            "So werden Serien bei allen Frequenz-Modi berechnet:\n" +
                "• Täglich: Jeder erfolgreiche Tag in Folge zählt +1. Ein heute noch offener Tag bricht die Serie nicht.\n" +
                "• Bestimmte Tage (Woche / Monat / Jahr): Jeder geplante Termin zählt +1; Ruhetage dazwischen werden übersprungen.\n" +
                "• Alle N Tage (Fest & Flexibel): Jeder fällige Termin zählt +1 (Wartetage brechen nichts). Bei „Flexibel“ verschiebt sich der nächste Termin nach jedem Abschluss um N Tage.\n" +
                "• X-mal (Kalender – Woche / Monat / Jahr): Sobald das Ziel erreicht ist, zählen ALLE aktiven Tage des Zeitraums (inkl. Ruhetage/Mond) zur Serie – z. B. +7 Tage für eine geschaffte Woche (bei Gesamt-Abschlüssen zählen dagegen nur die tatsächlich gemachten Tage).\n" +
                "• X-mal (Rollierend – 7 / 30 / 365 Tage): Ab Erreichen des Ziels zählt jeder Tag +1, solange das gleitende Fenster der letzten 7 / 30 / 365 Tage erfüllt bleibt.\n" +
                "• Pause & Abgewöhnen: Pausierte Tage werden neutral übersprungen. Bei „Abgewöhnen“ zählt jeder bestätigte Tag im erlaubten Rahmen.",

            "როგორ ითვლება სერიები ყველა სიხშირის რეჟიმში:\n" +
                "• ყოველდღიური: ყოველი ზედიზედ შესრულებული დღე +1 (დღევანდელი მომლოდინე დღე სერიას არ არღვევს).\n" +
                "• კონკრეტული დღეები (კვირა / თვე / წელი): თითოეული დაგეგმილი დღე +1; დასვენების დღეები გამოტოვებულია.\n" +
                "• ყოველ N დღეში (ფიქსირებული და მოქნილი): ყოველი დაგეგმილი დღე +1; მოქნილ რეჟიმში შემდეგი ვადა ითვლება შესრულებიდან.\n" +
                "• X-ჯერ (კალენდარული – კვირა / თვე / წელი): მიზნის შესრულებისას პერიოდის ყველა აქტიური დღე (დასვენების დღეების ჩათვლით, მაგ. 7 დღე კვირაში) ემატება სერიას.\n" +
                "• X-ჯერ (მცოცავი – 7 / 30 / 365 დღე): ყოველი დღე, როცა ბოლო N დღის ფანჯარა მიზანს აკმაყოფილებს, +1.\n" +
                "• პაუზა და უარის თქმა: პაუზის დღეები გამოტოვებულია ნეიტრალურად. უარის თქმის ჩვევებში ითვლება ლიმიტში დადასტურებული დღეები.",

            "所有频率模式的连续天数计算规则：\n" +
                "• 每日习惯：连续每天完成+1；当天未完成且未标失败时不中断昨天的连续。\n" +
                "• 指定日期（每周/每月/每年特定日）：每个计划日完成+1，中间休息日跳过不中断。\n" +
                "• 每 N 天（固定与弹性）：每个到期日完成+1（等待日跳过）；弹性模式下，每次完成后按当前日期重新顺延 N 天。\n" +
                "• 周期 X 次（日历自然周 / 月 / 年）：达标后该周期内的全部有效天（含月亮休息日，例如一周 7 天）都会计入连续天数（而总完成次数仅计实际打卡日）。\n" +
                "• 周期 X 次（滚动 7 / 30 / 365 天）：达标后，只要截至当日的最近 7/30/365 天仍满足目标，每天+1。\n" +
                "• 暂停与戒除类：暂停日中性跳过；戒除类习惯在已确认且未超限的每一天计为成功。",

            "How streaks are counted across all frequency modes:\n" +
                "• Daily: Each consecutive completed day adds +1. An unlogged pending today does not break yesterday's streak.\n" +
                "• Specific Days (Week / Month / Year): Each completed scheduled occurrence adds +1; unscheduled rest days are skipped.\n" +
                "• Every N Days (Fixed & Flexible): Each due day adds +1 (wait days are skipped). In Flexible mode, the next due date shifts N days from your completion.\n" +
                "• X Times (Calendar – Week / Month / Year): Reaching the period goal counts ALL active days of that period (including rest/moon days, e.g. 7 days for a completed week), whereas Total Completions only count actual check-ins.\n" +
                "• X Times (Rolling – 7 / 30 / 365 days): Once reached, each consecutive day adds +1 while the trailing 7/30/365-day window stays above target.\n" +
                "• Paused Days & Quit Habits: Paused days are skipped neutrally. Quit habits count each confirmed day within your limit.",

            "Règles de calcul des séries selon la fréquence :\n" +
                "• Quotidien : Chaque jour réussi consécutif ajoute +1. Le jour en cours en attente ne casse pas la série d'hier.\n" +
                "• Jours spécifiques (Semaine / Mois / Année) : Chaque jour prévu accompli ajoute +1 ; les jours de repos sont ignorés.\n" +
                "• Tous les N jours (Fixe & Flexible) : Chaque échéance validée ajoute +1. En mode Flexible, le prochain délai repart du jour de validation.\n" +
                "• X fois (Calendaire – Semaine / Mois / Année) : Une fois l'objectif atteint, TOUS les jours actifs de la période (y compris les jours de repos/lune, ex. 7 jours/semaine) comptent pour la série (contrairement au total des réussites).\n" +
                "• X fois (Glissant – 7 / 30 / 365 j) : Une fois atteint, chaque jour ajoute +1 tant que la fenêtre glissante reste validée.\n" +
                "• Pause & Habitudes à éviter : Les jours en pause sont ignorés sans pénalité ; les jours confirmés dans votre limite comptent."
        )
    }
}
