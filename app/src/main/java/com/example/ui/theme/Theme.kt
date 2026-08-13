package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = ProPolishPrimaryContainer,
    secondary = ProPolishPrimary,
    tertiary = TealMapAccent,
    background = Color(0xFF1A1C1E),
    surface = Color(0xFF2B2D30),
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ProPolishPrimary,
    secondary = ProPolishPrimaryContainer,
    tertiary = TealMapAccent,
    background = ProPolishBackground,
    surface = ProPolishSurface,
    onPrimary = Color.White,
    onSecondary = ProPolishOnPrimaryContainer,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
  )

@Composable
fun TravelAppTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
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

