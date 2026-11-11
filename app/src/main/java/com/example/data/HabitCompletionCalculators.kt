package com.example.data

import java.text.SimpleDateFormat
import java.util.*

object HabitCompletionCalculators {

    fun calculateCompletionRate(habit: Habit, logs: List<HabitLog>, todayStr: String? = null): Int {
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val startSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val startSdfStr = startSdf.format(Date(validStartMillis))

        val limitDateStr = todayStr ?: "9999-12-31"
        val habitLogs = logs.filter { it.habitId == habit.id && it.date >= startSdfStr && it.date <= limitDateStr }
        
        val completedEpochDays = habitLogs.filter { log ->
            isLogCompleted(habit, log)
        }.map { HabitCalculationEngine.dateToEpochDaysFast(it.date) }.toSet()
        
        if (habit.frequency == "TIMES_WEEKLY") {
            val targetTimes = habit.getPeriodicTargetCount(3)
            val today = if (todayStr != null) {
                try { java.time.LocalDate.parse(todayStr) } catch (e: Exception) { java.time.LocalDate.now() }
            } else {
                java.time.LocalDate.now()
            }
            val habitStartDate = try {
                java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            } catch (e: Exception) {
                today
            }

            if (habitStartDate.isAfter(today)) return 0

            var weekMonday = habitStartDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
            val currentWeekMonday = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))

            var totalExpectedCompletions = 0
            var safetyCount = 0
            while (!weekMonday.isAfter(currentWeekMonday) && safetyCount < 2000) {
                safetyCount++
                totalExpectedCompletions += targetTimes
                weekMonday = weekMonday.plusWeeks(1)
            }

            if (habit.isNegative) {
                var totalDays = 0
                var cleanDays = 0
                val failedDates = habitLogs.filter { it.value == -1f }.map { it.date }.toSet()
                val pausedDates = habitLogs.filter { it.isPaused }.map { it.date }.toSet()
                var cur = habitStartDate
                while (!cur.isAfter(today)) {
                    val dStr = cur.toString()
                    if (!pausedDates.contains(dStr)) {
                        totalDays++
                        if (!failedDates.contains(dStr)) {
                            cleanDays++
                        }
                    }
                    cur = cur.plusDays(1)
                }
                return if (totalDays > 0) ((cleanDays.toFloat() / totalDays.toFloat()) * 100).toInt().coerceIn(0, 100) else 100
            }

            if (totalExpectedCompletions == 0) return 0
            val completedCount = habitLogs.filter { log ->
                isLogCompleted(habit, log)
            }.size
            return (completedCount.toFloat() / totalExpectedCompletions.toFloat() * 100).toInt().coerceIn(0, 100)
        }

        if (habit.frequency == "TIMES_MONTHLY") {
            val targetTimes = habit.getPeriodicTargetCount(15)
            val today = if (todayStr != null) {
                try { java.time.LocalDate.parse(todayStr) } catch (e: Exception) { java.time.LocalDate.now() }
            } else {
                java.time.LocalDate.now()
            }
            val habitStartDate = try {
                java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            } catch (e: Exception) {
                today
            }

            if (habitStartDate.isAfter(today)) return 0

            var monthFirstDay = habitStartDate.withDayOfMonth(1)
            val currentMonthFirstDay = today.withDayOfMonth(1)

            var totalExpectedCompletions = 0
            var safetyCount = 0
            while (!monthFirstDay.isAfter(currentMonthFirstDay) && safetyCount < 2000) {
                safetyCount++
                totalExpectedCompletions += targetTimes
                monthFirstDay = monthFirstDay.plusMonths(1)
            }

            if (habit.isNegative) {
                var totalDays = 0
                var cleanDays = 0
                val failedDates = habitLogs.filter { it.value == -1f }.map { it.date }.toSet()
                val pausedDates = habitLogs.filter { it.isPaused }.map { it.date }.toSet()
                var cur = habitStartDate
                while (!cur.isAfter(today)) {
                    val dStr = cur.toString()
                    if (!pausedDates.contains(dStr)) {
                        totalDays++
                        if (!failedDates.contains(dStr)) {
                            cleanDays++
                        }
                    }
                    cur = cur.plusDays(1)
                }
                return if (totalDays > 0) ((cleanDays.toFloat() / totalDays.toFloat()) * 100).toInt().coerceIn(0, 100) else 100
            }

            if (totalExpectedCompletions == 0) return 0
            val completedCount = habitLogs.filter { log ->
                isLogCompleted(habit, log)
            }.size
            return (completedCount.toFloat() / totalExpectedCompletions.toFloat() * 100).toInt().coerceIn(0, 100)
        }

        if (habit.frequency == "TIMES_YEARLY") {
            val targetTimes = habit.getPeriodicTargetCount(50)
            val today = if (todayStr != null) {
                try { java.time.LocalDate.parse(todayStr) } catch (e: Exception) { java.time.LocalDate.now() }
            } else {
                java.time.LocalDate.now()
            }
            val habitStartDate = try {
                java.time.Instant.ofEpochMilli(validStartMillis.coerceAtLeast(946684800000L))
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            } catch (e: Exception) {
                today
            }

            if (habitStartDate.isAfter(today)) return 0

            var yearFirstDay = habitStartDate.withDayOfYear(1)
            val currentYearFirstDay = today.withDayOfYear(1)

            var totalExpectedCompletions = 0
            var safetyCount = 0
            while (!yearFirstDay.isAfter(currentYearFirstDay) && safetyCount < 2000) {
                safetyCount++
                totalExpectedCompletions += targetTimes
                yearFirstDay = yearFirstDay.plusYears(1)
            }

            if (habit.isNegative) {
                var totalDays = 0
                var cleanDays = 0
                val failedDates = habitLogs.filter { it.value == -1f }.map { it.date }.toSet()
                val pausedDates = habitLogs.filter { it.isPaused }.map { it.date }.toSet()
                var cur = habitStartDate
                while (!cur.isAfter(today)) {
                    val dStr = cur.toString()
                    if (!pausedDates.contains(dStr)) {
                        totalDays++
                        if (!failedDates.contains(dStr)) {
                            cleanDays++
                        }
                    }
                    cur = cur.plusDays(1)
                }
                return if (totalDays > 0) ((cleanDays.toFloat() / totalDays.toFloat()) * 100).toInt().coerceIn(0, 100) else 100
            }

            if (totalExpectedCompletions == 0) return 0
            val completedCount = habitLogs.filter { log ->
                isLogCompleted(habit, log)
            }.size
            return (completedCount.toFloat() / totalExpectedCompletions.toFloat() * 100).toInt().coerceIn(0, 100)
        }
        
        val loggedEpochDays = habitLogs.map { HabitCalculationEngine.dateToEpochDaysFast(it.date) }.toSet()
        val pausedEpochDays = habitLogs.filter { it.isPaused }.map { HabitCalculationEngine.dateToEpochDaysFast(it.date) }.toSet()

        val todayEpoch = if (todayStr != null) {
            try { java.time.LocalDate.parse(todayStr).toEpochDay().toInt() } catch (e: Exception) { HabitCalculationEngine.millisToEpochDays(System.currentTimeMillis()) }
        } else {
            HabitCalculationEngine.millisToEpochDays(System.currentTimeMillis())
        }
        val startEpoch = HabitCalculationEngine.millisToEpochDays(validStartMillis)

        if (startEpoch > todayEpoch) return 0

        var completedDays = 0
        var totalDays = 0

        val getDayStr = { ep: Int ->
            val localDate = java.time.LocalDate.ofEpochDay(ep.toLong())
            String.format(Locale.US, "%04d-%02d-%02d", localDate.year, localDate.monthValue, localDate.dayOfMonth)
        }

        for (d in startEpoch..todayEpoch) {
            val dStr = getDayStr(d)
            if (!isHabitActiveOnDate(habit, dStr) || pausedEpochDays.contains(d)) {
                continue
            }
            totalDays++
            val successful = if (habit.isNegative) {
                !loggedEpochDays.contains(d) || completedEpochDays.contains(d)
            } else {
                completedEpochDays.contains(d)
            }
            if (successful) completedDays++
        }

        return if (totalDays > 0) {
            (completedDays.toFloat() / totalDays.toFloat() * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }
    }

    fun getCompletedLogsCount(habit: Habit, logs: List<HabitLog>, period: String, referenceTimeMs: Long? = null): Int {
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val startSdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val startSdfStr = startSdf.format(Date(validStartMillis))

        val limitDateStr = referenceTimeMs?.let {
            startSdf.format(Date(it))
        } ?: "9999-12-31"
        val habitLogs = logs.filter { it.habitId == habit.id && it.date >= startSdfStr && it.date <= limitDateStr }
        val cal = Calendar.getInstance()
        if (referenceTimeMs != null) {
            cal.timeInMillis = referenceTimeMs
        }
        val limit = when (period) {
            "WEEK" -> {
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            "MONTH" -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            "YEAR" -> {
                cal.set(Calendar.DAY_OF_YEAR, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            else -> 0L
        }

        if (!habit.isNegative) {
            return habitLogs.count { log ->
                val logTime = parseDateStringToMillis(log.date)
                (period == "ALL" || logTime >= limit) && isLogCompleted(habit, log)
            }
        } else {
            val startEpoch = HabitCalculationEngine.millisToEpochDays(validStartMillis)
            val todayEpoch = if (referenceTimeMs != null) HabitCalculationEngine.millisToEpochDays(referenceTimeMs) else HabitCalculationEngine.millisToEpochDays(System.currentTimeMillis())
            val limitEpoch = if (limit > 0L) HabitCalculationEngine.millisToEpochDays(limit) else startEpoch
            
            val searchStart = maxOf(startEpoch, limitEpoch)
            if (searchStart > todayEpoch) return 0

            val completedEpochDays = habitLogs.filter { log ->
                isLogCompleted(habit, log)
            }.map { HabitCalculationEngine.dateToEpochDaysFast(it.date) }.toSet()

            val loggedEpochDays = habitLogs.map { HabitCalculationEngine.dateToEpochDaysFast(it.date) }.toSet()

            var completedDays = 0
            val getDayStr = { ep: Int ->
                val localDate = java.time.LocalDate.ofEpochDay(ep.toLong())
                String.format(Locale.US, "%04d-%02d-%02d", localDate.year, localDate.monthValue, localDate.dayOfMonth)
            }

            for (d in searchStart..todayEpoch) {
                val dStr = getDayStr(d)
                if (!isHabitActiveOnDate(habit, dStr)) {
                    continue
                }
                val successful = !loggedEpochDays.contains(d) || completedEpochDays.contains(d)
                if (successful) {
                    completedDays++
                }
            }
            return completedDays
        }
    }

    private val dateToMillisCache = java.util.concurrent.ConcurrentHashMap<String, Long>()

    private fun parseDateStringToMillis(dateStr: String): Long {
        return dateToMillisCache.getOrPut(dateStr) {
            try {
                val parts = dateStr.split("-")
                if (parts.size == 3) {
                    val year = parts[0].toInt()
                    val month = parts[1].toInt()
                    val day = parts[2].toInt()
                    val localDate = java.time.LocalDate.of(year, month, day)
                    localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                } else {
                    System.currentTimeMillis()
                }
            } catch (e: Exception) {
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    sdf.parse(dateStr)?.time ?: System.currentTimeMillis()
                } catch (ex: Exception) {
                    System.currentTimeMillis()
                }
            }
        }
    }
}
