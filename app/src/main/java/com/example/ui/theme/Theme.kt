package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  isEInk: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  updateThemeColors(if (isEInk) false else darkTheme, isEInk = isEInk)
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val activity = view.context as? Activity
      val window = activity?.window
      if (window != null) {
        val isLightBars = isEInk || !darkTheme
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.isAppearanceLightStatusBars = isLightBars
        insetsController.isAppearanceLightNavigationBars = isLightBars

        (activity as? androidx.activity.ComponentActivity)?.let { compAct ->
          try {
            compAct.enableEdgeToEdge(
              statusBarStyle = if (isLightBars) {
                androidx.activity.SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
              } else {
                androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
              },
              navigationBarStyle = if (isLightBars) {
                androidx.activity.SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
              } else {
                androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
              }
            )
          } catch (_: Throwable) {}
        }
      }
    }
  }
  val colorScheme = if (isEInk) {
    lightColorScheme(
      primary = PrimaryViolet,
      onPrimary = Color.White,
      secondary = SecondaryViolet,
      onSecondary = Color.White,
      background = Color.White,
      onBackground = Color.Black,
      surface = Color.White,
      onSurface = Color.Black,
      surfaceVariant = Color(0xFFF5F5F7),
      onSurfaceVariant = Color(0xFF111115),
      outline = Color(0xFF111115),
      error = ErrorRed
    )
  } else if (darkTheme) {
    darkColorScheme(
      primary = PrimaryViolet,
      onPrimary = TextPrimary,
      secondary = SecondaryViolet,
      onSecondary = TextPrimary,
      background = AppBg,
      onBackground = TextPrimary,
      surface = AppCard,
      onSurface = TextPrimary,
      surfaceVariant = AppCard,
      onSurfaceVariant = TextSecondary,
      outline = AppBorder,
      error = ErrorRed
    )
  } else {
    lightColorScheme(
      primary = PrimaryViolet,
      onPrimary = Color.White,
      secondary = SecondaryViolet,
      onSecondary = Color.White,
      background = Color(0xFFF0F2F6),
      onBackground = Color(0xFF0F172A),
      surface = Color.White,
      onSurface = Color(0xFF0F172A),
      surfaceVariant = Color(0xFFE2E8F0),
      onSurfaceVariant = Color(0xFF64748B),
      outline = Color(0xFFCBD2DE),
      error = ErrorRed
    )
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
