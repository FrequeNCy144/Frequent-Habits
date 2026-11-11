package com.example.data.sync

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SyncTombstone(
    val type: String, // "HABIT", "FOLDER", "LOG", "DAILY_NOTE", "TIME_CAPSULE", "MILESTONE"
    val key: String,   // syncUuid or composite key (e.g. "${habitUuid}_${date}")
    val deletedAt: Long
)

object SyncTombstoneManager {
    private const val PREFS_NAME = "sync_tombstones_prefs"
    private const val KEY_TOMBSTONES = "stored_tombstones"
    private const val MAX_TOMBSTONE_AGE_MS = 60L * 24 * 60 * 60 * 1000 // 60 days retention

    @Synchronized
    fun getTombstones(context: Context): List<SyncTombstone> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = prefs.getString(KEY_TOMBSTONES, null) ?: return emptyList()
        val list = mutableListOf<SyncTombstone>()
        val now = System.currentTimeMillis()
        var pruned = false

        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val type = obj.optString("type", "")
                if (type == "HABIT_ID" || type == "FOLDER_ID") {
                    pruned = true
                    continue
                }
                val deletedAt = obj.optLong("deletedAt", 0L)
                // Filter out entries older than 60 days
                if (now - deletedAt <= MAX_TOMBSTONE_AGE_MS) {
                    list.add(
                        SyncTombstone(
                            type = type,
                            key = obj.optString("key", ""),
                            deletedAt = deletedAt
                        )
                    )
                } else {
                    pruned = true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (pruned) {
            saveTombstones(context, list)
        }
        return list
    }

    @Synchronized
    fun recordTombstone(context: Context, type: String, key: String, deletedAt: Long = System.currentTimeMillis()) {
        if (key.isBlank() || type.isBlank()) return
        val current = getTombstones(context).toMutableList()
        val index = current.indexOfFirst { it.type == type && it.key == key }
        if (index != -1) {
            if (deletedAt > current[index].deletedAt) {
                current[index] = SyncTombstone(type, key, deletedAt)
                saveTombstones(context, current)
            }
        } else {
            current.add(SyncTombstone(type, key, deletedAt))
            saveTombstones(context, current)
        }
    }

    @Synchronized
    fun removeTombstone(context: Context, type: String, key: String) {
        if (key.isBlank() || type.isBlank()) return
        val current = getTombstones(context).toMutableList()
        val changed = current.removeAll { it.type == type && it.key == key }
        if (changed) {
            saveTombstones(context, current)
        }
    }

    fun recordHabitTombstone(context: Context, uuid: String, habitId: Int = 0) {
        val now = System.currentTimeMillis()
        if (uuid.isNotBlank()) {
            recordTombstone(context, "HABIT", uuid, now)
        }
    }

    fun recordFolderTombstone(context: Context, uuid: String, folderId: Int = 0) {
        val now = System.currentTimeMillis()
        if (uuid.isNotBlank()) {
            recordTombstone(context, "FOLDER", uuid, now)
        }
    }

    fun recordLogTombstone(context: Context, habitUuidOrId: String, date: String) {
        recordTombstone(context, "LOG", "${habitUuidOrId}_${date}", System.currentTimeMillis())
    }

    fun recordDailyNoteTombstone(context: Context, date: String) {
        recordTombstone(context, "DAILY_NOTE", date, System.currentTimeMillis())
    }

    fun recordTimeCapsuleTombstone(context: Context, type: String, targetPeriod: String) {
        recordTombstone(context, "TIME_CAPSULE", "${type}_${targetPeriod}", System.currentTimeMillis())
    }

    fun isTombstoned(context: Context, type: String, key: String, entityUpdatedAt: Long = 0L): Boolean {
        if (key.isBlank()) return false
        val tombstones = getTombstones(context)
        return tombstones.any {
            it.type == type && it.key == key && (entityUpdatedAt == 0L || it.deletedAt >= entityUpdatedAt)
        }
    }

    @Synchronized
    fun mergeRemoteTombstones(context: Context, remoteTombstones: List<SyncTombstone>) {
        if (remoteTombstones.isEmpty()) return
        val local = getTombstones(context).associateBy { "${it.type}_${it.key}" }.toMutableMap()
        var changed = false

        for (rt in remoteTombstones) {
            if (rt.type.isBlank() || rt.key.isBlank()) continue
            val compositeKey = "${rt.type}_${rt.key}"
            val existing = local[compositeKey]
            if (existing == null) {
                local[compositeKey] = rt
                changed = true
            } else if (rt.deletedAt > existing.deletedAt) {
                local[compositeKey] = rt
                changed = true
            }
        }

        if (changed) {
            saveTombstones(context, local.values.toList())
        }
    }

    fun exportTombstonesToJson(context: Context): JSONArray {
        val array = JSONArray()
        val list = getTombstones(context)
        for (item in list) {
            val obj = JSONObject().apply {
                put("type", item.type)
                put("key", item.key)
                put("deletedAt", item.deletedAt)
            }
            array.put(obj)
        }
        return array
    }

    fun parseTombstonesFromJson(jsonArray: JSONArray?): List<SyncTombstone> {
        if (jsonArray == null) return emptyList()
        val list = mutableListOf<SyncTombstone>()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.optJSONObject(i) ?: continue
            val type = obj.optString("type", "")
            val key = obj.optString("key", "")
            val deletedAt = obj.optLong("deletedAt", 0L)
            if (type.isNotBlank() && key.isNotBlank() && deletedAt > 0L) {
                list.add(SyncTombstone(type, key, deletedAt))
            }
        }
        return list
    }

    private fun saveTombstones(context: Context, list: List<SyncTombstone>) {
        try {
            val array = JSONArray()
            for (item in list) {
                val obj = JSONObject().apply {
                    put("type", item.type)
                    put("key", item.key)
                    put("deletedAt", item.deletedAt)
                }
                array.put(obj)
            }
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_TOMBSTONES, array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
