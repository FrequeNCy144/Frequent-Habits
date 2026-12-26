package com.example.data

import com.example.tr
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class IntervalUnit(
    val code: String,
    val maxAmount: Int
) {
    DAY("D", 365),
    WEEK("W", 52),
    MONTH("M", 24),
    YEAR("Y", 10);

    companion object {
        fun fromCode(raw: String?): IntervalUnit {
            return when (raw?.trim()?.uppercase()) {
                "W", "WEEK", "WEEKS" -> WEEK
                "M", "MONTH", "MONTHS" -> MONTH
                "Y", "YEAR", "YEARS" -> YEAR
                else -> DAY
            }
        }
    }
}

sealed class IntervalSpec {
    data class Every(
        val amount: Int,
        val unit: IntervalUnit,
        val isFlexible: Boolean,
        val weekdays: Set<Int> = emptySet(),
        val monthSpec: MonthSpecificSpec? = null
    ) : IntervalSpec()

    data class ActiveRest(
        val activeDays: Int,
        val restDays: Int
    ) : IntervalSpec()
}

enum class MonthOrdinal(
    val token: String,
    val nthValue: Int
) {
    FIRST("1", 1),
    SECOND("2", 2),
    THIRD("3", 3),
    FOURTH("4", 4),
    FIFTH("5", 5),
    LAST("L", -1);

    companion object {
        fun fromToken(raw: String?): MonthOrdinal? {
            return when (raw?.trim()?.uppercase()) {
                "1" -> FIRST
                "2" -> SECOND
                "3" -> THIRD
                "4" -> FOURTH
                "5" -> FIFTH
                "L", "LAST", "-1" -> LAST
                else -> null
            }
        }
    }
}

data class MonthWeekdayRule(
    val ordinal: MonthOrdinal,
    val isoWeekday: Int
) {
    fun toToken(): String = "w:${ordinal.token}:$isoWeekday"

    fun matches(date: LocalDate): Boolean {
        if (date.dayOfWeek.value != isoWeekday) return false
        return if (ordinal == MonthOrdinal.LAST) {
            date.plusDays(7).monthValue != date.monthValue
        } else {
            val occurrence = ((date.dayOfMonth - 1) / 7) + 1
            occurrence == ordinal.nthValue
        }
    }

    companion object {
        fun parseToken(raw: String): MonthWeekdayRule? {
            val trimmed = raw.trim()
            if (!trimmed.startsWith("w:")) return null
            val parts = trimmed.split(":")
            if (parts.size != 3) return null
            val ordinal = MonthOrdinal.fromToken(parts[1]) ?: return null
            val weekday = parts[2].toIntOrNull()?.takeIf { it in 1..7 } ?: return null
            return MonthWeekdayRule(ordinal, weekday)
        }
    }
}

data class MonthSpecificSpec(
    val calendarDays: Set<Int> = emptySet(),
    val weekdayRules: List<MonthWeekdayRule> = emptyList(),
    val intervalMonths: Int = 1
) {
    val isWeekdayModePreferred: Boolean
        get() = weekdayRules.isNotEmpty() && calendarDays.isEmpty()

    val hasAnySelection: Boolean
        get() = calendarDays.isNotEmpty() || weekdayRules.isNotEmpty()

    fun matches(date: LocalDate): Boolean {
        val dayOfMonth = date.dayOfMonth
        val lastDay = date.lengthOfMonth()
        if (calendarDays.contains(dayOfMonth) || (calendarDays.contains(32) && dayOfMonth == lastDay)) {
            return true
        }
        return weekdayRules.any { it.matches(date) }
    }

    fun matches(startLocalDate: LocalDate, date: LocalDate): Boolean {
        if (date.isBefore(startLocalDate)) return false
        val safeInterval = intervalMonths.coerceIn(1, 24)
        if (safeInterval > 1) {
            val totalMonths = (date.year - startLocalDate.year) * 12 + (date.monthValue - startLocalDate.monthValue)
            if (totalMonths < 0 || totalMonths % safeInterval != 0) {
                return false
            }
        }
        return matches(date)
    }
}

object HabitSchedulePatternHelper {

    fun parseIntervalSpec(raw: String?): IntervalSpec {
        val clean = HabitSchedulePackageCHelper.stripCarryOver(raw)
        if (clean.startsWith("cycle:")) {
            val parts = clean.split(":")
            val active = (parts.getOrNull(1)?.toIntOrNull() ?: 5).coerceIn(1, 90)
            val rest = (parts.getOrNull(2)?.toIntOrNull() ?: 2).coerceIn(1, 90)
            return IntervalSpec.ActiveRest(activeDays = active, restDays = rest)
        }
        val segments = if (clean.isEmpty()) emptyList() else clean.split(";")
        val basePart = segments.firstOrNull().orEmpty().trim()
        val parts = if (basePart.isEmpty()) emptyList() else basePart.split(":")

        var parsedWeekdays: Set<Int> = emptySet()
        var parsedMonthSpec: MonthSpecificSpec? = null
        for (i in 1 until segments.size) {
            val seg = segments[i].trim()
            when {
                seg.startsWith("wd=") -> {
                    parsedWeekdays = seg.removePrefix("wd=")
                        .split(",")
                        .mapNotNull { it.trim().toIntOrNull() }
                        .filter { it in 1..7 }
                        .toSortedSet()
                }
                seg.startsWith("ms=") -> {
                    val mSpec = parseMonthSpecificBody(seg.removePrefix("ms="))
                    if (mSpec.hasAnySelection) {
                        parsedMonthSpec = mSpec.copy(intervalMonths = 1)
                    }
                }
            }
        }

        return when {
            parts.size >= 3 -> {
                val unit = IntervalUnit.fromCode(parts[1])
                val amount = (parts[0].toIntOrNull() ?: 2).coerceIn(1, unit.maxAmount)
                val isFlexible = parts[2].trim().lowercase() != "alternate"
                IntervalSpec.Every(
                    amount = amount,
                    unit = unit,
                    isFlexible = isFlexible,
                    weekdays = if (unit == IntervalUnit.WEEK) parsedWeekdays else emptySet(),
                    monthSpec = if (unit == IntervalUnit.MONTH) parsedMonthSpec else null
                )
            }
            parts.size == 2 -> {
                val amount = (parts[0].toIntOrNull() ?: 2).coerceIn(1, IntervalUnit.DAY.maxAmount)
                val isFlexible = parts[1].trim().lowercase() != "alternate"
                IntervalSpec.Every(amount = amount, unit = IntervalUnit.DAY, isFlexible = isFlexible)
            }
            else -> {
                val amount = (basePart.toIntOrNull() ?: 2).coerceIn(1, IntervalUnit.DAY.maxAmount)
                IntervalSpec.Every(amount = amount, unit = IntervalUnit.DAY, isFlexible = true)
            }
        }
    }

    fun parseIntervalSpec(habit: Habit): IntervalSpec = parseIntervalSpec(habit.specificDays)

    fun serializeIntervalSpec(spec: IntervalSpec): String {
        return when (spec) {
            is IntervalSpec.ActiveRest -> {
                "cycle:${spec.activeDays.coerceIn(1, 90)}:${spec.restDays.coerceIn(1, 90)}"
            }
            is IntervalSpec.Every -> {
                val clamped = spec.amount.coerceIn(1, spec.unit.maxAmount)
                val mode = if (spec.isFlexible) "flexible" else "alternate"
                val base = if (spec.unit == IntervalUnit.DAY) {
                    "$clamped:$mode"
                } else {
                    "$clamped:${spec.unit.code}:$mode"
                }
                val extras = buildList {
                    if (spec.unit == IntervalUnit.WEEK) {
                        val validDays = spec.weekdays.filter { it in 1..7 }.sorted()
                        if (validDays.isNotEmpty()) {
                            add("wd=" + validDays.joinToString(","))
                        }
                    } else if (spec.unit == IntervalUnit.MONTH && spec.monthSpec != null && spec.monthSpec.hasAnySelection) {
                        add("ms=" + serializeMonthSpecificBody(spec.monthSpec.calendarDays, spec.monthSpec.weekdayRules))
                    }
                }
                if (extras.isEmpty()) base else "$base;${extras.joinToString(";")}"
            }
        }
    }

    fun isFlexibleIntervalHabit(habit: Habit): Boolean {
        if (habit.frequency != "INTERVAL") return false
        val spec = parseIntervalSpec(habit.specificDays)
        return spec is IntervalSpec.Every && spec.isFlexible
    }

    fun hasAutoDeferralBehavior(habit: Habit): Boolean {
        return HabitSchedulePackageCHelper.hasAutoDeferralBehavior(habit)
    }

    fun addInterval(
        anchor: LocalDate,
        multiplier: Int,
        amount: Int,
        unit: IntervalUnit
    ): LocalDate {
        val total = amount.toLong() * multiplier.toLong()
        return when (unit) {
            IntervalUnit.DAY -> anchor.plusDays(total)
            IntervalUnit.WEEK -> anchor.plusWeeks(total)
            IntervalUnit.MONTH -> anchor.plusMonths(total)
            IntervalUnit.YEAR -> anchor.plusYears(total)
        }
    }

    fun matchesFixedInterval(
        startLocalDate: LocalDate,
        date: LocalDate,
        amount: Int,
        unit: IntervalUnit
    ): Boolean {
        if (date.isBefore(startLocalDate)) return false
        val safeAmount = amount.coerceAtLeast(1)
        return when (unit) {
            IntervalUnit.DAY -> ChronoUnit.DAYS.between(startLocalDate, date) % safeAmount.toLong() == 0L
            IntervalUnit.WEEK -> ChronoUnit.DAYS.between(startLocalDate, date) % (safeAmount.toLong() * 7L) == 0L
            IntervalUnit.MONTH -> {
                val totalMonths = (date.year - startLocalDate.year) * 12 + (date.monthValue - startLocalDate.monthValue)
                if (totalMonths < 0 || totalMonths % safeAmount != 0) {
                    false
                } else {
                    startLocalDate.plusMonths(totalMonths.toLong()) == date
                }
            }
            IntervalUnit.YEAR -> {
                val totalYears = date.year - startLocalDate.year
                if (totalYears < 0 || totalYears % safeAmount != 0) {
                    false
                } else {
                    startLocalDate.plusYears(totalYears.toLong()) == date
                }
            }
        }
    }

    fun matchesFixedInterval(
        startLocalDate: LocalDate,
        date: LocalDate,
        spec: IntervalSpec.Every
    ): Boolean {
        if (date.isBefore(startLocalDate)) return false
        if (spec.unit == IntervalUnit.WEEK && spec.weekdays.isNotEmpty()) {
            return HabitSchedulePackageBHelper.matchesWeekSpecific(
                startLocalDate = startLocalDate,
                date = date,
                spec = WeekSpecificSpec(intervalWeeks = spec.amount.coerceIn(1, 52), days = spec.weekdays)
            )
        }
        if (spec.unit == IntervalUnit.MONTH && spec.monthSpec != null && spec.monthSpec.hasAnySelection) {
            return spec.monthSpec.copy(intervalMonths = spec.amount.coerceIn(1, 24)).matches(startLocalDate, date)
        }
        return matchesFixedInterval(startLocalDate, date, spec.amount, spec.unit)
    }

    fun matchesActiveRest(
        startLocalDate: LocalDate,
        date: LocalDate,
        activeDays: Int,
        restDays: Int
    ): Boolean {
        val daysBetween = ChronoUnit.DAYS.between(startLocalDate, date)
        if (daysBetween < 0) return false
        val active = activeDays.coerceAtLeast(1)
        val rest = restDays.coerceAtLeast(1)
        val cycleLen = (active + rest).toLong()
        return (daysBetween % cycleLen) < active.toLong()
    }

    private fun parseMonthSpecificBody(rawBody: String, intervalMonths: Int = 1): MonthSpecificSpec {
        if (rawBody.isBlank()) return MonthSpecificSpec(intervalMonths = intervalMonths)
        val calendarDays = linkedSetOf<Int>()
        val weekdayRules = mutableListOf<MonthWeekdayRule>()
        val seenTokens = hashSetOf<String>()
        for (rawToken in rawBody.split(",")) {
            val token = rawToken.trim()
            if (token.isEmpty()) continue
            when {
                token.startsWith("w:") -> {
                    val rule = MonthWeekdayRule.parseToken(token)
                    if (rule != null && seenTokens.add(rule.toToken())) {
                        weekdayRules.add(rule)
                    }
                }
                token.equals("L", ignoreCase = true) || token.equals("last", ignoreCase = true) || token == "32" -> {
                    calendarDays.add(32)
                }
                else -> {
                    val num = token.toIntOrNull()
                    if (num != null && num in 1..31) {
                        calendarDays.add(num)
                    }
                }
            }
        }
        return MonthSpecificSpec(
            calendarDays = calendarDays,
            weekdayRules = weekdayRules.sortedWith(
                compareBy<MonthWeekdayRule> {
                    if (it.ordinal == MonthOrdinal.LAST) 99 else it.ordinal.nthValue
                }.thenBy { it.isoWeekday }
            ),
            intervalMonths = intervalMonths.coerceIn(1, 24)
        )
    }

    private fun serializeMonthSpecificBody(
        calendarDays: Set<Int>,
        weekdayRules: List<MonthWeekdayRule>
    ): String {
        val tokens = mutableListOf<String>()
        calendarDays.filter { it in 1..32 }.sorted().forEach { tokens.add(it.toString()) }
        weekdayRules
            .distinctBy { it.toToken() }
            .sortedWith(compareBy<MonthWeekdayRule> { if (it.ordinal == MonthOrdinal.LAST) 99 else it.ordinal.nthValue }.thenBy { it.isoWeekday })
            .forEach { tokens.add(it.toToken()) }
        return if (tokens.isEmpty()) "1" else tokens.joinToString(",")
    }

    fun parseMonthSpecificSpec(raw: String?): MonthSpecificSpec {
        var body = HabitSchedulePackageCHelper.stripCarryOver(raw).removePrefix("month:")
        if (body.isBlank()) return MonthSpecificSpec()
        var intervalMonths = 1
        if (body.startsWith("every:")) {
            val rest = body.removePrefix("every:")
            val colonIdx = rest.indexOf(':')
            if (colonIdx > 0) {
                intervalMonths = (rest.substring(0, colonIdx).toIntOrNull() ?: 1).coerceIn(1, 24)
                body = rest.substring(colonIdx + 1)
            } else {
                intervalMonths = (rest.toIntOrNull() ?: 1).coerceIn(1, 24)
                body = ""
            }
        }
        return parseMonthSpecificBody(body, intervalMonths)
    }

    fun serializeMonthSpecificSpec(
        calendarDays: Set<Int>,
        weekdayRules: List<MonthWeekdayRule>,
        intervalMonths: Int = 1
    ): String {
        val body = serializeMonthSpecificBody(calendarDays, weekdayRules)
        val clampedInterval = intervalMonths.coerceIn(1, 24)
        return if (clampedInterval > 1) {
            "month:every:$clampedInterval:$body"
        } else {
            "month:$body"
        }
    }

    fun formatMonthOrdinalShort(ordinal: MonthOrdinal, language: String): String {
        return when (ordinal) {
            MonthOrdinal.FIRST -> when (language) {
                "de" -> "1."
                "ka" -> "1-ლი"
                "zh" -> "第1个"
                "fr" -> "1er"
                "ru" -> "1-й"
                else -> "1st"
            }
            MonthOrdinal.SECOND -> when (language) {
                "de" -> "2."
                "ka" -> "მე-2"
                "zh" -> "第2个"
                "fr" -> "2e"
                "ru" -> "2-й"
                else -> "2nd"
            }
            MonthOrdinal.THIRD -> when (language) {
                "de" -> "3."
                "ka" -> "მე-3"
                "zh" -> "第3个"
                "fr" -> "3e"
                "ru" -> "3-й"
                else -> "3rd"
            }
            MonthOrdinal.FOURTH -> when (language) {
                "de" -> "4."
                "ka" -> "მე-4"
                "zh" -> "第4个"
                "fr" -> "4e"
                "ru" -> "4-й"
                else -> "4th"
            }
            MonthOrdinal.FIFTH -> when (language) {
                "de" -> "5."
                "ka" -> "მე-5"
                "zh" -> "第5个"
                "fr" -> "5e"
                "ru" -> "5-й"
                else -> "5th"
            }
            MonthOrdinal.LAST -> tr(language, "Letzter", "ბოლო", "最后", "Last", "Dernier")
        }
    }

    fun formatWeekdayShort(isoWeekday: Int, language: String): String {
        return when (isoWeekday) {
            1 -> tr(language, "Mo", "ორშ", "周一", "Mon", "Lun")
            2 -> tr(language, "Di", "სამ", "周二", "Tue", "Mar")
            3 -> tr(language, "Mi", "ოთხ", "周三", "Wed", "Mer")
            4 -> tr(language, "Do", "ხუთ", "周四", "Thu", "Jeu")
            5 -> tr(language, "Fr", "პარ", "周五", "Fri", "Ven")
            6 -> tr(language, "Sa", "შაბ", "周六", "Sat", "Sam")
            else -> tr(language, "So", "კვი", "周日", "Sun", "Dim")
        }
    }

    fun formatMonthWeekdayRule(rule: MonthWeekdayRule, language: String): String {
        val ord = formatMonthOrdinalShort(rule.ordinal, language)
        val day = formatWeekdayShort(rule.isoWeekday, language)
        return when (language) {
            "zh" -> "$ord$day"
            else -> "$ord $day"
        }
    }

    fun formatIntervalUnitLabel(unit: IntervalUnit, amount: Int, language: String, short: Boolean = false): String {
        if (short) {
            return when (unit) {
                IntervalUnit.DAY -> tr(language, "T.", "დღ.", "天", "d", "j")
                IntervalUnit.WEEK -> tr(language, "W.", "კვ.", "周", "wk", "sem")
                IntervalUnit.MONTH -> tr(language, "Mon.", "თვ.", "月", "mo", "m")
                IntervalUnit.YEAR -> tr(language, "J.", "წ.", "年", "yr", "a")
            }
        }
        return when (unit) {
            IntervalUnit.DAY -> when (language) {
                "de" -> if (amount == 1) "Tag" else "Tage"
                "ka" -> "დღე"
                "zh" -> "天"
                "fr" -> if (amount == 1) "jour" else "jours"
                "ru" -> com.example.ruPlural(amount, "день", "дня", "дней")
                else -> if (amount == 1) "day" else "days"
            }
            IntervalUnit.WEEK -> when (language) {
                "de" -> if (amount == 1) "Woche" else "Wochen"
                "ka" -> "კვირა"
                "zh" -> "周"
                "fr" -> if (amount == 1) "semaine" else "semaines"
                "ru" -> com.example.ruPlural(amount, "неделя", "недели", "недель")
                else -> if (amount == 1) "week" else "weeks"
            }
            IntervalUnit.MONTH -> when (language) {
                "de" -> if (amount == 1) "Monat" else "Monate"
                "ka" -> "თვე"
                "zh" -> "个月"
                "fr" -> "mois"
                "ru" -> com.example.ruPlural(amount, "месяц", "месяца", "месяцев")
                else -> if (amount == 1) "month" else "months"
            }
            IntervalUnit.YEAR -> when (language) {
                "de" -> if (amount == 1) "Jahr" else "Jahre"
                "ka" -> "წელი"
                "zh" -> "年"
                "fr" -> if (amount == 1) "an" else "ans"
                "ru" -> com.example.ruPlural(amount, "год", "года", "лет")
                else -> if (amount == 1) "year" else "years"
            }
        }
    }

    fun formatIntervalSummary(spec: IntervalSpec, language: String, short: Boolean = false): String {
        return when (spec) {
            is IntervalSpec.ActiveRest -> {
                if (short) {
                    "${spec.activeDays}/${spec.restDays} " + tr(language, "Zyklus", "ციკლი", "循环", "cycle", "cycle")
                } else {
                    when (language) {
                        "de" -> "${spec.activeDays} aktiv · ${spec.restDays} Pause"
                        "ka" -> "${spec.activeDays} აქტ. · ${spec.restDays} დასვ."
                        "zh" -> "连续${spec.activeDays}天 · 休息${spec.restDays}天"
                        "fr" -> "${spec.activeDays} actif · ${spec.restDays} repos"
                        "ru" -> "${spec.activeDays} акт. · ${spec.restDays} отдых"
                        else -> "${spec.activeDays} active · ${spec.restDays} rest"
                    }
                }
            }
            is IntervalSpec.Every -> {
                val unitLabel = formatIntervalUnitLabel(spec.unit, spec.amount, language, short)
                val baseSummary = when (language) {
                    "de" -> "Alle ${spec.amount} $unitLabel"
                    "ka" -> "ყოველ ${spec.amount} $unitLabel"
                    "zh" -> "每 ${spec.amount} $unitLabel"
                    "fr" -> if (short) "Tous les ${spec.amount}$unitLabel" else "Tous les ${spec.amount} $unitLabel"
                    "ru" -> if (short) {
                        val ruShort = when (spec.unit) {
                            IntervalUnit.DAY -> "д"
                            IntervalUnit.WEEK -> "нед"
                            IntervalUnit.MONTH -> "мес"
                            IntervalUnit.YEAR -> "г"
                        }
                        "Раз в ${spec.amount}$ruShort"
                    } else {
                        val ruAcc = when (spec.unit) {
                            IntervalUnit.DAY -> com.example.ruPlural(spec.amount, "день", "дня", "дней")
                            IntervalUnit.WEEK -> com.example.ruPlural(spec.amount, "неделю", "недели", "недель")
                            IntervalUnit.MONTH -> com.example.ruPlural(spec.amount, "месяц", "месяца", "месяцев")
                            IntervalUnit.YEAR -> com.example.ruPlural(spec.amount, "год", "года", "лет")
                        }
                        if (spec.amount == 1) {
                            when (spec.unit) {
                                IntervalUnit.DAY -> "Каждый день"
                                IntervalUnit.WEEK -> "Каждую неделю"
                                IntervalUnit.MONTH -> "Каждый месяц"
                                IntervalUnit.YEAR -> "Каждый год"
                            }
                        } else {
                            "Каждые ${spec.amount} $ruAcc"
                        }
                    }
                    else -> if (short) "Every ${spec.amount}$unitLabel" else "Every ${spec.amount} $unitLabel"
                }
                if (short) return baseSummary
                return when {
                    spec.unit == IntervalUnit.WEEK && spec.weekdays.isNotEmpty() -> {
                        val daysStr = spec.weekdays.sorted().joinToString(", ") { formatWeekdayShort(it, language) }
                        "$baseSummary ($daysStr)"
                    }
                    spec.unit == IntervalUnit.MONTH && spec.monthSpec != null && spec.monthSpec.hasAnySelection -> {
                        val sub = formatMonthSpecCompact(spec.monthSpec, language)
                        "$baseSummary ($sub)"
                    }
                    else -> baseSummary
                }
            }
        }
    }

    fun formatMonthSpecCompact(spec: MonthSpecificSpec, language: String): String {
        val parts = mutableListOf<String>()
        spec.calendarDays.sorted().forEach { d ->
            parts.add(if (d == 32) tr(language, "Letzter", "ბოლო", "末日", "Last", "Dernier") else d.toString())
        }
        spec.weekdayRules.forEach { parts.add(formatMonthWeekdayRule(it, language)) }
        return if (parts.size <= 3) parts.joinToString(", ") else "${parts.take(2).joinToString(", ")} +${parts.size - 2}"
    }

    fun formatMonthSpecificSummary(spec: MonthSpecificSpec, language: String): String {
        val detail = formatMonthSpecCompact(spec, language)
            .ifBlank { tr(language, "Monatstage", "თვის დღეები", "每月日期", "Month Days", "Jours du mois") }
        return if (spec.intervalMonths > 1) {
            when (language) {
                "de" -> "Alle ${spec.intervalMonths} Mon. ($detail)"
                "ka" -> "ყოველ ${spec.intervalMonths} თვეში ($detail)"
                "zh" -> "每 ${spec.intervalMonths} 个月 ($detail)"
                "fr" -> "Tous les ${spec.intervalMonths} mois ($detail)"
                "ru" -> "Каждые ${spec.intervalMonths} мес. ($detail)"
                else -> "Every ${spec.intervalMonths} mo. ($detail)"
            }
        } else {
            detail
        }
    }

    fun formatFrequencyLabel(habit: Habit, language: String): String {
        return when (habit.frequency) {
            "DAILY", "EVERYDAY" -> tr(language, "Täglich", "ყოველდღე", "每日", "Daily", "Quotidien")
            "SPECIFIC", "SPECIFIC_DAYS" -> {
                val raw = HabitSchedulePackageCHelper.stripCarryOver(habit.specificDays)
                when {
                    raw.startsWith("month:") -> {
                        val spec = parseMonthSpecificSpec(raw)
                        val detail = when {
                            spec.weekdayRules.isNotEmpty() && spec.calendarDays.isEmpty() -> {
                                spec.weekdayRules.take(2).joinToString(", ") { formatMonthWeekdayRule(it, language) } +
                                    if (spec.weekdayRules.size > 2) " +${spec.weekdayRules.size - 2}" else ""
                            }
                            spec.weekdayRules.isNotEmpty() && spec.calendarDays.isNotEmpty() -> {
                                formatMonthSpecCompact(spec, language)
                            }
                            else -> tr(language, "Monatstage", "თვის დღეები", "每月日期", "Month Days", "Jours du mois")
                        }
                        if (spec.intervalMonths > 1) {
                            when (language) {
                                "de" -> "Alle ${spec.intervalMonths} Mon. ($detail)"
                                "ka" -> "ყოველ ${spec.intervalMonths} თვეში ($detail)"
                                "zh" -> "每 ${spec.intervalMonths} 个月 ($detail)"
                                "fr" -> "Tous les ${spec.intervalMonths} mois ($detail)"
                                "ru" -> "Каждые ${spec.intervalMonths} мес. ($detail)"
                                else -> "Every ${spec.intervalMonths} mo. ($detail)"
                            }
                        } else detail
                    }
                    raw.startsWith("year:") -> {
                        val spec = HabitSchedulePackageBHelper.parseYearSpecificSpec(raw)
                        if (spec.relativeRules.isNotEmpty() && spec.fixedDates.isEmpty()) {
                            spec.relativeRules.take(2).joinToString(", ") { HabitSchedulePackageBHelper.formatYearRelativeRule(it, language) } +
                                if (spec.relativeRules.size > 2) " +${spec.relativeRules.size - 2}" else ""
                        } else {
                            tr(language, "Jahrestage", "წლის დღეები", "每年日期", "Year Dates", "Dates annuelles")
                        }
                    }
                    else -> {
                        val weekSpec = HabitSchedulePackageBHelper.parseWeekSpecificSpec(raw)
                        if (weekSpec.intervalWeeks > 1) {
                            HabitSchedulePackageBHelper.formatWeekSpecificSummary(weekSpec, language)
                        } else {
                            tr(language, "Wochentage", "კვირის დღეები", "周几", "Weekdays", "Jours de semaine")
                        }
                    }
                }
            }
            "TIMES_WEEKLY", "TIMES_MONTHLY", "TIMES_YEARLY" -> {
                val spec = HabitSchedulePackageBHelper.parsePeriodicSpec(habit.specificDays)
                if (spec.periodMultiplier > 1) {
                    HabitSchedulePackageBHelper.formatPeriodicSummary(habit.frequency, spec, language)
                } else {
                    when (habit.frequency) {
                        "TIMES_WEEKLY" -> tr(language, "Wöchentlich", "კვირაში", "每周", "Weekly", "Hebdomadaire")
                        "TIMES_MONTHLY" -> tr(language, "Monatlich", "თვეში", "每月", "Monthly", "Mensuel")
                        else -> tr(language, "Jährlich", "წლიური", "每年", "Yearly", "Annuel")
                    }
                }
            }
            HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                val spec = HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                HabitSchedulePackageCHelper.formatCustomPeriodicSummary(spec, language)
            }
            "INTERVAL" -> formatIntervalSummary(parseIntervalSpec(habit.specificDays), language, short = false)
            else -> habit.frequency
        }
    }
}
