package com.example.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.WeekFields

data class HabitScheduleException(
    val type: String, // "SWAP" or "BONUS"
    val activeDate: String,
    val replacedDate: String? = null
)

object HabitScheduleExceptionHelper {
    const val TYPE_SWAP = "SWAP"
    const val TYPE_BONUS = "BONUS"

    fun parseExceptions(raw: String?): List<HabitScheduleException> {
        if (raw.isNullOrBlank()) return emptyList()
        val result = ArrayList<HabitScheduleException>()
        for (token in raw.split(";")) {
            val trimmed = token.trim()
            if (trimmed.isEmpty()) continue
            when {
                trimmed.startsWith("$TYPE_SWAP:") -> {
                    val body = trimmed.removePrefix("$TYPE_SWAP:")
                    val parts = body.split(">")
                    if (parts.size == 2) {
                        val active = parts[0].trim()
                        val replaced = parts[1].trim()
                        if (active.length == 10 && replaced.length == 10 && active != replaced) {
                            result.add(HabitScheduleException(TYPE_SWAP, active, replaced))
                        }
                    }
                }
                trimmed.startsWith("$TYPE_BONUS:") -> {
                    val active = trimmed.removePrefix("$TYPE_BONUS:").trim()
                    if (active.length == 10) {
                        result.add(HabitScheduleException(TYPE_BONUS, active, null))
                    }
                }
            }
        }
        return result
    }

    fun parseExceptions(habit: Habit): List<HabitScheduleException> =
        parseExceptions(habit.scheduleExceptions)

    fun serializeExceptions(exceptions: List<HabitScheduleException>): String {
        if (exceptions.isEmpty()) return ""
        return exceptions.joinToString(";") { ex ->
            if (ex.type == TYPE_SWAP && !ex.replacedDate.isNullOrBlank()) {
                "$TYPE_SWAP:${ex.activeDate}>${ex.replacedDate}"
            } else {
                "$TYPE_BONUS:${ex.activeDate}"
            }
        }
    }

    fun isSwappedInOnDate(habit: Habit, dateStr: String): Boolean {
        val raw = habit.scheduleExceptions
        if (raw.isBlank() || !raw.contains("$TYPE_SWAP:$dateStr>")) return false
        return parseExceptions(raw).any { it.type == TYPE_SWAP && it.activeDate == dateStr }
    }

    fun isSwappedOutOnDate(habit: Habit, dateStr: String): Boolean {
        val raw = habit.scheduleExceptions
        if (raw.isBlank() || !raw.contains(">$dateStr")) return false
        return parseExceptions(raw).any { it.type == TYPE_SWAP && it.replacedDate == dateStr }
    }

    fun getSwapReplacedDate(habit: Habit, activeDate: String): String? {
        val raw = habit.scheduleExceptions
        if (raw.isBlank() || !raw.contains("$TYPE_SWAP:$activeDate>")) return null
        return parseExceptions(raw)
            .firstOrNull { it.type == TYPE_SWAP && it.activeDate == activeDate }
            ?.replacedDate
    }

    fun getSwappedTargetForReplacedDate(habit: Habit, replacedDate: String): String? {
        val raw = habit.scheduleExceptions
        if (raw.isBlank() || !raw.contains(">$replacedDate")) return null
        return parseExceptions(raw)
            .firstOrNull { it.type == TYPE_SWAP && it.replacedDate == replacedDate }
            ?.activeDate
    }

    fun isBonusOnDate(habit: Habit, dateStr: String): Boolean {
        val raw = habit.scheduleExceptions
        if (raw.isBlank() || !raw.contains("$TYPE_BONUS:$dateStr")) return false
        return parseExceptions(raw).any { it.type == TYPE_BONUS && it.activeDate == dateStr }
    }

    fun hasAnyExceptionOnDate(habit: Habit, dateStr: String): Boolean {
        if (habit.scheduleExceptions.isBlank()) return false
        return parseExceptions(habit.scheduleExceptions).any {
            it.activeDate == dateStr || it.replacedDate == dateStr
        }
    }

    fun withAddedSwap(habit: Habit, activeDate: String, replacedDate: String): Habit {
        val existing = parseExceptions(habit.scheduleExceptions).toMutableList()
        existing.removeAll {
            it.activeDate == activeDate ||
                it.replacedDate == replacedDate ||
                it.activeDate == replacedDate ||
                it.replacedDate == activeDate
        }
        existing.add(HabitScheduleException(TYPE_SWAP, activeDate, replacedDate))
        return habit.copy(
            scheduleExceptions = serializeExceptions(existing.sortedBy { it.activeDate }),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun withAddedBonus(habit: Habit, activeDate: String): Habit {
        val existing = parseExceptions(habit.scheduleExceptions).toMutableList()
        existing.removeAll { it.activeDate == activeDate || it.replacedDate == activeDate }
        existing.add(HabitScheduleException(TYPE_BONUS, activeDate, null))
        return habit.copy(
            scheduleExceptions = serializeExceptions(existing.sortedBy { it.activeDate }),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun withoutExceptionOnDate(habit: Habit, dateStr: String): Habit {
        val existing = parseExceptions(habit.scheduleExceptions).toMutableList()
        existing.removeAll { it.activeDate == dateStr || it.replacedDate == dateStr }
        return habit.copy(
            scheduleExceptions = serializeExceptions(existing),
            updatedAt = System.currentTimeMillis()
        )
    }

    /**
     * Finds candidate base-scheduled dates around [targetDateStr] that can be swapped onto [targetDateStr].
     * Prioritizes:
     * 1. Remaining days in the same ISO week (>= targetDateStr)
     * 2. Earlier uncompleted days in the same ISO week (< targetDateStr)
     * 3. Upcoming scheduled days in the next 14 days
     */
    fun findCandidateSwapDates(
        habit: Habit,
        targetDateStr: String,
        logs: List<HabitLog>,
        maxResults: Int = 8
    ): List<String> {
        val targetDate = try {
            LocalDate.parse(targetDateStr)
        } catch (_: Exception) {
            return emptyList()
        }
        val validStart = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val startLocalDate = java.time.Instant.ofEpochMilli(validStart)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()

        val completedDates = logs.asSequence()
            .filter { it.habitId == habit.id && isLogCompleted(habit, it) }
            .map { it.date }
            .toHashSet()

        val weekFields = WeekFields.ISO
        val targetWeek = targetDate.get(weekFields.weekOfWeekBasedYear())
        val targetWeekYear = targetDate.get(weekFields.weekBasedYear())

        val sameWeekFuture = mutableListOf<String>()
        val sameWeekPast = mutableListOf<String>()
        val upcomingOtherWeeks = mutableListOf<String>()
        val recentPastOther = mutableListOf<String>()

        for (offset in -6..21) {
            if (offset == 0) continue
            val candDate = targetDate.plusDays(offset.toLong())
            if (candDate.isBefore(startLocalDate)) continue
            val candStr = candDate.toString()
            if (isSwappedOutOnDate(habit, candStr)) continue
            if (isSwappedInOnDate(habit, candStr)) continue
            if (completedDates.contains(candStr)) continue
            if (!isHabitActiveOnBaseSchedule(habit, candStr, logs)) continue

            val sameWeek = candDate.get(weekFields.weekOfWeekBasedYear()) == targetWeek &&
                candDate.get(weekFields.weekBasedYear()) == targetWeekYear
            when {
                sameWeek && offset > 0 -> sameWeekFuture.add(candStr)
                sameWeek && offset < 0 -> sameWeekPast.add(candStr)
                offset > 0 -> upcomingOtherWeeks.add(candStr)
                else -> recentPastOther.add(candStr)
            }
        }

        // Closest past dates first so user picks most recent missed day if catching up
        sameWeekPast.sortDescending()
        recentPastOther.sortDescending()

        val combined = ArrayList<String>(maxResults)
        for (list in listOf(sameWeekFuture, sameWeekPast, upcomingOtherWeeks, recentPastOther)) {
            for (d in list) {
                if (combined.size >= maxResults) break
                combined.add(d)
            }
        }
        if (combined.isEmpty() && habit.frequency == "INTERVAL") {
            val extendedFuture = mutableListOf<String>()
            val extendedPast = mutableListOf<String>()
            for (offset in -45..90) {
                if (offset in -6..21) continue
                val candDate = targetDate.plusDays(offset.toLong())
                if (candDate.isBefore(startLocalDate)) continue
                val candStr = candDate.toString()
                if (isSwappedOutOnDate(habit, candStr)) continue
                if (isSwappedInOnDate(habit, candStr)) continue
                if (completedDates.contains(candStr)) continue
                if (!isHabitActiveOnBaseSchedule(habit, candStr, logs)) continue
                if (offset > 0) extendedFuture.add(candStr) else extendedPast.add(candStr)
            }
            extendedPast.sortDescending()
            for (d in extendedFuture + extendedPast) {
                if (combined.size >= maxResults) break
                combined.add(d)
            }
        }
        return combined
    }

    fun supportsScheduleException(habit: Habit): Boolean {
        if (habit.isArchived || habit.isCompletedGoal) return false
        return habit.frequency == "SPECIFIC" || habit.frequency == "INTERVAL"
    }

    fun formatShortDateWithWeekday(dateStr: String, language: String): String {
        val d = try {
            LocalDate.parse(dateStr)
        } catch (_: Exception) {
            return dateStr
        }
        val dayName = when (d.dayOfWeek) {
            DayOfWeek.MONDAY -> when (language) { "de" -> "Mo"; "fr" -> "Lun"; "ka" -> "ორშ"; "zh" -> "周一"; "ru" -> "Пн"; else -> "Mon" }
            DayOfWeek.TUESDAY -> when (language) { "de" -> "Di"; "fr" -> "Mar"; "ka" -> "სამ"; "zh" -> "周二"; "ru" -> "Вт"; else -> "Tue" }
            DayOfWeek.WEDNESDAY -> when (language) { "de" -> "Mi"; "fr" -> "Mer"; "ka" -> "ოთხ"; "zh" -> "周三"; "ru" -> "Ср"; else -> "Wed" }
            DayOfWeek.THURSDAY -> when (language) { "de" -> "Do"; "fr" -> "Jeu"; "ka" -> "ხუთ"; "zh" -> "周四"; "ru" -> "Чт"; else -> "Thu" }
            DayOfWeek.FRIDAY -> when (language) { "de" -> "Fr"; "fr" -> "Ven"; "ka" -> "პარ"; "zh" -> "周五"; "ru" -> "Пт"; else -> "Fri" }
            DayOfWeek.SATURDAY -> when (language) { "de" -> "Sa"; "fr" -> "Sam"; "ka" -> "შაბ"; "zh" -> "周六"; "ru" -> "Сб"; else -> "Sat" }
            DayOfWeek.SUNDAY -> when (language) { "de" -> "So"; "fr" -> "Dim"; "ka" -> "კვი"; "zh" -> "周日"; "ru" -> "Вс"; else -> "Sun" }
            null -> ""
        }
        val locale = when (language) {
            "de" -> java.util.Locale.GERMAN
            "fr" -> java.util.Locale.FRENCH
            "zh" -> java.util.Locale.CHINESE
            "ru" -> java.util.Locale.forLanguageTag("ru")
            else -> java.util.Locale.ENGLISH
        }
        val formattedDate = d.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.", locale))
        return "$dayName, $formattedDate"
    }
}
