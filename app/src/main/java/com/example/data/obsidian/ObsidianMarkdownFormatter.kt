package com.example.data.obsidian

import com.example.data.EffectiveDateHelper
import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.HabitScheduleExceptionHelper
import com.example.data.PeriodicStreakCalculator
import com.example.data.isHabitActiveOnDate
import com.example.data.isLogCompleted
import com.example.tr
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object ObsidianMarkdownFormatter {

    const val SECTION_HEADER = "## 🎯 Gewohnheiten"
    const val COMMENT_START = "<!-- frequent-habits-start -->"
    const val COMMENT_END = "<!-- frequent-habits-end -->"

    fun formatDayMarkdown(
        date: LocalDate,
        habits: List<Habit>,
        logs: List<HabitLog>,
        options: ObsidianSyncOptions = ObsidianSyncOptions(),
        lang: String = "de",
        todayStr: String = EffectiveDateHelper.todayString()
    ): String {
        return mergeAllIntoExistingContent("", date, habits, logs, options, lang, todayStr)
    }

    fun formatDayFrontmatterMap(
        date: LocalDate,
        habits: List<Habit>,
        logs: List<HabitLog>,
        options: ObsidianSyncOptions,
        todayStr: String = EffectiveDateHelper.todayString()
    ): Map<String, Any> {
        val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dayLogsMap = logs.filter { it.date == dateStr }.associateBy { it.habitId }

        val syncHabits = if (options.selectedHabitIds.isEmpty()) {
            habits.filter { !it.isArchived }
        } else {
            habits.filter { !it.isArchived && it.id in options.selectedHabitIds }
        }

        val activeHabits = syncHabits.filter {
            isHabitActiveOnDate(it, dateStr, logs) || HabitScheduleExceptionHelper.isBonusOnDate(it, dateStr)
        }

        var completedCount = 0
        var nonPausedActiveCount = 0

        activeHabits.forEach { habit ->
            val log = dayLogsMap[habit.id]
            val isPaused = log?.isPaused == true
            if (!isPaused) {
                nonPausedActiveCount++
                val isDoneToday = isLogCompleted(habit, log)
                val isExplicitFail = log?.value == -1f || (habit.type == "BINARY" && habit.isNegative && log != null && log.value > 0f)
                val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
                val isPeriodicMet = isPeriodic && !isExplicitFail &&
                    PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, logs, todayStr)
                if (!isExplicitFail && (isDoneToday || isPeriodicMet)) {
                    completedCount++
                }
            }
        }

        val percent = if (nonPausedActiveCount > 0) (completedCount * 100 / nonPausedActiveCount) else 0

        val map = linkedMapOf<String, Any>()
        map["habits_rate"] = percent
        map["habits_completed"] = completedCount
        map["habits_total"] = nonPausedActiveCount
        map["habits_total_strength"] = options.totalStrengthScore

        if (options.syncIndividualHabits) {
            val usedKeys = mutableSetOf<String>()
            activeHabits.forEach { habit ->
                var key = ObsidianTemplates.sanitizeYamlKey(habit.name)
                var counter = 2
                while (key in usedKeys) {
                    key = "${ObsidianTemplates.sanitizeYamlKey(habit.name)}_$counter"
                    counter++
                }
                usedKeys.add(key)

                val log = dayLogsMap[habit.id]
                val isExplicitFail = log?.isPaused != true &&
                    (log?.value == -1f || (habit.type == "BINARY" && habit.isNegative && log != null && log.value > 0f))
                val value: Any = when {
                    habit.type == "NUMBER" || habit.type == "NUMERICAL" -> {
                        val currentVal = when (log?.value) {
                            null, -1f, -3f -> 0f
                            -2f -> if (habit.isNegative) 0f else habit.targetValue
                            else -> log.value
                        }
                        if (currentVal % 1f == 0f) currentVal.toInt() else currentVal
                    }
                    PeriodicStreakCalculator.isPeriodicHabit(habit) -> {
                        val isDoneToday = isLogCompleted(habit, log)
                        val isPeriodicMet = !isExplicitFail &&
                            PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, logs, todayStr)
                        !isExplicitFail && (isDoneToday || isPeriodicMet)
                    }
                    else -> isLogCompleted(habit, log)
                }
                map[key] = value
            }
        }

        return map
    }

    fun formatDayChecklist(
        date: LocalDate,
        habits: List<Habit>,
        logs: List<HabitLog>,
        options: ObsidianSyncOptions,
        lang: String = "de",
        todayStr: String = EffectiveDateHelper.todayString()
    ): String {
        val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dayLogsMap = logs.filter { it.date == dateStr }.associateBy { it.habitId }

        val syncHabits = if (options.selectedHabitIds.isEmpty()) {
            habits.filter { !it.isArchived }
        } else {
            habits.filter { !it.isArchived && it.id in options.selectedHabitIds }
        }

        val activeHabits = syncHabits.filter {
            isHabitActiveOnDate(it, dateStr, logs) || HabitScheduleExceptionHelper.isBonusOnDate(it, dateStr)
        }

        var completedCount = 0
        var nonPausedCount = 0
        val itemsList = StringBuilder()

        activeHabits.forEach { habit ->
            val log = dayLogsMap[habit.id]
            val isPaused = log?.isPaused == true
            val isDoneToday = isLogCompleted(habit, log)
            val isExplicitFail = !isPaused && (log?.value == -1f || (habit.type == "BINARY" && habit.isNegative && log != null && log.value > 0f))
            val isPeriodic = PeriodicStreakCalculator.isPeriodicHabit(habit)
            val isPeriodicMet = isPeriodic && !isExplicitFail &&
                PeriodicStreakCalculator.isPeriodicTargetSatisfied(habit, dateStr, logs, todayStr)
            val supportsRestMoon = isPeriodic && (!(habit.type == "NUMBER" && habit.isAggregateSum) || habit.isNegative)
            val isRestDay = supportsRestMoon && isPeriodicMet && !isDoneToday && !isExplicitFail && (
                log?.value == -3f || (dateStr < todayStr && (log == null || log.value == 0f))
            )

            if (!isPaused) {
                nonPausedCount++
                if (!isExplicitFail && (isDoneToday || isPeriodicMet)) {
                    completedCount++
                }
            }

            val statusEmoji = when {
                isPaused -> "⏸️"
                isDoneToday -> "✅"
                isExplicitFail -> "❌"
                isRestDay -> "🌙"
                isPeriodicMet -> "🟢"
                else -> "⬜"
            }

            val detailText = when {
                isPaused -> {
                    " · `" + tr(lang, "Pausiert", "შეჩერებული", "已暂停", "Paused", "En pause") + "`"
                }
                isRestDay -> {
                    " · `" + tr(lang, "Ruhetag", "დასვენების დღე", "休息日", "Rest day", "Jour de repos") + "`"
                }
                isPeriodicMet && !isDoneToday && !isExplicitFail -> {
                    " · `" + tr(lang, "Periodenziel", "პერიოდის მიზანი", "周期目标", "Period goal", "Objectif de période") + "`"
                }
                habit.type == "NUMBER" || habit.type == "NUMERICAL" -> {
                    val currentVal = when (log?.value) {
                        null, -1f, -3f -> 0f
                        -2f -> if (habit.isNegative) 0f else habit.targetValue
                        else -> log.value
                    }
                    val formattedCurrent = if (currentVal % 1f == 0f) currentVal.toInt().toString() else String.format(Locale.US, "%.1f", currentVal)
                    val targetVal = habit.targetValue
                    val formattedTarget = if (targetVal % 1f == 0f) targetVal.toInt().toString() else String.format(Locale.US, "%.1f", targetVal)
                    val unitStr = if (habit.unit.isNotBlank()) " ${habit.unit}" else ""
                    val limitPrefix = if (habit.isNegative) tr(lang, "max. ", "მაქს. ", "最多 ", "max. ", "max. ") else ""
                    " · `$formattedCurrent / $limitPrefix$formattedTarget$unitStr`"
                }
                habit.isNegative -> {
                    when {
                        isDoneToday -> " · `" + tr(lang, "Vermieden", "თავიდან აცილებული", "成功避免", "Avoided", "Évité") + "`"
                        log?.value == -1f || (log != null && log.value > 0f) -> " · `" + tr(lang, "Nicht vermieden", "ვერ ავიცილე", "未避免", "Not avoided", "Non évité") + "`"
                        else -> ""
                    }
                }
                else -> ""
            }

            itemsList.append("> - $statusEmoji **${habit.name}**$detailText\n")
        }

        val percent = if (nonPausedCount > 0) (completedCount * 100 / nonPausedCount) else 0

        val totalTiles = 10
        val greenTiles = if (nonPausedCount > 0) (completedCount * totalTiles / nonPausedCount) else 0
        val whiteTiles = totalTiles - greenTiles
        val progressTiles = "🟩".repeat(greenTiles) + "⬜".repeat(whiteTiles)

        return buildString {
            appendLine("> [!check] **Habits**")
            appendLine("> $progressTiles $completedCount/$nonPausedCount ($percent%)")
            appendLine(">")
            appendLine("> ---")
            if (activeHabits.isEmpty()) {
                appendLine("> - _" + tr(lang, "Keine aktiven Gewohnheiten für diesen Tag.", "ამ დღეს აქტიური ჩვევები არ არის.", "该日无活跃习惯。", "No active habits for this day.", "Aucune habitude active ce jour.") + "_")
            } else {
                append(itemsList.toString())
            }
            appendLine(">")
            appendLine("> ---")
            append("> 🏆 **${options.totalStrengthScore}%** Strength  •  ⭐ **${options.perfectDaysStreak}d** " + tr(lang, "Perfekt", "სრული", "完美", "Perfect", "Parfait") + "  •  👑 **${options.longestPerfectDaysStreak}d** " + tr(lang, "Rekord", "რეკორდი", "最佳", "Best", "Record"))
        }
    }

    fun mergeAllIntoExistingContent(
        existingContent: String,
        date: LocalDate,
        habits: List<Habit>,
        logs: List<HabitLog>,
        options: ObsidianSyncOptions,
        lang: String = "de",
        todayStr: String = EffectiveDateHelper.todayString()
    ): String {
        val cleanExisting = existingContent.replace("\r\n", "\n")

        // 1. Handle YAML Frontmatter
        var (frontmatterContent, bodyContent) = extractFrontmatterAndBody(cleanExisting)

        if (options.syncFrontmatter) {
            val habitFrontmatter = formatDayFrontmatterMap(date, habits, logs, options, todayStr)
            frontmatterContent = mergeFrontmatter(frontmatterContent, habitFrontmatter)
        }

        // 2. Handle Checklist Body
        if (options.syncChecklist) {
            val checklistMarkdown = formatDayChecklist(date, habits, logs, options, lang, todayStr)
            bodyContent = mergeChecklistIntoBody(bodyContent, checklistMarkdown, date)
        } else {
            bodyContent = removeChecklistSection(bodyContent)
        }

        // 3. Assemble complete document
        return buildString {
            if (!frontmatterContent.isNullOrBlank()) {
                appendLine("---")
                append(frontmatterContent.trimEnd())
                appendLine()
                appendLine("---")
                if (bodyContent.isNotBlank()) {
                    appendLine()
                }
            }
            append(bodyContent.trim())
            appendLine()
        }
    }

    private fun extractFrontmatterAndBody(content: String): Pair<String?, String> {
        val trimmed = content.trimStart()
        if (!trimmed.startsWith("---")) {
            return Pair(null, content)
        }
        val closingIdx = trimmed.indexOf("\n---", 3)
        if (closingIdx == -1) {
            return Pair(null, content)
        }
        val rawFrontmatter = trimmed.substring(3, closingIdx).trim()
        val rawBody = trimmed.substring(closingIdx + 4).trimStart('\n')
        return Pair(rawFrontmatter, rawBody)
    }

    private fun mergeFrontmatter(existingFrontmatter: String?, newHabitValues: Map<String, Any>): String {
        val existingLines = existingFrontmatter?.lines() ?: emptyList()
        val preservedLines = existingLines.filter { line ->
            val trimmed = line.trimStart()
            !trimmed.startsWith("habits_") && !trimmed.startsWith("habit_")
        }

        return buildString {
            preservedLines.forEach { line ->
                appendLine(line)
            }
            if (preservedLines.isNotEmpty() && preservedLines.last().isNotBlank()) {
                appendLine()
            }
            newHabitValues.forEach { (key, value) ->
                appendLine("$key: $value")
            }
        }.trimEnd()
    }

    private fun mergeChecklistIntoBody(body: String, newSection: String, date: LocalDate): String {
        val lines = body.lines().toMutableList()

        // 1. Check if Habits callout already exists in body (Update case)
        val habitHeaderRegex = Regex("""(?i)^\s*>\s*\[!(?:check|habits)\]\s*\*?\*?Habits\*?\*?.*""")
        val habitHeaderLineIndex = lines.indexOfFirst { habitHeaderRegex.matches(it) }

        if (habitHeaderLineIndex != -1) {
            var blockEndIndex = habitHeaderLineIndex
            while (blockEndIndex + 1 < lines.size && lines[blockEndIndex + 1].trimStart().startsWith(">")) {
                blockEndIndex++
            }

            val prefix = lines.subList(0, habitHeaderLineIndex).joinToString("\n").trimEnd()
            val suffix = lines.subList(blockEndIndex + 1, lines.size).joinToString("\n").trimStart()

            return buildString {
                if (prefix.isNotEmpty()) {
                    appendLine(prefix)
                    appendLine()
                }
                appendLine(newSection.trim())
                if (suffix.isNotEmpty()) {
                    appendLine()
                    append(suffix)
                }
            }
        }

        // 2. Fallback check for old comment markers (<!-- frequent-habits-start -->)
        val commentStartIdx = body.indexOf(COMMENT_START)
        val commentEndIdx = body.indexOf(COMMENT_END)
        if (commentStartIdx != -1 && commentEndIdx != -1 && commentEndIdx > commentStartIdx) {
            val beforeMarker = body.substring(0, commentStartIdx)
            val headerIdx = beforeMarker.lastIndexOf("## ")
            val replaceStart = if (headerIdx != -1 && headerIdx >= beforeMarker.length - 80) headerIdx else commentStartIdx
            val replaceEnd = commentEndIdx + COMMENT_END.length

            val prefix = body.substring(0, replaceStart).trimEnd()
            val suffix = body.substring(replaceEnd).trimStart()

            return buildString {
                if (prefix.isNotEmpty()) {
                    appendLine(prefix)
                    appendLine()
                }
                appendLine(newSection.trim())
                if (suffix.isNotEmpty()) {
                    appendLine()
                    append(suffix)
                }
            }
        }

        // 3. New insertion case (Habit block does NOT exist yet)

        // If body is completely blank (new note template):
        if (body.isBlank()) {
            return buildString {
                appendLine(newSection.trim())
                appendLine()
                appendLine("> [!morning-journal] **Morning Journal**")
                appendLine()
                appendLine()
                appendLine()
                appendLine("> [!tip] **Brain Dump**")
            }.trimEnd()
        }

        // Search for Morning Journal anchor line
        val morningJournalRegex = Regex("""(?i)^\s*>\s*\[!(?:morning-journal|reminder|journal)\]\s*\*?\*?Morning Journal\*?\*?.*""")
        val morningJournalIndex = lines.indexOfFirst { morningJournalRegex.matches(it) }

        if (morningJournalIndex != -1) {
            val prefix = lines.subList(0, morningJournalIndex).joinToString("\n").trimEnd()
            val suffix = lines.subList(morningJournalIndex, lines.size).joinToString("\n")

            return buildString {
                if (prefix.isNotEmpty()) {
                    appendLine(prefix)
                    appendLine()
                }
                appendLine(newSection.trim())
                appendLine()
                append(suffix)
            }
        }

        // Fallback: Search for Health anchor line
        val healthRegex = Regex("""(?i)^\s*>\s*\[!(?:info|health)\]\s*\*?\*?Health\*?\*?.*""")
        val healthIndex = lines.indexOfFirst { healthRegex.matches(it) }

        if (healthIndex != -1) {
            var healthEndIndex = healthIndex
            while (healthEndIndex + 1 < lines.size && lines[healthEndIndex + 1].trimStart().startsWith(">")) {
                healthEndIndex++
            }

            val prefix = lines.subList(0, healthEndIndex + 1).joinToString("\n").trimEnd()
            val suffix = lines.subList(healthEndIndex + 1, lines.size).joinToString("\n").trimStart()

            return buildString {
                appendLine(prefix)
                appendLine()
                appendLine(newSection.trim())
                if (suffix.isNotEmpty()) {
                    appendLine()
                    append(suffix)
                }
            }
        }

        // Default Fallback: Insert at top of body (after # H1 title if present)
        val h1Index = lines.indexOfFirst { it.trimStart().startsWith("# ") }
        return if (h1Index == 0) {
            val titleLine = lines[0]
            val rest = lines.subList(1, lines.size).joinToString("\n").trimStart()
            if (rest.isNotEmpty()) {
                "$titleLine\n\n${newSection.trim()}\n\n$rest"
            } else {
                "$titleLine\n\n${newSection.trim()}"
            }
        } else {
            "${newSection.trim()}\n\n${body.trimStart()}"
        }
    }

    private fun removeChecklistSection(body: String): String {
        val lines = body.lines().toMutableList()
        val habitHeaderRegex = Regex("""(?i)^\s*>\s*\[!(?:check|habits)\]\s*\*?\*?Habits\*?\*?.*""")
        val habitHeaderLineIndex = lines.indexOfFirst { habitHeaderRegex.matches(it) }

        if (habitHeaderLineIndex != -1) {
            var blockEndIndex = habitHeaderLineIndex
            while (blockEndIndex + 1 < lines.size && lines[blockEndIndex + 1].trimStart().startsWith(">")) {
                blockEndIndex++
            }
            val prefix = lines.subList(0, habitHeaderLineIndex).joinToString("\n").trimEnd()
            val suffix = lines.subList(blockEndIndex + 1, lines.size).joinToString("\n").trimStart()

            return if (prefix.isNotEmpty() && suffix.isNotEmpty()) {
                "$prefix\n\n$suffix"
            } else {
                prefix + suffix
            }
        }
        return body
    }
}
