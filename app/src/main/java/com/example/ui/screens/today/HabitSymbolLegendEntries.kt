package com.example.ui.screens.today

import com.example.tr

internal enum class LegendSymbolType {
    REQUIRED_OPEN,
    PAST_PENDING,
    OPTIONAL_BUFFER,
    PERIOD_TARGET_REACHED,
    PERIOD_REST_DAY,
    COMPLETED_TODAY,
    FAILED_TODAY,
    PAUSED,
    NUMERIC_RING,
    STREAK_HABIT,
    STREAK_HABIT_PENDING,
    STREAK_PERFECT,
    STREAK_PERFECT_PENDING
}

internal enum class LegendCategory {
    EMPTY_ACTIONABLE,
    LOGGED_STATE,
    NUMERIC_STATE,
    STREAK_STATE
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
    val hint: String? = null,
    val showStepArrows: Boolean = true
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
            type = LegendSymbolType.PAST_PENDING,
            category = LegendCategory.EMPTY_ACTIONABLE,
            badge = tr(language, "Nachholbar", "შესავსები", "可补录", "Catch-up", "À rattraper"),
            title = tr(
                language,
                "Offen · Vergangene Tage",
                "ღია · გასული დღეები",
                "待补录 · 过往天数",
                "Open · Past Catch-Up",
                "Ouvert · Jours passés"
            ),
            description = tr(
                language,
                "Gelber Ring für offene Tage im Nachholfenster (Standard 7 Tage). Solange noch Tage offen sind, pausiert deine Serie ohne abzureißen — erst nach Ablauf des Fensters zählen sie als gescheitert.",
                "ყვითელი რგოლი გასულ დღეებზე (სტანდარტულად 7 დღე). სანამ ღიაა, სერია პაუზდება გაწყვეტის გარეშე.",
                "黄色圆环代表补录窗口内（默认7天）的过往待办日。在此期间连胜暂不中断，超期后才计为未达成。",
                "Amber ring for open past days inside your catch-up window (default 7 days). Your streak pauses without breaking until the window expires.",
                "Anneau ambre pour les jours passés dans la fenêtre de rattrapage (7 jours par défaut). La série est suspendue sans casser avant expiration."
            ),
            hint = tr(
                language,
                "In Einstellungen → Verhalten anpassbar (1–30 Tage)",
                "შეცვლა: პარამეტრები → ქცევა (1–30 დღე)",
                "可在 设置 → 行为 中调整（1–30天）",
                "Configurable in Settings → Behavior (1–30 days)",
                "Réglable dans Paramètres → Comportement (1–30 j)"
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
        ),
        LegendEntry(
            type = LegendSymbolType.STREAK_HABIT,
            category = LegendCategory.STREAK_STATE,
            badge = tr(language, "Serie", "სერია", "连胜", "Streak", "Série"),
            title = tr(
                language,
                "Gewohnheits-Flamme",
                "ჩვევის ალი",
                "单习惯火焰",
                "Habit Streak Flame",
                "Flamme d'habitude"
            ),
            description = tr(
                language,
                "Durchgehende Flamme: Alle vergangenen Tage im Fenster sind erledigt. Gestrichelte Flamme: Es gibt noch offene Tage nachzutragen — einfach auf die Flamme tippen!",
                "მყარი ალი: ყველა წინა დღე შევსებულია. წყვეტილი ალი: დარჩენილია ღია დღეები — შეეხეთ შესავსებად!",
                "实线火焰：过往窗口期天数已全部处理。虚线火焰：仍有过往日期待补录——点击火焰即可直接补录！",
                "Solid flame: all past days in the window are settled. Dashed flame: past days remain open — tap the flame to catch up!",
                "Flamme pleine : tous les jours passés sont réglés. Flamme en pointillés : jours ouverts à rattraper d'un toucher !"
            ),
            tapSteps = listOf(
                LegendTapStep(
                    LegendSymbolType.STREAK_HABIT,
                    tr(language, "Aktiv", "აქტიური", "活跃", "Active", "Active")
                ),
                LegendTapStep(
                    LegendSymbolType.STREAK_HABIT_PENDING,
                    tr(language, "Offen (Tap!)", "ღია (შეეხეთ)", "待补录(点击)", "Pending (Tap!)", "Ouvert (Toucher)")
                )
            )
        ),
        LegendEntry(
            type = LegendSymbolType.STREAK_PERFECT,
            category = LegendCategory.STREAK_STATE,
            badge = tr(language, "Perfekte Tage", "სრულყოფილი დღეები", "完美日", "Perfect Days", "Jours parfaits"),
            title = tr(
                language,
                "Perfekte-Tage-Flamme",
                "სრულყოფილი დღეების ალი",
                "完美日三焰图标",
                "Perfect Day Flame",
                "Flamme Jour Parfait"
            ),
            description = tr(
                language,
                "Dreifache Flamme für aufeinanderfolgende 100%-Tage. Wird gestrichelt, sobald noch Gewohnheiten vergangener Tage offen sind — tippen öffnet direkt die Nachtrage-Ansicht.",
                "სამმაგი ალი ზედიზედ 100%-იანი დღეებისთვის. წყვეტილია, როცა გასული დღეები ღიაა — შეხებით გაიხსნება შევსება.",
                "三束火焰代表连续 100% 完美日。若过往窗口期内尚有未确认习惯，火焰呈虚线，点击即可直接打开补录窗口。",
                "Triple-tongue flame for consecutive 100% days. Appears dashed whenever past days still have open habits — tap to open Catch-Up.",
                "Triple flamme pour les jours consécutifs à 100 %. En pointillés s'il reste des jours ouverts — touchez pour rattraper."
            ),
            tapSteps = listOf(
                LegendTapStep(
                    LegendSymbolType.STREAK_PERFECT,
                    tr(language, "Perfekt", "სრულყ.", "完美", "Perfect", "Parfait")
                ),
                LegendTapStep(
                    LegendSymbolType.STREAK_PERFECT_PENDING,
                    tr(language, "Offen (Tap!)", "ღია (შეეხეთ)", "待补录(点击)", "Pending (Tap!)", "Ouvert (Toucher)")
                )
            )
        )
    )
}
