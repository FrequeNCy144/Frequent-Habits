package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CleanHands
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EmojiFoodBeverage
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MobileOff
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NoFood
import androidx.compose.material.icons.rounded.NoMeals
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhonelinkErase
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.SmokeFree
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Sports
import androidx.compose.material.icons.rounded.SportsBar
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Official Google Material Rounded icon registry shared by both in-app Compose UI
 * and Android Home Screen Widget bitmap rendering.
 */
object HabitMaterialIcons {

    fun get(name: String): ImageVector = when (name.lowercase()) {
        // Sport & Health
        "dumbbell" -> Icons.Rounded.FitnessCenter
        "run" -> Icons.AutoMirrored.Rounded.DirectionsRun
        "bicycle" -> Icons.AutoMirrored.Rounded.DirectionsBike
        "pool" -> Icons.Rounded.Pool
        "heart" -> Icons.Rounded.Favorite
        "meditation" -> Icons.Rounded.SelfImprovement
        "bed" -> Icons.Rounded.Bed
        "spa" -> Icons.Rounded.Spa
        "scale" -> Icons.Rounded.MonitorWeight
        "fire" -> Icons.Rounded.LocalFireDepartment
        "pill" -> Icons.Rounded.Medication
        "sport" -> Icons.Rounded.Sports
        "soccer" -> Icons.Rounded.SportsSoccer
        "trophy" -> Icons.Rounded.EmojiEvents
        "target" -> Icons.Rounded.TrackChanges
        "yoga" -> Icons.Rounded.SportsGymnastics
        "teeth" -> Icons.Rounded.CleanHands
        "footsteps" -> Icons.Rounded.Hiking
        "walk" -> Icons.AutoMirrored.Rounded.DirectionsWalk
        "shower" -> Icons.Rounded.Shower
        "no_food" -> Icons.Rounded.NoMeals
        "pray" -> Icons.Rounded.VolunteerActivism
        "mountain" -> Icons.Rounded.Terrain
        "vibration" -> Icons.Rounded.Watch
        "medical" -> Icons.Rounded.MedicalServices
        "beer" -> Icons.Rounded.SportsBar
        "fastfood" -> Icons.Rounded.Fastfood
        "cold_shower" -> Icons.Rounded.AcUnit
        "supplements" -> Icons.Rounded.Vaccines
        "breathwork" -> Icons.Rounded.Air
        "posture" -> Icons.Rounded.AccessibilityNew

        // Daily & Nature
        "sparkle" -> Icons.Rounded.AutoAwesome
        "sun" -> Icons.Rounded.WbSunny
        "morning_sun" -> Icons.Rounded.WbTwilight
        "moon" -> Icons.Rounded.DarkMode
        "sleep_early" -> Icons.Rounded.Bedtime
        "water", "water_drop" -> Icons.Rounded.WaterDrop
        "coffee" -> Icons.Rounded.Coffee
        "tea" -> Icons.Rounded.EmojiFoodBeverage
        "food", "apple" -> Icons.Rounded.Restaurant
        "restaurant" -> Icons.Rounded.SoupKitchen
        "salad" -> Icons.Rounded.RiceBowl
        "smile" -> Icons.Rounded.SentimentVerySatisfied
        "sad" -> Icons.Rounded.SentimentDissatisfied
        "smoke_free" -> Icons.Rounded.SmokeFree
        "no_cell" -> Icons.Rounded.PhonelinkErase
        "digital_detox" -> Icons.Rounded.MobileOff
        "plant" -> Icons.Rounded.Yard
        "water_plants" -> Icons.Rounded.LocalFlorist
        "pet" -> Icons.Rounded.Pets
        "leaf", "eco_leaf", "fruit" -> Icons.Rounded.Eco
        "eco" -> Icons.Rounded.Public
        "recycle" -> Icons.Rounded.Recycling
        "drink" -> Icons.Rounded.LocalDrink
        "cake" -> Icons.Rounded.Cake
        "cookie" -> Icons.Rounded.Cookie
        "no_sugar" -> Icons.Rounded.NoFood
        "touch_app" -> Icons.Rounded.TouchApp
        "all_inclusive" -> Icons.Rounded.AllInclusive
        "forest" -> Icons.Rounded.Forest

        // Learning & Work
        "book" -> Icons.Rounded.MenuBook
        "journal" -> Icons.Rounded.EditNote
        "school" -> Icons.Rounded.School
        "graduation" -> Icons.Rounded.WorkspacePremium
        "code" -> Icons.Rounded.Code
        "work" -> Icons.Rounded.Work
        "laptop" -> Icons.Rounded.LaptopMac
        "pencil" -> Icons.Rounded.Edit
        "brush" -> Icons.Rounded.Brush
        "palette" -> Icons.Rounded.Palette
        "brain" -> Icons.Rounded.Psychology
        "language" -> Icons.Rounded.Translate
        "lightbulb" -> Icons.Rounded.Lightbulb
        "camera" -> Icons.Rounded.PhotoCamera
        "music" -> Icons.Rounded.MusicNote
        "headphones" -> Icons.Rounded.Headphones
        "audiobook" -> Icons.Rounded.RecordVoiceOver
        "guitar" -> Icons.Rounded.Audiotrack
        "piano" -> Icons.Rounded.Piano
        "mic" -> Icons.Rounded.Mic
        "chess" -> Icons.Rounded.Extension
        "description" -> Icons.Rounded.Description
        "analytics" -> Icons.Rounded.Analytics
        "bug_report" -> Icons.Rounded.BugReport
        "task" -> Icons.Rounded.TaskAlt
        "hourglass" -> Icons.Rounded.HourglassBottom
        "key" -> Icons.Rounded.VpnKey

        // Home & Finance
        "clean" -> Icons.Rounded.CleaningServices
        "cleaning" -> Icons.Rounded.Checklist
        "home" -> Icons.Rounded.Home
        "money" -> Icons.Rounded.AttachMoney
        "piggy" -> Icons.Rounded.Savings
        "wallet" -> Icons.Rounded.AccountBalanceWallet
        "shopping" -> Icons.Rounded.ShoppingCart
        "clock" -> Icons.Rounded.Schedule
        "timer" -> Icons.Rounded.Timer
        "alarm" -> Icons.Rounded.Alarm
        "calendar" -> Icons.Rounded.CalendarToday
        "phone" -> Icons.Rounded.PhoneAndroid
        "car" -> Icons.Rounded.DirectionsCar
        "travel" -> Icons.Rounded.Luggage
        "flight" -> Icons.Rounded.Flight
        "bell", "notification" -> Icons.Rounded.Notifications
        "party" -> Icons.Rounded.Celebration
        "star" -> Icons.Rounded.Star
        "shield" -> Icons.Rounded.Shield
        "chat" -> Icons.Rounded.ChatBubble
        "gamepad" -> Icons.Rounded.SportsEsports
        "gift" -> Icons.Rounded.CardGiftcard
        "diamond" -> Icons.Rounded.Diamond
        "trending_up" -> Icons.AutoMirrored.Rounded.TrendingUp
        "trending_down" -> Icons.AutoMirrored.Rounded.TrendingDown
        "backup" -> Icons.Rounded.CloudUpload
        "bar_chart" -> Icons.Rounded.BarChart
        "check_circle" -> Icons.Rounded.CheckCircle
        "person" -> Icons.Rounded.Person
        "people" -> Icons.Rounded.Groups
        "archive" -> Icons.Rounded.Archive
        "add_circle" -> Icons.Rounded.AddCircle
        "info" -> Icons.Rounded.Info
        "lock" -> Icons.Rounded.Lock
        "lock_open" -> Icons.Rounded.LockOpen
        "open_in_new" -> Icons.AutoMirrored.Rounded.OpenInNew
        "settings" -> Icons.Rounded.Settings
        "laundry" -> Icons.Rounded.LocalLaundryService
        "movie" -> Icons.Rounded.Movie
        "folder" -> Icons.Rounded.Folder

        else -> Icons.Rounded.AutoAwesome
    }
}
