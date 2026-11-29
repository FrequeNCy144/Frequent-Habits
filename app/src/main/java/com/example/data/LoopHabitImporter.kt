package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Handles importing Loop Habit Tracker backups (.db SQLite databases and enhanced Habits.csv/Checkmarks.csv ZIPs).
 */
object LoopHabitImporter {

    private val loopPaletteColors = listOf(
        "red",      // 0: Red
        "orange",   // 1: Deep Orange
        "orange",   // 2: Orange
        "yellow",   // 3: Amber
        "yellow",   // 4: Yellow
        "green",    // 5: Lime
        "green",    // 6: Light Green
        "green",    // 7: Green
        "teal",     // 8: Teal
        "cyan",     // 9: Cyan
        "blue",     // 10: Light Blue
        "blue",     // 11: Blue
        "indigo",   // 12: Indigo
        "purple",   // 13: Deep Purple
        "purple",   // 14: Purple
        "pink",     // 15: Pink
        "orange",   // 16: Brown
        "indigo",   // 17: Dark Grey
        "blue",     // 18: Grey
        "teal"      // 19: Blue Grey
    )

    fun mapLoopFrequency(freqNum: Int, freqDen: Int): Pair<String, String> {
        val num = freqNum.coerceAtLeast(1)
        val den = freqDen.coerceAtLeast(1)
        return when {
            num == 1 && den == 1 -> "DAILY" to ""
            num == 1 && den > 1 -> "INTERVAL" to "${den}:flexible"
            den == 7 && num >= 7 -> "DAILY" to ""
            den == 7 -> "TIMES_WEEKLY" to "${num.coerceIn(1, 6)}:rolling"
            den in 28..31 && num >= den -> "DAILY" to ""
            den in 28..31 -> "TIMES_MONTHLY" to "${num.coerceIn(1, 28)}:rolling"
            den >= 365 && num < den -> "TIMES_YEARLY" to "${num.coerceIn(1, 365)}:rolling"
            num >= den -> "DAILY" to ""
            else -> {
                val approxWeekly = ((num * 7.0) / den).roundToInt().coerceIn(1, 6)
                "TIMES_WEEKLY" to "${approxWeekly}:rolling"
            }
        }
    }

    fun mapLoopColorIndexOrHex(rawColor: String, fallbackIdx: Int): String {
        val trimmed = rawColor.trim()
        val paletteIdx = trimmed.toIntOrNull()
        if (paletteIdx != null) {
            return loopPaletteColors[paletteIdx.mod(loopPaletteColors.size)]
        }
        return CsvImportUtilities.mapHexToColorName(trimmed, fallbackIdx)
    }

    fun isLoopHabitsCsvHeader(headerLower: List<String>): Boolean {
        val hasName = headerLower.any { it.contains("name") }
        val hasLoopFreqCols = headerLower.any { it.contains("numrepetitions") || it == "freq_num" } &&
            headerLower.any { it.contains("interval") || it == "freq_den" }
        val hasPositionAndFreq = headerLower.any { it.contains("position") } &&
            (headerLower.any { it.contains("frequency") } || hasLoopFreqCols)
        return hasName && (hasLoopFreqCols || hasPositionAndFreq)
    }

    fun parseLoopZipData(
        habitsLines: List<List<String>>,
        checkmarkFiles: Map<String, List<List<String>>>
    ): CsvImportPreview {
        if (habitsLines.isEmpty()) {
            return CsvImportPreview("Loop Habit Tracker", emptyList(), 0, "-")
        }

        val header = habitsLines.first().map { it.trim().lowercase(Locale.ROOT) }
        val nameIdx = header.indexOfFirst { it == "name" || it.contains("name") }.coerceAtLeast(0)
        val typeIdx = header.indexOfFirst { it == "type" || it.contains("type") && !it.contains("target") }
        val descIdx = header.indexOfFirst { it.contains("description") || it.contains("question") }
        val questionIdx = header.indexOfFirst { it.contains("question") }
        val colorIdx = header.indexOfFirst { it.contains("color") }
        val unitIdx = header.indexOfFirst { it.contains("unit") }
        val targetIdx = header.indexOfFirst { it.contains("target") && it.contains("value") }
        val targetTypeIdx = header.indexOfFirst { it.contains("target") && it.contains("type") }
        val numRepIdx = header.indexOfFirst { it.contains("numrepetitions") || it == "freq_num" }
        val intervalIdx = header.indexOfFirst { it == "interval" || it == "freq_den" }
        val archivedIdx = header.indexOfFirst { it.contains("archived") }

        val habitsList = mutableListOf<ImportedHabitData>()
        var totalLogs = 0
        val allDates = mutableSetOf<String>()

        val combinedCheckmarks = checkmarkFiles["Checkmarks.csv"] ?: checkmarkFiles["checkmarks.csv"]

        for (rowIdx in 1 until habitsLines.size) {
            val row = habitsLines[rowIdx]
            if (row.size <= nameIdx) continue

            val name = row[nameIdx].trim()
            if (name.isBlank()) continue

            val rawType = if (typeIdx in 0 until row.size) row[typeIdx].trim() else "0"
            val isNumeric = rawType == "1" || rawType.lowercase(Locale.ROOT).contains("num")

            val rawDesc = if (descIdx in 0 until row.size) row[descIdx].trim() else ""
            val rawQuestion = if (questionIdx in 0 until row.size) row[questionIdx].trim() else ""
            val desc = rawDesc.ifBlank { rawQuestion }
            val colorRaw = if (colorIdx in 0 until row.size) row[colorIdx].trim() else ""
            val unit = if (unitIdx in 0 until row.size) row[unitIdx].trim() else ""
            val targetVal = if (targetIdx in 0 until row.size) {
                row[targetIdx].trim().replace(',', '.').toFloatOrNull()?.takeIf { it > 0f } ?: 1f
            } else 1f

            val rawTargetType = if (targetTypeIdx in 0 until row.size) row[targetTypeIdx].trim().uppercase(Locale.ROOT) else ""
            val isNegative = rawTargetType == "1" || rawTargetType.contains("AT_MOST") || rawTargetType.contains("MOST")

            val freqNum = if (numRepIdx in 0 until row.size) row[numRepIdx].trim().toIntOrNull() ?: 1 else 1
            val freqDen = if (intervalIdx in 0 until row.size) row[intervalIdx].trim().toIntOrNull() ?: 1 else 1
            val (frequency, specificDays) = mapLoopFrequency(freqNum, freqDen)

            val isArchived = if (archivedIdx in 0 until row.size) {
                val v = row[archivedIdx].trim().lowercase(Locale.ROOT)
                v == "1" || v == "true" || v == "yes"
            } else false

            val habitColor = mapLoopColorIndexOrHex(colorRaw, rowIdx)
            val logs = mutableListOf<ImportedLogData>()

            if (combinedCheckmarks != null && combinedCheckmarks.isNotEmpty()) {
                val checkHeader = combinedCheckmarks.first().map { it.trim().lowercase(Locale.ROOT) }
                val habitColIdx = checkHeader.indexOfFirst { it == name.lowercase(Locale.ROOT) || it.contains(name.lowercase(Locale.ROOT)) }

                if (habitColIdx != -1) {
                    for (cRowIdx in 1 until combinedCheckmarks.size) {
                        val cRow = combinedCheckmarks[cRowIdx]
                        if (cRow.size > habitColIdx) {
                            val normDate = CsvImportUtilities.normalizeDate(cRow[0])
                            if (normDate != null) {
                                parseLoopCsvCheckmark(cRow[habitColIdx].trim(), isNumeric)?.let { log ->
                                    logs.add(log.copy(date = normDate))
                                    allDates.add(normDate)
                                }
                            }
                        }
                    }
                }
            } else {
                val safeName = name.lowercase(Locale.ROOT).replace(" ", "").replace("_", "")
                val paddedIdx = rowIdx.toString().padStart(3, '0')
                val matchFile = checkmarkFiles.entries.find { (k, _) ->
                    val cleanK = k.lowercase(Locale.ROOT).replace(" ", "").replace("_", "")
                    cleanK.contains(safeName) || cleanK.contains("habit$rowIdx") || cleanK.startsWith(paddedIdx)
                }?.value

                if (matchFile != null && matchFile.isNotEmpty()) {
                    val firstRow = matchFile[0]
                    val hasHeader = firstRow.isNotEmpty() && CsvImportUtilities.normalizeDate(firstRow[0]) == null
                    val startIndex = if (hasHeader) 1 else 0

                    for (cRowIdx in startIndex until matchFile.size) {
                        val cRow = matchFile[cRowIdx]
                        if (cRow.size >= 2) {
                            val normDate = CsvImportUtilities.normalizeDate(cRow[0])
                            if (normDate != null) {
                                parseLoopCsvCheckmark(cRow[1].trim(), isNumeric)?.let { log ->
                                    logs.add(log.copy(date = normDate))
                                    allDates.add(normDate)
                                }
                            }
                        }
                    }
                }
            }

            habitsList.add(
                ImportedHabitData(
                    name = name,
                    description = desc,
                    color = habitColor,
                    isNegative = isNegative,
                    type = if (isNumeric) "NUMBER" else "BINARY",
                    unit = if (isNumeric) unit else "",
                    targetValue = if (isNumeric) targetVal else 1f,
                    frequency = frequency,
                    specificDays = specificDays,
                    isArchived = isArchived,
                    logs = logs
                )
            )
            totalLogs += logs.size
        }

        return CsvImportPreview(
            sourceName = "Loop Habit Tracker (ZIP Export)",
            habits = habitsList,
            totalLogsCount = totalLogs,
            dateRange = CsvImportUtilities.formatDateRange(allDates)
        )
    }

    private fun parseLoopCsvCheckmark(rawVal: String, isNumeric: Boolean): ImportedLogData? {
        if (rawVal.isBlank()) return null
        val lower = rawVal.lowercase(Locale.ROOT)
        if (lower == "unknown" || rawVal == "-1") return null
        if (lower == "skip" || (!isNumeric && rawVal == "3")) {
            return ImportedLogData(date = "", value = 0f, isPaused = true)
        }
        if (isNumeric) {
            val num = rawVal.replace(',', '.').toFloatOrNull() ?: return null
            if (num < 0f) return null
            return ImportedLogData(date = "", value = num, isPaused = false)
        }
        if (lower == "yes_auto" || rawVal == "1") {
            return ImportedLogData(date = "", value = -2f, isPaused = false)
        }
        val parsed = CsvImportUtilities.parseLogValue(rawVal)
        return when {
            parsed > 0f -> ImportedLogData(date = "", value = -2f, isPaused = false)
            parsed < 0f -> ImportedLogData(date = "", value = -1f, isPaused = false)
            else -> null
        }
    }

    fun parseLoopSqliteDatabase(context: Context, uri: Uri): CsvImportPreview {
        var tempFile: File? = null
        var sqliteDb: SQLiteDatabase? = null
        try {
            tempFile = File.createTempFile("loop_import_", ".db", context.cacheDir)
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return CsvImportPreview(
                sourceName = "Loop Habit Tracker (.db)",
                habits = emptyList(),
                totalLogsCount = 0,
                dateRange = "-",
                errorMessage = "Die Datenbankdatei konnte nicht geöffnet werden."
            )

            sqliteDb = SQLiteDatabase.openDatabase(
                tempFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )

            val habitCols = getTableColumns(sqliteDb, "habits")
            val repCols = getTableColumns(sqliteDb, "repetitions")
            if (habitCols.isEmpty() || !habitCols.contains("name") || repCols.isEmpty()) {
                return CsvImportPreview(
                    sourceName = "SQLite Datenbank (.db)",
                    habits = emptyList(),
                    totalLogsCount = 0,
                    dateRange = "-",
                    errorMessage = "Keine gültige Loop Habit Tracker Datenbank (.db) erkannt (Tabellen 'Habits' / 'Repetitions' fehlen)."
                )
            }

            val idCol = if ("id" in habitCols) "id" else if ("_id" in habitCols) "_id" else "rowid"
            val repHabitCol = if ("habit" in repCols) "habit" else "habit_id"
            val orderClause = if ("position" in habitCols) "position ASC, $idCol ASC" else "$idCol ASC"

            val repsByHabit = mutableMapOf<Long, MutableList<Pair<Long, Long>>>()
            sqliteDb.rawQuery("SELECT $repHabitCol, timestamp, value FROM Repetitions", null).use { cursor ->
                while (cursor.moveToNext()) {
                    val hId = cursor.getLong(0)
                    val ts = cursor.getLong(1)
                    val v = cursor.getLong(2)
                    repsByHabit.getOrPut(hId) { mutableListOf() }.add(ts to v)
                }
            }

            val habitsList = mutableListOf<ImportedHabitData>()
            val allDates = mutableSetOf<String>()
            var totalLogs = 0

            sqliteDb.rawQuery("SELECT * FROM Habits ORDER BY $orderClause", null).use { cursor ->
                var rowIdx = 0
                while (cursor.moveToNext()) {
                    fun getStr(col: String): String {
                        val idx = cursor.getColumnIndex(col)
                        return if (idx >= 0 && !cursor.isNull(idx)) cursor.getString(idx) ?: "" else ""
                    }
                    fun getIntOr(col: String, defaultVal: Int): Int {
                        val idx = cursor.getColumnIndex(col)
                        return if (idx >= 0 && !cursor.isNull(idx)) cursor.getInt(idx) else defaultVal
                    }
                    fun getIntOrNull(col: String): Int? {
                        val idx = cursor.getColumnIndex(col)
                        return if (idx >= 0 && !cursor.isNull(idx)) cursor.getInt(idx) else null
                    }
                    fun getDoubleOr(col: String, defaultVal: Double): Double {
                        val idx = cursor.getColumnIndex(col)
                        return if (idx >= 0 && !cursor.isNull(idx)) cursor.getDouble(idx) else defaultVal
                    }

                    val loopId = cursor.getLong(cursor.getColumnIndexOrThrow(idCol))
                    val name = getStr("name").trim()
                    if (name.isBlank()) continue

                    val question = getStr("question").trim()
                    val desc = getStr("description").trim().ifBlank { question }
                    val freqNum = getIntOr("freq_num", 1)
                    val freqDen = getIntOr("freq_den", 1)
                    val (frequency, specificDays) = mapLoopFrequency(freqNum, freqDen)

                    val colorInt = getIntOr("color", rowIdx)
                    val colorName = mapLoopColorIndexOrHex(colorInt.toString(), rowIdx)

                    val typeInt = getIntOr("type", 0)
                    val isNumeric = typeInt == 1
                    val targetTypeInt = getIntOr("target_type", 0)
                    val isNegative = targetTypeInt == 1
                    val rawTarget = getDoubleOr("target_value", 1.0).toFloat()
                    val targetVal = if (isNumeric && rawTarget > 0f) rawTarget else if (isNumeric) 1f else 1f
                    val unit = if (isNumeric) getStr("unit").trim() else ""
                    val isArchived = getIntOr("archived", 0) == 1

                    val remHour = getIntOrNull("reminder_hour")
                    val remMin = getIntOrNull("reminder_min")
                    val reminderEnabled = remHour != null && remHour in 0..23

                    val logs = mutableListOf<ImportedLogData>()
                    val rawReps = repsByHabit[loopId].orEmpty()
                    for ((tsMillis, rawValue) in rawReps) {
                        val dateStr = try {
                            Instant.ofEpochMilli(tsMillis)
                                .atOffset(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(DateTimeFormatter.ISO_LOCAL_DATE)
                        } catch (_: Exception) {
                            continue
                        }

                        val log = if (isNumeric) {
                            if (rawValue < 0L) null
                            else ImportedLogData(date = dateStr, value = rawValue / 1000f, isPaused = false)
                        } else {
                            when (rawValue) {
                                2L -> ImportedLogData(date = dateStr, value = -2f, isPaused = false)
                                3L -> ImportedLogData(date = dateStr, value = 0f, isPaused = true)
                                0L -> ImportedLogData(date = dateStr, value = -1f, isPaused = false)
                                else -> null // Skip YES_AUTO (1) and UNKNOWN (-1)
                            }
                        }

                        if (log != null) {
                            logs.add(log)
                            allDates.add(dateStr)
                        }
                    }

                    habitsList.add(
                        ImportedHabitData(
                            name = name,
                            description = desc,
                            category = if (isArchived) "Archiviert" else "Importiert",
                            color = colorName,
                            isNegative = isNegative,
                            type = if (isNumeric) "NUMBER" else "BINARY",
                            unit = unit,
                            targetValue = targetVal,
                            frequency = frequency,
                            specificDays = specificDays,
                            isArchived = isArchived,
                            reminderEnabled = reminderEnabled,
                            reminderHour = remHour ?: 18,
                            reminderMinute = remMin ?: 0,
                            logs = logs.sortedBy { it.date }
                        )
                    )
                    totalLogs += logs.size
                    rowIdx++
                }
            }

            return CsvImportPreview(
                sourceName = "Loop Habit Tracker (.db Datenbank)",
                habits = habitsList,
                totalLogsCount = totalLogs,
                dateRange = CsvImportUtilities.formatDateRange(allDates)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return CsvImportPreview(
                sourceName = "Loop Habit Tracker (.db)",
                habits = emptyList(),
                totalLogsCount = 0,
                dateRange = "-",
                errorMessage = "Fehler beim Lesen der SQLite-Datenbank: ${e.localizedMessage}"
            )
        } finally {
            try { sqliteDb?.close() } catch (_: Exception) {}
            try { tempFile?.delete() } catch (_: Exception) {}
        }
    }

    private fun getTableColumns(db: SQLiteDatabase, tableName: String): Set<String> {
        val cols = mutableSetOf<String>()
        try {
            db.rawQuery("PRAGMA table_info($tableName)", null).use { c ->
                val nameIdx = c.getColumnIndex("name")
                if (nameIdx != -1) {
                    while (c.moveToNext()) {
                        cols.add(c.getString(nameIdx).lowercase(Locale.ROOT))
                    }
                }
            }
        } catch (_: Exception) {}
        return cols
    }
}
