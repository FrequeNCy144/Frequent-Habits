package com.example.data

import com.example.tr
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

data class WeekSpecificSpec(
    val intervalWeeks: Int = 1,
    val days: Set<Int> = emptySet()
)

data class PeriodicSpec(
    val targetCount: Int,
    val periodMultiplier: Int = 1,
    val isCalendar: Boolean = false
)

data class PeriodicWindow(
    val windowStart: LocalDate,
    val windowEnd: LocalDate,
    val periodEnd: LocalDate
)

data class YearRelativeRule(
    val month: Int,
    val ordinal: MonthOrdinal,
    val isoWeekday: Int
) {
    fun toToken(): String = "r:$month:${ordinal.token}:$isoWeekday"

    fun matches(date: LocalDate): Boolean {
        if (date.monthValue != month) return false
        return MonthWeekdayRule(ordinal, isoWeekday).matches(date)
    }

    companion object {
        fun parseToken(raw: String): YearRelativeRule? {
            val trimmed = raw.trim()
            if (!trimmed.startsWith("r:")) return null
            val parts = trimmed.split(":")
            if (parts.size != 4) return null
            val month = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
            val ordinal = MonthOrdinal.fromToken(parts[2]) ?: return null
            val weekday = parts[3].toIntOrNull()?.takeIf { it in 1..7 } ?: return null
            return YearRelativeRule(month, ordinal, weekday)
        }
    }
}

data class YearSpecificSpec(
    val fixedDates: Set<String> = emptySet(),
    val relativeRules: List<YearRelativeRule> = emptyList()
) {
    val isRelativeOnly: Boolean
        get() = relativeRules.isNotEmpty() && fixedDates.isEmpty()

    fun matches(date: LocalDate): Boolean {
        val month = date.monthValue
        val day = date.dayOfMonth
        val isLeap = date.isLeapYear
        val currentMonthDayStr = String.format(java.util.Locale.US, "%02d-%02d", month, day)

        if (fixedDates.any { t ->
            if (t == currentMonthDayStr) true
            else if (t == "02-29" && !isLeap && month == 2 && day == 28) true
            else false
        }) {
            return true
        }

        return relativeRules.any { it.matches(date) }
    }
}

object HabitSchedulePackageBHelper {

    fun parseWeekSpecificSpec(raw: String?): WeekSpecificSpec {
        val clean = HabitSchedulePackageCHelper.stripCarryOver(raw)
        if (clean.isBlank()) return WeekSpecificSpec(1, setOf(1, 2, 3, 4, 5))

        return if (clean.startsWith("week:")) {
            val body = clean.removePrefix("week:")
            val parts = body.split(":")
            if (parts.size >= 2) {
                val interval = (parts[0].toIntOrNull() ?: 1).coerceIn(1, 12)
                val days = parts[1].split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.toSet()
                WeekSpecificSpec(interval, if (days.isEmpty()) setOf(1, 2, 3, 4, 5) else days)
            } else {
                val days = parts[0].split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.toSet()
                WeekSpecificSpec(1, if (days.isEmpty()) setOf(1, 2, 3, 4, 5) else days)
            }
        } else {
            val days = clean.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..7 }.toSet()
            WeekSpecificSpec(1, if (days.isEmpty()) setOf(1, 2, 3, 4, 5) else days)
        }
    }

    fun serializeWeekSpecificSpec(spec: WeekSpecificSpec): String {
        val validDays = spec.days.filter { it in 1..7 }.sorted()
        val daysStr = if (validDays.isEmpty()) "1,2,3,4,5" else validDays.joinToString(",")
        val clampedInterval = spec.intervalWeeks.coerceIn(1, 12)
        return if (clampedInterval <= 1) {
            daysStr
        } else {
            "week:$clampedInterval:$daysStr"
        }
    }

    fun matchesWeekSpecific(
        startLocalDate: LocalDate,
        date: LocalDate,
        spec: WeekSpecificSpec
    ): Boolean {
        if (date.isBefore(startLocalDate)) return false
        val interval = spec.intervalWeeks.coerceIn(1, 12)
        if (interval > 1) {
            val startMonday = startLocalDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val currentMonday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val weeksDiff = ChronoUnit.WEEKS.between(startMonday, currentMonday)
            if (weeksDiff < 0 || (weeksDiff % interval.toLong() != 0L)) {
                return false
            }
        }
        return spec.days.contains(date.dayOfWeek.value)
    }

    fun parsePeriodicSpec(raw: String?, defaultTarget: Int = 3): PeriodicSpec {
        val clean = HabitSchedulePackageCHelper.stripCarryOver(raw)
        if (clean.isBlank()) return PeriodicSpec(targetCount = defaultTarget, periodMultiplier = 1, isCalendar = false)
        val parts = clean.split(":")
        val isCalendar = clean.contains(":calendar")
        val targetCount = (parts.getOrNull(0)?.toIntOrNull() ?: defaultTarget).coerceAtLeast(1)

        val multiplier = if (parts.size >= 3) {
            (parts.getOrNull(1)?.toIntOrNull() ?: 1).coerceIn(1, 12)
        } else if (parts.size == 2 && parts[1] != "calendar" && parts[1] != "rolling") {
            (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12)
        } else {
            1
        }

        return PeriodicSpec(
            targetCount = targetCount,
            periodMultiplier = multiplier,
            isCalendar = isCalendar
        )
    }

    fun serializePeriodicSpec(targetCount: Int, periodMultiplier: Int, isCalendar: Boolean): String {
        val mode = if (isCalendar) "calendar" else "rolling"
        val mult = periodMultiplier.coerceIn(1, 12)
        val clampedTarget = targetCount.coerceAtLeast(1)
        return if (mult > 1) {
            "$clampedTarget:$mult:$mode"
        } else {
            "$clampedTarget:$mode"
        }
    }

    fun calculatePeriodicWindow(
        frequency: String,
        periodMultiplier: Int,
        curDate: LocalDate,
        habitStartDate: LocalDate,
        isCalendar: Boolean,
        todayDate: LocalDate
    ): PeriodicWindow {
        val mult = periodMultiplier.coerceIn(1, 12).toLong()
        if (!isCalendar) {
            val days = when (frequency) {
                "TIMES_WEEKLY" -> 7L * mult - 1L
                "TIMES_MONTHLY" -> 30L * mult - 1L
                else -> 365L * mult - 1L
            }
            val startOfWindow = curDate.minusDays(days)
            val effStart = if (startOfWindow.isBefore(habitStartDate)) habitStartDate else startOfWindow
            return PeriodicWindow(windowStart = effStart, windowEnd = curDate, periodEnd = curDate)
        }

        val (pStart, pEnd) = when (frequency) {
            "TIMES_WEEKLY" -> {
                val startMonday = habitStartDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val curMonday = curDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val w = ChronoUnit.WEEKS.between(startMonday, curMonday)
                val b = if (w >= 0) w / mult else 0
                val bStart = startMonday.plusWeeks(b * mult)
                bStart to bStart.plusWeeks(mult).minusDays(1)
            }
            "TIMES_MONTHLY" -> {
                val startMonth = habitStartDate.withDayOfMonth(1)
                val curMonth = curDate.withDayOfMonth(1)
                val m = ChronoUnit.MONTHS.between(startMonth, curMonth)
                val b = if (m >= 0) m / mult else 0
                val bStart = startMonth.plusMonths(b * mult)
                bStart to bStart.plusMonths(mult).minusDays(1)
            }
            else -> {
                val y = (curDate.year - habitStartDate.year).toLong()
                val b = if (y >= 0) y / mult else 0
                val bStart = LocalDate.of((habitStartDate.year + b * mult).toInt(), 1, 1)
                bStart to bStart.plusYears(mult).minusDays(1)
            }
        }
        val effStart = if (pStart.isBefore(habitStartDate)) habitStartDate else pStart
        val effEnd = if (pEnd.isAfter(todayDate)) todayDate else pEnd
        return PeriodicWindow(windowStart = effStart, windowEnd = effEnd, periodEnd = pEnd)
    }

    fun parseYearSpecificSpec(raw: String?): YearSpecificSpec {
        val body = HabitSchedulePackageCHelper.stripCarryOver(raw).removePrefix("year:")
        if (body.isBlank()) return YearSpecificSpec()
        val fixed = linkedSetOf<String>()
        val relative = mutableListOf<YearRelativeRule>()
        val seenTokens = hashSetOf<String>()
        for (token in body.split(",")) {
            val t = token.trim()
            if (t.isEmpty()) continue
            if (t.startsWith("r:")) {
                val rule = YearRelativeRule.parseToken(t)
                if (rule != null && seenTokens.add(rule.toToken())) {
                    relative.add(rule)
                }
            } else {
                fixed.add(t)
            }
        }
        return YearSpecificSpec(
            fixedDates = fixed,
            relativeRules = relative.sortedWith(
                compareBy<YearRelativeRule> { it.month }
                    .thenBy { if (it.ordinal == MonthOrdinal.LAST) 99 else it.ordinal.nthValue }
                    .thenBy { it.isoWeekday }
            )
        )
    }

    fun serializeYearSpecificSpec(
        fixedDates: Set<String>,
        relativeRules: List<YearRelativeRule>
    ): String {
        val tokens = mutableListOf<String>()
        fixedDates.filter { it.isNotBlank() }.sorted().forEach { tokens.add(it) }
        relativeRules
            .distinctBy { it.toToken() }
            .sortedWith(
                compareBy<YearRelativeRule> { it.month }
                    .thenBy { if (it.ordinal == MonthOrdinal.LAST) 99 else it.ordinal.nthValue }
                    .thenBy { it.isoWeekday }
            )
            .forEach { tokens.add(it.toToken()) }
        return if (tokens.isEmpty()) "year:01-01" else "year:" + tokens.joinToString(",")
    }

    fun formatMonthNameShort(month: Int, language: String): String {
        return when (month) {
            1 -> tr(language, "Jan", "იან", "1月", "Jan", "Jan")
            2 -> tr(language, "Feb", "თებ", "2月", "Feb", "Fév")
            3 -> tr(language, "Mär", "მარ", "3月", "Mar", "Mar")
            4 -> tr(language, "Apr", "აპრ", "4月", "Apr", "Avr")
            5 -> tr(language, "Mai", "მაი", "5月", "May", "Mai")
            6 -> tr(language, "Jun", "ივნ", "6月", "Jun", "Juin")
            7 -> tr(language, "Jul", "ივლ", "7月", "Jul", "Juil")
            8 -> tr(language, "Aug", "აგვ", "8月", "Aug", "Août")
            9 -> tr(language, "Sep", "სექ", "9月", "Sep", "Sep")
            10 -> tr(language, "Okt", "ოქტ", "10月", "Oct", "Oct")
            11 -> tr(language, "Nov", "ნოე", "11月", "Nov", "Nov")
            12 -> tr(language, "Dez", "დეკ", "12月", "Dec", "Déc")
            else -> "$month"
        }
    }

    fun formatYearRelativeRule(rule: YearRelativeRule, language: String): String {
        val ord = HabitSchedulePatternHelper.formatMonthOrdinalShort(rule.ordinal, language)
        val day = HabitSchedulePatternHelper.formatWeekdayShort(rule.isoWeekday, language)
        val mName = formatMonthNameShort(rule.month, language)

        return when (language) {
            "de" -> "$ord $day im $mName"
            "ka" -> "$ord $day $mName-ში"
            "zh" -> "${rule.month}月$ord$day"
            "fr" -> "$ord $day en $mName"
            "ru" -> {
                val ruMonth = when (rule.month) {
                    1 -> "января"
                    2 -> "февраля"
                    3 -> "марта"
                    4 -> "апреля"
                    5 -> "мая"
                    6 -> "июня"
                    7 -> "июля"
                    8 -> "августа"
                    9 -> "сентября"
                    10 -> "октября"
                    11 -> "ноября"
                    12 -> "декабря"
                    else -> mName
                }
                "$ord $day $ruMonth"
            }
            else -> "$ord $day in $mName"
        }
    }

    fun formatWeekSpecificSummary(spec: WeekSpecificSpec, language: String): String {
        val daysStr = spec.days.sorted().joinToString(", ") { HabitSchedulePatternHelper.formatWeekdayShort(it, language) }
        val interval = spec.intervalWeeks
        return when (language) {
            "de" -> "Alle $interval Wochen ($daysStr)"
            "ka" -> "ყოველ $interval კვირაში ($daysStr)"
            "zh" -> "每 $interval 周（$daysStr）"
            "fr" -> "Toutes les $interval semaines ($daysStr)"
            "ru" -> "Каждые $interval ${com.example.ruPlural(interval, "неделю", "недели", "недель")} ($daysStr)"
            else -> "Every $interval weeks ($daysStr)"
        }
    }

    fun formatPeriodicSummary(frequency: String, spec: PeriodicSpec, language: String): String {
        val count = spec.targetCount
        val mult = spec.periodMultiplier
        return when (frequency) {
            "TIMES_WEEKLY" -> when (language) {
                "de" -> "$count× alle $mult Wochen"
                "ka" -> "$count× ყოველ $mult კვირაში"
                "zh" -> "每 $mult 周 $count 次"
                "fr" -> "$count× toutes les $mult semaines"
                "ru" -> "$count× каждые $mult ${com.example.ruPlural(mult, "неделю", "недели", "недель")}"
                else -> "$count× every $mult weeks"
            }
            "TIMES_MONTHLY" -> when (language) {
                "de" -> if (mult == 3) "$count× / Quartal (3 Mon.)" else "$count× alle $mult Monate"
                "ka" -> "$count× ყოველ $mult თვეში"
                "zh" -> if (mult == 3) "每季度 $count 次" else "每 $mult 个月 $count 次"
                "fr" -> if (mult == 3) "$count× / trimestre (3 mois)" else "$count× tous les $mult mois"
                "ru" -> if (mult == 3) "$count× в квартал (3 мес.)" else "$count× каждые $mult ${com.example.ruPlural(mult, "месяц", "месяца", "месяцев")}"
                else -> if (mult == 3) "$count× / quarter (3 mo.)" else "$count× every $mult months"
            }
            else -> when (language) {
                "de" -> "$count× alle $mult Jahre"
                "ka" -> "$count× ყოველ $mult წელიწადში"
                "zh" -> "每 $mult 年 $count 次"
                "fr" -> "$count× tous les $mult ans"
                "ru" -> "$count× каждые $mult ${com.example.ruPlural(mult, "год", "года", "лет")}"
                else -> "$count× every $mult years"
            }
        }
    }
}
