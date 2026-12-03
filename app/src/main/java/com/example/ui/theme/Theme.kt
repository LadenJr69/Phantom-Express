package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PhantomColorScheme = darkColorScheme(
  primary = SpectralCyan,
  onPrimary = ForestGreenDeep,
  primaryContainer = ForestGreenDark,
  onPrimaryContainer = SpectralCyanLight,
  secondary = MutedViolet,
  onSecondary = Color.White,
  secondaryContainer = MutedVioletDark,
  onSecondaryContainer = MutedVioletLight,
  tertiary = SuitRelicGold,
  onTertiary = ForestGreenDeep,
  background = CharcoalDark,
  onBackground = PaleMoonlight,
  surface = CharcoalSurface,
  onSurface = PaleMoonlight,
  surfaceVariant = CharcoalCard,
  onSurfaceVariant = MoonlightDim,
  outline = CharcoalCardBorder
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = PhantomColorScheme,
    typography = Typography,
    content = content
  )
}
