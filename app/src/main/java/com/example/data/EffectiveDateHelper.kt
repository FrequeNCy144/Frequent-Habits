package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Calendar
import java.util.Date

/**
 * Central single source of truth for the configurable subjective "day start" offset (0..16 hours).
 *
 * When [cachedDayStartHour] > 0 (e.g. 4 for 04:00 AM), wall-clock hours 00:00..03:59 still belong
 * to the previous calendar date: effectiveToday = LocalDateTime.now().minusHours(offset).toLocalDate().
 * Uses java.time.LocalDateTime wall-clock arithmetic so DST transitions are handled seamlessly.
 */
object EffectiveDateHelper {
    private const val PREFS_NAME = "habits_settings"
    private const val FALLBACK_PREFS_NAME = "habit_app_prefs"
    const val KEY_DAY_START_HOUR = "day_start_hour"
    const val MIN_HOUR = 0
    const val MAX_HOUR = 16

    @Volatile
    private var cachedDayStartHour: Int = 0

    @Volatile
    private var isInitialized: Boolean = false

    private val _dayStartHourState = MutableStateFlow(0)
    val dayStartHourState: StateFlow<Int> = _dayStartHourState.asStateFlow()

    fun init(context: Context) {
        if (!isInitialized) {
            synchronized(this) {
                if (!isInitialized) {
                    loadFromPrefs(context)
                    isInitialized = true
                }
            }
        }
    }

    fun reload(context: Context) {
        synchronized(this) {
            loadFromPrefs(context)
            isInitialized = true
        }
    }

    private fun loadFromPrefs(context: Context) {
        val primary = getPrefs(context)
        val raw = if (primary.contains(KEY_DAY_START_HOUR)) {
            primary.getInt(KEY_DAY_START_HOUR, 0)
        } else {
            try {
                context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
                    .getInt(KEY_DAY_START_HOUR, 0)
            } catch (_: Throwable) {
                0
            }
        }
        val clamped = raw.coerceIn(MIN_HOUR, MAX_HOUR)
        cachedDayStartHour = clamped
        _dayStartHourState.value = clamped
    }

    fun getDayStartHour(): Int = cachedDayStartHour

    fun getDayStartHour(context: Context): Int {
        init(context)
        return cachedDayStartHour
    }

    fun setDayStartHour(context: Context, hour: Int) {
        val clamped = hour.coerceIn(MIN_HOUR, MAX_HOUR)
        getPrefs(context).edit()
            .putInt(KEY_DAY_START_HOUR, clamped)
            .putLong("settings_updated_at", System.currentTimeMillis())
            .commit()
        try {
            context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_DAY_START_HOUR, clamped)
                .commit()
        } catch (_: Throwable) {}

        cachedDayStartHour = clamped
        _dayStartHourState.value = clamped
        isInitialized = true
    }

    fun computeEffectiveDateForHour(
        offsetHours: Int,
        now: LocalDateTime = LocalDateTime.now()
    ): LocalDate {
        return now.minusHours(offsetHours.coerceIn(MIN_HOUR, MAX_HOUR).toLong()).toLocalDate()
    }

    fun nowEffectiveDateTime(now: LocalDateTime = LocalDateTime.now()): LocalDateTime {
        return now.minusHours(cachedDayStartHour.toLong())
    }

    fun today(): LocalDate = computeEffectiveDateForHour(cachedDayStartHour)

    fun today(context: Context): LocalDate {
        init(context)
        return today()
    }

    fun todayString(): String = today().toString()

    fun todayString(context: Context): String {
        init(context)
        return todayString()
    }

    fun todayEpochDay(): Long = today().toEpochDay()

    fun todayEpochDay(context: Context): Long {
        init(context)
        return todayEpochDay()
    }

    fun dateToEpochMillisNoon(date: LocalDate): Long {
        return date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun defaultHabitStartMillis(context: Context? = null): Long {
        val effToday = if (context != null) today(context) else today()
        return dateToEpochMillisNoon(effToday)
    }

    fun todayEpochMillisNoon(context: Context? = null): Long = defaultHabitStartMillis(context)

    fun todayCalendar(context: Context? = null): Calendar {
        val effDate = if (context != null) today(context) else today()
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, effDate.year)
            set(Calendar.MONTH, effDate.monthValue - 1)
            set(Calendar.DAY_OF_MONTH, effDate.dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun todayDate(context: Context? = null): Date {
        val effDate = if (context != null) today(context) else today()
        return Date.from(effDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
    }

    fun epochMillisToEffectiveDate(millis: Long): LocalDate {
        val ldt = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(millis), ZoneId.systemDefault())
        return computeEffectiveDateForHour(cachedDayStartHour, ldt)
    }

    fun epochMillisToEffectiveDateString(millis: Long): String = epochMillisToEffectiveDate(millis).toString()

    fun millisUntilNextCutoff(
        now: LocalDateTime = LocalDateTime.now(),
        offsetHours: Int = cachedDayStartHour,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        return millisUntilNextCutoffZoned(now.atZone(zoneId), offsetHours)
    }

    fun millisUntilNextCutoffZoned(
        nowZoned: ZonedDateTime = ZonedDateTime.now(),
        offsetHours: Int = cachedDayStartHour
    ): Long {
        val clamped = offsetHours.coerceIn(MIN_HOUR, MAX_HOUR)
        val zone = nowZoned.zone
        val todayCutoff = nowZoned.toLocalDate().atTime(clamped, 0).atZone(zone)
        val nextCutoff = if (nowZoned.isBefore(todayCutoff)) {
            todayCutoff
        } else {
            nowZoned.toLocalDate().plusDays(1).atTime(clamped, 0).atZone(zone)
        }
        return Duration.between(nowZoned, nextCutoff).toMillis().coerceAtLeast(1000L)
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}
