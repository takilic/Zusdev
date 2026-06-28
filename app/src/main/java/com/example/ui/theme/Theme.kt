package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = NeonCyan,
  secondary = NeonGreen,
  tertiary = NeonPink,
  background = DarkBg,
  surface = DarkSurface,
  onPrimary = Color.Black,
  onSecondary = Color.Black,
  onTertiary = Color.White,
  onBackground = LightText,
  onSurface = LightText,
)

private val LightColorScheme = DarkColorScheme // Default to premium dark always

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark TV style always
  dynamicColor: Boolean = false, // Force custom brand neon identity
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
