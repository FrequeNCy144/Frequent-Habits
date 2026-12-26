package com.example

import kotlin.math.abs

internal fun ruPlural(n: Int, one: String, few: String, many: String): String {
    val mod100 = abs(n) % 100
    val mod10 = abs(n) % 10
    return when {
        mod10 == 1 && mod100 != 11 -> one
        mod10 in 2..4 && mod100 !in 12..14 -> few
        else -> many
    }
}

internal fun translateDynamicRussian(en: String, de: String): String {
    val s = if (en.isNotBlank()) en else de
    if (s.isBlank()) return de

    translateLongDynamicRussian(s, de)?.let { return it }

    val regexRules: List<Pair<Regex, (MatchResult) -> String>> = listOf(
        // D2, D126
        Regex("""^Audio imported successfully: (.+)$""") to { m -> "Аудио успешно импортировано: ${m.groupValues[1]}" },
        // D3
        Regex("""^Active goal • (.+) / (.+)$""") to { m -> "Активная цель • ${m.groupValues[1]} / ${m.groupValues[2]}" },
        // D4..D9
        Regex("""^Created '(.+)'$""") to { m -> "Создано: «${m.groupValues[1]}»" },
        Regex("""^End goal '(.+)' created$""") to { m -> "Конечная цель «${m.groupValues[1]}» создана" },
        Regex("""^Reward '(.+)' created$""") to { m -> "Награда «${m.groupValues[1]}» создана" },
        Regex("""^66 days reached on '(.+)'$""") to { m -> "66 дней достигнуто в «${m.groupValues[1]}»" },
        // D10..D14, D193..D198
        Regex("""^(.+): Impulse$""") to { m -> "${m.groupValues[1]}: Импульс" },
        Regex("""^(.+): Wave$""") to { m -> "${m.groupValues[1]}: Волна" },
        Regex("""^(.+): Resonance$""") to { m -> "${m.groupValues[1]}: Резонанс" },
        Regex("""^(.+): Harmony$""") to { m -> "${m.groupValues[1]}: Гармония" },
        Regex("""^(.+): Zenith$""") to { m -> "${m.groupValues[1]}: Зенит" },
        Regex("""^(.+): Wood Streak$""") to { m -> "${m.groupValues[1]}: Деревянная серия" },
        Regex("""^(.+): Bronze Streak$""") to { m -> "${m.groupValues[1]}: Бронзовая серия" },
        Regex("""^(.+): Silver Streak$""") to { m -> "${m.groupValues[1]}: Серебряная серия" },
        Regex("""^(.+): Gold Streak$""") to { m -> "${m.groupValues[1]}: Золотая серия" },
        Regex("""^(.+): Diamond Streak$""") to { m -> "${m.groupValues[1]}: Бриллиантовая серия" },
        Regex("""^(.+): Milestone Reached$""") to { m -> "${m.groupValues[1]}: Этап достигнут" },
        // D15, D106
        Regex("""^Rate (\d+%?)$""") to { m -> "Доля: ${m.groupValues[1]}" },
        Regex("""^Rate \((\d+%)\)$""") to { m -> "Доля (${m.groupValues[1]})" },
        // D20..D27, D112..D113
        Regex("""^Longest Streak: (\d+) Days$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Лучшая серия: $n ${ruPlural(n, "день", "дня", "дней")}"
        },
        Regex("""^Path to (.+) \((\d+)/(\d+) Days\)$""") to { m ->
            val name = RUSSIAN_TRANSLATIONS[m.groupValues[1]] ?: m.groupValues[1]
            "Путь к «$name» (${m.groupValues[2]}/${m.groupValues[3]} дн.)"
        },
        Regex("""^Unlocked: (.+) \((\d+) days\)!$""") to { m ->
            val name = RUSSIAN_TRANSLATIONS[m.groupValues[1]] ?: m.groupValues[1]
            val n = m.groupValues[2].toIntOrNull() ?: 0
            "Открыто: $name ($n ${ruPlural(n, "день", "дня", "дней")})!"
        },
        Regex("""^Locked: (.+) \((\d+) days required, current: (\d+)\)$""") to { m ->
            val name = RUSSIAN_TRANSLATIONS[m.groupValues[1]] ?: m.groupValues[1]
            val n = m.groupValues[2].toIntOrNull() ?: 0
            "Закрыто: $name (нужно $n ${ruPlural(n, "день", "дня", "дней")}, сейчас: ${m.groupValues[3]})"
        },
        Regex("""^(\d+) Days$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "день", "дня", "дней")}"
        },
        Regex("""^(\d+) Day$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 1
            "$n ${ruPlural(n, "день", "дня", "дней")}"
        },
        Regex("""^Progress: (.+) / (.+)$""") to { m -> "Прогресс: ${m.groupValues[1]} / ${m.groupValues[2]}" },
        // D28, D29
        Regex("""^Do you really want to permanently delete "(.+)" from your mastered goals\?$""") to { m ->
            "Удалить «${m.groupValues[1]}» навсегда из списка достигнутых целей?"
        },
        Regex("""^Remove the personal reward "(.+)"\?$""") to { m ->
            "Удалить личную награду «${m.groupValues[1]}»?"
        },
        // D30, D33, D34, D35, D36
        Regex("""^(\d+) of (\d+)$""") to { m -> "${m.groupValues[1]} из ${m.groupValues[2]}" },
        Regex("""^(\d+) of (\d+) habits completed \((\d+%)\)$""") to { m ->
            "Выполнено ${m.groupValues[1]} из ${m.groupValues[2]} привычек (${m.groupValues[3]})"
        },
        Regex("""^Strength: (\d+%?)$""") to { m -> "Сила: ${m.groupValues[1]}" },
        Regex("""^(\d{4}) REVIEW$""") to { m -> "ИТОГИ ${m.groupValues[1]} ГОДА" },
        Regex("""^Your (\d{4}) Story$""") to { m -> "Ваш ${m.groupValues[1]} год в истории" },
        // D39, D40
        Regex("""^Example: For 30 days at (\d+)%, you can have up to (\d+) slip-ups\.$""") to { m ->
            val slips = m.groupValues[2].toIntOrNull() ?: 0
            "Пример: за 30 дней при ${m.groupValues[1]}% допустимо не более $slips ${ruPlural(slips, "срыва", "срывов", "срывов")}."
        },
        Regex("""^Example: For 30 days at (\d+)%, you need to complete your goal on at least (\d+) days\.$""") to { m ->
            val req = m.groupValues[2].toIntOrNull() ?: 0
            "Пример: за 30 дней при ${m.groupValues[1]}% нужно выполнять цель минимум $req ${ruPlural(req, "день", "дня", "дней")}."
        },
        // D41..D44
        Regex("""^Challenge · (\d+) rewards$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Челлендж · $n ${ruPlural(n, "награда", "награды", "наград")}"
        },
        Regex("""^(\d+) reward\(s\)$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "награда", "награды", "наград")}"
        },
        Regex("""^Sorted alphabetically \((\d+) available\)$""") to { m ->
            "По алфавиту (доступно: ${m.groupValues[1]})"
        },
        Regex("""^Select Day: (.+)$""") to { m -> "Выбран день: ${m.groupValues[1]}" },
        // D46..D53
        Regex("""^Starts on Mon, (.+) – regular tracking from Monday to Sunday\.$""") to { m ->
            "Начало в Пн, ${m.groupValues[1]} — обычный учёт с понедельника по воскресенье."
        },
        Regex("""^Starts on ([^,]+), (.+) – first period runs until Sun, (.+) \((\d+) days\)\. Then regular Mon–Sun\.$""") to { m ->
            val dCount = m.groupValues[4].toIntOrNull() ?: 1
            "Начало: ${m.groupValues[1]}, ${m.groupValues[2]} — первый период до Вс, ${m.groupValues[3]} ($dCount ${ruPlural(dCount, "день", "дня", "дней")}). Далее Пн–Вс."
        },
        Regex("""^Current initial period: ([^,]+), (.+) until Sun, (.+) \((\d+) days\)\. Then regular Mon–Sun\.$""") to { m ->
            val dCount = m.groupValues[4].toIntOrNull() ?: 1
            "Текущий начальный период: ${m.groupValues[1]}, ${m.groupValues[2]} до Вс, ${m.groupValues[3]} ($dCount ${ruPlural(dCount, "день", "дня", "дней")}). Далее Пн–Вс."
        },
        Regex("""^Starts on (.+) – regular tracking from 1st to last day of month\.$""") to { m ->
            "Начало: ${m.groupValues[1]} — обычный учёт с 1-го по последний день месяца."
        },
        Regex("""^Starts on (.+) – first period runs until (.+) \((\d+) days\)\. Then regular 1st to last day of month\.$""") to { m ->
            val dCount = m.groupValues[3].toIntOrNull() ?: 1
            "Начало: ${m.groupValues[1]} — первый период до ${m.groupValues[2]} ($dCount ${ruPlural(dCount, "день", "дня", "дней")}). Далее с 1-го по последнее число."
        },
        Regex("""^Current initial period: (.+) until (.+) \((\d+) days\)\. Then regular 1st to last day of month\.$""") to { m ->
            val dCount = m.groupValues[3].toIntOrNull() ?: 1
            "Текущий начальный период: с ${m.groupValues[1]} по ${m.groupValues[2]} ($dCount ${ruPlural(dCount, "день", "дня", "дней")}). Далее с 1-го по последнее число."
        },
        Regex("""^Starts on (.+) – counts the trailing (\d+) days starting from that date\.$""") to { m ->
            val n = m.groupValues[2].toIntOrNull() ?: 7
            "Начало: ${m.groupValues[1]} — учитывает скользящие $n ${ruPlural(n, "день", "дня", "дней")} начиная с этой даты."
        },
        Regex("""^Rolling window: Always considers the trailing (\d+) days from today \(no earlier than start date\)\.$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 7
            "Скользящее окно: всегда учитывает последние $n ${ruPlural(n, "день", "дня", "дней")} до сегодня (не ранее даты старта)."
        },
        Regex("""^Rolling window: Evaluates the trailing (\d+) days from today \(not before start date\)\.$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 7
            "Скользящее окно: оценивает последние $n ${ruPlural(n, "день", "дня", "дней")} от сегодняшнего дня (не ранее даты старта)."
        },
        Regex("""^Fixed block: Current cycle runs from (.+) to (.+)\.$""") to { m ->
            "Фиксированный блок: текущий цикл с ${m.groupValues[1]} по ${m.groupValues[2]}."
        },
        // D54..D60, D122, D140..D143, D152..D154
        Regex("""^(\d+) month day\(s\)$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "день месяца", "дня месяца", "дней месяца")}"
        },
        Regex("""^(\d+) year date\(s\)$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "дата года", "даты года", "дат года")}"
        },
        Regex("""^(\d+)× / week$""") to { m -> "${m.groupValues[1]}× / нед." },
        Regex("""^(\d+)× / month$""") to { m -> "${m.groupValues[1]}× / мес." },
        Regex("""^(\d+)× / year$""") to { m -> "${m.groupValues[1]}× / год" },
        Regex("""^(\d+)×/wk$""") to { m -> "${m.groupValues[1]}×/нед" },
        Regex("""^(\d+)×/mo$""") to { m -> "${m.groupValues[1]}×/мес" },
        Regex("""^(\d+)× per week$""") to { m -> "${m.groupValues[1]}× в неделю" },
        Regex("""^(\d+)× per month$""") to { m -> "${m.groupValues[1]}× в месяц" },
        Regex("""^(\d+)× per year$""") to { m -> "${m.groupValues[1]}× в год" },
        Regex("""^Every (\d+) days$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "Каждые $n ${ruPlural(n, "день", "дня", "дней")}"
        },
        Regex("""^Every (\d+) weeks$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "Каждые $n ${ruPlural(n, "неделю", "недели", "недель")}"
        },
        Regex("""^Every (\d+) months$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "Каждые $n ${ruPlural(n, "месяц", "месяца", "месяцев")}"
        },
        Regex("""^(\d+) weeks$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "$n ${ruPlural(n, "неделя", "недели", "недель")}"
        },
        Regex("""^(\d+) months$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "$n ${ruPlural(n, "месяц", "месяца", "месяцев")}"
        },
        Regex("""^(\d+) years$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "$n ${ruPlural(n, "год", "года", "лет")}"
        },
        Regex("""^(Clean|Active) days per (\d+) (.+)$""") to { m ->
            val prefix = if (m.groupValues[1] == "Clean") "Чистых дней за" else "Активных дней за"
            val n = m.groupValues[2].toIntOrNull() ?: 2
            val rawUnit = m.groupValues[3].trim().lowercase()
            val unitRu = when {
                rawUnit.startsWith("day") || rawUnit.startsWith("д") -> ruPlural(n, "день", "дня", "дней")
                rawUnit.startsWith("week") || rawUnit.startsWith("нед") -> ruPlural(n, "неделю", "недели", "недель")
                rawUnit.startsWith("month") || rawUnit.startsWith("мес") -> ruPlural(n, "месяц", "месяца", "месяцев")
                rawUnit.startsWith("year") || rawUnit.startsWith("год") || rawUnit.startsWith("лет") -> ruPlural(n, "год", "года", "лет")
                else -> m.groupValues[3]
            }
            "$prefix $n $unitRu"
        },
        Regex("""^Calendar block \((\d+)×\): Counts from (.+) to (.+), then resets for the next \d+× block\.$""") to { m ->
            "Календарный блок (${m.groupValues[1]}×): с ${m.groupValues[2]} по ${m.groupValues[3]}, затем сброс для следующего блока."
        },
        Regex("""^Rolling (\d+)d window$""") to { m ->
            "Скользящее окно ${m.groupValues[1]} дн."
        },
        Regex("""^(\d+)-week block$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "Блок: $n ${ruPlural(n, "неделя", "недели", "недель")}"
        },
        Regex("""^(\d+)-month block$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "Блок: $n ${ruPlural(n, "месяц", "месяца", "месяцев")}"
        },
        Regex("""^(\d+)-year block$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 2
            "Блок: $n ${ruPlural(n, "год", "года", "лет")}"
        },
        Regex("""^Every (\d+) ?d$""") to { m -> "Раз в ${m.groupValues[1]}д" },
        Regex("""^(\d+) month rules$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "правило месяца", "правила месяца", "правил месяца")}"
        },
        // D62..D68
        Regex("""^"After '(.+)'\.\.\."$""") to { m -> "«После «${m.groupValues[1]}»…»" },
        Regex("""^Total Target(.*)$""") to { m -> "Общая цель${m.groupValues[1]}" },
        Regex("""^(\d+) Day Streak$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Серия: $n ${ruPlural(n, "день", "дня", "дней")}"
        },
        Regex("""^(\d+) Completions$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "выполнение", "выполнения", "выполнений")}"
        },
        Regex("""^Milestone: (.+)$""") to { m ->
            val label = RUSSIAN_TRANSLATIONS[m.groupValues[1]] ?: m.groupValues[1]
            "Этап: $label"
        },
        Regex("""^Reduce target for today to (.+)$""") to { m -> "Снизить цель на сегодня до ${m.groupValues[1]}" },
        Regex("""^Current: (.+)$""") to { m -> "Текущая: ${m.groupValues[1]}" },
        // D69..D83
        Regex("""^(\d+) open on 1 past day$""") to { m -> "${m.groupValues[1]} открыто за 1 прошлый день" },
        Regex("""^(\d+) open across (\d+) past days$""") to { m ->
            val days = m.groupValues[2].toIntOrNull() ?: 0
            "${m.groupValues[1]} открыто за $days ${ruPlural(days, "прошлый день", "прошлых дня", "прошлых дней")}"
        },
        Regex("""^(\d+) active exception\(s\) on this day$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "активное исключение", "активных исключения", "активных исключений")} на этот день"
        },
        Regex("""^Catch-Up · (\d+) Days$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Дозапись · $n ${ruPlural(n, "день", "дня", "дней")}"
        },
        Regex("""^Missed logging yesterday\? It won't turn red right away\. It stays amber and catchable for up to (\d+) days — only after this window expires does it count as missed\.$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Забыли отметить привычку вчера? Она не станет сразу красной — останется жёлтой и доступной для дозаписи до $n ${ruPlural(n, "дня", "дней", "дней")}. Пропуском она станет только после этого срока."
        },
        Regex("""^Follows Android system \(currently: (Dark|Light)\)$""") to { m ->
            val cur = if (m.groupValues[1] == "Dark") "Тёмная" else "Светлая"
            "Как в системе Android (сейчас: $cur)"
        },
        Regex("""^Status: (\d+) / (\d+) Slots occupied$""") to { m ->
            "Статус: занято слотов ${m.groupValues[1]} / ${m.groupValues[2]}"
        },
        Regex("""^Active habit day: (.+)$""") to { m -> "Активный день привычек: ${m.groupValues[1]}" },
        Regex("""^00:00–(.+) still counts toward the previous day\.$""") to { m ->
            "00:00–${m.groupValues[1]} ещё засчитываются за вчерашний день."
        },
        Regex("""^All Habits \((\d+)\)$""") to { m -> "Все привычки (${m.groupValues[1]})" },
        Regex("""^(\d+) of (\d+) selected$""") to { m -> "Выбрано ${m.groupValues[1]} из ${m.groupValues[2]}" },
        Regex("""^Today \+ past (\d+) days open$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Сегодня + ещё $n ${ruPlural(n, "прошлый день", "прошлых дня", "прошлых дней")}"
        },
        Regex("""^No results for '(.+)'$""") to { m -> "По запросу «${m.groupValues[1]}» ничего не найдено" },
        Regex("""^There are already (\d+) entries/notes and (\d+) newly started habits on (.+)\. Setting day start to (.+) moves 'Today' back to (.+)\.\n\nMove these entries to (.+)\?$""") to { m ->
            "На дату ${m.groupValues[3]} уже есть записи/заметки (${m.groupValues[1]}) и начатые привычки (${m.groupValues[2]}). При смене начала дня на ${m.groupValues[4]} дата «Сегодня» сдвинется на ${m.groupValues[5]}.\n\nПеренести эти записи на ${m.groupValues[6]}?"
        },
        // D85..D114
        Regex("""^Linking error: (.+)$""") to { m -> "Ошибка привязки: ${m.groupValues[1]}" },
        Regex("""^Today's note '(.+)' updated\.$""") to { m -> "Заметка за сегодня «${m.groupValues[1]}» обновлена." },
        Regex("""^Note for (.+) updated\.$""") to { m -> "Заметка за ${m.groupValues[1]} обновлена." },
        Regex("""^Last 30 days synced \((\d+) notes\)\.$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Синхронизировано за 30 дней ($n ${ruPlural(n, "заметка", "заметки", "заметок")})."
        },
        Regex("""^Last backup: (.+)$""") to { m -> "Последняя копия: ${m.groupValues[1]}" },
        Regex("""^Last synced: (.+)$""") to { m -> "Последняя синхронизация: ${m.groupValues[1]}" },
        Regex("""^Offline: (.+)$""") to { m -> "Офлайн: ${m.groupValues[1]}" },
        Regex("""^(.+) reactivated$""") to { m -> "${m.groupValues[1]} восстановлена" },
        Regex("""^Are you sure you want to delete '(.+)' permanently\? All tracking history will be lost\.$""") to { m ->
            "Вы уверены, что хотите навсегда удалить «${m.groupValues[1]}»? Вся история отметок будет утеряна."
        },
        Regex("""^max\. (.+)$""") to { m -> "макс. ${m.groupValues[1]}" },
        Regex("""^Day start \((.+)\), Game Mode, Haptics & Legend$""") to { m ->
            "Начало дня (${m.groupValues[1]}), режим игры, вибрация и легенда"
        },
        Regex("""^(\d+) soundscapes & focus audio$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "звуковой фон и аудиофайл", "звуковых фона и аудиофайла", "звуковых фонов и аудиофайлов")}"
        },
        Regex("""^Syncing \((.+)\)\.\.\.$""") to { m -> "Синхронизация (${m.groupValues[1]})..." },
        Regex("""^(\d+) audio files imported$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Импортировано $n ${ruPlural(n, "аудиофайл", "аудиофайла", "аудиофайлов")}"
        },
        Regex("""^Do you really want to delete '(.+)' from the app\?$""") to { m ->
            "Удалить «${m.groupValues[1]}» из приложения?"
        },
        Regex("""^ / Max: (.+)$""") to { m -> " / Макс.: ${m.groupValues[1]}" },
        Regex("""^ / Target: (.+)$""") to { m -> " / Цель: ${m.groupValues[1]}" },
        Regex("""^Hard Streak: Any missed day resets your counter to 0\. You need (.+) consecutive successful days\.$""") to { m ->
            "Жёсткая серия: любой пропуск сбрасывает счётчик на 0. Нужно ${m.groupValues[1]} дн. подряд без пропусков."
        },
        Regex("""^Success Rate: Over the span of (.+) days, you must maintain at least (\d+)% successful days\.$""") to { m ->
            "Доля успеха: за ${m.groupValues[1]} дн. нужно сохранить минимум ${m.groupValues[2]}% успешных дней."
        },
        Regex("""^Target Clean: (.+)$""") to { m -> "Цель чистоты: ${m.groupValues[1]}" },
        Regex("""^Total Target: (.+)$""") to { m -> "Общая цель: ${m.groupValues[1]}" },
        Regex("""^(\d+) unbroken streak days needed\. A slip-up resets to 0!$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Осталось $n ${ruPlural(n, "день", "дня", "дней")} без срывов. Любой срыв сбросит счётчик на 0!"
        },
        Regex("""^(\d+) unbroken streak days needed\. A missed day resets to 0!$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Осталось $n ${ruPlural(n, "день", "дня", "дней")} без пропусков. Пропуск сбросит счётчик на 0!"
        },
        Regex("""^(\d+) days left in challenge\. Keep your rate above (\d+)%\.$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "В челлендже ${ruPlural(n, "остался", "осталось", "осталось")} $n ${ruPlural(n, "день", "дня", "дней")}. Удерживайте долю выше ${m.groupValues[2]}%."
        },
        Regex("""^(\d+) clean days remaining to reach goal$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "До цели ${ruPlural(n, "остался", "осталось", "осталось")} $n ${ruPlural(n, "чистый день", "чистых дня", "чистых дней")}"
        },
        Regex("""^Current pace: ~(.+) / day$""") to { m -> "Текущий темп: ~${m.groupValues[1]} / день" },
        Regex("""^Active since: (.+)$""") to { m -> "Активна с: ${m.groupValues[1]}" },
        // D123..D125
        Regex("""^Your (\d{4}) Review is Ready! 🎉$""") to { m -> "Ваши итоги ${m.groupValues[1]} года готовы! 🎉" },
        Regex("""^(.+) (\d{4}) Review$""") to { m -> "Итоги месяца: ${m.groupValues[1]} ${m.groupValues[2]}" },
        Regex("""^(\d{4}) Review$""") to { m -> "Итоги ${m.groupValues[1]} года" },
        // D133..D154
        Regex("""^(\d+) open$""") to { m -> "${m.groupValues[1]} открыто" },
        Regex("""^Show all (\d+) more insights$""") to { m -> "Показать ещё ${m.groupValues[1]} инсайт." },
        Regex("""^Manual log \((.+)\):$""") to { m -> "Ручной ввод (${m.groupValues[1]}):" },
        Regex("""^Message from the past \((.+)\)$""") to { m -> "Послание из прошлого (${m.groupValues[1]})" },
        Regex("""^Message to your future self \((.+)\)$""") to { m -> "Послание будущему себе (${m.groupValues[1]})" },
        Regex("""^Sealed until (.+)$""") to { m -> "Запечатано до: ${m.groupValues[1]}" },
        Regex("""^(\d+) days ago$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "день", "дня", "дней")} назад"
        },
        Regex("""^All \((\d+)\)$""") to { m -> "Все (${m.groupValues[1]})" },
        Regex("""^Monthly \((\d+)\)$""") to { m -> "За месяц (${m.groupValues[1]})" },
        Regex("""^Yearly \((\d+)\)$""") to { m -> "За год (${m.groupValues[1]})" },
        Regex("""^Review (.+) (\d{4})$""") to { m -> "Итоги: ${m.groupValues[1]} ${m.groupValues[2]}" },
        Regex("""^(\d{4}) Year in Review$""") to { m -> "Итоги ${m.groupValues[1]} года" },
        Regex("""^Active \((\d+)\)$""") to { m -> "Активные (${m.groupValues[1]})" },
        Regex("""^Unlocked \((\d+)\)$""") to { m -> "Открытые (${m.groupValues[1]})" },
        // D155..D158: Challenge completions
        Regex("""^Congratulations! You maintained an unbroken streak of (.+) days and conquered the challenge!$""") to { m ->
            "Поздравляем! Вы держали непрерывную серию ${m.groupValues[1]} дн. и покорили челлендж!"
        },
        Regex("""^Congratulations! You successfully completed the (.+)-day challenge with your target rate!$""") to { m ->
            "Поздравляем! Вы успешно завершили ${m.groupValues[1]}-дневный челлендж с нужным процентом!"
        },
        Regex("""^Congratulations! You accumulated (.+) clean days and conquered the challenge!$""") to { m ->
            "Поздравляем! Вы собрали ${m.groupValues[1]} чистых дней и покорили челлендж!"
        },
        Regex("""^Congratulations! You reached (.+) of (.+) and mastered this goal\.$""") to { m ->
            "Поздравляем! Вы достигли ${m.groupValues[1]} из ${m.groupValues[2]} и успешно закрыли эту цель."
        },
        // D159..D187: Reviews & Widget
        Regex("""^Trophies & rewards unlocked in (\d{4})$""") to { m ->
            "Трофеи и награды, открытые в ${m.groupValues[1]} году"
        },
        Regex("""^Your (\d{4}) at a Glance$""") to { m -> "Ваш ${m.groupValues[1]} год в цифрах" },
        Regex("""^(.+) Summary$""") to { m -> "Итоги: ${m.groupValues[1]}" },
        Regex("""^Your routine, your habits, and your progress in (.+)\. Let's celebrate your growth!$""") to { m ->
            "Ваша рутина, привычки и прогресс за ${m.groupValues[1]}. Давайте отпразднуем ваш рост!"
        },
        Regex("""^Your Dedication in (.+)$""") to { m -> "Ваш вклад: ${m.groupValues[1]}" },
        Regex("""^([+\-]?\d+)% vs\. last month \((\d+)\)$""") to { m ->
            "${m.groupValues[1]}% к прошлому месяцу (${m.groupValues[2]})"
        },
        Regex("""^(\d+) active days \((\d+%)\)$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "активный день", "активных дня", "активных дней")} (${m.groupValues[2]})"
        },
        Regex("""^Logged progress • (\d+) rest days protected$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Записан прогресс • защищено ${ruPlural(n, "день", "дня", "дней")} отдыха: $n"
        },
        Regex("""^Change: ([+\-]?\d+) points(.*)$""") to { m ->
            "Изменение: ${m.groupValues[1]} баллов${m.groupValues[2]}"
        },
        Regex("""^(\d{4}) IN REVIEW$""") to { m -> "${m.groupValues[1]} ГОД В ЦИФРАХ" },
        Regex("""^Your (\d{4}) Review$""") to { m -> "Ваши итоги ${m.groupValues[1]} года" },
        Regex("""^Success rate: (\d+%)\s*•\s*(\d+) check-ins$""") to { m ->
            "Доля успеха: ${m.groupValues[1]} • ${m.groupValues[2]} отметок"
        },
        Regex("""^(\d+%) of all days with at least one check-in$""") to { m ->
            "${m.groupValues[1]} всех дней года с хотя бы одной отметкой"
        },
        Regex("""^(\d+) completions in (.+)$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "выполнение", "выполнения", "выполнений")} (${m.groupValues[2]})"
        },
        Regex("""^(\d+) of (\d+) units \((\d+%)\)$""") to { m ->
            "${m.groupValues[1]} из ${m.groupValues[2]} ед. (${m.groupValues[3]})"
        },
        Regex("""^Your biggest progress in (\d{4}) and opportunity for (\d{4})$""") to { m ->
            "Ваш главный прогресс в ${m.groupValues[1]} и потенциал на ${m.groupValues[2]} год"
        },
        Regex("""^\+(\d+%) strength in (\d{4}) \((\d+) completions\)$""") to { m ->
            "+${m.groupValues[1]} силы в ${m.groupValues[2]} (${m.groupValues[3]} вып.)"
        },
        Regex("""^Focus for (\d{4})$""") to { m -> "Фокус на ${m.groupValues[1]} год" },
        Regex("""^All habits were developed consistently throughout (\d{4})! Keep it up next year! 🌟$""") to { m ->
            "Все привычки развивались равномерно весь ${m.groupValues[1]} год! Продолжайте в новом году! 🌟"
        },
        Regex("""^Your strongest times & longest streak in (\d{4})$""") to { m ->
            "Ваши самые сильные периоды и лучшая серия в ${m.groupValues[1]} году"
        },
        Regex("""^Longest Streak in (\d{4})$""") to { m -> "Лучшая серия в ${m.groupValues[1]} г." },
        Regex("""^(\d{4}) Star Habit$""") to { m -> "Привычка-звезда ${m.groupValues[1]}" },
        Regex("""^Completions in (\d{4})$""") to { m -> "Выполнений в ${m.groupValues[1]}" },
        Regex("""^Not enough data for a star habit in (\d{4})\.$""") to { m ->
            "Недостаточно данных для привычки-звезды за ${m.groupValues[1]} год."
        },
        Regex("""^App Default \((\d+%)\)$""") to { m -> "По умолчанию (${m.groupValues[1]})" },
        Regex("""^App \((On|Off)\)$""") to { m ->
            "Приложение (${if (m.groupValues[1] == "On") "Вкл." else "Выкл."})"
        },
        // D188..D192: ReviewAwardsCalculator
        Regex("""^Reached (\d+) total completions$""") to { m ->
            "Достигнуто всего выполнений: ${m.groupValues[1]}"
        },
        Regex("""^Reached (\d+) consecutive perfect days$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "Освоено $n ${ruPlural(n, "идеальный день", "идеальных дня", "идеальных дней")} подряд"
        },
        Regex("""^(\d+) consecutive perfect days$""") to { m ->
            val n = m.groupValues[1].toIntOrNull() ?: 0
            "$n ${ruPlural(n, "идеальный день", "идеальных дня", "идеальных дней")} подряд"
        },
        Regex("""^(\d+)-day streak achieved$""") to { m ->
            "Достигнута серия из ${m.groupValues[1]} дн."
        },
        Regex("""^Started your journey with '(.+)'$""") to { m ->
            "Вы начали свой путь с «${m.groupValues[1]}»"
        },
        // Obsidian sync results
        Regex("""^Invalid folder path: (.*)$""") to { m ->
            "Неверный путь к папке: ${m.groupValues[1]}"
        },
        Regex("""^Note '(.+)' is already up to date\. \(Syncthing protection\)$""") to { m ->
            "Заметка «${m.groupValues[1]}» уже актуальна (защита Syncthing)."
        },
        Regex("""^Could not create file '(.+)' in the Obsidian folder\.$""") to { m ->
            "Не удалось создать файл «${m.groupValues[1]}» в папке Obsidian."
        },
        Regex("""^Could not write to '(.+)'\.$""") to { m ->
            "Не удалось записать в файл «${m.groupValues[1]}»."
        },
        Regex("""^Note '(.+)' updated successfully\.$""") to { m ->
            "Заметка «${m.groupValues[1]}» успешно обновлена."
        },
        Regex("""^Sync error: (.*)$""") to { m ->
            "Ошибка синхронизации: ${m.groupValues[1]}"
        }
    )

    for ((regex, transform) in regexRules) {
        regex.matchEntire(s)?.let { return transform(it) }
    }

    var str = s
    str = str.replace("Habit updated!", "Привычка обновлена!")
    str = str.replace("Habit added!", "Привычка добавлена!")
    str = str.replace("Total Completions", "Всего выполнений")
    str = str.replace("Total Check-ins", "Всего отметок")
    str = str.replace("Total Check-Ins", "Всего отметок")
    str = str.replace("Active Habits", "Активные привычки")
    str = str.replace("Days Longest Streak", "Дней лучшей серии")
    str = str.replace("Achievements", "Достижения")
    str = str.replace("Statistics", "Статистика")
    str = str.replace("Settings", "Настройки")
    str = str.replace("Habits", "Привычки")
    str = str.replace("Profile", "Профиль")
    str = str.replace("Today", "Сегодня")
    str = str.replace("Yesterday", "Вчера")
    str = str.replace("Tomorrow", "Завтра")
    str = str.replace("Delete", "Удалить")
    str = str.replace("Edit", "Изменить")
    str = str.replace("Save", "Сохранить")
    str = str.replace("Cancel", "Отмена")
    str = str.replace("Done", "Выполнено")
    return str
}
