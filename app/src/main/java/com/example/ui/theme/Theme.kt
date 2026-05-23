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

private val DarkColorScheme = darkColorScheme(
  primary = UsmaniaPrimary,
  onPrimary = UsmaniaOnPrimary,
  primaryContainer = UsmaniaPrimaryContainer,
  secondary = UsmaniaSecondary,
  onSecondary = UsmaniaOnSecondary,
  secondaryContainer = UsmaniaSecondaryContainer,
  tertiary = UsmaniaTertiary,
  onTertiary = UsmaniaOnTertiary,
  background = UsmaniaOnBackground,
  onBackground = UsmaniaBackground,
  surface = Color(0xFF1E1F22),
  onSurface = Color(0xFFF0F0F3),
  surfaceVariant = Color(0xFF2B2D31),
  onSurfaceVariant = Color(0xFFBECABB),
  outline = UsmaniaOutlineVariant
)

private val LightColorScheme = lightColorScheme(
  primary = UsmaniaPrimary,
  onPrimary = UsmaniaOnPrimary,
  primaryContainer = UsmaniaPrimaryContainer,
  secondary = UsmaniaSecondary,
  onSecondary = UsmaniaOnSecondary,
  secondaryContainer = UsmaniaSecondaryContainer,
  tertiary = UsmaniaTertiary,
  onTertiary = UsmaniaOnTertiary,
  background = UsmaniaBackground,
  onBackground = UsmaniaOnBackground,
  surface = UsmaniaSurface,
  onSurface = UsmaniaOnSurface,
  surfaceVariant = UsmaniaSurfaceVariant,
  onSurfaceVariant = UsmaniaOnSurfaceVariant,
  outline = UsmaniaOutline,
  outlineVariant = UsmaniaOutlineVariant,
  error = UsmaniaError
)

@Composable
fun MyApplicationTheme(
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
