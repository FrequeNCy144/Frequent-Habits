package com.example.data

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

object HabitBuilderImporter {

    fun isHabitBuilderZip(filenames: Set<String>): Boolean {
        val lowerNames = filenames.map { it.lowercase(Locale.ROOT).substringAfterLast("/").substringAfterLast("\\") }
        return lowerNames.contains("actions.csv") || (lowerNames.contains("habits.csv") && lowerNames.contains("metadata.txt"))
    }

    fun isHabitBuilderSingleCsv(header: List<String>): Boolean {
        val lower = header.map { it.trim().lowercase(Locale.ROOT) }
        return lower.contains("name") && lower.contains("color") && lower.contains("order") && lower.contains("archived")
    }

    fun parseHabitBuilderZip(
        habitsLines: List<List<String>>?,
        actionsLines: List<List<String>>?
    ): CsvImportPreview {
        if (habitsLines == null || habitsLines.isEmpty()) {
            return CsvImportPreview(
                sourceName = "HabitBuilder (by Olivér Falvai)",
                habits = emptyList(),
                totalLogsCount = 0,
                dateRange = "-",
                errorMessage = "Keine habits.csv Datei im HabitBuilder-Backup gefunden."
            )
        }

        // 1. Parse actions.csv if present
        // habit_id -> set of date strings ("yyyy-MM-dd")
        val actionsByHabitId = mutableMapOf<Int, MutableSet<String>>()
        val allDates = mutableSetOf<String>()
        var totalActions = 0

        if (actionsLines != null && actionsLines.size > 1) {
            val actionHeader = actionsLines[0].map { it.trim().lowercase(Locale.ROOT) }
            val habitIdCol = actionHeader.indexOfFirst { it == "habit_id" || it == "habitid" }
            val timestampCol = actionHeader.indexOfFirst { it == "timestamp" || it == "time" || it == "date" }

            if (habitIdCol != -1 && timestampCol != -1) {
                for (i in 1 until actionsLines.size) {
                    val row = actionsLines[i]
                    if (row.size <= maxOf(habitIdCol, timestampCol)) continue

                    val habitId = row[habitIdCol].trim().toIntOrNull() ?: continue
                    val tsRaw = row[timestampCol].trim().toLongOrNull() ?: continue

                    val dateStr = try {
                        val instant = Instant.ofEpochMilli(tsRaw)
                        instant.atZone(ZoneId.systemDefault()).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
                    } catch (e: Exception) {
                        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(tsRaw))
                    }

                    val set = actionsByHabitId.getOrPut(habitId) { mutableSetOf() }
                    if (set.add(dateStr)) {
                        allDates.add(dateStr)
                        totalActions++
                    }
                }
            }
        }

        // 2. Parse habits.csv
        val habitHeader = habitsLines[0].map { it.trim().lowercase(Locale.ROOT) }
        val idCol = habitHeader.indexOfFirst { it == "id" }
        val nameCol = habitHeader.indexOfFirst { it == "name" }
        val colorCol = habitHeader.indexOfFirst { it == "color" }
        val notesCol = habitHeader.indexOfFirst { it == "notes" || it == "note" || it == "description" }
        val archivedCol = habitHeader.indexOfFirst { it == "archived" }

        val importedHabits = mutableListOf<ImportedHabitData>()

        for (i in 1 until habitsLines.size) {
            val row = habitsLines[i]
            if (row.isEmpty() || (nameCol != -1 && row.size <= nameCol)) continue

            val rawId = if (idCol in 0 until row.size) row[idCol].trim().toIntOrNull() else null
            val name = if (nameCol in 0 until row.size) row[nameCol].trim() else "Gewohnheit $i"
            if (name.isBlank()) continue

            val rawColor = if (colorCol in 0 until row.size) row[colorCol].trim() else ""
            val notes = if (notesCol in 0 until row.size) row[notesCol].trim() else ""
            val isArchived = if (archivedCol in 0 until row.size) row[archivedCol].trim().toBoolean() else false

            val mappedColor = mapHabitBuilderColor(rawColor)

            // Look up actions for this habit id
            val dateSet = if (rawId != null) actionsByHabitId[rawId] ?: emptySet() else emptySet()
            val logs = dateSet.sorted().map { d ->
                ImportedLogData(date = d, value = 1.0f, isPaused = false)
            }

            importedHabits.add(
                ImportedHabitData(
                    name = name,
                    description = notes,
                    category = if (isArchived) "Archiviert" else "Importiert",
                    icon = "sparkle",
                    color = mappedColor,
                    type = "BINARY",
                    unit = "",
                    targetValue = 1.0f,
                    frequency = "DAILY",
                    isArchived = isArchived,
                    logs = logs
                )
            )
        }

        val dateRange = formatDateRange(allDates)

        return CsvImportPreview(
            sourceName = "HabitBuilder (by Olivér Falvai)",
            habits = importedHabits,
            totalLogsCount = totalActions,
            dateRange = dateRange
        )
    }

    fun parseHabitBuilderSingleCsv(lines: List<List<String>>): CsvImportPreview {
        return parseHabitBuilderZip(lines, null)
    }

    private fun mapHabitBuilderColor(colorStr: String): String {
        return when (colorStr.trim().lowercase(Locale.ROOT)) {
            "red" -> "red"
            "green" -> "green"
            "blue" -> "blue"
            "yellow" -> "yellow"
            "cyan" -> "cyan"
            "pink" -> "pink"
            else -> "purple"
        }
    }

    private fun formatDateRange(dates: Set<String>): String {
        if (dates.isEmpty()) return "-"
        val sorted = dates.sorted()
        return "${sorted.first()} bis ${sorted.last()} (${dates.size} Tage)"
    }
}
