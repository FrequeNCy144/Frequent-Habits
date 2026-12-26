package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import com.example.data.obsidian.ObsidianMarkdownFormatter
import com.example.data.obsidian.ObsidianSyncOptions
import com.example.data.sync.SyncMergeEngine
import com.example.data.sync.SyncTombstoneManager
import com.example.data.sync.WebDavSyncZipHelper
import android.net.Uri
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExportAndSyncMoonTest {

    private lateinit var context: Context

    private fun millisFor(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        clearState()
    }

    @After
    fun tearDown() {
        clearState()
    }

    private fun clearState() {
        runBlocking {
            val db = AppDatabase.getDatabase(context)
            db.habitDao().clearAllLogs()
            db.habitDao().clearAllHabits()
            db.habitDao().clearAllDailyNotes()
            db.habitDao().clearAllTimeCapsuleNotes()
            db.habitDao().clearAllMilestoneRewards()
        }
        listOf(
            "habits_settings",
            "habit_app_prefs",
            "sync_tombstones_prefs",
            "obsidian_sync_prefs",
            "habit_prefs",
            "audio_soundscape_prefs"
        ).forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
        }
        EffectiveDateHelper.setDayStartHour(context, 0)
        PendingWindowPreferences.setWindowDays(context, PendingWindowPreferences.DEFAULT_WINDOW_DAYS)
        FolderStorageHelper.reload(context)
    }

    @Test
    fun backupJsonAndZipRoundTrip_preservesMoonLogsPendingWindowAndDayStart() = runBlocking {
        val db = AppDatabase.getDatabase(context)
        val dao = db.habitDao()
        val today = LocalDate.of(2026, 6, 18)
        val startMs = millisFor(today.minusDays(10))
        val uuid = UUID.randomUUID().toString()

        val habit = Habit(
            id = 10,
            name = "Workout 3x/Week",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs,
            scheduleExceptions = """[{"type":"BONUS","activeDate":"2026-06-17"}]""",
            syncUuid = uuid,
            updatedAt = 5000L
        )
        dao.insertHabit(habit)

        // Completed Mon, Tue, Wed + Moon (-3f) on Thu + MinimalViable on Fri
        dao.insertLog(HabitLog(id = 1, habitId = 10, date = "2026-06-15", value = -2f, timestamp = 1000L))
        dao.insertLog(HabitLog(id = 2, habitId = 10, date = "2026-06-16", value = -2f, timestamp = 2000L))
        dao.insertLog(HabitLog(id = 3, habitId = 10, date = "2026-06-17", value = -2f, isMinimalViable = true, timestamp = 3000L))
        dao.insertLog(HabitLog(id = 4, habitId = 10, date = "2026-06-18", value = -3f, timestamp = 4000L))

        PendingWindowPreferences.setWindowDays(context, 14)
        EffectiveDateHelper.setDayStartHour(context, 4)

        val zipBytesOut = ByteArrayOutputStream()
        assertTrue(BackupArchiveHelper.exportBackupToOutputStream(context, zipBytesOut))
        val zipBytes = zipBytesOut.toByteArray()
        assertTrue(zipBytes.isNotEmpty())

        // Reset DB and preferences cleanly before restore
        clearState()
        assertEquals(7, PendingWindowPreferences.currentWindowDays())
        assertEquals(0, EffectiveDateHelper.getDayStartHour())
        assertTrue(dao.getAllHabitsRaw().isEmpty())

        val (restoredOk, msg) = BackupArchiveHelper.restoreDatabaseFromInputStreamDetailed(
            context,
            ByteArrayInputStream(zipBytes)
        )
        assertTrue("Restore failed: $msg", restoredOk)

        val restoredHabits = dao.getAllHabitsRaw()
        assertEquals(1, restoredHabits.size)
        assertEquals(habit.scheduleExceptions, restoredHabits.first().scheduleExceptions)
        assertEquals(uuid, restoredHabits.first().syncUuid)

        val restoredLogs = dao.getAllLogsRaw().associateBy { it.date }
        assertEquals(4, restoredLogs.size)
        assertEquals(-3f, restoredLogs["2026-06-18"]!!.value, 0.001f)
        assertTrue(restoredLogs["2026-06-17"]!!.isMinimalViable)

        assertEquals(14, PendingWindowPreferences.currentWindowDays())
        assertEquals(14, PendingWindowPreferences.getWindowDays(context))
        assertEquals(4, EffectiveDateHelper.getDayStartHour())
    }

    @Test
    fun webDavSyncMerge_syncsMoonLogsPendingWindowAndTombstones() = runBlocking {
        val db = AppDatabase.getDatabase(context)
        val dao = db.habitDao()
        val habitUuid = "habit-uuid-moon-sync"
        val startMs = millisFor(LocalDate.of(2026, 6, 1))

        val now = System.currentTimeMillis()
        val localHabitId = dao.insertHabit(
            Habit(
                name = "Run 3x",
                type = "BINARY",
                frequency = "TIMES_WEEKLY",
                specificDays = "3:calendar",
                startDate = startMs,
                createdAt = startMs,
                syncUuid = habitUuid,
                updatedAt = now + 1000L
            )
        ).toInt()

        // Local device has older completion on 2026-06-18 and an even older log on 2026-06-19
        dao.insertLog(HabitLog(habitId = localHabitId, date = "2026-06-18", value = -2f, timestamp = now + 1000L))
        dao.insertLog(HabitLog(habitId = localHabitId, date = "2026-06-19", value = -3f, timestamp = now + 1000L))

        val remoteJson = """
            {
              "version": 4,
              "habits": [
                {
                  "id": 99,
                  "name": "Run 3x",
                  "type": "BINARY",
                  "frequency": "TIMES_WEEKLY",
                  "specificDays": "3:calendar",
                  "startDate": $startMs,
                  "createdAt": $startMs,
                  "syncUuid": "$habitUuid",
                  "updatedAt": ${now + 2000L}
                }
              ],
              "logs": [
                {
                  "id": 1,
                  "habitId": 99,
                  "habitSyncUuid": "$habitUuid",
                  "habitName": "Run 3x",
                  "date": "2026-06-18",
                  "value": -3.0,
                  "timestamp": ${now + 5000L},
                  "isPaused": false,
                  "isMinimalViable": false
                },
                {
                  "id": 2,
                  "habitId": 99,
                  "habitSyncUuid": "$habitUuid",
                  "habitName": "Run 3x",
                  "date": "2026-06-20",
                  "value": -3.0,
                  "timestamp": ${now + 6000L},
                  "isPaused": false,
                  "isMinimalViable": false
                }
              ],
              "dailyNotes": [],
              "timeCapsuleNotes": [],
              "milestoneRewards": [],
              "settings": {
                "day_start_hour": 3,
                "pending_window_days": 14,
                "settings_updated_at": ${now + 9000L}
              },
              "tombstones": [
                {
                  "type": "LOG",
                  "key": "${habitUuid}_2026-06-19",
                  "deletedAt": ${now + 7000L}
                }
              ]
            }
        """.trimIndent()

        val mergeResult = SyncMergeEngine.mergeRemoteJsonWithLocalDb(context, remoteJson)
        assertTrue("Merge failed: ${mergeResult.error}", mergeResult.success)

        val logsByDate = dao.getAllLogsRaw().associateBy { it.date }
        // 2026-06-18 was overwritten by newer Moon (-3f)
        assertEquals(-3f, logsByDate["2026-06-18"]!!.value, 0.001f)
        // 2026-06-19 was deleted via tombstone
        assertNull(logsByDate["2026-06-19"])
        // 2026-06-20 Moon (-3f) was inserted from remote
        assertEquals(-3f, logsByDate["2026-06-20"]!!.value, 0.001f)

        // Merged JSON retains Moon logs and new settings
        val merged = mergeResult.mergedJson!!
        assertTrue(merged.contains("\"pending_window_days\": 14") || merged.contains("\"pending_window_days\":14"))
        assertEquals(14, PendingWindowPreferences.currentWindowDays())
        assertEquals(3, EffectiveDateHelper.getDayStartHour())
    }

    @Test
    fun obsidianMarkdownFormatter_rendersMoonRestPastAutoRestAndExplicitFailAccurately() {
        val mon = LocalDate.of(2026, 6, 15)
        val thu = LocalDate.of(2026, 6, 18)
        val fri = LocalDate.of(2026, 6, 19)
        val sat = LocalDate.of(2026, 6, 20)
        val startMs = millisFor(mon)

        val periodicBinary = Habit(
            id = 1,
            name = "Gym 3x",
            type = "BINARY",
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )
        val periodicNumber = Habit(
            id = 2,
            name = "Pages 3x",
            type = "NUMBER",
            unit = "p",
            targetValue = 10f,
            frequency = "TIMES_WEEKLY",
            specificDays = "3:calendar",
            startDate = startMs,
            createdAt = startMs
        )

        val allLogs = listOf(
            // Habit 1: Mon..Wed completed; Thu explicit Moon (-3f); Fri unlogged past day; Sat (today) explicit Fail (-1f)
            HabitLog(habitId = 1, date = "2026-06-15", value = -2f),
            HabitLog(habitId = 1, date = "2026-06-16", value = -2f),
            HabitLog(habitId = 1, date = "2026-06-17", value = -2f),
            HabitLog(habitId = 1, date = "2026-06-18", value = -3f),
            HabitLog(habitId = 1, date = "2026-06-20", value = -1f),
            // Habit 2: Mon..Wed completed; Thu unlogged; Sat (today) no log yet
            HabitLog(habitId = 2, date = "2026-06-15", value = 10f),
            HabitLog(habitId = 2, date = "2026-06-16", value = 10f),
            HabitLog(habitId = 2, date = "2026-06-17", value = 10f)
        )

        val options = ObsidianSyncOptions(totalStrengthScore = 95, perfectDaysStreak = 5, longestPerfectDaysStreak = 5)
        val habits = listOf(periodicBinary, periodicNumber)

        // 1) Check Thu (explicit -3f on Gym 3x, past unlogged auto-rest on Pages 3x)
        val thuMarkdown = ObsidianMarkdownFormatter.formatDayMarkdown(
            date = thu,
            habits = habits,
            logs = allLogs,
            options = options,
            lang = "de",
            todayStr = sat.toString()
        )
        assertTrue(thuMarkdown.contains("> - 🌙 **Gym 3x** · `Ruhetag`"))
        assertTrue(thuMarkdown.contains("> - 🌙 **Pages 3x** · `Ruhetag`"))
        assertTrue(thuMarkdown.contains("habits_rate: 100"))
        assertTrue(thuMarkdown.contains("habit_gym_3x: true"))
        // Numeric YAML key remains 0 (not -3 or string)
        assertTrue(thuMarkdown.contains("habit_pages_3x: 0"))

        // 2) Check Fri (past unlogged day after weekly goal met -> Moon Ruhetag)
        val friMarkdown = ObsidianMarkdownFormatter.formatDayMarkdown(
            date = fri,
            habits = habits,
            logs = allLogs,
            options = options,
            lang = "de",
            todayStr = sat.toString()
        )
        assertTrue(friMarkdown.contains("> - 🌙 **Gym 3x** · `Ruhetag`"))

        // 3) Check Sat (today): Gym 3x explicitly failed (-1f) -> ❌ and false; Pages 3x unlogged today -> 🟢 Periodenziel
        val satMarkdown = ObsidianMarkdownFormatter.formatDayMarkdown(
            date = sat,
            habits = habits,
            logs = allLogs,
            options = options,
            lang = "de",
            todayStr = sat.toString()
        )
        assertTrue(satMarkdown.contains("> - ❌ **Gym 3x**"))
        assertTrue(satMarkdown.contains("> - 🟢 **Pages 3x** · `Periodenziel`"))
        assertTrue(satMarkdown.contains("habits_rate: 50"))
        assertTrue(satMarkdown.contains("habit_gym_3x: false"))
    }

    @Test
    fun webDavSyncMerge_remapsFoldersStacksAndClearsTombstonedFolders() = runBlocking {
        val db = AppDatabase.getDatabase(context)
        val dao = db.habitDao()
        val now = System.currentTimeMillis()
        val startMs = millisFor(LocalDate.of(2026, 6, 1))

        // Local device has its own Folder #1 (different syncUuid than remote Folder #1)
        val localFolder = HabitFolder(
            id = 1,
            name = "Local Morning",
            syncUuid = "folder-uuid-local-1",
            updatedAt = now
        )
        FolderStorageHelper.saveFolders(context, listOf(localFolder))

        val parentRemoteUuid = "habit-uuid-parent-remote"
        val childRemoteUuid = "habit-uuid-child-remote"
        val tombstonedFolderUuid = "folder-uuid-deleted"
        val remoteFolderUuid = "folder-uuid-remote-fitness"

        // Remote device also assigned id=1 to Fitness, id=2 to Deleted Folder, and stacks Child(id=50) -> Parent(id=40)
        val remoteJson = """
            {
              "version": 4,
              "folders": [
                {
                  "id": 1,
                  "name": "Remote Fitness",
                  "icon": "fitness",
                  "color": "emerald",
                  "isCollapsed": false,
                  "sortOrder": 1,
                  "syncUuid": "$remoteFolderUuid",
                  "updatedAt": ${now + 2000L}
                },
                {
                  "id": 2,
                  "name": "Deleted Folder",
                  "syncUuid": "$tombstonedFolderUuid",
                  "updatedAt": ${now + 1000L}
                }
              ],
              "habits": [
                {
                  "id": 40,
                  "name": "Warmup",
                  "type": "BINARY",
                  "frequency": "DAILY",
                  "folderId": 1,
                  "startDate": $startMs,
                  "createdAt": $startMs,
                  "syncUuid": "$parentRemoteUuid",
                  "updatedAt": ${now + 3000L}
                },
                {
                  "id": 50,
                  "name": "Pushups",
                  "type": "BINARY",
                  "frequency": "DAILY",
                  "folderId": 2,
                  "stackedOnHabitId": 40,
                  "startDate": $startMs,
                  "createdAt": $startMs,
                  "syncUuid": "$childRemoteUuid",
                  "updatedAt": ${now + 3000L}
                }
              ],
              "logs": [],
              "tombstones": [
                {
                  "type": "FOLDER",
                  "key": "$tombstonedFolderUuid",
                  "deletedAt": ${now + 5000L}
                }
              ]
            }
        """.trimIndent()

        val result = SyncMergeEngine.mergeRemoteJsonWithLocalDb(context, remoteJson)
        assertTrue("Merge failed: ${result.error}", result.success)

        val folders = FolderStorageHelper.loadFolders(context)
        assertEquals(2, folders.size)
        val mergedLocal = folders.first { it.syncUuid == "folder-uuid-local-1" }
        val mergedRemote = folders.first { it.syncUuid == remoteFolderUuid }
        assertNotEquals(mergedLocal.id, mergedRemote.id)

        val habitsByUuid = dao.getAllHabitsRaw().associateBy { it.syncUuid }
        val warmup = habitsByUuid[parentRemoteUuid]!!
        val pushups = habitsByUuid[childRemoteUuid]!!

        // Warmup must point to the newly allocated local folder ID for Remote Fitness, not Local Morning (#1)
        assertEquals(mergedRemote.id, warmup.folderId)
        // Pushups folder was tombstoned -> cleared to null; stackedOnHabitId remapped from remote 40 -> local warmup.id
        assertNull(pushups.folderId)
        assertEquals(warmup.id, pushups.stackedOnHabitId)
    }

    @Test
    fun webDavSyncZipHelper_preventsZipSlipAndPrioritizesBackupJson() = runBlocking {
        val tempZip = File(context.cacheDir, "test_sync_zip_security.zip")
        val evilOutsideFile = File(context.filesDir, "evil_escape.mp3")
        val audioDir = File(context.filesDir, "audios")
        evilOutsideFile.delete()
        audioDir.deleteRecursively()

        try {
            ZipOutputStream(tempZip.outputStream()).use { zos ->
                zos.putNextEntry(ZipEntry("other.json"))
                zos.write("""{"wrong":true}""".toByteArray())
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("backup.json"))
                zos.write("""{"version":4,"habits":[]}""".toByteArray())
                zos.closeEntry()

                zos.putNextEntry(ZipEntry("audios/../../evil_escape.mp3"))
                zos.write(byteArrayOf(1, 2, 3, 4))
                zos.closeEntry()
            }

            val extracted = WebDavSyncZipHelper.extractSyncZipFile(context, tempZip)
            assertEquals("""{"version":4,"habits":[]}""", extracted.jsonString)
            assertFalse("Zip-Slip must not write outside audios directory", evilOutsideFile.exists())
            assertTrue("Sanitized filename should land inside audios/", File(audioDir, "evil_escape.mp3").exists())
        } finally {
            tempZip.delete()
            evilOutsideFile.delete()
            audioDir.deleteRecursively()
        }
    }

    @Test
    fun csvAndHabitBuilderImport_preservesSkipArchivedAndRejectsInvalidDates() = runBlocking {
        val csvFile = File(context.cacheDir, "test_import_skip.csv")
        try {
            csvFile.writeText(
                """
                Habit Name,Date,Value
                Meditation,2026-06-18,1
                Meditation,2026-06-19,1
                Meditation,2026-02-30,1
                Meditation,2026-06-19,skip
                """.trimIndent()
            )
            val preview = CsvImporter.analyzeFile(context, Uri.fromFile(csvFile))
            assertNull(preview.errorMessage)
            assertEquals(1, preview.habits.size)
            // Invalid date 2026-02-30 rejected; skip preserved as paused
            assertTrue(preview.habits.first().logs.none { it.date == "2026-02-30" })
            assertTrue(preview.habits.first().logs.any { it.date == "2026-06-19" && it.isPaused })

            assertTrue(CsvImporter.importDataToDatabase(context, preview, replaceExisting = true))

            // Second additive import updating the same date overwrites existing log instead of duplicating
            assertTrue(CsvImporter.importDataToDatabase(context, preview, replaceExisting = false))
            val dao = AppDatabase.getDatabase(context).habitDao()
            val logs = dao.getAllLogsRaw()
            assertEquals(2, logs.size)
            assertTrue(logs.first { it.date == "2026-06-19" }.isPaused)

            // HabitBuilder archived flag preserved
            val hbPreview = HabitBuilderImporter.parseHabitBuilderSingleCsv(
                listOf(
                    listOf("id", "name", "color", "order", "archived", "notes"),
                    listOf("1", "Old Habit", "0", "0", "true", "done")
                )
            )
            assertEquals(1, hbPreview.habits.size)
            assertTrue(hbPreview.habits.first().isArchived)
        } finally {
            csvFile.delete()
        }
    }

    @Test
    fun backupRestore_restoresFoldersWhenSettingsOmittedAndUpdatesFlow() = runBlocking {
        val now = System.currentTimeMillis()
        val jsonWithoutSettings = """
            {
              "version": 4,
              "habits": [
                {
                  "id": 1,
                  "name": "Stretch",
                  "folderId": 7
                }
              ],
              "folders": [
                {
                  "id": 7,
                  "name": "Body",
                  "icon": "fitness",
                  "color": "blue",
                  "isCollapsed": false,
                  "sortOrder": 0,
                  "syncUuid": "folder-body-7",
                  "updatedAt": $now
                }
              ]
            }
        """.trimIndent()

        val (ok, msg) = BackupManager.restoreDatabaseFromJsonDetailed(context, jsonWithoutSettings)
        assertTrue("Restore failed: $msg", ok)
        assertEquals(1, FolderStorageHelper.foldersFlow.value.size)
        assertEquals("Body", FolderStorageHelper.foldersFlow.value.first().name)
        assertEquals(7, FolderStorageHelper.foldersFlow.value.first().id)
    }
}
