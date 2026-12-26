package com.example.ui.screens.profile

import com.example.ui.components.Achievement
import com.example.tr

object AchievementExplanations {
    fun habitStreaksText(language: String): String {
        val base = tr(
            language,
            "Gewohnheiten-Serien belohnen dich für deine Ausdauer bei jeder einzelnen Gewohnheit!\n\n" +
                    "Basierend auf deiner längsten Serie aller Zeiten erhältst du folgende Abzeichen:\n\n" +
                    "• 🪵 Holz-Serie: 7 Tage\n" +
                    "• 🥉 Bronze-Serie: 14 Tage\n" +
                    "• 🥈 Silber-Serie: 30 Tage\n" +
                    "• 🥇 Gold-Serie: 100 Tage\n" +
                    "• 💎 Diamant-Serie: 365 Tage\n\n" +
                    "Tippe auf die Abzeichen in der jeweiligen Gewohnheitskarte, um weitere Details zu sehen!",
            "ჩვევების სერიები დაგაჯილდოებთ თითოეული ჩვევის სტაბილურობისთვის!\n\n" +
                    "თქვენი ყველაზე გრძელი სერიის მიხედვით იღებთ შემდეგ სამკერდე ნიშნებს:\n\n" +
                    "• 🪵 ხის სერია: 7 დღე\n" +
                    "• 🥉 ბრინჯაოს სერია: 14 დღე\n" +
                    "• 🥈 ვერცხლის სერია: 30 დღე\n" +
                    "• 🥇 ოქროს სერია: 100 დღე\n" +
                    "• 💎 ბრილიანტის სერია: 365 დღე\n\n" +
                    "შეეხეთ სამკერდე ნიშნებს თითოეული ჩვევის ბარათში დამატებითი დეტალების სანახავად!",
            "习惯连续记录奖励你在每个习惯上的长期坚持！\n\n" +
                    "根据该习惯的历史最长连续天数，可解锁以下勋章：\n\n" +
                    "• 🪵 木质连续：7 天\n" +
                    "• 🥉 青铜连续：14 天\n" +
                    "• 🥈 白银连续：30 天\n" +
                    "• 🥇 黄金连续：100 天\n" +
                    "• 💎 钻石连续：365 天\n\n" +
                    "点击各习惯卡片中的勋章即可查看详情！",
            "Habit Streaks reward your consistency on every individual habit!\n\n" +
                    "Based on your all-time longest streak, you earn these badges:\n\n" +
                    "• 🪵 Wood Streak: 7 days\n" +
                    "• 🥉 Bronze Streak: 14 days\n" +
                    "• 🥈 Silver Streak: 30 days\n" +
                    "• 🥇 Gold Streak: 100 days\n" +
                    "• 💎 Diamond Streak: 365 days\n\n" +
                    "Tap on the badges in each habit card to see more details!",
            "Les séries d'habitudes récompensent votre régularité sur chaque habitude !\n\n" +
                    "Selon votre plus longue série historique, vous débloquez ces badges :\n\n" +
                    "• 🪵 Série Bois : 7 jours\n" +
                    "• 🥉 Série Bronze : 14 jours\n" +
                    "• 🥈 Série Argent : 30 jours\n" +
                    "• 🥇 Série Or : 100 jours\n" +
                    "• 💎 Série Diamant : 365 jours\n\n" +
                    "Appuyez sur les badges de chaque carte d'habitude pour voir plus de détails !"
        )
        return "$base\n\n${com.example.ui.screens.habitdetail.StreakExplanationHelper.buildAllModesGuide(language)}"
    }

    fun completionsText(language: String): String {
        return tr(
            language,
            "Gesamt-Abschlüsse zählen, wie oft du deine Gewohnheitsziele insgesamt erfolgreich erledigt hast!\n\n" +
                    "• Tägliche & geplante Gewohnheiten: Jeder tatsächlich abgeschlossene Tag zählt +1.\n" +
                    "• Wochen-, Monats- & Jahresziele (X-mal): Es zählen NUR die Tage, an denen du die Gewohnheit wirklich erledigt hast – z. B. ergibt „3x pro Woche“ genau 3 Abschlüsse (oder 4 bei einem Extra-Tag). Übrige Ruhetage (Mond) werden NICHT dazugezählt!\n" +
                    "• Summen-Ziele (z. B. 15 km / Woche): Jede erfolgreich erfüllte Woche / Periode zählt +1.\n" +
                    "• Pausierte Tage zählen nicht; erledigte Bonus-Tage zählen +1; bei „Abgewöhnen“ zählt jeder bestätigte saubere Tag im Limit.\n\n" +
                    "Erreiche folgende Meilensteine:\n\n" +
                    "• 🌱 Erster Schritt: 10 Abschlüsse insgesamt\n" +
                    "• 🔄 Gewohnheits-Routine: 50 Abschlüsse insgesamt\n" +
                    "• 🧠 Eiserner Wille: 200 Abschlüsse insgesamt\n" +
                    "• 🏆 Lebensstil-Transformation: 500 Abschlüsse insgesamt\n" +
                    "• 👑 Meister der Beständigkeit: 1000 Abschlüsse insgesamt",
            "მთლიანი დასრულებები ითვლის რამდენჯერ შეასრულეთ თქვენი ჩვევები!\n\n" +
                    "• ყოველდღიური და დაგეგმილი ჩვევები: თითოეული შესრულებული დღე = +1.\n" +
                    "• კვირის/თვის/წლის მიზნები (X-ჯერ): ითვლება მხოლოდ ის დღეები, როცა რეალურად შეასრულეთ (მაგ. „კვირაში 3-ჯერ“ = 3 დასრულება და არა 7). დასვენების დღეები (მთვარე) არ ემატება!\n" +
                    "• ჯამური მიზნები: თითოეული შესრულებული პერიოდი = +1.\n" +
                    "• პაუზის დღეები არ ითვლება; შესრულებული ბონუს დღეები = +1.\n\n" +
                    "მიაღწიეთ ამ ეტაპებს:\n\n" +
                    "• 🌱 პირველი ნაბიჯი: სულ 10 დასრულება\n" +
                    "• 🔄 ჩვევა: სულ 50 დასრულება\n" +
                    "• 🧠 რკინის ნება: სულ 200 დასრულება\n" +
                    "• 🏆 ცხოვრების წესის ტრანსფორმაცია: ჯამში 500 დასრულება\n" +
                    "• 👑 მიმდევრულობის ოსტატი: ჯამში 1000 დასრულება",
            "累计完成次数统计你实际达成习惯目标的总次数！\n\n" +
                    "• 每日及指定日习惯：每次实际完成计 +1。\n" +
                    "• 每周/每月/每年（X 次）目标：仅统计你真正完成的天数（例如「每周 3 次」计为 3 次，加上额外奖励天为 4 次），达成后的休息日（月亮）不会额外算入！\n" +
                    "• 累计数值目标（如每周 15 km）：每完成一个周期计 +1。\n" +
                    "• 暂停日不计入；已完成的加练/奖励日计 +1；戒除类习惯每个确认达标的日期计 +1。\n\n" +
                    "达成以下里程碑：\n\n" +
                    "• 🌱 第一步：累计 10 次完成\n" +
                    "• 🔄 习惯养成：累计 50 次完成\n" +
                    "• 🧠 钢铁意志：累计 200 次完成\n" +
                    "• 🏆 生活蜕变：累计 500 次完成\n" +
                    "• 👑 坚持大师：累计 1000 次完成",
            "Total Completions count how many times you actually completed your habit goals!\n\n" +
                    "• Daily & scheduled habits: Each completed day counts +1.\n" +
                    "• Weekly, monthly & yearly targets (X times): Counts ONLY the days you actually did — e.g. \"3x per week\" counts as 3 completions (or 4 with a bonus day). Remaining rest days (moon) do NOT add extra completions.\n" +
                    "• Aggregate sum goals (e.g. 15 km/week): Each completed target period counts +1.\n" +
                    "• Paused days don't count; completed bonus days add +1; Quit habits count each confirmed clean day within limit.\n\n" +
                    "Achieve these milestones:\n\n" +
                    "• 🌱 First Step: 10 completions in total\n" +
                    "• 🔄 Habit Routine: 50 completions in total\n" +
                    "• 🧠 Iron Will: 200 completions in total\n" +
                    "• 🏆 Lifestyle Transformation: 500 completions in total\n" +
                    "• 👑 Master of Consistency: 1000 completions in total",
            "Le total des réussites compte uniquement vos validations réelles !\n\n" +
                    "• Habitudes quotidiennes et planifiées : Chaque jour validé compte +1.\n" +
                    "• Objectifs hebdo/mensuels/annuels (X fois) : Seuls les jours réellement accomplis comptent (ex. « 3x/semaine » = 3 réussites, pas 7). Les jours de repos (lune) ne sont pas ajoutés.\n" +
                    "• Objectifs cumulés (ex. 15 km/semaine) : Chaque période réussie compte +1.\n" +
                    "• Les jours en pause sont exclus ; les jours bonus accomplis comptent +1.\n\n" +
                    "Atteignez ces paliers :\n\n" +
                    "• 🌱 Premier pas : 10 réussites au total\n" +
                    "• 🔄 Routine d'habitude : 50 réussites au total\n" +
                    "• 🧠 Volonté de fer : 200 réussites au total\n" +
                    "• 🏆 Transformation de vie : 500 réussites au total\n" +
                    "• 👑 Maître de la constance : 1000 réussites au total"
        )
    }

    fun perfectDaysText(language: String): String {
        return tr(
            language,
            "Perfekte Tage belohnen Tage, an denen du deine Disziplin zu 100% gehalten hast!\n\n" +
                    "Wie zählen Wochen-, Monats- & Jahresziele?\n" +
                    "• Puffer-Tage: Solange dein Periodenziel noch erreichbar ist (z. B. 1/3 am Dienstag), bleiben noch offene Tage neutral und unterbrechen die Perfekte-Tage-Serie NICHT.\n" +
                    "• Ziel erreicht = ganze Woche abgedeckt: Sobald dein Ziel erreicht ist (z. B. 3/3), gelten die übrigen Ruhetage (Mond) als erfüllt. Sind alle anderen Tagesziele ebenfalls erledigt, zählen alle 7 Tage als Perfekte Woche!\n" +
                    "• Pause & Bonus: Pausierte Tage werden neutral übersprungen; nicht gemachte Bonus-Tage schaden nicht.\n" +
                    "• Abgewöhnen / Summen-Limits: Erfordert bestätigte saubere Tage innerhalb deines Limits.\n\n" +
                    "• 📅 Perfekte Woche: 7 perfekte Tage am Stück\n" +
                    "• 🗓️ Perfekter Monat: 30 perfekte Tage am Stück\n" +
                    "• 💯 100 perfekte Tage: 100 perfekte Tage am Stück\n" +
                    "• 📆 Perfektes Jahr: 365 perfekte Tage am Stück\n" +
                    "• 👑 Perfektion: 1000 perfekte Tage am Stück",
            "Perfect Days აჯილდოვებს ზედიზედ დღეებს, როცა შეინარჩუნეთ 100%-იანი დისციპლინა!\n\n" +
                    "როგორ ითვლება კვირის/თვის/წლის მიზნები:\n" +
                    "• ბუფერული დღეები: სანამ პერიოდის მიზანი მიღწევადია, ღია დღეები ნეიტრალურია და სერიას არ წყვეტს.\n" +
                    "• მიზნის მიღწევის შემდეგ დარჩენილი დასვენების დღეები (მთვარე) შესრულებულად ითვლება, ამიტომ კვირის 7-ვე დღე შეიძლება იყოს იდეალური.\n" +
                    "• პაუზის დღეები გამოტოვებულია ნეიტრალურად.\n\n" +
                    "• 📅 იდეალური კვირა: ზედიზედ 7 სრულყოფილი დღე\n" +
                    "• 🗓️ იდეალური თვე: ზედიზედ 30 სრულყოფილი დღე\n" +
                    "• 💯 100 იდეალური დღე: ზედიზედ 100 სრულყოფილი დღე\n" +
                    "• 📆 იდეალური წელი: ზედიზედ 365 სრულყოფილი დღე\n" +
                    "• 👑 სრულყოფილება: ზედიზედ 1000 სრულყოფილი დღე",
            "完美日奖励连续保持 100% 纪律的天数！\n\n" +
                    "每周/每月/每年目标如何计算？\n" +
                    "• 缓冲期天数：只要当前周期目标仍有可能完成，未打卡日会保持中性跳过，不会中断完美日连胜。\n" +
                    "• 达标后整周受保护：一旦达成周期目标（如 3/3），剩余休息日（月亮）视同满足。只要其他每日习惯也全部完成，即可达成整周 7 天的完美周！\n" +
                    "• 暂停与加练日：暂停日中性跳过；未完成的奖励日不影响完美日；戒除与限额习惯须保持在限制内。\n\n" +
                    "• 📅 完美周：连续 7 个完美天\n" +
                    "• 🗓️ 完美月：连续 30 个完美天\n" +
                    "• 💯 100完美天：连续 100 个完美天\n" +
                    "• 📆 完美年：连续 365 个完美天\n" +
                    "• 👑 完美极致：连续 1000 个完美天",
            "Perfect Days reward consecutive days where you maintained 100% discipline!\n\n" +
                    "How do weekly, monthly & yearly targets count?\n" +
                    "• Buffer days: While your period goal is still reachable, unlogged buffer days stay neutral and do NOT break your streak.\n" +
                    "• Goal met = rest of week counts as fulfilled: Once your target is reached (e.g. 3/3), remaining rest days (moon) count as satisfied — letting you earn a full 7-day Perfect Week when your daily habits are done too!\n" +
                    "• Paused & Bonus: Paused days skip neutrally; uncompleted bonus days never penalize you; Quit/limit habits must stay confirmed within limit.\n\n" +
                    "• 📅 Perfect Week: 7 consecutive perfect days\n" +
                    "• 🗓️ Perfect Month: 30 consecutive perfect days\n" +
                    "• 💯 100 Perfect Days: 100 consecutive perfect days\n" +
                    "• 📆 Perfect Year: 365 consecutive perfect days\n" +
                    "• 👑 Perfection: 1000 consecutive perfect days",
            "Les Jours parfaits récompensent les jours consécutifs à 100% de discipline !\n\n" +
                    "Comment comptent les objectifs hebdo/mensuels/annuels ?\n" +
                    "• Jours tampons : Tant que l'objectif reste atteignable sur la période, les jours restants sont neutres et ne cassent pas la série.\n" +
                    "• Objectif atteint = repos validé : Une fois l'objectif atteint (ex. 3/3), les jours de repos (lune) comptent comme satisfaits — vous pouvez ainsi réussir une Semaine parfaite de 7 jours.\n" +
                    "• Pause & Bonus : Les jours en pause sont ignorés ; les jours bonus non faits ne pénalisent pas.\n\n" +
                    "• 📅 Semaine parfaite : 7 jours parfaits consécutifs\n" +
                    "• 🗓️ Mois parfait : 30 jours parfaits consécutifs\n" +
                    "• 💯 100 jours parfaits : 100 jours parfaits consécutifs\n" +
                    "• 📆 Année parfaite : 365 jours parfaits consécutifs\n" +
                    "• 👑 Perfection : 1000 jours parfaits consécutifs"
        )
    }

    fun getCompletionsAchievements(totalGlobalCompletions: Int, language: String): List<Achievement> {
        return listOf(
            Achievement(
                type = "COMPLETIONS",
                tier = "COMP_10",
                title = tr(language, "Erster Schritt", "პირველი ნაბიჯი", "第一步", "First Step", "Premier pas"),
                description = tr(language, "Trage insgesamt 10 Erledigungen ein.", "დაარეგისტრირეთ სულ 10 დასრულება ყველა ჩვევაში.", "记录累计 10 次完成。", "Log a total of 10 completions across all habits.", "Enregistrez un total de 10 réussites."),
                targetValue = 10,
                currentValue = totalGlobalCompletions,
                isUnlocked = totalGlobalCompletions >= 10
            ),
            Achievement(
                type = "COMPLETIONS",
                tier = "COMP_50",
                title = tr(language, "Gewohnheits-Routine", "ჩვევების რუტინა", "习惯养成", "Habit Routine", "Routine d'habitude"),
                description = tr(language, "Trage insgesamt 50 Erledigungen ein.", "დაარეგისტრირეთ სულ 50 დასრულება ყველა ჩვევაში.", "记录累计 50 次完成。", "Log a total of 50 completions across all habits.", "Enregistrez un total de 50 réussites."),
                targetValue = 50,
                currentValue = totalGlobalCompletions,
                isUnlocked = totalGlobalCompletions >= 50
            ),
            Achievement(
                type = "COMPLETIONS",
                tier = "COMP_200",
                title = tr(language, "Eiserner Wille", "რკინის ნება", "钢铁意志", "Iron Will", "Volonté de fer"),
                description = tr(language, "Trage insgesamt 200 Erledigungen ein.", "დაარეგისტრირეთ სულ 200 დასრულება ყველა ჩვევაში.", "记录累计 200 次完成。", "Log a total of 200 completions across all habits.", "Enregistrez un total de 200 réussites."),
                targetValue = 200,
                currentValue = totalGlobalCompletions,
                isUnlocked = totalGlobalCompletions >= 200
            ),
            Achievement(
                type = "COMPLETIONS",
                tier = "COMP_500",
                title = tr(language, "Lebensstil-Transformation", "ცხოვრების წესის ტრანსფორმაცია", "生活蜕变", "Lifestyle Transformation", "Transformation de vie"),
                description = tr(language, "Trage insgesamt 500 Erledigungen ein.", "დაარეგისტრირეთ სულ 500 დასრულება ყველა ჩვევაში.", "记录累计 500 次完成。", "Log a total of 500 completions across all habits.", "Enregistrez un total de 500 réussites."),
                targetValue = 500,
                currentValue = totalGlobalCompletions,
                isUnlocked = totalGlobalCompletions >= 500
            ),
            Achievement(
                type = "COMPLETIONS",
                tier = "COMP_1000",
                title = tr(language, "Meister der Beständigkeit", "მიმდევრულობის ოსტატი", "坚持大师", "Master of Consistency", "Maître de la constance"),
                description = tr(language, "Trage insgesamt 1000 Erledigungen ein.", "დაარეგისტრირეთ სულ 1000 დასრულება ყველა ჩვევაში.", "记录累计 1000 次完成。", "Log a total of 1000 completions across all habits.", "Enregistrez un total de 1000 réussites."),
                targetValue = 1000,
                currentValue = totalGlobalCompletions,
                isUnlocked = totalGlobalCompletions >= 1000
            )
        )
    }

    fun getPerfectDaysAchievements(perfectDaysStreak: Int, currentPerfectStreak: Int, language: String): List<Achievement> {
        return listOf(
            Achievement(
                type = "PERFECT_DAYS",
                tier = "PERF_7",
                title = tr(language, "Perfekte Woche", "იდეალური კვირა", "完美周", "Perfect Week", "Semaine parfaite"),
                description = tr(language, "Erreiche eine Serie von 7 perfekten Tagen am Stück.", "მიაღწიეთ ზედიზედ 7 სრულყოფილი დღის სერიას.", "连续达成 7 个完美天。", "Achieve a streak of 7 consecutive perfect days.", "Atteignez 7 jours parfaits consécutifs."),
                targetValue = 7,
                currentValue = if (perfectDaysStreak >= 7) 7 else currentPerfectStreak,
                isUnlocked = perfectDaysStreak >= 7
            ),
            Achievement(
                type = "PERFECT_DAYS",
                tier = "PERF_30",
                title = tr(language, "Perfekter Monat", "იდეალური თვე", "完美月", "Perfect Month", "Mois parfait"),
                description = tr(language, "Erreiche eine Serie von 30 perfekten Tagen am Stück.", "მიაღწიეთ ზედიზედ 30 სრულყოფილი დღის სერიას.", "连续达成 30 个完美天。", "Achieve a streak of 30 consecutive perfect days.", "Atteignez 30 jours parfaits consécutifs."),
                targetValue = 30,
                currentValue = if (perfectDaysStreak >= 30) 30 else currentPerfectStreak,
                isUnlocked = perfectDaysStreak >= 30
            ),
            Achievement(
                type = "PERFECT_DAYS",
                tier = "PERF_100",
                title = tr(language, "100 perfekte Tage", "100 იდეალური დღე", "100完美天", "100 Perfect Days", "100 jours parfaits"),
                description = tr(language, "Erreiche eine Serie von 100 perfekten Tagen am Stück.", "მიაღწიეთ ზედიზედ 100 სრულყოფილი დღის სერიას.", "连续达成 100 个完美天。", "Achieve a streak of 100 consecutive perfect days.", "Atteignez 100 jours parfaits consécutifs."),
                targetValue = 100,
                currentValue = if (perfectDaysStreak >= 100) 100 else currentPerfectStreak,
                isUnlocked = perfectDaysStreak >= 100
            ),
            Achievement(
                type = "PERFECT_DAYS",
                tier = "PERF_365",
                title = tr(language, "Perfektes Jahr", "იდეალური წელი", "完美年", "Perfect Year", "Année parfaite"),
                description = tr(language, "Erreiche eine Serie von 365 perfekten Tagen am Stück.", "მიაღწიეთ ზედიზედ 365 სრულყოფილი დღის სერიებს.", "连续达成 365 个完美天。", "Achieve a streak of 365 consecutive perfect days.", "Atteignez 365 jours parfaits consécutifs."),
                targetValue = 365,
                currentValue = if (perfectDaysStreak >= 365) 365 else currentPerfectStreak,
                isUnlocked = perfectDaysStreak >= 365
            ),
            Achievement(
                type = "PERFECT_DAYS",
                tier = "PERF_1000",
                title = tr(language, "Perfektion", "სრულყოფილება", "完美极致", "Perfection", "Perfection"),
                description = tr(language, "Erreiche eine Serie von 1000 perfekten Tagen am Stück.", "მიაღწიეთ ზედიზედ 1000 სრულყოფილი დღის სერიებს.", "连续达成 1000 个完美天。", "Achieve a streak of 1000 consecutive perfect days.", "Atteignez 1000 jours parfaits consécutifs."),
                targetValue = 1000,
                currentValue = if (perfectDaysStreak >= 1000) 1000 else currentPerfectStreak,
                isUnlocked = perfectDaysStreak >= 1000
            )
        )
    }

    fun frequencyResonanceAndRarityGuide(language: String): String {
        return tr(
            language,
            "Die Frequenz-Resonanz zeigt deinen gesamten Fortschritt über alle Ringe hinweg:\n\n" +
                    "• Serien: Ausdauer bei einzelnen Gewohnheiten (7 bis 365 Tage)\n" +
                    "• Abschlüsse: Gesamtanzahl deiner erledigten Einträge (10 bis 1000)\n" +
                    "• Perfekte Tage: Tage in Folge mit 100% Disziplin\n" +
                    "• Impulse: Besondere Methoden, Anker und App-Funktionen\n" +
                    "• Persönliche Ziele: Deine beim Erstellen gesetzten Endziele & Belohnungen\n\n" +
                    "Seltenheits-Ränge (Farben der Siegel):\n" +
                    "🔵 Häufig (Common): Erste Impulse & Einstiegs-Meilensteine (z. B. 7 Tage, 10 Abschlüsse)\n" +
                    "🩵 Selten (Rare): Stabile Routinen & bewährte Methoden (z. B. 30 Tage, Fokus-Timer, Habit Stacking)\n" +
                    "🟣 Episch (Epic): Tiefe Meisterschaft & Konstanz (z. B. 100 Tage, Comeback, Datensafe)\n" +
                    "🟡 Legendär (Legendary): Außergewöhnliche Langzeit-Harmonie (365–1000 Tage, 66-Tage-Anker)\n" +
                    "🟢 Persönlich (Personal): Deine selbst gesetzten Ziele und Belohnungen",
            "სიხშირის რეზონანსი ასახავს თქვენს სრულ პროგრესს:\n\n" +
                    "• სერიები: ცალკეული ჩვევების უწყვეტობა (7–365 დღე)\n" +
                    "• შესრულებები: ჯამური დასრულებული ჩანაწერები\n" +
                    "• სრულყოფილი დღეები: ზედიზედ 100%-იანი დღეები\n" +
                    "• იმპულსები: მეთოდები, ღუზები და ფუნქციები\n" +
                    "• პირადი მიზნები: საკუთარი მიზნები და ჯილდოები\n\n" +
                    "იშვიათობის დონეები:\n" +
                    "🔵 ჩვეულებრივი (Common): საწყისი ნაბიჯები\n" +
                    "🩵 იშვიათი (Rare): სტაბილური რუტინა და მეთოდები\n" +
                    "🟣 ეპიკური (Epic): მაღალი ოსტატობა\n" +
                    "🟡 ლეგენდარული (Legendary): გრძელვადიანი ჰარმონია (365+ დღე)\n" +
                    "🟢 საკუთარი (Personal): თქვენი პირადი მიზნები",
            "谐振能量场综合展示你在各个维度的成长进度：\n\n" +
                    "• 连续：单个习惯的坚持天数（7 至 365 天）\n" +
                    "• 打卡：所有习惯累计完成次数（10 至 1000 次）\n" +
                    "• 完美日：连续 100% 达标的天数\n" +
                    "• 脉冲：核心方法论、习惯锚点与功能探索\n" +
                    "• 个人目标：创建习惯时设定的终点目标与奖励\n\n" +
                    "稀有度等级说明（徽章光环色）：\n" +
                    "🔵 常规 (Common)：起步脉冲与早期里程碑（7 天、10 次打卡）\n" +
                    "🩵 稀有 (Rare)：稳固习惯与核心方法（30 天、专注计时、习惯叠加）\n" +
                    "🟣 史诗 (Epic)：深度掌控与韧性（100 天、王者归来、数据备份）\n" +
                    "🟡 传说 (Legendary)：长期巅峰共鸣（365–1000 天、66 天自动化）\n" +
                    "🟢 自定义 (Personal)：你设定的个人目标与奖励",
            "Frequency Resonance tracks your overall mastery across all orbital rings:\n\n" +
                    "• Streaks: Consistency on individual habits (7 to 365 days)\n" +
                    "• Total: Combined completions across all habits (10 to 1000)\n" +
                    "• Perfect: Consecutive 100% discipline days\n" +
                    "• Impulses: Proven habit methods, anchors & app features\n" +
                    "• Personal Goals: End goals and rewards set when creating habits\n\n" +
                    "Rarity Ranks (Seal Colors):\n" +
                    "🔵 Common: First steps & early milestones (7 days, 10 completions)\n" +
                    "🩵 Rare: Solid routines & core methods (30 days, Focus Timer, Habit Stacking)\n" +
                    "🟣 Epic: Deep mastery & resilience (100 days, Comeback, Data Safe)\n" +
                    "🟡 Legendary: Extraordinary long-term harmony (365–1000 days, 66-Day Anchor)\n" +
                    "🟢 Personal: Your own custom goals and rewards",
            "La Résonance de fréquence résume votre progression globale :\n\n" +
                    "• Séries : Régularité par habitude (7 à 365 jours)\n" +
                    "• Total : Nombre total de validations (10 à 1000)\n" +
                    "• Parfait : Jours consécutifs à 100 % de discipline\n" +
                    "• Impulsions : Méthodes clés, ancres et fonctions\n" +
                    "• Objectifs personnels : Vos buts et récompenses\n\n" +
                    "Rangs de rareté (couleurs des sceaux) :\n" +
                    "🔵 Commun : Premiers élans et jalons initiaux\n" +
                    "🩵 Rare : Routine solide et méthodes clés\n" +
                    "🟣 Épique : Maîtrise avancée et constance\n" +
                    "🟡 Légendaire : Harmonie exceptionnelle sur le long terme\n" +
                    "🟢 Personnel : Vos propres objectifs et récompenses"
        )
    }
}
