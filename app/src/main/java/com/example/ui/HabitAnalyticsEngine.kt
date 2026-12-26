package com.example.ui

import com.example.data.Habit
import com.example.data.HabitLog
import com.example.data.getPeriodicMultiplier
import com.example.data.getPeriodicTargetCount
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object HabitAnalyticsEngine {

    fun calculateAnalyticsUiState(
        habitId: Int?,
        habits: List<Habit>,
        logs: List<HabitLog>,
        lang: String,
        filter: String,
        verlaufOffset: Int
    ): HabitAnalyticsUiState? {
        if (habitId == null) return null
        val habit = habits.find { it.id == habitId } ?: return null
        val habitLogs = logs.filter { it.habitId == habitId }

        val today = com.example.data.EffectiveDateHelper.today()
        val validStartMillis = if (habit.startDate > 946684800000L) habit.startDate else habit.createdAt
        val startDate = Instant.ofEpochMilli(validStartMillis).atZone(ZoneId.systemDefault()).toLocalDate()

        val minVerlaufOffset = when (filter) {
            "WEEK" -> {
                val todayMonday = today.minusDays((today.dayOfWeek.value - 1).toLong())
                val startMonday = startDate.minusDays((startDate.dayOfWeek.value - 1).toLong())
                val diffDays = ChronoUnit.DAYS.between(startMonday, todayMonday)
                val diffWeeks = diffDays / 7
                -diffWeeks.toInt()
            }
            "MONTH" -> {
                val diffMonths = ChronoUnit.MONTHS.between(
                    startDate.withDayOfMonth(1),
                    today.withDayOfMonth(1)
                )
                -diffMonths.toInt()
            }
            "YEAR" -> {
                val diffYears = ChronoUnit.YEARS.between(
                    startDate.withDayOfYear(1),
                    today.withDayOfYear(1)
                )
                -diffYears.toInt()
            }
            else -> 0
        }.coerceAtMost(0)

        val coercedOffset = verlaufOffset.coerceAtLeast(minVerlaufOffset).coerceAtMost(0)

        val verlaufTitle = when (filter) {
            "WEEK" -> {
                val targetMonday = today.minusDays((today.dayOfWeek.value - 1).toLong()).plusWeeks(coercedOffset.toLong())
                val targetSunday = targetMonday.plusDays(6)
                val formatter = DateTimeFormatter.ofPattern(
                    if (lang == "ru") "d MMM" else "d. MMM",
                    when (lang) {
                        "de" -> Locale.GERMANY
                        "zh" -> Locale.SIMPLIFIED_CHINESE
                        "fr" -> Locale.FRANCE
                        "ru" -> Locale.forLanguageTag("ru")
                        else -> Locale.US
                    }
                )
                "${targetMonday.format(formatter)} - ${targetSunday.format(formatter)} ${targetSunday.year}"
            }
            "MONTH" -> {
                val targetMonthDate = today.withDayOfMonth(1).plusMonths(coercedOffset.toLong())
                val formatter = DateTimeFormatter.ofPattern(
                    "MMMM yyyy",
                    when (lang) {
                        "de" -> Locale.GERMANY
                        "zh" -> Locale.SIMPLIFIED_CHINESE
                        "fr" -> Locale.FRANCE
                        "ru" -> Locale.forLanguageTag("ru")
                        else -> Locale.US
                    }
                )
                targetMonthDate.format(formatter)
            }
            else -> {
                val targetYearDate = today.plusYears(coercedOffset.toLong())
                "${targetYearDate.year}"
            }
        }

        val canPrevVerlauf = coercedOffset > minVerlaufOffset
        val canNextVerlauf = coercedOffset < 0

        val barData = mutableListOf<Pair<String, Float>>()
        val todayStr = today.toString()
        val startSdfStr = startDate.toString()
        val logsByDate = habitLogs.associateBy { it.date }

        fun dayRatio(dStr: String): Float {
            if (dStr < startSdfStr || dStr > todayStr) return 0f
            val isActive = com.example.data.isHabitActiveOnDate(habit, dStr, habitLogs, todayStr)
            val isBonus = !isActive && com.example.data.HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)
            if (!isActive && !isBonus) return 0f
            val logForDate = logsByDate[dStr]
            if (logForDate?.isPaused == true) return 0f
            if (isBonus && logForDate == null) return 0f
            return if (habit.type == "BINARY") {
                if (com.example.data.isLogCompleted(habit, logForDate)) 1f else 0f
            } else {
                val effectiveTarget = if (logForDate?.isMinimalViable == true && habit.minimalViableValue != null) {
                    habit.minimalViableValue
                } else {
                    habit.targetValue
                }
                if (logForDate == null || logForDate.value == -3f || logForDate.value == -1f || logForDate.value == 0f) {
                    0f
                } else if (logForDate.value == -2f) {
                    1f
                } else if (habit.isNegative) {
                    if (logForDate.value > effectiveTarget) 0f else 1f
                } else {
                    (logForDate.value / effectiveTarget.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                }
            }
        }

        when (filter) {
            "WEEK" -> {
                val targetMonday = today.minusDays((today.dayOfWeek.value - 1).toLong()).plusWeeks(coercedOffset.toLong())
                val labels = if (lang == "de") listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
                else if (lang == "ka") listOf("ორშ", "სამ", "ოთხ", "ხუთ", "პარ", "შაბ", "კვი")
                else if (lang == "zh") listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
                else if (lang == "fr") listOf("Lu", "Ma", "Me", "Je", "Ve", "Sa", "Di")
                else if (lang == "ru") listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                else listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")

                for (i in 0 until 7) {
                    val dDate = targetMonday.plusDays(i.toLong())
                    barData.add(labels[i] to dayRatio(dDate.toString()))
                }
            }
            "MONTH" -> {
                val targetMonthDate = today.withDayOfMonth(1).plusMonths(coercedOffset.toLong())
                val daysCount = targetMonthDate.lengthOfMonth()

                for (i in 1..daysCount) {
                    val dDate = targetMonthDate.withDayOfMonth(i)
                    barData.add(i.toString() to dayRatio(dDate.toString()))
                }
            }
            else -> {
                val targetYear = today.year + coercedOffset
                val months = if (lang == "de")
                    listOf("Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez")
                else if (lang == "ka")
                    listOf("იან", "თებ", "მარ", "აპრ", "მაი", "ივნ", "ივლ", "აგვ", "სექ", "ოქტ", "ნოე", "დეკ")
                else if (lang == "zh")
                    listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
                else if (lang == "fr")
                    listOf("Jan", "Fév", "Mar", "Avr", "Mai", "Jun", "Jul", "Aoû", "Sep", "Oct", "Nov", "Déc")
                else if (lang == "ru")
                    listOf("Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек")
                else
                    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

                val isPeriodic = com.example.data.PeriodicStreakCalculator.isPeriodicHabit(habit)

                for (m in 1..12) {
                    val targetMonthDate = LocalDate.of(targetYear, m, 1)
                    val maxDays = targetMonthDate.lengthOfMonth()
                    var completedDays = 0
                    var validDaysInMonth = 0
                    var sumValueInMonth = 0f
                    var hasAnyCheckInInMonth = false
                    var hasExplicitFailInMonth = false

                    for (d in 1..maxDays) {
                        val dDate = LocalDate.of(targetYear, m, d)
                        val dStr = dDate.toString()
                        if (dStr >= startSdfStr && dStr <= todayStr) {
                            val isActive = com.example.data.isHabitActiveOnDate(habit, dStr, habitLogs, todayStr)
                            val isBonus = !isActive && com.example.data.HabitScheduleExceptionHelper.isBonusOnDate(habit, dStr)
                            if (isActive) {
                                val logForDate = logsByDate[dStr]
                                if (logForDate?.isPaused == true) continue
                                validDaysInMonth++
                                if (logForDate != null) {
                                    if (logForDate.value > 0f || logForDate.value == -2f) {
                                        hasAnyCheckInInMonth = true
                                    }
                                    if (logForDate.value == -1f) {
                                        hasExplicitFailInMonth = true
                                    }
                                    if (logForDate.value > 0f) {
                                        sumValueInMonth += logForDate.value
                                    }
                                }
                                if (com.example.data.isLogCompleted(habit, logForDate)) {
                                    completedDays++
                                }
                            } else if (isBonus) {
                                val logForDate = logsByDate[dStr]
                                if (logForDate != null && !logForDate.isPaused && com.example.data.isLogCompleted(habit, logForDate)) {
                                    validDaysInMonth++
                                    completedDays++
                                    if (logForDate.value > 0f || logForDate.value == -2f) {
                                        hasAnyCheckInInMonth = true
                                    }
                                    if (logForDate.value > 0f) {
                                        sumValueInMonth += logForDate.value
                                    }
                                }
                            }
                        }
                    }

                    val ratio = if (validDaysInMonth == 0) {
                        0f
                    } else if (isPeriodic) {
                        val mult = habit.getPeriodicMultiplier().toFloat()
                        if (habit.type == "NUMBER" && habit.isAggregateSum) {
                            val expectedSum = when (habit.frequency) {
                                "TIMES_WEEKLY" -> habit.targetValue * (validDaysInMonth / (7f * mult))
                                "TIMES_MONTHLY" -> habit.targetValue * (validDaysInMonth / (maxDays.toFloat() * mult))
                                com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                                    val periodDays = com.example.data.HabitSchedulePackageCHelper.approxPeriodDays(
                                        com.example.data.HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                                    ).toFloat().coerceAtLeast(1f)
                                    habit.targetValue * (validDaysInMonth / periodDays)
                                }
                                else -> habit.targetValue * (validDaysInMonth / (365f * mult))
                            }.coerceAtLeast(0.01f)
                            if (habit.isNegative) {
                                if (!hasAnyCheckInInMonth || hasExplicitFailInMonth) 0f
                                else if (sumValueInMonth <= expectedSum) 1f
                                else (expectedSum / sumValueInMonth).coerceIn(0f, 1f)
                            } else {
                                (sumValueInMonth / expectedSum).coerceIn(0f, 1f)
                            }
                        } else {
                            val expectedCount = when (habit.frequency) {
                                "TIMES_WEEKLY" -> (habit.getPeriodicTargetCount(3) * (validDaysInMonth / (7f * mult)))
                                "TIMES_MONTHLY" -> (habit.getPeriodicTargetCount(15) * (validDaysInMonth / (maxDays.toFloat() * mult)))
                                com.example.data.HabitSchedulePackageCHelper.FREQUENCY_TIMES_CUSTOM -> {
                                    val cSpec = com.example.data.HabitSchedulePackageCHelper.parseCustomPeriodicSpec(habit.specificDays)
                                    val periodDays = com.example.data.HabitSchedulePackageCHelper.approxPeriodDays(cSpec).toFloat().coerceAtLeast(1f)
                                    cSpec.targetCount * (validDaysInMonth / periodDays)
                                }
                                else -> (habit.getPeriodicTargetCount(50) * (validDaysInMonth / (365f * mult)))
                            }.coerceAtLeast(1f)
                            (completedDays.toFloat() / expectedCount).coerceIn(0f, 1f)
                        }
                    } else {
                        completedDays.toFloat() / validDaysInMonth.toFloat()
                    }
                    barData.add(months[m - 1] to ratio)
                }
            }
        }

        return HabitAnalyticsUiState(
            minVerlaufOffset = minVerlaufOffset,
            verlaufTitle = verlaufTitle,
            canPrevVerlauf = canPrevVerlauf,
            canNextVerlauf = canNextVerlauf,
            barData = barData
        )
    }
}
