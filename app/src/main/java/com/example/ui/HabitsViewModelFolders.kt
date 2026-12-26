package com.example.ui

import androidx.lifecycle.viewModelScope
import com.example.HabitWidgetProvider
import com.example.data.FolderStorageHelper
import com.example.data.HabitFolder
import com.example.data.sync.SyncTombstoneManager
import com.example.data.sync.WebDavAutoSyncObserver
import kotlinx.coroutines.launch
import java.util.UUID

internal fun HabitsViewModel.persistFolders(folders: List<HabitFolder>) {
    _allFolders.value = folders
    FolderStorageHelper.saveFolders(getApplication(), folders)
    HabitWidgetProvider.triggerUpdate(getApplication())
    WebDavAutoSyncObserver.notifyChange(getApplication())
}

fun HabitsViewModel.saveFoldersOrder(folders: List<HabitFolder>) {
    val updated = folders.mapIndexed { i, f -> f.copy(sortOrder = i) }
    persistFolders(updated)
}

fun HabitsViewModel.revertFolderOrders(savedOrders: Map<Int, Int>) {
    val updated = _allFolders.value.map { folder ->
        val savedOrder = savedOrders[folder.id]
        if (savedOrder != null) folder.copy(sortOrder = savedOrder) else folder
    }.sortedBy { it.sortOrder }
    persistFolders(updated)
}

fun HabitsViewModel.toggleFolderCollapsed(folderId: Int) {
    val updated = _allFolders.value.map {
        if (it.id == folderId) it.copy(isCollapsed = !it.isCollapsed) else it
    }
    persistFolders(updated)
}

fun HabitsViewModel.deleteFolder(folder: HabitFolder) {
    viewModelScope.launch {
        SyncTombstoneManager.recordFolderTombstone(getApplication(), folder.syncUuid, folder.id)
        val habitsInFolder = allHabits.value.filter { it.folderId == folder.id }
        habitsInFolder.forEach { habit ->
            repository.updateHabit(habit.copy(folderId = null))
        }
        val updated = _allFolders.value.filter { it.id != folder.id }
        persistFolders(updated)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.moveFolder(folderId: Int, up: Boolean) {
    val list = _allFolders.value.sortedBy { it.sortOrder }.toMutableList()
    val index = list.indexOfFirst { it.id == folderId }
    if (index == -1) return
    val targetIndex = if (up) index - 1 else index + 1
    if (targetIndex in list.indices) {
        val item = list.removeAt(index)
        list.add(targetIndex, item)
        val now = System.currentTimeMillis()
        val updated = list.mapIndexed { i, f -> f.copy(sortOrder = i, updatedAt = now) }
        persistFolders(updated)
        HabitWidgetProvider.triggerUpdate(getApplication())
    }
}

fun HabitsViewModel.moveLooseHabit(habitId: Int, up: Boolean) {
    viewModelScope.launch {
        val habitList = allHabits.value.filter { it.folderId == null }.sortedBy { it.sortOrder }.toMutableList()
        val index = habitList.indexOfFirst { it.id == habitId }
        if (index == -1) return@launch
        val targetIndex = if (up) index - 1 else index + 1
        if (targetIndex in habitList.indices) {
            val item = habitList.removeAt(index)
            habitList.add(targetIndex, item)
            habitList.forEachIndexed { i, h ->
                repository.updateHabit(h.copy(sortOrder = i))
            }
            HabitWidgetProvider.triggerUpdate(getApplication())
        }
    }
}

fun HabitsViewModel.moveNestedHabit(folderId: Int, habitId: Int, up: Boolean) {
    viewModelScope.launch {
        val habitList = allHabits.value.filter { it.folderId == folderId }.sortedBy { it.sortOrder }.toMutableList()
        val index = habitList.indexOfFirst { it.id == habitId }
        if (index == -1) return@launch
        val targetIndex = if (up) index - 1 else index + 1
        if (targetIndex in habitList.indices) {
            val item = habitList.removeAt(index)
            habitList.add(targetIndex, item)
            habitList.forEachIndexed { i, h ->
                repository.updateHabit(h.copy(sortOrder = i))
            }
            HabitWidgetProvider.triggerUpdate(getApplication())
        }
    }
}

fun HabitsViewModel.addFolder(name: String, icon: String, color: String): Int {
    val newId = (_allFolders.value.maxOfOrNull { it.id } ?: 0) + 1
    val newFolder = HabitFolder(
        id = newId,
        name = name,
        icon = icon,
        color = color,
        sortOrder = _allFolders.value.size,
        syncUuid = UUID.randomUUID().toString(),
        updatedAt = System.currentTimeMillis()
    )
    val updated = _allFolders.value + newFolder
    persistFolders(updated)
    return newId
}

fun HabitsViewModel.saveFolder(name: String, icon: String, color: String): Int {
    return addFolder(name, icon, color)
}

fun HabitsViewModel.updateFolder(folder: HabitFolder) {
    val uuid = if (folder.syncUuid.isNotBlank()) folder.syncUuid else UUID.randomUUID().toString()
    val updatedFolder = folder.copy(syncUuid = uuid, updatedAt = System.currentTimeMillis())
    val updated = _allFolders.value.map { if (it.id == folder.id) updatedFolder else it }
    persistFolders(updated)
}
