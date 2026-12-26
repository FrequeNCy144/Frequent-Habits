package com.example.data.obsidian

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/**
 * Formats dates using Obsidian / Moment.js tokens as well as standard Java pattern tokens.
 * Supports:
 * - YYYY / yyyy (4-digit year)
 * - YY / yy (2-digit year)
 * - MMMM (full month name, e.g. "November")
 * - MMM (short month name, e.g. "Nov")
 * - MM (2-digit month, e.g. "11")
 * - M (1-digit month, e.g. "11" or "5")
 * - dddd (full weekday name, e.g. "Wednesday", "Mittwoch")
 * - ddd (short weekday name, e.g. "Wed", "Mi")
 * - Do (day of month with ordinal suffix, e.g. "11th" in en, "11." in de)
 * - DD / dd (2-digit day of month, e.g. "11")
 * - D / d (1-digit day of month, e.g. "11" or "5")
 * - EEEE / EEE (Java weekday tokens)
 * - [literal text] (escaped text in brackets)
 */
object ObsidianDateFormatter {

    fun format(pattern: String, date: LocalDate, locale: Locale = Locale.getDefault()): String {
        val trimmed = pattern.trim()
        if (trimmed.isEmpty()) {
            return date.toString()
        }

        val sb = StringBuilder()
        var i = 0
        val len = trimmed.length

        while (i < len) {
            val c = trimmed[i]

            // Check for bracketed literal [text]
            if (c == '[') {
                val closeIdx = trimmed.indexOf(']', i + 1)
                if (closeIdx != -1) {
                    sb.append(trimmed.substring(i + 1, closeIdx))
                    i = closeIdx + 1
                    continue
                }
            }

            // Match longest token first
            when {
                trimmed.startsWith("YYYY", i) || trimmed.startsWith("yyyy", i) -> {
                    sb.append(String.format(locale, "%04d", date.year))
                    i += 4
                }
                trimmed.startsWith("YY", i) || trimmed.startsWith("yy", i) -> {
                    sb.append(String.format(locale, "%02d", date.year % 100))
                    i += 2
                }
                trimmed.startsWith("MMMM", i) -> {
                    sb.append(date.month.getDisplayName(TextStyle.FULL, locale))
                    i += 4
                }
                trimmed.startsWith("MMM", i) -> {
                    sb.append(date.month.getDisplayName(TextStyle.SHORT, locale))
                    i += 3
                }
                trimmed.startsWith("MM", i) -> {
                    sb.append(String.format(locale, "%02d", date.monthValue))
                    i += 2
                }
                trimmed.startsWith("M", i) && (i + 1 == len || !trimmed[i + 1].isLetter()) -> {
                    sb.append(date.monthValue.toString())
                    i += 1
                }
                trimmed.startsWith("dddd", i) -> {
                    sb.append(date.dayOfWeek.getDisplayName(TextStyle.FULL, locale))
                    i += 4
                }
                trimmed.startsWith("ddd", i) -> {
                    sb.append(date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale))
                    i += 3
                }
                trimmed.startsWith("Do", i) -> {
                    sb.append(formatOrdinalDay(date.dayOfMonth, locale))
                    i += 2
                }
                trimmed.startsWith("DD", i) || trimmed.startsWith("dd", i) -> {
                    sb.append(String.format(locale, "%02d", date.dayOfMonth))
                    i += 2
                }
                (trimmed.startsWith("D", i) || trimmed.startsWith("d", i)) && (i + 1 == len || !trimmed[i + 1].isLetter()) -> {
                    sb.append(date.dayOfMonth.toString())
                    i += 1
                }
                trimmed.startsWith("EEEE", i) -> {
                    sb.append(date.dayOfWeek.getDisplayName(TextStyle.FULL, locale))
                    i += 4
                }
                trimmed.startsWith("EEE", i) -> {
                    sb.append(date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale))
                    i += 3
                }
                trimmed.startsWith("E", i) && (i + 1 == len || !trimmed[i + 1].isLetter()) -> {
                    sb.append(date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale))
                    i += 1
                }
                else -> {
                    sb.append(c)
                    i++
                }
            }
        }

        return sb.toString()
    }

    private fun formatOrdinalDay(day: Int, locale: Locale): String {
        return when (locale.language) {
            "de" -> "$day."
            "en" -> {
                val suffix = when {
                    day in 11..13 -> "th"
                    day % 10 == 1 -> "st"
                    day % 10 == 2 -> "nd"
                    day % 10 == 3 -> "rd"
                    else -> "th"
                }
                "$day$suffix"
            }
            "fr" -> if (day == 1) "1er" else "$day"
            "zh" -> "${day}日"
            "ka" -> "$day"
            "ru" -> "$day-е"
            else -> "$day."
        }
    }
}
