package com.example.ui.theme

import androidx.compose.ui.graphics.Color

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf

// Application Theme Palette
var AppBg by mutableStateOf(Color(0xFF0C0C0E))
var AppCard by mutableStateOf(Color(0xFF1E1E24))
var AppBorder by mutableStateOf(Color(0xFF2E2E37))
var PrimaryViolet by mutableStateOf(Color(0xFF783CFA))   // Exact vibrant purple accent (+ New button, checked items, active day)
var SecondaryViolet by mutableStateOf(Color(0xFFA78BFA)) // Soft purple highlight/text

fun updateThemeColors(isDark: Boolean, isEInk: Boolean = false) {
    val newBg: Color
    val newCard: Color
    val newBorder: Color
    val newTextPrimary: Color
    val newTextSecondary: Color
    val newProgressTrack: Color
    val newProgressEndText: Color
    val newSuccessBg: Color
    val newFailedBg: Color
    val newPausedBg: Color

    if (isEInk) {
        newBg = Color(0xFFFFFFFF)
        newCard = Color(0xFFFFFFFF)
        newBorder = Color(0xFF111115)
        newTextPrimary = Color(0xFF000000)
        newTextSecondary = Color(0xFF222226)
        newProgressTrack = Color(0xFFE5E5EA)
        newProgressEndText = Color(0xFF000000)
        newSuccessBg = Color(0xFFF0FDF4)
        newFailedBg = Color(0xFFFEF2F2)
        newPausedBg = Color(0xFFFEFCE8)
    } else if (isDark) {
        newBg = Color(0xFF0C0C0E)
        newCard = Color(0xFF1E1E24)
        newBorder = Color(0xFF2E2E37)
        newTextPrimary = Color(0xFFFFFFFF)
        newTextSecondary = Color(0xFF9E9EA8)
        newProgressTrack = Color(0xFF2A2A32)
        newProgressEndText = Color(0xFFDDD6FE)
        newSuccessBg = Color(0xFF133227)
        newFailedBg = Color(0xFF311721)
        newPausedBg = Color(0xFF321E18)
    } else {
        newBg = Color(0xFFF0F2F6)
        newCard = Color(0xFFFFFFFF)
        newBorder = Color(0xFFCBD2DE)
        newTextPrimary = Color(0xFF0F172A)
        newTextSecondary = Color(0xFF64748B)
        newProgressTrack = Color(0xFFE2E8F0)
        newProgressEndText = Color(0xFF6366F1)
        newSuccessBg = Color(0xFFDCFCE7)
        newFailedBg = Color(0xFFFEE2E2)
        newPausedBg = Color(0xFFFEF3C7)
    }

    if (AppBg != newBg) AppBg = newBg
    if (AppCard != newCard) AppCard = newCard
    if (AppBorder != newBorder) AppBorder = newBorder
    if (TextPrimary != newTextPrimary) TextPrimary = newTextPrimary
    if (TextSecondary != newTextSecondary) TextSecondary = newTextSecondary
    if (ProgressTrack != newProgressTrack) ProgressTrack = newProgressTrack
    if (ProgressEndText != newProgressEndText) ProgressEndText = newProgressEndText
    if (SuccessBg != newSuccessBg) SuccessBg = newSuccessBg
    if (FailedBg != newFailedBg) FailedBg = newFailedBg
    if (PausedBg != newPausedBg) PausedBg = newPausedBg
}

fun updateAccentColors(colorHex: String) {
    if (colorHex.startsWith("#")) {
        try {
            val parsedPrimary = Color(android.graphics.Color.parseColor(colorHex))
            val parsedSecondary = parsedPrimary.copy(alpha = 0.7f)
            if (PrimaryViolet != parsedPrimary) PrimaryViolet = parsedPrimary
            if (SecondaryViolet != parsedSecondary) SecondaryViolet = parsedSecondary
            return
        } catch(e: Exception) {}
    }
    if (colorHex.startsWith("0x") || colorHex.startsWith("0X")) {
        try {
            val parsedPrimary = Color(colorHex.substring(2).toLong(16) or 0xFF000000)
            val parsedSecondary = parsedPrimary.copy(alpha = 0.7f)
            if (PrimaryViolet != parsedPrimary) PrimaryViolet = parsedPrimary
            if (SecondaryViolet != parsedSecondary) SecondaryViolet = parsedSecondary
            return
        } catch(e: Exception) {}
    }
    if (colorHex.uppercase() in listOf("SYSTEM", "DYNAMIC", "AUTO")) {
        val sysColor = com.example.ui.HabitIconMapping.systemAccentColor ?: Color(0xFF783CFA)
        val sysSecondary = sysColor.copy(alpha = 0.7f)
        if (PrimaryViolet != sysColor) PrimaryViolet = sysColor
        if (SecondaryViolet != sysSecondary) SecondaryViolet = sysSecondary
        return
    }
    val (primary, secondary) = when (colorHex.uppercase()) {
        "ELECTRIC_BLUE", "BLUE" -> Color(0xFF3B82F6) to Color(0xFF93C5FD)
        "EMERALD_GREEN", "GREEN" -> Color(0xFF10B981) to Color(0xFF6EE7B7)
        "SUNSET_ORANGE", "ORANGE" -> Color(0xFFF97316) to Color(0xFFFDBA74)
        "CRIMSON_RED", "RED" -> Color(0xFFEF4444) to Color(0xFFFCA5A5)
        "NEON_TEAL", "TEAL" -> Color(0xFF14B8A6) to Color(0xFF5EEAD4)
        "ROSE_PINK", "PINK", "ROSE" -> Color(0xFFF43F5E) to Color(0xFFFDA4AF)
        "CYAN" -> Color(0xFF06B6D4) to Color(0xFF67E8F9)
        "YELLOW" -> Color(0xFFF59E0B) to Color(0xFFFDE047)
        "INDIGO" -> Color(0xFF6366F1) to Color(0xFFA5B4FC)
        "PURPLE" -> Color(0xFF783CFA) to Color(0xFFA78BFA)
        else -> {
            try {
                val hex = if (colorHex.startsWith("#")) colorHex else "#$colorHex"
                val parsedPrimary = Color(android.graphics.Color.parseColor(hex))
                parsedPrimary to parsedPrimary.copy(alpha = 0.7f)
            } catch (e: Exception) {
                Color(0xFF783CFA) to Color(0xFFA78BFA) // Default
            }
        }
    }
    if (PrimaryViolet != primary) PrimaryViolet = primary
    if (SecondaryViolet != secondary) SecondaryViolet = secondary
}
var TextPrimary by mutableStateOf(Color(0xFFFFFFFF))     // Pure white text
var TextSecondary by mutableStateOf(Color(0xFF9E9EA8))   // Muted slate gray text
var ProgressTrack by mutableStateOf(Color(0xFF2A2A32))   // Dark neutral track for empty day squares & progress bars
var ProgressEndText by mutableStateOf(Color(0xFFDDD6FE))  // Soft light purple

// Feedback colors
val SuccessGreen = Color(0xFF10B981)
var SuccessBg by mutableStateOf(Color(0xFF133227))
val RestBlue = Color(0xFF38BDF8)
val RestBlueLight = Color(0xFF0284C7)
val ErrorRed = Color(0xFFEF4444)
val FailedRed = Color(0xFFEF4444)
var FailedBg by mutableStateOf(Color(0xFF311721))
var PausedBg by mutableStateOf(Color(0xFF321E18))

// Habit customized dot colors
val HabitBlue = Color(0xFF3B82F6)
val HabitPurple = Color(0xFF783CFA)
val HabitCyan = Color(0xFF06B6D4)
val HabitGreen = Color(0xFF10B981)
val HabitYellow = Color(0xFFF59E0B)
val HabitOrange = Color(0xFFF97316)
val HabitRed = Color(0xFFEF4444)
val HabitPink = Color(0xFFEC4899)
val HabitSlate = Color(0xFF64748B)
val HabitTeal = Color(0xFF14B8A6)
val HabitRose = Color(0xFFF43F5E)
val HabitIndigo = Color(0xFF6366F1)

// Streak flame colors (independent dedicated colors decoupled from accent color)
// Normal Streak: Richtig leuchtendes heißes Orange
val NormalStreakFlame = Color(0xFFFF5E00) // Vibrant glowing hot fire orange
val HabitStreakFlame = NormalStreakFlame // Habit streaks flame
val StreakFlame = NormalStreakFlame // Legacy alias
val DailyStreakFlame = NormalStreakFlame

// Perfect Streak: Cooles leuchtendes Eisblau
val PerfectStreakFlame = Color(0xFF00E5FF) // Cool vibrant electric ice blue flame
val PerfectStreakIceBlue = PerfectStreakFlame // Alias
val PerfectStreakCyan = Color(0xFF38BDF8) // Ice cyan accent

val AccentRed = Color(0xFFEF4444)
