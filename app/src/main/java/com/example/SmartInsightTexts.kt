package com.example

import java.time.DayOfWeek
import java.util.Locale

internal object SmartInsightTexts {

    fun weekdayName(language: String, dayOfWeek: DayOfWeek): String =
        if (language == "ru") {
            when (dayOfWeek) {
                DayOfWeek.MONDAY -> "понедельник"
                DayOfWeek.TUESDAY -> "вторник"
                DayOfWeek.WEDNESDAY -> "среда"
                DayOfWeek.THURSDAY -> "четверг"
                DayOfWeek.FRIDAY -> "пятница"
                DayOfWeek.SATURDAY -> "суббота"
                DayOfWeek.SUNDAY -> "воскресенье"
            }
        } else {
            when (dayOfWeek) {
                DayOfWeek.MONDAY -> tr(language, "Montag", "ორშაბათი", "周一", "Monday", "lundi")
                DayOfWeek.TUESDAY -> tr(language, "Dienstag", "სამშაბათი", "周二", "Tuesday", "mardi")
                DayOfWeek.WEDNESDAY -> tr(language, "Mittwoch", "ოთხშაბათი", "周三", "Wednesday", "mercredi")
                DayOfWeek.THURSDAY -> tr(language, "Donnerstag", "ხუთშაბათი", "周四", "Thursday", "jeudi")
                DayOfWeek.FRIDAY -> tr(language, "Freitag", "პარასკევი", "周五", "Friday", "vendredi")
                DayOfWeek.SATURDAY -> tr(language, "Samstag", "შაბათი", "周六", "Saturday", "samedi")
                DayOfWeek.SUNDAY -> tr(language, "Sonntag", "კვირა", "周日", "Sunday", "dimanche")
            }
        }

    fun formatNumber(value: Long, language: String): String {
        val locale = when (language) {
            "de" -> Locale.GERMANY
            "fr" -> Locale.FRANCE
            "ru" -> Locale.forLanguageTag("ru")
            else -> Locale.US
        }
        return String.format(locale, "%,d", value)
    }

    fun catchUp(language: String, greeting: String, daysUntilExpiry: Int): String {
        val lastChance = daysUntilExpiry <= 1
        return when (language) {
            "de" -> if (lastChance) {
                "${greeting}**Achtung!** Letzte Chance: Trage fehlende Gewohnheiten nach, sonst bricht deine Serie!"
            } else {
                "${greeting}**Achtung!** Trage deine fehlenden Gewohnheiten nach – sonst läuft deine Serie in 2 Tagen ab!"
            }
            "ka" -> if (lastChance) {
                "${greeting}**ყურადღება!** ბოლო შანსი: შეავსე გამოტოვებული ჩვევები, თორემ სერია შეწყდება!"
            } else {
                "${greeting}**ყურადღება!** შეავსე გამოტოვებული ჩვევები 2 დღეში, თორემ სერია შეწყდება!"
            }
            "zh" -> if (lastChance) {
                "${greeting}**注意！** 最后机会：请补录漏掉的习惯，否则连胜即将中断！"
            } else {
                "${greeting}**注意！** 请在2天内补录漏掉的习惯，否则连胜即将中断！"
            }
            "fr" -> if (lastChance) {
                "${greeting}**Attention !** Dernière chance : rattrape tes habitudes manquantes ou ta série va casser !"
            } else {
                "${greeting}**Attention !** Rattrape tes habitudes manquantes d'ici 2 jours ou tu risques de perdre ta série !"
            }
            "ru" -> if (lastChance) {
                "${greeting}**Внимание!** Последний шанс: отметьте пропущенные привычки, иначе серия прервётся!"
            } else {
                "${greeting}**Внимание!** Отметьте пропущенные привычки в течение 2 дней, иначе серия прервётся!"
            }
            else -> if (lastChance) {
                "${greeting}**Heads up!** Last chance: catch up on missing habits or risk losing your streak!"
            } else {
                "${greeting}**Heads up!** Catch up on missing habits within 2 days or risk losing your streak!"
            }
        }
    }

    fun strictTodayReminder(language: String, greeting: String, openTodayCount: Int): String = when (language) {
        "de" -> if (openTodayCount == 1) {
            "${greeting}**Letzte Chance heute!** 1 Gewohnheit ist noch offen – im 1-Tag-Modus verfällt sie um Mitternacht."
        } else {
            "${greeting}**Letzte Chance heute!** Noch **$openTodayCount Gewohnheiten** offen – im 1-Tag-Modus verfallen sie um Mitternacht."
        }
        "ka" -> if (openTodayCount == 1) {
            "${greeting}**ბოლო შანსი დღეს!** 1 ჩვევა ჯერ ღიაა – შუაღამისას სერია შეწყდება."
        } else {
            "${greeting}**ბოლო შანსი დღეს!** **$openTodayCount ჩვევა** ჯერ ღიაა – შუაღამისას სერია შეწყდება."
        }
        "zh" -> "${greeting}**今日最后机会！** 还有 **$openTodayCount 项习惯** 未完成——1 天严格模式下将在零点结算并中断连胜。"
        "fr" -> if (openTodayCount == 1) {
            "${greeting}**Dernière chance aujourd'hui !** 1 habitude reste à valider avant minuit (mode 1 jour strict)."
        } else {
            "${greeting}**Dernière chance aujourd'hui !** Encore **$openTodayCount habitudes** ouvertes avant minuit (mode 1 jour strict)."
        }
        "ru" -> "${greeting}**Последний шанс сегодня!** Осталось невыполненных привычек: **$openTodayCount** — в строгом режиме (1 день) они сгорят в полночь!"
        else -> if (openTodayCount == 1) {
            "${greeting}**Last chance today!** 1 habit is still open — in strict 1-day mode it expires at midnight."
        } else {
            "${greeting}**Last chance today!** **$openTodayCount habits** are still open — in strict 1-day mode they expire at midnight."
        }
    }

    fun yearlyReview(language: String, greeting: String, year: Int): String = when (language) {
        "de" -> "${greeting}dein **Jahres-Review $year** ist bereit! Öffne deine Zeitkapsel. ⏳"
        "ka" -> "${greeting}თქვენი **$year წლის მიმოხილვა** მზად არის! გახსენით დროის კაფსულა. ⏳"
        "zh" -> "${greeting}你的 **$year 年度回顾** 已生成！开启时光胶囊。⏳"
        "fr" -> "${greeting}ton **Bilan annuel $year** est prêt ! Ouvre ta capsule temporelle. ⏳"
        "ru" -> "${greeting}ваши **итоги $year года** готовы! Откройте капсулу времени. ⏳"
        else -> "${greeting}your **$year yearly review** is ready! Open your time capsule. ⏳"
    }

    fun monthlyReview(language: String, greeting: String): String = when (language) {
        "de" -> "${greeting}dein **Monats-Review** ist bereit! Öffne deine Zeitkapsel. ⏳"
        "ka" -> "${greeting}თქვენი **თვიური მიმოხილვა** მზად არის! გახსენით დროის კაფსულა. ⏳"
        "zh" -> "${greeting}你的 **月度回顾** 已生成！开启时光胶囊。⏳"
        "fr" -> "${greeting}ton **Bilan mensuel** est prêt ! Ouvre ta capsule temporelle. ⏳"
        "ru" -> "${greeting}ваш **месячный отчёт** готов! Откройте капсулу времени. ⏳"
        else -> "${greeting}your **monthly review** is ready! Open your time capsule. ⏳"
    }

    fun perfectStreakMilestone(language: String, greeting: String, streak: Int, isNewRecord: Boolean): String {
        if (isNewRecord) {
            return when (language) {
                "de" -> "${greeting}neuer persönlicher Rekord! 🔥 **$streak perfekte Tage** in Folge – so stark warst du noch nie."
                "ka" -> "${greeting}ახალი პირადი რეკორდი! 🔥 ზედიზედ **$streak იდეალური დღე** – შენი საუკეთესო შედეგია."
                "zh" -> "${greeting}新个人纪录！🔥 连续 **$streak 个完美日**——这是你迄今最强的状态。"
                "fr" -> "${greeting}nouveau record personnel ! 🔥 **$streak jours parfaits** d'affilée – ton meilleur score."
                "ru" -> "${greeting}новый личный рекорд! 🔥 **$streak ${ruPlural(streak, "идеальный день", "идеальных дня", "идеальных дней")}** подряд — ваш лучший результат!"
                else -> "${greeting}new personal record! 🔥 **$streak perfect days** in a row – your best run yet."
            }
        }
        return when (language) {
            "de" -> "${greeting}Meilenstein geknackt! 🔥 **$streak perfekte Tage** in Folge – bleib auf diesem Lauf!"
            "ka" -> "${greeting}მნიშვნელოვანი ნიშნული! 🔥 ზედიზედ **$streak იდეალური დღე** – გააგრძელე ასე!"
            "zh" -> "${greeting}达成里程碑！🔥 已连续 **$streak 个完美日**——继续保持这股势头！"
            "fr" -> "${greeting}cap franchi ! 🔥 **$streak jours parfaits** consécutifs – continue sur cette lancée !"
            "ru" -> "${greeting}новый этап пройден! 🔥 **$streak ${ruPlural(streak, "идеальный день", "идеальных дня", "идеальных дней")}** подряд — не сбавляйте темп!"
            else -> "${greeting}milestone unlocked! 🔥 **$streak perfect days** in a row – keep this run alive!"
        }
    }

    fun habitStreakMilestone(language: String, greeting: String, habitName: String, streak: Int): String {
        if (streak == 66) {
            return when (language) {
                "de" -> "${greeting}66-Tage-Marke! 🧠 **„$habitName“** läuft seit **66 Tagen** in Folge – ab hier wird Routine oft automatisch."
                "ka" -> "${greeting}66 დღის ნიშნული! 🧠 **„$habitName“** უკვე **66 დღეა** გრძელდება – აქ ჩვევა ავტომატური ხდება."
                "zh" -> "${greeting}66天里程碑！🧠 **“$habitName”** 已连续 **66 天**——研究显示习惯常在此刻成为自然。"
                "fr" -> "${greeting}cap des 66 jours ! 🧠 **« $habitName »** tient depuis **66 jours** – c'est souvent là qu'une habitude s'ancre."
                "ru" -> "${greeting}отметка 66 дней! 🧠 **«$habitName»** держится **66 дней** подряд — именно здесь действие становится автоматизмом."
                else -> "${greeting}66-day mark! 🧠 **'$habitName'** just hit a **66-day streak** – right where routines start becoming automatic."
            }
        }
        return when (language) {
            "de" -> "${greeting}starke Serie! 🔥 **„$habitName“** steht bei **$streak Tagen** in Folge."
            "ka" -> "${greeting}ძლიერი სერია! 🔥 **„$habitName“** უკვე **$streak დღეა** უწყვეტად სრულდება."
            "zh" -> "${greeting}超强连胜！🔥 **“$habitName”** 已连续坚持 **$streak 天**。"
            "fr" -> "${greeting}belle série ! 🔥 **« $habitName »** atteint **$streak jours** consécutifs."
            "ru" -> "${greeting}мощная серия! 🔥 **«$habitName»** уже **$streak ${ruPlural(streak, "день", "дня", "дней")}** подряд."
            else -> "${greeting}huge streak! 🔥 **'$habitName'** just reached **$streak days** in a row."
        }
    }

    fun totalCompletionsMilestone(language: String, greeting: String, milestone: Int): String {
        val m = formatNumber(milestone.toLong(), language)
        return when (language) {
            "de" -> "${greeting}Meilenstein! 🚀 Du hast gerade die Marke von **$m Abschlüssen** insgesamt geknackt."
            "ka" -> "${greeting}მნიშვნელოვანი ეტაპი! 🚀 სულ **$m შესრულებას** გადააბიჯეთ."
            "zh" -> "${greeting}全新里程碑！🚀 你的累计完成次数刚刚突破 **$m 次**。"
            "fr" -> "${greeting}cap symbolique ! 🚀 Tu viens de franchir les **$m réussites** au total."
            "ru" -> "${greeting}важный рубеж! 🚀 Вы преодолели планку в **$m выполнений** по всем привычкам."
            else -> "${greeting}milestone reached! 🚀 You just crossed **$m total completions** across your habits."
        }
    }

    fun habitCompletionsMilestone(language: String, greeting: String, habitName: String, milestone: Int): String {
        val m = formatNumber(milestone.toLong(), language)
        return when (language) {
            "de" -> "${greeting}starker Meilenstein für **„$habitName“**: Du hast es bereits **$m-mal** durchgezogen! ⭐"
            "ka" -> "${greeting}**„$habitName“**-ის დიდი ნიშნული: უკვე **$m-ჯერ** შეასრულეთ! ⭐"
            "zh" -> "${greeting}**“$habitName”** 达成里程碑：你已经累计完成 **$m 次**！⭐"
            "fr" -> "${greeting}joli cap pour **« $habitName »** : déjà **$m réalisations** au compteur ! ⭐"
            "ru" -> "${greeting}отличный этап для **«$habitName»**: выполнено уже **$m раз**! ⭐"
            else -> "${greeting}big milestone for **'$habitName'**: you've completed it **$m times**! ⭐"
        }
    }

    fun numericMilestone(language: String, greeting: String, habitName: String, milestone: Long, unit: String): String {
        val m = formatNumber(milestone, language)
        return when (language) {
            "de" -> "${greeting}beeindruckend! 🏅 Bei **„$habitName“** hast du insgesamt bereits **$m $unit** gesammelt."
            "ka" -> "${greeting}შთამბეჭდავია! 🏅 **„$habitName“**-ში სულ უკვე **$m $unit** დააგროვეთ."
            "zh" -> "${greeting}令人惊叹！🏅 你在 **“$habitName”** 上已累计达到 **$m $unit**。"
            "fr" -> "${greeting}impressionnant ! 🏅 Pour **« $habitName »**, tu as déjà cumulé **$m $unit**."
            "ru" -> "${greeting}впечатляет! 🏅 В привычке **«$habitName»** вы накопили уже **$m $unit**."
            else -> "${greeting}impressive! 🏅 You've now logged over **$m $unit** in total for **'$habitName'**."
        }
    }

    fun recordWeek(language: String, greeting: String, count: Int, prevBest: Int): String = when (language) {
        "de" -> "${greeting}neue Rekordwoche! ⚡ **$count Abschlüsse** in den letzten 7 Tagen – dein alter Bestwert lag bei **$prevBest**."
        "ka" -> "${greeting}ახალი რეკორდული კვირა! ⚡ **$count შესრულება** ბოლო 7 დღეში – წინა საუკეთესო იყო **$prevBest**."
        "zh" -> "${greeting}全新单周纪录！⚡ 过去7天完成 **$count 次**，刷新了此前 **$prevBest 次** 的最佳成绩。"
        "fr" -> "${greeting}nouvelle semaine record ! ⚡ **$count réussites** ces 7 derniers jours (ancien record : **$prevBest**)."
        "ru" -> "${greeting}новая рекордная неделя! ⚡ **$count ${ruPlural(count, "выполнение", "выполнения", "выполнений")}** за 7 дней — прошлый рекорд: **$prevBest**."
        else -> "${greeting}new record week! ⚡ **$count completions** in the last 7 days – beating your previous best of **$prevBest**."
    }

    fun beatLastMonth(language: String, greeting: String, currCount: Int, prevFullCount: Int): String = when (language) {
        "de" -> "${greeting}Vormonat schon übertroffen! 🏆 Du stehst bei **$currCount Abschlüssen** (gesamter Vormonat: **$prevFullCount**)."
        "ka" -> "${greeting}წინა თვე უკვე დაჯაბნეთ! 🏆 უკვე გაქვთ **$currCount შესრულება** (მთელი წინა თვე: **$prevFullCount**)."
        "zh" -> "${greeting}已超越上月总量！🏆 本月已达 **$currCount 次**（上月全月：**$prevFullCount 次**）。"
        "fr" -> "${greeting}mois dernier déjà battu ! 🏆 Tu en es à **$currCount réussites** (tout le mois précédent : **$prevFullCount**)."
        "ru" -> "${greeting}результат прошлого месяца превзойдён! 🏆 У вас уже **$currCount ${ruPlural(currCount, "выполнение", "выполнения", "выполнений")}** (за весь прошлый месяц — **$prevFullCount**)."
        else -> "${greeting}already beat last month! 🏆 You're at **$currCount completions** (all of last month was **$prevFullCount**)."
    }

    fun monthPaceAhead(language: String, greeting: String, currCount: Int, prevPaceCount: Int, pctAhead: Int, dayOfMonth: Int): String = when (language) {
        "de" -> "${greeting}starkes Tempo! 📈 Nach $dayOfMonth Tagen liegst du **+$pctAhead%** vor dem Vormonat (**$currCount** vs. **$prevPaceCount** im gleichen Zeitraum)."
        "ka" -> "${greeting}ძლიერი ტემპი! 📈 $dayOfMonth დღის შემდეგ წინა თვეზე **+$pctAhead%-ით** წინ ხართ (**$currCount** vs. **$prevPaceCount** იმავე პერიოდში)."
        "zh" -> "${greeting}节奏超前！📈 本月前 $dayOfMonth 天比上月同期高出 **+$pctAhead%**（**$currCount** 对比 **$prevPaceCount** 次）。"
        "fr" -> "${greeting}super rythme ! 📈 Après $dayOfMonth jours, tu as **+$pctAhead%** d'avance sur le mois dernier (**$currCount** contre **$prevPaceCount** sur la même période)."
        "ru" -> "${greeting}сильный темп! 📈 За $dayOfMonth дн. вы опережаете прошлый месяц на **+$pctAhead%** (**$currCount** против **$prevPaceCount** за тот же срок)."
        else -> "${greeting}strong pace! 📈 $dayOfMonth days in, you're **+$pctAhead%** ahead of last month's pace (**$currCount** vs. **$prevPaceCount** in the same span)."
    }

    fun comeback(language: String, greeting: String, habitName: String, missedDays: Int, backDays: Int): String = when (language) {
        "de" -> "${greeting}starkes Comeback! 💪 Nach **$missedDays Tagen** Pause hast du **„$habitName“** wieder **$backDays-mal** in Folge geschafft."
        "ka" -> "${greeting}ძლიერი დაბრუნება! 💪 **$missedDays-დღიანი** პაუზის შემდეგ **„$habitName“** ზედიზედ **$backDays-ჯერ** შეასრულეთ."
        "zh" -> "${greeting}精彩回归！💪 在中断 **$missedDays 天** 后，你已连续 **$backDays 天** 重启 **“$habitName”**。"
        "fr" -> "${greeting}super retour ! 💪 Après **$missedDays jours** de pause, tu as repris **« $habitName »** **$backDays fois** d'affilée."
        "ru" -> "${greeting}отличное возвращение! 💪 После **$missedDays дн.** перерыва вы снова выполнили **«$habitName»** **$backDays раз** подряд."
        else -> "${greeting}great comeback! 💪 After **$missedDays missed days**, you're back with **$backDays straight** completions on **'$habitName'**."
    }

    fun habitMastery(language: String, greeting: String, habitName: String, strength: Int): String = when (language) {
        "de" -> "${greeting}**„$habitName“** wird zur echten Routine: Stärke bei **$strength%**! 💎"
        "ka" -> "${greeting}**„$habitName“** ნამდვილ რუტინად იქცა: სიძლიერე **$strength%**! 💎"
        "zh" -> "${greeting}**“$habitName”** 已成为稳固习惯：稳固度达到 **$strength%**！💎"
        "fr" -> "${greeting}**« $habitName »** devient un vrai réflexe : force à **$strength%** ! 💎"
        "ru" -> "${greeting}**«$habitName»** уже стало прочной привычкой: сила **$strength%**! 💎"
        else -> "${greeting}**'$habitName'** is locked in as a real routine: **$strength%** strength! 💎"
    }

    fun habitSynergy(language: String, greeting: String, anchorName: String, targetName: String, withPct: Int, withoutPct: Int): String = when (language) {
        "de" -> "${greeting}Spannendes Muster: Wenn du **„$anchorName“** abhakst, schaffst du **„$targetName“** zu **$withPct%** (sonst nur **$withoutPct%**)! ✨"
        "ka" -> "${greeting}საინტერესო კავშირი: როცა **„$anchorName“**-ს ასრულებთ, **„$targetName“**-ს **$withPct%-ში** აღწევთ (სხვაგვარად **$withoutPct%**)! ✨"
        "zh" -> "${greeting}有趣发现：当你完成 **“$anchorName”** 时，**“$targetName”** 的完成率高达 **$withPct%**（否则仅 **$withoutPct%**）！✨"
        "fr" -> "${greeting}Fait intéressant : quand tu valides **« $anchorName »**, tu réussis **« $targetName »** dans **$withPct%** des cas (contre **$withoutPct%** sinon) ! ✨"
        "ru" -> "${greeting}интересная связь: когда вы выполняете **«$anchorName»**, привычка **«$targetName»** выполняется в **$withPct%** случаев (иначе лишь в **$withoutPct%**)! ✨"
        else -> "${greeting}Cool pattern: on days you complete **'$anchorName'**, you also hit **'$targetName'** **$withPct%** of the time (vs. **$withoutPct%** otherwise)! ✨"
    }

    fun weekOverWeekSurge(language: String, greeting: String, thisWeek: Int, prevWeek: Int, pctUp: Int): String = when (language) {
        "de" -> "${greeting}richtiger Aufschwung! 🚀 **+$pctUp%** mehr Abschlüsse in den letzten 7 Tagen (**$thisWeek** statt **$prevWeek** in der Vorwoche)."
        "ka" -> "${greeting}შესამჩნევი ზრდა! 🚀 **+$pctUp%-ით** მეტი შესრულება ბოლო 7 დღეში (**$thisWeek** წინა კვირის **$prevWeek**-ის ნაცვლად)."
        "zh" -> "${greeting}势头大涨！🚀 最近7天完成量提升 **+$pctUp%**（**$thisWeek** 次，上周为 **$prevWeek** 次）。"
        "fr" -> "${greeting}belle accélération ! 🚀 **+$pctUp%** de réussites ces 7 derniers jours (**$thisWeek** contre **$prevWeek** la semaine d'avant)."
        "ru" -> "${greeting}настоящий подъём! 🚀 На **+$pctUp%** больше выполнений за последние 7 дней (**$thisWeek** против **$prevWeek** неделей ранее)."
        else -> "${greeting}real surge! 🚀 **+$pctUp%** more completions in the last 7 days (**$thisWeek** vs. **$prevWeek** the week before)."
    }

    fun habitImprovement(language: String, greeting: String, habitName: String, thisWeek: Int, lastWeek: Int): String = when (language) {
        "de" -> "${greeting}**„$habitName“** zieht deutlich an: **$thisWeek Abschlüsse** in den letzten 7 Tagen statt **$lastWeek** in der Vorwoche! 🎉"
        "ka" -> "${greeting}**„$habitName“** აშკარად უმჯობესდება: **$thisWeek შესრულება** ბოლო 7 დღეში წინა კვირის **$lastWeek**-ის ნაცვლად! 🎉"
        "zh" -> "${greeting}**“$habitName”** 进步明显：最近7天完成 **$thisWeek 次**（上周仅 **$lastWeek 次**）！🎉"
        "fr" -> "${greeting}**« $habitName »** décolle cette semaine : **$thisWeek réussites** contre **$lastWeek** la semaine précédente ! 🎉"
        "ru" -> "${greeting}**«$habitName»** заметно набирает обороты: **$thisWeek вып.** за последние 7 дней против **$lastWeek** на прошлой неделе! 🎉"
        else -> "${greeting}**'$habitName'** is trending way up: **$thisWeek completions** in the last 7 days vs. **$lastWeek** last week! 🎉"
    }

    fun weekendVsWeekday(language: String, greeting: String, weekdayRate: Int, weekendRate: Int): String {
        val weekdayStronger = weekdayRate > weekendRate
        return when (language) {
            "de" -> if (weekdayStronger) {
                "${greeting}unter der Woche bist du eine Maschine: **$weekdayRate%** Erfolgsquote Mo–Fr gegenüber **$weekendRate%** am Wochenende! 📊"
            } else {
                "${greeting}Wochenend-Profi! Am Wochenende liegt deine Quote bei **$weekendRate%** – deutlich über **$weekdayRate%** unter der Woche! 📊"
            }
            "ka" -> if (weekdayStronger) {
                "${greeting}სამუშაო დღეებში ბევრად სტაბილური ხართ: **$weekdayRate%** ორშ–პარ, ხოლო შაბათ-კვირას **$weekendRate%**! 📊"
            } else {
                "${greeting}შაბათ-კვირის ლიდერი! უქმეებზე თქვენი შედეგი **$weekendRate%-ია**, სამუშაო დღეებში კი **$weekdayRate%**! 📊"
            }
            "zh" -> if (weekdayStronger) {
                "${greeting}工作日状态更稳：周一至周五完成率 **$weekdayRate%**，周末为 **$weekendRate%**！📊"
            } else {
                "${greeting}周末达人！你的周末完成率高达 **$weekendRate%**，明显高于工作日的 **$weekdayRate%**！📊"
            }
            "fr" -> if (weekdayStronger) {
                "${greeting}tu carbures en semaine : **$weekdayRate%** de réussite du lun. au ven. contre **$weekendRate%** le week-end ! 📊"
            } else {
                "${greeting}champion(ne) du week-end ! **$weekendRate%** de réussite le week-end contre **$weekdayRate%** en semaine ! 📊"
            }
            "ru" -> if (weekdayStronger) {
                "${greeting}в будни вы особенно стабильны: **$weekdayRate%** успеха Пн–Пт против **$weekendRate%** в выходные! 📊"
            } else {
                "${greeting}мастер выходных! В субботу и воскресенье ваш успех **$weekendRate%** против **$weekdayRate%** в будни! 📊"
            }
            else -> if (weekdayStronger) {
                "${greeting}you thrive on weekday structure: **$weekdayRate%** success Mon–Fri vs. **$weekendRate%** on weekends! 📊"
            } else {
                "${greeting}weekend warrior! Your weekend completion rate is **$weekendRate%** vs. **$weekdayRate%** on weekdays! 📊"
            }
        }
    }

    fun strongestWeekday(language: String, greeting: String, dayName: String, ratePct: Int, weakestDayName: String, weakestRatePct: Int): String = when (language) {
        "de" -> "${greeting}dein stärkster Tag ist der **$dayName** mit **$ratePct%** Erfolgsquote (am **$weakestDayName** sind es **$weakestRatePct%**). 📈"
        "ka" -> "${greeting}თქვენი ყველაზე ძლიერი დღეა **$dayName** (**$ratePct%**, ხოლო **$weakestDayName**-ს **$weakestRatePct%**). 📈"
        "zh" -> "${greeting}你表现最稳的一天是 **$dayName**，完成率高达 **$ratePct%**（**$weakestDayName** 为 **$weakestRatePct%**）。📈"
        "fr" -> "${greeting}ton meilleur jour est le **$dayName** avec **$ratePct%** de réussite (contre **$weakestRatePct%** le **$weakestDayName**). 📈"
        "ru" -> "${greeting}ваш самый сильный день — **$dayName** (**$ratePct%** успеха; **$weakestDayName** — **$weakestRatePct%**). 📈"
        else -> "${greeting}your strongest day is **$dayName** at **$ratePct%** completion rate (vs. **$weakestRatePct%** on **$weakestDayName**). 📈"
    }

    fun weakestWeekday(language: String, greeting: String, dayName: String, ratePct: Int): String = when (language) {
        "de" -> "${greeting}am **$dayName** liegt deine Erfolgsquote nur bei **$ratePct%** – dein größter Hebel für eine noch rundere Woche! 💡"
        "ka" -> "${greeting}**$dayName**-ს თქვენი შედეგი მხოლოდ **$ratePct%-ია** – მცირე ნაბიჯი აქ მთელ კვირას გააძლიერებს! 💡"
        "zh" -> "${greeting}**$dayName** 的完成率目前只有 **$ratePct%**——把这一天稳住，整周都会更轻松！💡"
        "fr" -> "${greeting}le **$dayName**, ton taux de réussite n'est que de **$ratePct%** – ton meilleur levier pour booster ta semaine ! 💡"
        "ru" -> "${greeting}**$dayName** — самый сложный день (**$ratePct%**): даже небольшой шаг поможет выровнять всю неделю! 💡"
        else -> "${greeting}**$dayName** is your toughest day at **$ratePct%** completion rate – a tiny step there could lift your whole week! 💡"
    }

    fun highCompletionRate(language: String, greeting: String, completionRate: Int): String = when (language) {
        "de" -> "${greeting}konstant stark! 🎯 Deine Gesamt-Erfolgsquote liegt bei beeindruckenden **$completionRate%**."
        "ka" -> "${greeting}საოცარი სტაბილურობა! 🎯 თქვენი საერთო წარმატების მაჩვენებელი **$completionRate%-ია**."
        "zh" -> "${greeting}极其稳定！🎯 你的总体完成率达到了令人佩服的 **$completionRate%**。"
        "fr" -> "${greeting}constance exemplaire ! 🎯 Ton taux de réussite global atteint **$completionRate%**."
        "ru" -> "${greeting}впечатляющее постоянство! 🎯 Ваш общий процент выполнения составляет **$completionRate%**."
        else -> "${greeting}remarkably consistent! 🎯 Your overall completion rate is an impressive **$completionRate%**."
    }

    fun lowestPerformerNudge(language: String, greeting: String, habitName: String, strength: Int): String = when (language) {
        "de" -> "${greeting}**„$habitName“** hängt gerade etwas durch (**$strength%** Stärke). Vielleicht hilft heute ein ganz kleiner Neustart? 🎯"
        "ka" -> "${greeting}**„$habitName“** ბოლო დროს დასუსტდა (**$strength%** სიძლიერე). იქნებ დღეს პატარა ნაბიჯით დაიწყოთ თავიდან? 🎯"
        "zh" -> "${greeting}**“$habitName”** 最近有点低迷（稳固度 **$strength%**）。今天不妨从小一步重新开始？🎯"
        "fr" -> "${greeting}**« $habitName »** marque un peu le pas (force : **$strength%**). Et si tu faisais un tout petit redémarrage aujourd'hui ? 🎯"
        "ru" -> "${greeting}привычка **«$habitName»** немного просела (сила **$strength%**). Может, начнём сегодня с совсем маленького шага? 🎯"
        else -> "${greeting}**'$habitName'** has been slipping lately (**$strength%** strength). Maybe a tiny reset today helps? 🎯"
    }

    fun tr(language: String, de: String, ka: String, zh: String, en: String, fr: String): String = when (language) {
        "de" -> de
        "ka" -> ka
        "zh" -> zh
        "fr" -> fr
        "ru" -> RUSSIAN_CONTEXT_TRANSLATIONS[de to en]
            ?: RUSSIAN_TRANSLATIONS[en]
            ?: RUSSIAN_TRANSLATIONS[de]
            ?: translateDynamicRussian(en, de)
        else -> en
    }
}
