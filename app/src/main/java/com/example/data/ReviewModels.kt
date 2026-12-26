package com.example.data

import java.util.Calendar
import androidx.compose.ui.graphics.Color
import com.example.tr
import com.example.ui.theme.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

fun parseHabitColor(colorName: String): Color {
    return when (colorName.lowercase()) {
        "blue" -> HabitBlue
        "purple", "violet" -> HabitPurple
        "cyan" -> HabitCyan
        "green" -> HabitGreen
        "yellow" -> HabitYellow
        "orange" -> HabitOrange
        "red" -> HabitRed
        "pink" -> HabitPink
        "slate" -> HabitSlate
        "teal" -> HabitTeal
        "rose" -> HabitRose
        "indigo" -> HabitIndigo
        else -> try {
            if (colorName.startsWith("#")) Color(android.graphics.Color.parseColor(colorName))
            else PrimaryViolet
        } catch (e: Exception) {
            PrimaryViolet
        }
    }
}

enum class ReviewAwardKind {
    COMPLETIONS,
    PERFECT_DAYS,
    STREAK,
    SIGNAL,
    PERSONAL_GOAL,
    MILESTONE_REWARD
}

@androidx.compose.runtime.Immutable
data class ReviewAwardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val categoryLabel: String,
    val kind: ReviewAwardKind,
    val rarityKey: String, // "COMMON", "RARE", "EPIC", "LEGENDARY", "CUSTOM"
    val iconKey: String,   // "fire", "fire_perfect", "target", "gift", "sparkle", "calendar", "plus", "anchor", "moon"
    val habitColor: String? = null,
    val unlockedDateStr: String? = null,
    val rewardText: String? = null
)

data class MonthlyReviewData(
    val year: Int,
    val month: Int,
    val monthName: String,
    val totalCompletions: Int,
    val totalCheckIns: Int = 0,
    val prevMonthCompletions: Int,
    val growthPercentage: Int,
    val startScore: Int,
    val endScore: Int,
    val scoreDelta: Int,
    val mvpHabit: Habit?,
    val mvpCompletions: Int,
    val mvpStrength: Int,
    val focusHabit: Habit?,
    val focusCompletions: Int,
    val focusExpected: Int,
    val bestDayOfWeekName: String,
    val bestDayOfWeekRate: Int,
    val activeDaysCount: Int = 0,
    val activeDaysPercentage: Int = 0,
    val perfectDaysCount: Int = 0,
    val successRate: Int = 0,
    val restDaysCount: Int = 0,
    val bestStreak: Int = 0,
    val bestStreakHabit: Habit? = null,
    val mvpStreak: Int = 0,
    val bestDayDateStr: String? = null,
    val bestDayCompletions: Int = 0,
    val weekdayBreakdown: List<Int> = emptyList(),
    val habitCount: Int = 0,
    val unlockedAwards: List<ReviewAwardItem> = emptyList()
)

fun calculateHabitStrengthOnDate(habit: Habit, logs: List<HabitLog>, targetDateStr: String): Int {
    return com.example.data.calculateHabitStrength(habit, logs, targetDateStr)
}

fun isLogCompleted(log: HabitLog, habit: Habit?): Boolean {
    if (habit == null) return false
    return com.example.data.isLogCompleted(habit, log)
}

fun calculateStreakFast(
    habit: Habit,
    logs: List<HabitLog>,
    targetDateStr: String? = null,
    pendingWindowDays: Int = PendingWindowPreferences.currentWindowDays()
): Pair<Int, Int> {
    return HabitCalculationEngine.calculateStreak(
        habit = habit,
        logs = logs,
        targetDateStr = targetDateStr,
        pendingWindowDays = pendingWindowDays
    )
}

data class YearlyReviewData(
    val year: Int,
    val totalCompletions: Int,
    val totalCheckIns: Int = 0,
    val activeDaysCount: Int,
    val activeDaysPercentage: Int,
    val topHabit: Habit?,
    val topHabitCompletions: Int,
    val growthHabit: Habit?,
    val growthHabitCompletions: Int,
    val bestMonthName: String,
    val bestMonthCompletions: Int,
    val bestDayOfWeekName: String,
    val bestDayOfWeekCompletions: Int,
    val perfectDaysCount: Int,
    val longestStreak: Int = 0,
    val longestStreakHabit: Habit? = null,
    val isStreakActive: Boolean = false,
    val startScore: Int = 0,
    val endScore: Int = 0,
    val scoreDelta: Int = 0,
    val growthDelta: Int = 0,
    val focusHabit: Habit? = null,
    val focusCompletions: Int = 0,
    val focusExpected: Int = 0,
    val successRate: Int = 0,
    val restDaysCount: Int = 0,
    val topHabitStreak: Int = 0,
    val topHabitStrength: Int = 0,
    val topHabitSuccessRate: Int = 0,
    val prevYearCompletions: Int = 0,
    val growthPercentage: Int = 0,
    val bestDayDateStr: String? = null,
    val bestDayCompletions: Int = 0,
    val monthlyBreakdown: List<Int> = emptyList(),
    val weekdayBreakdown: List<Int> = emptyList(),
    val habitCount: Int = 0,
    val unlockedAwards: List<ReviewAwardItem> = emptyList()
)



fun getMonthNameLocalized(month: Int, language: String): String {
    val GermanMonths = listOf(
        "Januar", "Februar", "März", "April", "Mai", "Juni",
        "Juli", "August", "September", "Oktober", "November", "Dezember"
    )
    val GeorgianMonths = listOf(
        "იანვარი", "თებერვალი", "მარტი", "აპრილი", "მაისი", "ივნისი",
        "ივლისი", "აგვისტო", "სექტემბერი", "ოქტომბერი", "ნოემბერი", "დეკემბერი"
    )
    val ChineseMonths = listOf(
        "一月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "十一月", "十二月"
    )
    val EnglishMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val FrenchMonths = listOf(
        "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
        "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
    )
    val RussianMonths = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    val idx = (month - 1).coerceIn(0, 11)
    return when (language) {
        "de" -> GermanMonths[idx]
        "ka" -> GeorgianMonths[idx]
        "zh" -> ChineseMonths[idx]
        "fr" -> FrenchMonths[idx]
        "ru" -> RussianMonths[idx]
        else -> EnglishMonths[idx]
    }
}

fun getDayOfWeekNameLocalized(dayOfWeek: Int, language: String): String {
    val GermanDays = mapOf(
        Calendar.MONDAY to "Montag",
        Calendar.TUESDAY to "Dienstag",
        Calendar.WEDNESDAY to "Mittwoch",
        Calendar.THURSDAY to "Donnerstag",
        Calendar.FRIDAY to "Freitag",
        Calendar.SATURDAY to "Samstag",
        Calendar.SUNDAY to "Sonntag"
    )
    val GeorgianDays = mapOf(
        Calendar.MONDAY to "ორშაბათი",
        Calendar.TUESDAY to "სამშაბათი",
        Calendar.WEDNESDAY to "ოთხშაბათი",
        Calendar.THURSDAY to "ხუთშაბათი",
        Calendar.FRIDAY to "პარასკევი",
        Calendar.SATURDAY to "შაბათი",
        Calendar.SUNDAY to "კვირა"
    )
    val ChineseDays = mapOf(
        Calendar.MONDAY to "周一",
        Calendar.TUESDAY to "周二",
        Calendar.WEDNESDAY to "周三",
        Calendar.THURSDAY to "周四",
        Calendar.FRIDAY to "周五",
        Calendar.SATURDAY to "周六",
        Calendar.SUNDAY to "周日"
    )
    val EnglishDays = mapOf(
        Calendar.MONDAY to "Monday",
        Calendar.TUESDAY to "Tuesday",
        Calendar.WEDNESDAY to "Wednesday",
        Calendar.THURSDAY to "Thursday",
        Calendar.FRIDAY to "Friday",
        Calendar.SATURDAY to "Saturday",
        Calendar.SUNDAY to "Sunday"
    )
    val FrenchDays = mapOf(
        Calendar.MONDAY to "Lundi",
        Calendar.TUESDAY to "Mardi",
        Calendar.WEDNESDAY to "Mercredi",
        Calendar.THURSDAY to "Jeudi",
        Calendar.FRIDAY to "Vendredi",
        Calendar.SATURDAY to "Samedi",
        Calendar.SUNDAY to "Dimanche"
    )
    val RussianDays = mapOf(
        Calendar.MONDAY to "Понедельник",
        Calendar.TUESDAY to "Вторник",
        Calendar.WEDNESDAY to "Среда",
        Calendar.THURSDAY to "Четверг",
        Calendar.FRIDAY to "Пятница",
        Calendar.SATURDAY to "Суббота",
        Calendar.SUNDAY to "Воскресенье"
    )
    return when (language) {
        "de" -> GermanDays[dayOfWeek] ?: "Montag"
        "ka" -> GeorgianDays[dayOfWeek] ?: "ორშაბათი"
        "zh" -> ChineseDays[dayOfWeek] ?: "周一"
        "fr" -> FrenchDays[dayOfWeek] ?: "Lundi"
        "ru" -> RussianDays[dayOfWeek] ?: "Понедельник"
        else -> EnglishDays[dayOfWeek] ?: "Monday"
    }
}


typealias MonthlyReview = MonthlyReviewData
typealias YearlyReview = YearlyReviewData
