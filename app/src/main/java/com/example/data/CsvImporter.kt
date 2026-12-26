package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipInputStream

data class ImportedLogData(
    val date: String, // "yyyy-MM-dd"
    val value: Float = 1.0f,
    val isPaused: Boolean = false
)

data class ImportedHabitData(
    val name: String,
    val description: String = "",
    val category: String = "Importiert",
    val icon: String = "sparkle",
    val color: String = "purple",
    val isNegative: Boolean = false,
    val type: String = "BINARY", // "BINARY" or "NUMBER"
    val unit: String = "",
    val targetValue: Float = 1.0f,
    val frequency: String = "DAILY",
    val specificDays: String = "",
    val isArchived: Boolean = false,
    val clickIncrement: Float = 1.0f,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val logs: List<ImportedLogData> = emptyList()
)

data class CsvImportPreview(
    val sourceName: String, // e.g. "Loop Habit Tracker", "HabitBull / Bull Tracker", "Generisches CSV"
    val habits: List<ImportedHabitData>,
    val totalLogsCount: Int,
    val dateRange: String,
    val errorMessage: String? = null
)

object CsvImporter {

    /**
     * Reads a file from Uri (CSV, ZIP, or SQLite .db) and analyzes its structure to generate an Import Preview.
     */
    suspend fun analyzeFile(context: Context, uri: Uri): CsvImportPreview = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: ""
            val fileName = getFileNameFromUri(context, uri).lowercase(Locale.ROOT)

            val headerBytes = ByteArray(16)
            val bytesRead = contentResolver.openInputStream(uri)?.use { it.read(headerBytes) } ?: 0
            val hasSqliteHeader = bytesRead == 16 && BackupRestoreValidator.isSqliteDatabase(headerBytes)
            val hasZipHeader = bytesRead >= 4 && BackupRestoreValidator.isZipArchive(headerBytes)

            when {
                hasSqliteHeader || fileName.endsWith(".db") || fileName.endsWith(".sqlite") || mimeType.contains("sqlite") ->
                    LoopHabitImporter.parseLoopSqliteDatabase(context, uri)
                hasZipHeader || fileName.endsWith(".zip") || mimeType.contains("zip") ->
                    parseZipFile(context, uri)
                else ->
                    parseSingleCsvFile(context, uri)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext CsvImportPreview(
                sourceName = "Unbekannt",
                habits = emptyList(),
                totalLogsCount = 0,
                dateRange = "-",
                errorMessage = "Fehler beim Lesen der Datei: ${e.localizedMessage}"
            )
        }
    }

    /**
     * Imports the habits and logs from a CsvImportPreview into Room database.
     */
    suspend fun importDataToDatabase(
        context: Context,
        preview: CsvImportPreview,
        replaceExisting: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        if (preview.habits.isEmpty()) return@withContext false
        val db = AppDatabase.getDatabase(context)

        try {
            val now = System.currentTimeMillis()
            val prepared = preview.habits.mapIndexed { idx, importedHabit ->
                var earliestDateMillis = EffectiveDateHelper.todayEpochMillisNoon()
                if (importedHabit.logs.isNotEmpty()) {
                    try {
                        val oldestDateStr = importedHabit.logs.minOf { it.date }
                        val parsedLocal = java.time.LocalDate.parse(oldestDateStr)
                        val noonMillis = EffectiveDateHelper.dateToEpochMillisNoon(parsedLocal)
                        if (noonMillis < earliestDateMillis) {
                            earliestDateMillis = noonMillis
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                val finalType = if (importedHabit.type.contains("NUMBER") || importedHabit.type.contains("NUMERIC")) "NUMBER" else "BINARY"
                val habit = Habit(
                    name = importedHabit.name.trim(),
                    description = importedHabit.description,
                    category = importedHabit.category,
                    icon = importedHabit.icon.ifBlank { "sparkle" },
                    color = importedHabit.color.ifBlank { getRandomColorName(idx) },
                    isNegative = importedHabit.isNegative,
                    type = finalType,
                    unit = if (finalType == "NUMBER") importedHabit.unit else "",
                    targetValue = if (finalType == "NUMBER" && importedHabit.targetValue > 0f) importedHabit.targetValue else 1.0f,
                    clickIncrement = if (finalType == "NUMBER" && importedHabit.clickIncrement > 0f) importedHabit.clickIncrement else 1.0f,
                    frequency = importedHabit.frequency.ifBlank { "DAILY" },
                    specificDays = importedHabit.specificDays,
                    isArchived = importedHabit.isArchived,
                    reminderEnabled = importedHabit.reminderEnabled,
                    reminderHour = importedHabit.reminderHour,
                    reminderMinute = importedHabit.reminderMinute,
                    sortOrder = idx,
                    startDate = earliestDateMillis,
                    createdAt = earliestDateMillis,
                    syncUuid = UUID.randomUUID().toString()
                )
                val logs = importedHabit.logs
                    .associateBy { it.date }
                    .values
                    .map { logData ->
                        val normalizedValue = when {
                            logData.isPaused -> 0f
                            finalType == "BINARY" && logData.value > 0f -> -2f
                            else -> logData.value
                        }
                        HabitLog(
                            habitId = 0,
                            date = logData.date,
                            value = normalizedValue,
                            isPaused = logData.isPaused,
                            timestamp = now
                        )
                    }
                habit to logs
            }
            db.habitDao().importHabitsAndLogsTransaction(prepared, replaceExisting)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ----------------------------------------------------------------------------------
    // ZIP PARSER (LOOP HABIT TRACKER EXPORTS)
    // ----------------------------------------------------------------------------------
    private fun parseZipFile(context: Context, uri: Uri): CsvImportPreview {
        var habitsCsvLines: List<List<String>>? = null
        val checkmarkFiles = mutableMapOf<String, List<List<String>>>() // filename or habitname -> lines

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            ZipInputStream(inputStream).use { zipStream ->
                var entry = zipStream.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && entry.name.lowercase(Locale.ROOT).endsWith(".csv")) {
                        val pathParts = entry.name.split("/", "\\")
                        val simpleName = pathParts.last()
                        
                        val reader = BufferedReader(InputStreamReader(zipStream, Charsets.UTF_8))
                        val lines = readCsvLinesFromReader(reader)

                        if (simpleName.equals("Habits.csv", ignoreCase = true)) {
                            habitsCsvLines = lines
                        } else if (simpleName.equals("actions.csv", ignoreCase = true)) {
                            checkmarkFiles["actions.csv"] = lines
                        } else if (!simpleName.equals("Scores.csv", ignoreCase = true) && !simpleName.equals("History.csv", ignoreCase = true)) {
                            if (simpleName.equals("Checkmarks.csv", ignoreCase = true) && pathParts.size == 1) {
                                checkmarkFiles["Checkmarks.csv"] = lines
                            } else {
                                checkmarkFiles[entry.name] = lines
                            }
                        }
                    }
                    zipStream.closeEntry()
                    entry = zipStream.nextEntry
                }
            }
        }

        if (habitsCsvLines != null) {
            val firstRow = habitsCsvLines!!.firstOrNull() ?: emptyList()
            if (HabitBuilderImporter.isHabitBuilderSingleCsv(firstRow)) {
                return HabitBuilderImporter.parseHabitBuilderZip(habitsCsvLines, checkmarkFiles["actions.csv"])
            }
            return parseLoopZipData(habitsCsvLines!!, checkmarkFiles)
        } else if (checkmarkFiles.containsKey("actions.csv")) {
            return HabitBuilderImporter.parseHabitBuilderZip(habitsCsvLines, checkmarkFiles["actions.csv"])
        } else if (checkmarkFiles.isNotEmpty()) {
            // ZIP with multiple CSVs but no explicit Habits.csv
            val habitsList = mutableListOf<ImportedHabitData>()
            var totalLogs = 0
            val datesFound = mutableSetOf<String>()

            checkmarkFiles.forEach { (filename, lines) ->
                val pathParts = filename.split("/", "\\")
                val habitNameRaw = if (pathParts.size > 1 && pathParts.last().equals("Checkmarks.csv", ignoreCase = true)) {
                    pathParts[pathParts.size - 2]
                } else {
                    pathParts.last().removeSuffix(".csv").removeSuffix(".CSV")
                }
                val habitName = habitNameRaw.replace("_", " ")
                val logs = mutableListOf<ImportedLogData>()

                if (lines.isNotEmpty()) {
                    val firstRow = lines[0]
                    val hasHeader = firstRow.isNotEmpty() && normalizeDate(firstRow[0]) == null
                    val startIndex = if (hasHeader) 1 else 0

                    for (i in startIndex until lines.size) {
                        val row = lines[i]
                        if (row.size >= 2) {
                            val normDate = normalizeDate(row[0])
                            if (normDate != null) {
                                parseGenericLogData(normDate, row[1])?.let { log ->
                                    logs.add(log)
                                    datesFound.add(normDate)
                                }
                            }
                        }
                    }
                }

                habitsList.add(ImportedHabitData(name = habitName, logs = logs))
                totalLogs += logs.size
            }

            val dateRange = formatDateRange(datesFound)
            return CsvImportPreview(
                sourceName = "Loop Habit Tracker (ZIP)",
                habits = habitsList,
                totalLogsCount = totalLogs,
                dateRange = dateRange
            )
        }

        return CsvImportPreview(
            sourceName = "ZIP Archiv",
            habits = emptyList(),
            totalLogsCount = 0,
            dateRange = "-",
            errorMessage = "Keine gültigen CSV-Dateien im ZIP-Archiv gefunden."
        )
    }

    private fun parseLoopZipData(
        habitsLines: List<List<String>>,
        checkmarkFiles: Map<String, List<List<String>>>
    ): CsvImportPreview = LoopHabitImporter.parseLoopZipData(habitsLines, checkmarkFiles)

    // ----------------------------------------------------------------------------------
    // SINGLE CSV PARSER (HABITBULL / LOOP HABITS.CSV / GENERIC MATRICES)
    // ----------------------------------------------------------------------------------
    private fun parseSingleCsvFile(context: Context, uri: Uri): CsvImportPreview {
        val lines = context.contentResolver.openInputStream(uri)?.use { inputStream ->
            val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
            readCsvLinesFromReader(reader)
        } ?: emptyList()

        if (lines.isEmpty()) {
            return CsvImportPreview(
                sourceName = "CSV Datei",
                habits = emptyList(),
                totalLogsCount = 0,
                dateRange = "-",
                errorMessage = "Die CSV-Datei ist leer."
            )
        }

        val headerRow = lines.first().map { it.trim() }
        val headerLower = headerRow.map { it.lowercase(Locale.ROOT) }

        // 0. Is this a HabitBuilder habits.csv?
        if (HabitBuilderImporter.isHabitBuilderSingleCsv(headerRow)) {
            return HabitBuilderImporter.parseHabitBuilderSingleCsv(lines)
        }

        // 1. Is this a Loop Habits.csv?
        if (LoopHabitImporter.isLoopHabitsCsvHeader(headerLower)) {
            return parseLoopZipData(lines, emptyMap())
        }

        // 2. Is this a Long-Format CSV (HabitBull / Generic with "Habit Name", "Date", "Value")?
        val habitNameColIdx = headerLower.indexOfFirst { it.contains("habit") || it == "name" || it == "title" || it == "gewohnheit" }
        val dateColIdx = headerLower.indexOfFirst { it.contains("date") || it == "datum" || it == "day" }
        val valueColIdx = headerLower.indexOfFirst { it.contains("value") || it.contains("status") || it.contains("completed") || it == "count" || it == "amount" || it == "ergebnis" || it == "wert" }
        val notesColIdx = headerLower.indexOfFirst { it.contains("note") || it.contains("notiz") || it.contains("comment") }

        if (habitNameColIdx != -1 && dateColIdx != -1) {
            // Standard Row/Long Format
            val habitsMap = mutableMapOf<String, MutableList<ImportedLogData>>()
            val allDates = mutableSetOf<String>()
            var totalLogs = 0

            for (i in 1 until lines.size) {
                val row = lines[i]
                if (row.size <= maxOf(habitNameColIdx, dateColIdx)) continue

                val habitName = row[habitNameColIdx].trim()
                val dateRaw = row[dateColIdx].trim()
                val normDate = normalizeDate(dateRaw) ?: continue

                if (habitName.isBlank()) continue

                val valStr = if (valueColIdx in 0 until row.size) row[valueColIdx].trim() else "1"
                parseGenericLogData(normDate, valStr)?.let { log ->
                    val logsList = habitsMap.getOrPut(habitName) { mutableListOf() }
                    logsList.add(log)
                    allDates.add(normDate)
                    totalLogs++
                }
            }

            val habitsList = habitsMap.entries.toList().mapIndexed { idx, entry ->
                ImportedHabitData(
                    name = entry.key,
                    color = getRandomColorName(idx),
                    logs = entry.value
                )
            }

            val detectedSource = if (lines.first().joinToString().lowercase(Locale.ROOT).contains("bull")) "Bull Habit Tracker (HabitBull)" else "Standard Habit CSV"

            return CsvImportPreview(
                sourceName = detectedSource,
                habits = habitsList,
                totalLogsCount = totalLogs,
                dateRange = formatDateRange(allDates)
            )
        }

        // 3. Is this a Wide / Matrix Format CSV?
        // Case A: Col 0 is Date, Col 1..N are Habit Names
        val firstColIsDate = lines.drop(1).take(5).all { row -> row.isNotEmpty() && normalizeDate(row[0]) != null }
        if (firstColIsDate && headerRow.size > 1) {
            val habitsList = mutableListOf<ImportedHabitData>()
            val habitNames = headerRow.drop(1)
            val allDates = mutableSetOf<String>()
            var totalLogs = 0

            habitNames.forEachIndexed { hIdx, hName ->
                if (hName.isNotBlank()) {
                    val colIdx = hIdx + 1
                    val logs = mutableListOf<ImportedLogData>()

                    for (rIdx in 1 until lines.size) {
                        val row = lines[rIdx]
                        if (row.size > colIdx) {
                            val normDate = normalizeDate(row[0])
                            if (normDate != null) {
                                parseGenericLogData(normDate, row[colIdx])?.let { log ->
                                    logs.add(log)
                                    allDates.add(normDate)
                                }
                            }
                        }
                    }

                    habitsList.add(
                        ImportedHabitData(
                            name = hName.trim(),
                            color = getRandomColorName(hIdx),
                            logs = logs
                        )
                    )
                    totalLogs += logs.size
                }
            }

            return CsvImportPreview(
                sourceName = "Matrix CSV (Datum in Spalte 1)",
                habits = habitsList,
                totalLogsCount = totalLogs,
                dateRange = formatDateRange(allDates)
            )
        }

        // Case B: Col 0 is Habit Name, Col 1..N are Dates
        val headerDates = headerRow.drop(1).map { normalizeDate(it) }
        val headerIsDates = headerDates.count { it != null } >= (headerRow.size - 1) / 2
        if (headerIsDates && headerRow.size > 1) {
            val habitsList = mutableListOf<ImportedHabitData>()
            val allDates = mutableSetOf<String>()
            var totalLogs = 0

            for (rIdx in 1 until lines.size) {
                val row = lines[rIdx]
                if (row.isEmpty()) continue
                val hName = row[0].trim()
                if (hName.isBlank()) continue

                val logs = mutableListOf<ImportedLogData>()
                for (cIdx in 1 until row.size) {
                    val normDate = if (cIdx - 1 < headerDates.size) headerDates[cIdx - 1] else null
                    if (normDate != null) {
                        parseGenericLogData(normDate, row[cIdx])?.let { log ->
                            logs.add(log)
                            allDates.add(normDate)
                        }
                    }
                }

                habitsList.add(
                    ImportedHabitData(
                        name = hName,
                        color = getRandomColorName(rIdx - 1),
                        logs = logs
                    )
                )
                totalLogs += logs.size
            }

            return CsvImportPreview(
                sourceName = "Matrix CSV (Gewohnheit in Spalte 1)",
                habits = habitsList,
                totalLogsCount = totalLogs,
                dateRange = formatDateRange(allDates)
            )
        }

        return CsvImportPreview(
            sourceName = "CSV Datei",
            habits = emptyList(),
            totalLogsCount = 0,
            dateRange = "-",
            errorMessage = "Das CSV-Format konnte nicht erkannt werden. Bitte stelle sicher, dass Spalten für Gewohnheiten und Datum vorhanden sind."
        )
    }

    // ----------------------------------------------------------------------------------
    // HELPERS & PARSING UTILITIES DELEGATED TO CsvImportUtilities
    // ----------------------------------------------------------------------------------

    private fun parseGenericLogData(date: String, rawVal: String): ImportedLogData? {
        val clean = rawVal.trim().trim('"', '\'')
        val lower = clean.lowercase(Locale.ROOT)
        if (lower == "skip" || clean == "3") {
            return ImportedLogData(date = date, value = 0f, isPaused = true)
        }
        val parsedVal = parseLogValue(rawVal)
        return if (parsedVal != 0f) {
            ImportedLogData(date = date, value = parsedVal, isPaused = false)
        } else {
            null
        }
    }

    private fun readCsvLinesFromReader(reader: BufferedReader): List<List<String>> = CsvImportUtilities.readCsvLinesFromReader(reader)
    private fun detectDelimiter(sampleLine: String): Char = CsvImportUtilities.detectDelimiter(sampleLine)
    private fun parseCsvRow(line: String, delimiter: Char): List<String> = CsvImportUtilities.parseCsvRow(line, delimiter)
    private fun normalizeDate(rawDateStr: String): String? = CsvImportUtilities.normalizeDate(rawDateStr)
    private fun parseLogValue(rawVal: String): Float = CsvImportUtilities.parseLogValue(rawVal)
    private fun formatDateRange(dates: Set<String>): String = CsvImportUtilities.formatDateRange(dates)
    private fun formatDateDisplay(dateStr: String): String = CsvImportUtilities.formatDateDisplay(dateStr)
    private fun getRandomColorName(index: Int): String = CsvImportUtilities.getRandomColorName(index)
    private fun mapHexToColorName(hex: String, index: Int): String = CsvImportUtilities.mapHexToColorName(hex, index)
    private fun getFileNameFromUri(context: Context, uri: Uri): String = CsvImportUtilities.getFileNameFromUri(context, uri)
}

