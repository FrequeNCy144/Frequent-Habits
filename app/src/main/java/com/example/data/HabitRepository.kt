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
}
