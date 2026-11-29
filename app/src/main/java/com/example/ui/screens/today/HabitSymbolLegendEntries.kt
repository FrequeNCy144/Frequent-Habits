package com.example.ui.screens.today

import com.example.tr

internal enum class LegendSymbolType {
    REQUIRED_OPEN,
    OPTIONAL_BUFFER,
    PERIOD_TARGET_REACHED,
    PERIOD_REST_DAY,
    COMPLETED_TODAY,
    FAILED_TODAY,
    PAUSED,
    NUMERIC_RING
}

internal enum class LegendCategory {
    EMPTY_ACTIONABLE,
    LOGGED_STATE,
    NUMERIC_STATE
}

internal data class LegendTapStep(
    val symbol: LegendSymbolType,
    val label: String
)

internal data class LegendEntry(
    val type: LegendSymbolType,
    val category: LegendCategory,
    val badge: String?,
    val title: String,
    val description: String,
    val tapSteps: List<LegendTapStep> = emptyList(),
    val hint: String? = null
)

internal fun buildLegendEntries(language: String): List<LegendEntry> {
    val emptyTag = tr(language, "Noch offen", "ცარიელი", "未打卡", "Empty", "Ouvert")
    val stepOpen = tr(language, "Offen", "ღია", "待办", "Open", "Ouvert")
    val stepDone = tr(language, "Erledigt", "დასრულ.", "完成", "Done", "Fait")
    val stepBonus = tr(language, "Bonus", "ბონუსი", "加练", "Bonus", "Bonus")
    val stepRest = tr(language, "Ruhetag", "დასვენება", "休息", "Rest", "Repos")
    val stepMissed = tr(language, "Verpasst", "გამოტოვ.", "未达", "Missed", "Manqué")

    return listOf(
        LegendEntry(
            type = LegendSymbolType.REQUIRED_OPEN,
            category = LegendCategory.EMPTY_ACTIONABLE,
            badge = emptyTag,
            title = tr(
                language,
                "Offen · Pflicht",
                "ღია · სავალდებულო",
                "待办 · 必做",
                "Open · Due today",
                "Ouvert · À faire"
            ),
            description = tr(
                language,
                "Heute noch nicht abgehakt. Zählt fest zum Tagesziel.",
                "დღეს ჯერ არ არის მონიშნული. ითვლება დღის მიზანში.",
                "今日尚未打卡，计入今日必须完成的目标。",
                "Not logged yet today. Counts toward today's goal.",
                "Pas encore validé aujourd'hui. Compte pour l'objectif du jour."
            ),
            tapSteps = listOf(
                LegendTapStep(LegendSymbolType.REQUIRED_OPEN, stepOpen),
                LegendTapStep(LegendSymbolType.COMPLETED_TODAY, stepDone),
                LegendTapStep(LegendSymbolType.FAILED_TODAY, stepMissed)
            )
        ),
        LegendEntry(
            type = LegendSymbolType.OPTIONAL_BUFFER,
            category = LegendCategory.EMPTY_ACTIONABLE,
            badge = emptyTag,
            title = tr(
                language,
                "Offen · Optional",
                "ღია · არასავალდებულო",
                "待办 · 可选",
                "Open · Optional",
                "Ouvert · Optionnel"
            ),
            description = tr(
                language,
                "Heute noch leer. Genug Puffertage übrig – offenlassen blockiert keine 100 %.",
                "დღეს ცარიელია. პერიოდში საკმარისი დღეა დარჩენილი — 100%-ს არ ბლოკავს.",
                "今日未打卡。周期余量充足，留空不影响 100%。",
                "Not logged yet today. Enough period days remain, so skipping won't block 100%.",
                "Encore vide aujourd'hui. Assez de jours restants, ne bloque pas les 100 %."
            ),
            tapSteps = listOf(
                LegendTapStep(LegendSymbolType.OPTIONAL_BUFFER, stepOpen),
                LegendTapStep(LegendSymbolType.COMPLETED_TODAY, stepDone),
                LegendTapStep(LegendSymbolType.FAILED_TODAY, stepMissed)
            )
        ),
        LegendEntry(
            type = LegendSymbolType.PERIOD_TARGET_REACHED,
            category = LegendCategory.EMPTY_ACTIONABLE,
            badge = emptyTag,
            title = tr(
                language,
                "Offen · Ziel erfüllt",
                "ღია · მიზანი სრულია",
                "待选 · 周期已达标",
                "Open · Goal met",
                "Ouvert · Atteint"
            ),
            description = tr(
                language,
                "Für heute noch leer! Dein Zeitraum-Ziel ist voll – wähle per Tippen Bonus oder Ruhetag.",
                "დღეს ისევ ცარიელია! პერიოდის მიზანი სრულია — აირჩიეთ ბონუსი ან დასვენება.",
                "今日仍未填写！本期目标已满，可点击选择加练或休息日。",
                "Still empty for today! Your period goal is met — tap to choose Bonus or Rest day.",
                "Encore vide aujourd'hui ! Objectif de période atteint — choisissez Bonus ou Repos."
            ),
            tapSteps = listOf(
                LegendTapStep(LegendSymbolType.PERIOD_TARGET_REACHED, stepOpen),
                LegendTapStep(LegendSymbolType.COMPLETED_TODAY, stepBonus),
                LegendTapStep(LegendSymbolType.PERIOD_REST_DAY, stepRest)
            )
        ),
        LegendEntry(
            type = LegendSymbolType.COMPLETED_TODAY,
            category = LegendCategory.LOGGED_STATE,
            badge = null,
            title = tr(
                language,
                "Erledigt / Bonus",
                "დასრულებული / ბონუსი",
                "已完成 / 额外加练",
                "Done / Bonus",
                "Terminé / Bonus"
            ),
            description = tr(
                language,
                "Für heute erledigt. Bei vollem Zeitraum-Ziel zählt ein weiterer Haken als Bonus.",
                "დღეს შესრულებულია. სრული პერიოდის შემდეგ ითვლება ბონუს დღედ.",
                "今日已完成。若本期目标已满，则计为额外加练日。",
                "Completed today. When your period goal is already met, this logs a Bonus day.",
                "Validé aujourd'hui. Compte comme jour bonus si la période est déjà remplie."
            ),
            tapSteps = listOf(
                LegendTapStep(LegendSymbolType.COMPLETED_TODAY, stepDone),
                LegendTapStep(LegendSymbolType.FAILED_TODAY, stepMissed),
                LegendTapStep(LegendSymbolType.REQUIRED_OPEN, stepOpen)
            )
        ),
        LegendEntry(
            type = LegendSymbolType.PERIOD_REST_DAY,
            category = LegendCategory.LOGGED_STATE,
            badge = null,
            title = tr(
                language,
                "Ruhetag",
                "დასვენების დღე",
                "休息日",
                "Rest day",
                "Jour de repos"
            ),
            description = tr(
                language,
                "Bewusste Pause nach erfülltem Ziel. Zählt nicht als verpasst.",
                "შეგნებული პაუზა მიღწეული მიზნის შემდეგ. არ ითვლება ჩავარდნად.",
                "目标达成后主动休息，不会增加次数，也不计入失败。",
                "Intentional rest after meeting your goal. Never counts as missed.",
                "Pause choisie après avoir atteint l'objectif. Jamais compté comme manqué."
            ),
            tapSteps = listOf(
                LegendTapStep(LegendSymbolType.PERIOD_REST_DAY, stepRest),
                LegendTapStep(LegendSymbolType.PERIOD_TARGET_REACHED, stepOpen),
                LegendTapStep(LegendSymbolType.COMPLETED_TODAY, stepBonus)
            )
        ),
        LegendEntry(
            type = LegendSymbolType.FAILED_TODAY,
            category = LegendCategory.LOGGED_STATE,
            badge = null,
            title = tr(
                language,
                "Verpasst / Rückfall",
                "გამოტოვებული / ჩავარდნა",
                "未达成 / 破戒",
                "Missed / Relapse",
                "Manqué / Rechute"
            ),
            description = tr(
                language,
                "Bewusst mit X markiert. Verhindert heute 100 %, auch bei Puffertagen.",
                "X-ით მონიშნულია. დღეს 100%-ს ბლოკავს მაშინაც კი, თუ მარაგი გაქვთ.",
                "主动标记为未完成，今日无法达到 100%。",
                "Marked with X. Prevents 100% today even if buffer days remain.",
                "Marqué d'un X. Empêche les 100 % aujourd'hui même avec des jours restants."
            ),
            tapSteps = listOf(
                LegendTapStep(LegendSymbolType.FAILED_TODAY, stepMissed),
                LegendTapStep(LegendSymbolType.REQUIRED_OPEN, stepOpen)
            )
        ),
        LegendEntry(
            type = LegendSymbolType.PAUSED,
            category = LegendCategory.LOGGED_STATE,
            badge = null,
            title = tr(
                language,
                "Pausiert",
                "დაპაუზებული",
                "已暂停",
                "Paused",
                "En pause"
            ),
            description = tr(
                language,
                "Neutral ausgeklammert – reduziert das Periodenziel und zählt heute nicht.",
                "ნეიტრალურად გამოტოვებული — დღეს არ ითვლება.",
                "中性跳过当天，并按需减少本期所需次数。",
                "Excluded neutrally — reduces the period target and skips today.",
                "Exclu de façon neutre — ajuste l'objectif et passe aujourd'hui."
            ),
            hint = tr(
                language,
                "Langdruck auf eine Gewohnheit",
                "ხანგრძლივი დაჭერა ჩვევაზე",
                "长按习惯条目设置",
                "Long-press a habit",
                "Appui long sur une habitude"
            )
        ),
        LegendEntry(
            type = LegendSymbolType.NUMERIC_RING,
            category = LegendCategory.NUMERIC_STATE,
            badge = null,
            title = tr(
                language,
                "Zahlen-Fortschritt",
                "რაოდენობრივი პროგრესი",
                "数值进度",
                "Numeric progress",
                "Progression chiffrée"
            ),
            description = tr(
                language,
                "Ring füllt sich bis zum Ziel. Gestrichelt, solange der Tag optional ist.",
                "რგოლი ივსება მიზნამდე. წყვეტილია, სანამ დღე არასავალდებულოა.",
                "圆环随数值填满至目标；可选缓冲日外环呈虚线。",
                "Ring fills toward your target; dashed track while today is optional.",
                "L'anneau se remplit jusqu'à l'objectif ; piste en pointillés si optionnel."
            ),
            hint = tr(
                language,
                "Tippen +1 · Langdruck für Schnell-Schritt",
                "შეხება +1 · ხანგრძლივი დაჭერა სწრაფი ნაბიჯისთვის",
                "轻触累加 · 长按快速增量",
                "Tap to add · Long-press for quick step",
                "Touchez pour ajouter · Appui long rapide"
            )
        )
    )
}
