package com.example.data.obsidian

import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.isHabitActiveOnDate
import com.example.data.isLogCompleted
import com.example.tr
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object ObsidianMarkdownFormatter {

    private const val SECTION_HEADER = "## 🎯 Gewohnheiten"
    private const val COMMENT_START = "<!-- frequent-habits-start -->"
    private const val COMMENT_END = "<!-- frequent-habits-end -->"

    fun formatDayMarkdown(
        date: LocalDate,
        habits: List<Habit>,
        logs: List<HabitLog>,
        lang: String = "de"
    ): String {
        val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val logsMap = logs.associateBy { it.habitId }

        val activeHabits = habits.filter { habit ->
            !habit.isArchived && isHabitActiveOnDate(habit, dateStr)
        }

        var completedCount = 0
        val itemsList = StringBuilder()

        activeHabits.forEach { habit ->
            val log = logsMap[habit.id]
            val isPaused = log?.isPaused == true
            val isCompleted = isLogCompleted(habit, log)
            if (isCompleted && !isPaused) {
                completedCount++
            }

            val checkbox = when {
                isPaused -> "- [-]"
                isCompleted -> "- [x]"
                else -> "- [ ]"
            }

            val detailText = when {
                isPaused -> {
                    " (" + tr(lang, "Übersprungen", "გამოტოვებული", "已跳过", "Skipped", "Ignoré") + ")"
                }
                habit.type == "NUMBER" || habit.type == "NUMERICAL" -> {
                    val currentVal = when (log?.value) {
                        null, -1f -> 0f
                        -2f -> habit.targetValue
                        else -> log.value
                    }
                    val formattedCurrent = if (currentVal % 1f == 0f) currentVal.toInt().toString() else String.format(Locale.US, "%.1f", currentVal)
                    val targetVal = habit.targetValue
                    val formattedTarget = if (targetVal % 1f == 0f) targetVal.toInt().toString() else String.format(Locale.US, "%.1f", targetVal)
                    val unitStr = if (habit.unit.isNotBlank()) " ${habit.unit}" else ""
                    val limitPrefix = if (habit.isNegative) tr(lang, "max. ", "მაქს. ", "最多 ", "max. ", "max. ") else ""
                    " ($formattedCurrent / $limitPrefix$formattedTarget$unitStr)"
                }
                habit.isNegative -> {
                    if (isCompleted) {
                        " (" + tr(lang, "Erfolgreich vermieden", "წარმატებით თავიდან აცილებული", "成功避免", "Avoided", "Évité") + ")"
                    } else {
                        " (" + tr(lang, "Nicht vermieden", "ვერ ავიცილე", "未避免", "Not avoided", "Non évité") + ")"
                    }
                }
                else -> ""
            }

            itemsList.append("$checkbox ${habit.name}$detailText\n")
        }

        val total = activeHabits.size
        val percent = if (total > 0) (completedCount * 100 / total) else 0

        val calloutTitle = tr(
            lang,
            "Rückblick: $completedCount von $total Gewohnheiten geschafft ($percent%)",
            "მიმოხილვა: $completedCount / $total შესრულებულია ($percent%)",
            "回顾：完成 $completedCount / $total 个习惯 ($percent%)",
            "Review: $completedCount of $total habits completed ($percent%)",
            "Bilan : $completedCount sur $total habitudes accomplies ($percent%)"
        )

        return buildString {
            appendLine(SECTION_HEADER)
            appendLine(COMMENT_START)
            appendLine("> [!check] $calloutTitle")
            if (activeHabits.isEmpty()) {
                appendLine("> _" + tr(lang, "Keine aktiven Gewohnheiten für diesen Tag.", "ამ დღეს აქტიური ჩვევები არ არის.", "该日无活跃习惯。", "No active habits for this day.", "Aucune habitude active ce jour.") + "_")
            } else {
                append(itemsList.toString())
            }
            append(COMMENT_END)
        }
    }

    fun mergeIntoExistingContent(
        existingContent: String,
        newSection: String,
        date: LocalDate
    ): String {
        val cleanExisting = existingContent.replace("\r\n", "\n")

        // 1. Try finding by comment markers
        val startMarkerIdx = cleanExisting.indexOf(COMMENT_START)
        val endMarkerIdx = cleanExisting.indexOf(COMMENT_END)

        if (startMarkerIdx != -1 && endMarkerIdx != -1 && endMarkerIdx > startMarkerIdx) {
            // Find the preceding header if present
            val beforeMarker = cleanExisting.substring(0, startMarkerIdx)
            val headerIdx = beforeMarker.lastIndexOf("## ")
            val replaceStart = if (headerIdx != -1 && headerIdx >= beforeMarker.length - 80) {
                headerIdx
            } else {
                startMarkerIdx
            }
            val replaceEnd = endMarkerIdx + COMMENT_END.length

            val prefix = cleanExisting.substring(0, replaceStart).trimEnd()
            val suffix = cleanExisting.substring(replaceEnd).trimStart()

            return buildString {
                if (prefix.isNotEmpty()) {
                    append(prefix)
                    append("\n\n")
                }
                append(newSection)
                if (suffix.isNotEmpty()) {
                    append("\n\n")
                    append(suffix)
                }
                append("\n")
            }
        }

        // 2. Try finding by Markdown header
        val headerRegex = Regex("""(?m)^##\s*(?:🎯\s*)?(?:Gewohnheiten|Habits).*$""")
        val headerMatch = headerRegex.find(cleanExisting)
        if (headerMatch != null) {
            val replaceStart = headerMatch.range.first
            val afterHeader = cleanExisting.substring(headerMatch.range.last + 1)
            // Look for next heading of level 1, 2, or 3
            val nextHeadingRegex = Regex("""(?m)^#{1,3}\s+.*$""")
            val nextMatch = nextHeadingRegex.find(afterHeader)

            val prefix = cleanExisting.substring(0, replaceStart).trimEnd()
            val suffix = if (nextMatch != null) {
                afterHeader.substring(nextMatch.range.first).trimStart()
            } else {
                ""
            }

            return buildString {
                if (prefix.isNotEmpty()) {
                    append(prefix)
                    append("\n\n")
                }
                append(newSection)
                if (suffix.isNotEmpty()) {
                    append("\n\n")
                    append(suffix)
                }
                append("\n")
            }
        }

        // 3. Fallback: Append or create new note
        if (cleanExisting.isBlank()) {
            val dateTitle = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            return "# $dateTitle\n\n$newSection\n"
        }

        return cleanExisting.trimEnd() + "\n\n" + newSection + "\n"
    }
}
