package com.example.data

import android.content.Context
import com.example.data.sync.SyncTombstoneManager
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class HabitRepository(private val habitDao: HabitDao, private val context: Context? = null) {

    var onDataChanged: (() -> Unit)? = null

    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    suspend fun getAllHabitsRaw(): List<Habit> = habitDao.getAllHabitsRaw()
    val allLogs: Flow<List<HabitLog>> = habitDao.getAllLogs()
    val allDailyNotes: Flow<List<DailyNote>> = habitDao.getAllDailyNotes()

    fun getDailyNote(date: String): Flow<DailyNote?> = habitDao.getDailyNote(date)

    suspend fun getDailyNoteRaw(date: String): DailyNote? = habitDao.getDailyNoteRaw(date)

    suspend fun saveDailyNote(date: String, content: String) {
        val now = System.currentTimeMillis()
        if (content.trim().isEmpty()) {
            val existing = habitDao.getDailyNoteRaw(date)
            if (existing != null) {
                habitDao.deleteDailyNote(existing)
                context?.let { SyncTombstoneManager.recordDailyNoteTombstone(it, date) }
            }
        } else {
            habitDao.insertDailyNote(DailyNote(date, content, updatedAt = now))
        }
        onDataChanged?.invoke()
    }

    fun getHabitById(id: Int): Flow<Habit?> = habitDao.getHabitById(id)

    suspend fun getHabitByIdSuspend(id: Int): Habit? = habitDao.getHabitByIdSuspend(id)

    suspend fun insertHabit(habit: Habit): Long {
        val uuid = if (habit.syncUuid.isNotBlank()) habit.syncUuid else UUID.randomUUID().toString()
        val prepared = habit.copy(syncUuid = uuid, updatedAt = System.currentTimeMillis())
        val result = habitDao.insertHabit(prepared)
        onDataChanged?.invoke()
        return result
    }

    suspend fun updateHabit(habit: Habit) {
        val uuid = if (habit.syncUuid.isNotBlank()) habit.syncUuid else UUID.randomUUID().toString()
        val prepared = habit.copy(syncUuid = uuid, updatedAt = System.currentTimeMillis())
        habitDao.updateHabit(prepared)
        onDataChanged?.invoke()
    }

    suspend fun updateHabits(habits: List<Habit>) {
        if (habits.isEmpty()) return
        val now = System.currentTimeMillis()
        val prepared = habits.map { habit ->
            val uuid = if (habit.syncUuid.isNotBlank()) habit.syncUuid else UUID.randomUUID().toString()
            habit.copy(syncUuid = uuid, updatedAt = now)
        }
        habitDao.updateHabits(prepared)
        onDataChanged?.invoke()
    }
    
    suspend fun updateHabitSortOrders(orders: List<Pair<Int, Int>>) {
        val now = System.currentTimeMillis()
        habitDao.updateHabitSortOrders(orders, now)
        onDataChanged?.invoke()
    }

    suspend fun deleteHabit(habit: Habit) {
        context?.let { SyncTombstoneManager.recordHabitTombstone(it, habit.syncUuid, habit.id) }
        habitDao.deleteHabit(habit)
        onDataChanged?.invoke()
    }

    suspend fun deleteHabitById(id: Int) {
        val habit = habitDao.getHabitByIdSuspend(id)
        if (habit != null) {
            context?.let { SyncTombstoneManager.recordHabitTombstone(it, habit.syncUuid, habit.id) }
        } else {
            context?.let { SyncTombstoneManager.recordHabitTombstone(it, "", id) }
        }
        habitDao.deleteHabitById(id)
        onDataChanged?.invoke()
    }

    fun getLogsForDate(date: String): Flow<List<HabitLog>> = habitDao.getLogsForDate(date)

    fun getLogsForHabit(habitId: Int): Flow<List<HabitLog>> = habitDao.getLogsForHabit(habitId)

    suspend fun getLogsForHabitRaw(habitId: Int): List<HabitLog> = habitDao.getLogsForHabitRaw(habitId)

    suspend fun getLogsForHabitOnDate(habitId: Int, date: String): List<HabitLog> =
        habitDao.getLogsForHabitOnDate(habitId, date)

    suspend fun getLogsForDateRaw(date: String): List<HabitLog> =
        habitDao.getLogsForDateRaw(date)

    suspend fun logHabit(habitId: Int, date: String, value: Float) {
        val habit = habitDao.getHabitByIdSuspend(habitId)
        if (habit != null && context != null) {
            if (habit.syncUuid.isNotBlank()) SyncTombstoneManager.removeTombstone(context, "LOG", "${habit.syncUuid}_${date}")
            SyncTombstoneManager.removeTombstone(context, "LOG", "${habitId}_${date}")
        }
        habitDao.logHabitTransaction(habitId, date, value)
        onDataChanged?.invoke()
    }

    suspend fun togglePauseHabit(habitId: Int, date: String) {
        habitDao.togglePauseHabitTransaction(habitId, date)
        onDataChanged?.invoke()
    }

    suspend fun setPauseStateForHabit(habitId: Int, date: String, shouldPause: Boolean) {
        habitDao.setPauseStateForHabit(habitId, date, shouldPause)
        onDataChanged?.invoke()
    }

    suspend fun setSickStateForHabit(habitId: Int, date: String, isSick: Boolean) {
        habitDao.setSickStateForHabit(habitId, date, isSick)
        onDataChanged?.invoke()
    }

    suspend fun toggleMinimalViableHabit(habitId: Int, date: String) {
        habitDao.toggleMinimalViableHabitTransaction(habitId, date)
        onDataChanged?.invoke()
    }

    suspend fun setMinimalViableStateForHabit(habitId: Int, date: String, shouldMinimalViable: Boolean) {
        habitDao.setMinimalViableStateForHabit(habitId, date, shouldMinimalViable)
        onDataChanged?.invoke()
    }

    suspend fun deleteLogsBeforeDate(habitId: Int, cutoffDateStr: String) {
        val habit = habitDao.getHabitByIdSuspend(habitId)
        val logsToPurge = habitDao.getLogsForHabitRaw(habitId).filter { it.date < cutoffDateStr }
        for (log in logsToPurge) {
            if (habit != null && habit.syncUuid.isNotBlank() && context != null) {
                SyncTombstoneManager.recordLogTombstone(context, habit.syncUuid, log.date)
            } else if (context != null) {
                SyncTombstoneManager.recordLogTombstone(context, habitId.toString(), log.date)
            }
            habitDao.deleteLog(log)
        }
        onDataChanged?.invoke()
    }

    suspend fun migrateLogsOnHabitTypeOrDirectionChange(oldHabit: Habit, newHabit: Habit) {
        if (oldHabit.type == newHabit.type && oldHabit.isNegative == newHabit.isNegative) return
        val existingLogs = habitDao.getLogsForHabitRaw(newHabit.id)
        if (existingLogs.isEmpty()) return

        val now = System.currentTimeMillis()
        for (log in existingLogs) {
            if (log.isPaused || log.value == -3f || log.value == -1f) continue

            when {
                oldHabit.type == "BINARY" && newHabit.type == "NUMBER" -> {
                    when {
                        oldHabit.isNegative && log.value > 0f -> {
                            habitDao.insertLog(log.copy(value = -1f, timestamp = now))
                        }
                        log.value == -2f || (!oldHabit.isNegative && log.value > 0f) -> {
                            val newVal = if (newHabit.isNegative) -2f else newHabit.targetValue.coerceAtLeast(0.01f)
                            habitDao.insertLog(log.copy(value = newVal, timestamp = now))
                        }
                    }
                }
                oldHabit.type == "NUMBER" && newHabit.type == "BINARY" -> {
                    when {
                        isLogCompleted(oldHabit, log) -> {
                            habitDao.insertLog(log.copy(value = -2f, timestamp = now))
                        }
                        log.value != 0f -> {
                            habitDao.insertLog(log.copy(value = -1f, timestamp = now))
                        }
                        else -> {
                            habitDao.deleteLog(log)
                        }
                    }
                }
                oldHabit.type == "BINARY" && newHabit.type == "BINARY" && oldHabit.isNegative != newHabit.isNegative -> {
                    if (!oldHabit.isNegative && log.value > 0f) {
                        habitDao.insertLog(log.copy(value = -2f, timestamp = now))
                    }
                }
            }
        }
        onDataChanged?.invoke()
    }

    suspend fun unlogHabit(habitId: Int, date: String) {
        val habit = habitDao.getHabitByIdSuspend(habitId)
        if (habit != null && context != null) {
            if (habit.syncUuid.isNotBlank()) SyncTombstoneManager.recordLogTombstone(context, habit.syncUuid, date)
            SyncTombstoneManager.recordLogTombstone(context, habitId.toString(), date)
        }
        habitDao.unlogHabitTransaction(habitId, date)
        onDataChanged?.invoke()
    }

    fun getTimeCapsuleNote(type: String, targetPeriod: String): Flow<TimeCapsuleNote?> =
        habitDao.getTimeCapsuleNote(type, targetPeriod)

    suspend fun getTimeCapsuleNoteRaw(type: String, targetPeriod: String): TimeCapsuleNote? =
        habitDao.getTimeCapsuleNoteRaw(type, targetPeriod)

    suspend fun saveTimeCapsuleNote(type: String, targetPeriod: String, content: String) {
        val now = System.currentTimeMillis()
        if (content.trim().isEmpty()) {
            val existing = habitDao.getTimeCapsuleNoteRaw(type, targetPeriod)
            if (existing != null) {
                habitDao.deleteTimeCapsuleNote(existing)
                context?.let { SyncTombstoneManager.recordTimeCapsuleTombstone(it, type, targetPeriod) }
            }
        } else {
            val existing = habitDao.getTimeCapsuleNoteRaw(type, targetPeriod)
            if (existing != null) {
                habitDao.insertTimeCapsuleNote(existing.copy(content = content, updatedAt = now))
            } else {
                habitDao.insertTimeCapsuleNote(TimeCapsuleNote(type = type, targetPeriod = targetPeriod, content = content, createdAt = now, updatedAt = now))
            }
        }
        onDataChanged?.invoke()
    }

    suspend fun clearAllData() {
        habitDao.clearAllLogs()
        habitDao.clearAllHabits()
        habitDao.clearAllTimeCapsuleNotes()
        habitDao.clearAllDailyNotes()
        habitDao.clearAllMilestoneRewards()
        onDataChanged?.invoke()
    }

    // Milestone Rewards
    val allMilestoneRewards: Flow<List<MilestoneReward>> = habitDao.getAllMilestoneRewards()
    suspend fun getAllMilestoneRewardsRaw(): List<MilestoneReward> = habitDao.getAllMilestoneRewardsRaw()
    fun getMilestoneRewardsForHabit(habitId: Int): Flow<List<MilestoneReward>> = habitDao.getMilestoneRewardsForHabit(habitId)
    suspend fun insertMilestoneReward(reward: MilestoneReward) {
        val uuid = if (reward.syncUuid.isNotBlank()) reward.syncUuid else UUID.randomUUID().toString()
        habitDao.insertMilestoneReward(reward.copy(syncUuid = uuid, updatedAt = System.currentTimeMillis()))
        onDataChanged?.invoke()
    }
    suspend fun updateMilestoneReward(reward: MilestoneReward) {
        val uuid = if (reward.syncUuid.isNotBlank()) reward.syncUuid else UUID.randomUUID().toString()
        habitDao.updateMilestoneReward(reward.copy(syncUuid = uuid, updatedAt = System.currentTimeMillis()))
        onDataChanged?.invoke()
    }
    suspend fun deleteMilestoneReward(reward: MilestoneReward) {
        context?.let { SyncTombstoneManager.recordTombstone(it, "MILESTONE", reward.syncUuid.ifBlank { "${reward.habitId}_${reward.rewardText}" }) }
        habitDao.deleteMilestoneReward(reward)
        onDataChanged?.invoke()
    }
    suspend fun deleteMilestoneRewardsForHabit(habitId: Int) {
        habitDao.deleteMilestoneRewardsForHabit(habitId)
        onDataChanged?.invoke()
    }

    private fun isMeaningfulLogForMigration(log: HabitLog): Boolean {
        return log.isPaused || log.isMinimalViable || (log.value != 0f && log.value != -3f)
    }

    suspend fun countEntriesOnDate(dateStr: String): Pair<Int, Int> {
        val meaningfulLogsCount = habitDao.getLogsForDateRaw(dateStr)
            .count { isMeaningfulLogForMigration(it) }
        val note = habitDao.getDailyNoteRaw(dateStr)
        val noteCount = if (note != null && note.content.isNotBlank()) 1 else 0
        val targetDate = try { java.time.LocalDate.parse(dateStr) } catch (_: Exception) { null }
        val allHabits = habitDao.getAllHabitsRaw()
        val exceptionsCount = allHabits.sumOf { habit ->
            HabitScheduleExceptionHelper.parseExceptions(habit)
                .count { it.activeDate == dateStr }
        }
        val habitsCount = if (targetDate != null) {
            allHabits.count { habit ->
                val validStart = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
                val startLocal = java.time.Instant.ofEpochMilli(validStart)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                startLocal == targetDate
            }
        } else 0
        return (meaningfulLogsCount + noteCount + exceptionsCount) to habitsCount
    }

    suspend fun migrateEntriesToDate(fromDateStr: String, toDateStr: String) {
        if (fromDateStr == toDateStr) return
        val fromLogs = habitDao.getLogsForDateRaw(fromDateStr)
        val now = System.currentTimeMillis()
        for (log in fromLogs) {
            val habit = habitDao.getHabitByIdSuspend(log.habitId)
            habitDao.deleteLog(log)
            if (habit != null && context != null) {
                if (habit.syncUuid.isNotBlank()) SyncTombstoneManager.recordLogTombstone(context, habit.syncUuid, fromDateStr)
                SyncTombstoneManager.recordLogTombstone(context, log.habitId.toString(), fromDateStr)
            }
            if (!isMeaningfulLogForMigration(log)) {
                continue
            }

            if (habit != null && context != null) {
                if (habit.syncUuid.isNotBlank()) SyncTombstoneManager.removeTombstone(context, "LOG", "${habit.syncUuid}_${toDateStr}")
                SyncTombstoneManager.removeTombstone(context, "LOG", "${log.habitId}_${toDateStr}")
            }

            val existingOnTarget = habitDao.getLogsForHabitOnDate(log.habitId, toDateStr).firstOrNull()
            when {
                existingOnTarget == null -> {
                    habitDao.insertLog(log.copy(id = 0, date = toDateStr, timestamp = now))
                }
                !isMeaningfulLogForMigration(existingOnTarget) -> {
                    habitDao.insertLog(
                        existingOnTarget.copy(
                            value = log.value,
                            isPaused = log.isPaused,
                            isMinimalViable = log.isMinimalViable,
                            timestamp = now
                        )
                    )
                }
                habit != null &&
                    habit.type == "NUMBER" &&
                    !habit.isNegative &&
                    !existingOnTarget.isPaused &&
                    !log.isPaused &&
                    existingOnTarget.value > 0f &&
                    log.value > 0f -> {
                    habitDao.insertLog(
                        existingOnTarget.copy(
                            value = existingOnTarget.value + log.value,
                            isMinimalViable = existingOnTarget.isMinimalViable || log.isMinimalViable,
                            timestamp = now
                        )
                    )
                }
            }
        }

        val fromNote = habitDao.getDailyNoteRaw(fromDateStr)
        if (fromNote != null && fromNote.content.isNotBlank()) {
            val toNote = habitDao.getDailyNoteRaw(toDateStr)
            val merged = when {
                toNote == null || toNote.content.isBlank() -> fromNote.content
                toNote.content.trim() == fromNote.content.trim() -> toNote.content
                else -> "${toNote.content}\n\n${fromNote.content}"
            }
            habitDao.insertDailyNote(DailyNote(toDateStr, merged, updatedAt = now))
            habitDao.deleteDailyNote(fromNote)
            context?.let { SyncTombstoneManager.recordDailyNoteTombstone(it, fromDateStr) }
        }

        val fromLocal = try { java.time.LocalDate.parse(fromDateStr) } catch (_: Exception) { null }
        val toLocal = try { java.time.LocalDate.parse(toDateStr) } catch (_: Exception) { null }
        if (fromLocal != null && toLocal != null) {
            val newStartMillis = EffectiveDateHelper.dateToEpochMillisNoon(toLocal)
            habitDao.getAllHabitsRaw().forEach { habit ->
                var updatedHabit = habit
                var changed = false

                val validStart = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
                val startLocal = java.time.Instant.ofEpochMilli(validStart)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                if (startLocal == fromLocal) {
                    updatedHabit = updatedHabit.copy(startDate = newStartMillis)
                    changed = true
                }

                val activeExceptions = HabitScheduleExceptionHelper.parseExceptions(updatedHabit)
                    .filter { it.activeDate == fromDateStr }
                if (activeExceptions.isNotEmpty()) {
                    for (ex in activeExceptions) {
                        val cleaned = HabitScheduleExceptionHelper.withoutExceptionOnDate(updatedHabit, fromDateStr)
                        updatedHabit = when {
                            ex.type == HabitScheduleExceptionHelper.TYPE_SWAP &&
                                !ex.replacedDate.isNullOrBlank() &&
                                ex.replacedDate != toDateStr -> {
                                HabitScheduleExceptionHelper.withAddedSwap(cleaned, toDateStr, ex.replacedDate)
                            }
                            ex.type == HabitScheduleExceptionHelper.TYPE_BONUS &&
                                !isHabitActiveOnBaseSchedule(cleaned, toDateStr, emptyList()) &&
                                !HabitScheduleExceptionHelper.hasAnyExceptionOnDate(cleaned, toDateStr) -> {
                                HabitScheduleExceptionHelper.withAddedBonus(cleaned, toDateStr)
                            }
                            else -> cleaned
                        }
                        changed = true
                    }
                }

                if (changed) {
                    val uuid = if (updatedHabit.syncUuid.isNotBlank()) updatedHabit.syncUuid else UUID.randomUUID().toString()
                    habitDao.updateHabit(updatedHabit.copy(syncUuid = uuid, updatedAt = now))
                }
            }
        }
        onDataChanged?.invoke()
    }
}
