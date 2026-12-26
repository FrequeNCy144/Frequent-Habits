package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

object FolderStorageHelper {
    private const val PREFS_NAME = "habits_settings"
    private const val KEY_FOLDERS = "saved_habit_folders"

    private val _foldersFlow = MutableStateFlow<List<HabitFolder>>(emptyList())
    val foldersFlow: StateFlow<List<HabitFolder>> = _foldersFlow.asStateFlow()
    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            reload(context)
        }
    }

    fun reload(context: Context): List<HabitFolder> {
        val list = loadFolders(context)
        _foldersFlow.value = list
        isInitialized = true
        return list
    }

    fun loadFolders(context: Context): List<HabitFolder> {
        var needsResave = false
        val loaded = try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonStr = prefs.getString(KEY_FOLDERS, null)
            if (jsonStr.isNullOrEmpty()) {
                emptyList()
            } else {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<HabitFolder>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    var uuid = obj.optString("syncUuid", "")
                    if (uuid.isBlank()) {
                        uuid = java.util.UUID.randomUUID().toString()
                        needsResave = true
                    }
                    val updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                    list.add(
                        HabitFolder(
                            id = obj.optInt("id", 0),
                            name = obj.optString("name", ""),
                            icon = obj.optString("icon", "folder"),
                            color = obj.optString("color", "purple"),
                            isCollapsed = obj.optBoolean("isCollapsed", false),
                            sortOrder = obj.optInt("sortOrder", i),
                            syncUuid = uuid,
                            updatedAt = updatedAt
                        )
                    )
                }
                list.sortedBy { it.sortOrder }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
        if (needsResave && loaded.isNotEmpty()) {
            saveFolders(context, loaded)
        }
        if (_foldersFlow.value.isEmpty() && loaded.isNotEmpty()) {
            _foldersFlow.value = loaded
        }
        return loaded
    }

    fun saveFolders(context: Context, folders: List<HabitFolder>) {
        try {
            val array = JSONArray()
            folders.forEach { folder ->
                val uuid = if (folder.syncUuid.isNotBlank()) folder.syncUuid else java.util.UUID.randomUUID().toString()
                val obj = JSONObject().apply {
                    put("id", folder.id)
                    put("name", folder.name)
                    put("icon", folder.icon)
                    put("color", folder.color)
                    put("isCollapsed", folder.isCollapsed)
                    put("sortOrder", folder.sortOrder)
                    put("syncUuid", uuid)
                    put("updatedAt", folder.updatedAt)
                }
                array.put(obj)
            }
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_FOLDERS, array.toString()).commit()
            _foldersFlow.value = folders
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun toggleFolderCollapse(context: Context, folderId: Int): List<HabitFolder> {
        val folders = loadFolders(context)
        val updated = folders.map {
            if (it.id == folderId) it.copy(isCollapsed = !it.isCollapsed) else it
        }
        saveFolders(context, updated)
        return updated
    }
}
