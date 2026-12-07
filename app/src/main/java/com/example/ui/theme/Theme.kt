package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.ThemeMode

@Immutable
data class CatSemanticColors(
  val answeredBg: Color,
  val answeredFg: Color,
  val flaggedBg: Color,
  val flaggedFg: Color,
  val unansweredBg: Color,
  val unansweredFg: Color,
  val currentBorder: Color,
  val passBg: Color,
  val passFg: Color,
  val failBg: Color,
  val failFg: Color,
  val twkAccent: Color,
  val tiuAccent: Color,
  val tkpAccent: Color,
)

private val LightSemanticColors =
  CatSemanticColors(
    answeredBg = CatEmeraldContainerLight,
    answeredFg = CatOnEmeraldContainerLight,
    flaggedBg = CatGoldContainerLight,
    flaggedFg = CatOnGoldContainerLight,
    unansweredBg = LightSurfaceVariant,
    unansweredFg = LightTextSecondary,
    currentBorder = CatNavy,
    passBg = CatEmeraldContainerLight,
    passFg = CatEmerald,
    failBg = CatCrimsonContainerLight,
    failFg = CatCrimson,
    twkAccent = Color(0xFFB91C1C),
    tiuAccent = CatNavyBright,
    tkpAccent = CatEmerald,
  )

private val DarkSemanticColors =
  CatSemanticColors(
    answeredBg = DarkEmeraldContainer,
    answeredFg = DarkOnEmeraldContainer,
    flaggedBg = DarkGoldContainer,
    flaggedFg = DarkOnGoldContainer,
    unansweredBg = DarkSurfaceVariant,
    unansweredFg = DarkTextSecondary,
    currentBorder = DarkPrimary,
    passBg = DarkEmeraldContainer,
    passFg = CatEmeraldBright,
    failBg = DarkCrimsonContainer,
    failFg = CatCrimsonLight,
    twkAccent = Color(0xFFFCA5A5),
    tiuAccent = DarkPrimary,
    tkpAccent = Color(0xFF6EE7B7),
  )

val LocalCatColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme =
  lightColorScheme(
    primary = CatNavy,
    onPrimary = Color.White,
    primaryContainer = CatNavyContainerLight,
    onPrimaryContainer = CatOnNavyContainerLight,
    secondary = CatEmerald,
    onSecondary = Color.White,
    secondaryContainer = CatEmeraldContainerLight,
    onSecondaryContainer = CatOnEmeraldContainerLight,
    tertiary = CatGold,
    onTertiary = Color.White,
    tertiaryContainer = CatGoldContainerLight,
    onTertiaryContainer = CatOnGoldContainerLight,
    error = CatCrimson,
    onError = Color.White,
    errorContainer = CatCrimsonContainerLight,
    onErrorContainer = CatOnCrimsonContainerLight,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = CatEmeraldBright,
    onSecondary = Color(0xFF002117),
    secondaryContainer = DarkEmeraldContainer,
    onSecondaryContainer = DarkOnEmeraldContainer,
    tertiary = CatGoldBright,
    onTertiary = Color(0xFF3E2200),
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = DarkOnGoldContainer,
    error = CatCrimsonLight,
    onError = Color(0xFF450A0A),
    errorContainer = DarkCrimsonContainer,
    onErrorContainer = DarkOnCrimsonContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun SimulasiCatTheme(
  themeMode: ThemeMode = ThemeMode.LIGHT,
  hasDarkTopBar: Boolean = false,
  content: @Composable () -> Unit,
) {
  val isDark =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
  val semanticColors = if (isDark) DarkSemanticColors else LightSemanticColors

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val activity = view.context as? Activity
      if (activity != null) {
        val insetsController = WindowCompat.getInsetsController(activity.window, view)
        insetsController.isAppearanceLightStatusBars = !isDark && !hasDarkTopBar
        insetsController.isAppearanceLightNavigationBars = !isDark
      }
    }
  }

  CompositionLocalProvider(LocalCatColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
