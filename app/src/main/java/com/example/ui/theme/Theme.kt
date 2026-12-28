package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ScaleSemanticColors(
  val imperialAccent: Color,
  val imperialContainer: Color,
  val metricAccent: Color,
  val metricContainer: Color,
  val tapeYellow: Color,
  val tapeInk: Color,
  val cardBorder: Color,
  val gridLine: Color,
)

val LocalScaleColors =
  staticCompositionLocalOf {
    ScaleSemanticColors(
      imperialAccent = ImperialVermilion,
      imperialContainer = ImperialSoftBg,
      metricAccent = MetricTeal,
      metricContainer = MetricSoftBg,
      tapeYellow = BananaGold,
      tapeInk = InkCharcoal,
      cardBorder = InkOutline,
      gridLine = Color(0x140E6B6E),
    )
  }

private val LightScaleColors =
  ScaleSemanticColors(
    imperialAccent = ImperialVermilion,
    imperialContainer = ImperialSoftBg,
    metricAccent = MetricTeal,
    metricContainer = MetricSoftBg,
    tapeYellow = BananaGold,
    tapeInk = InkCharcoal,
    cardBorder = InkOutline,
    gridLine = Color(0x140E6B6E),
  )

private val DarkScaleColors =
  ScaleSemanticColors(
    imperialAccent = ImperialDarkAccent,
    imperialContainer = ImperialDarkBg,
    metricAccent = MetricDarkAccent,
    metricContainer = MetricDarkBg,
    tapeYellow = BananaGold,
    tapeInk = InkCharcoal,
    cardBorder = NightOutline,
    gridLine = Color(0x185AD2D6),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = InkCharcoal,
    onPrimary = PaperBackground,
    primaryContainer = BananaGold,
    onPrimaryContainer = InkCharcoal,
    secondary = MetricTeal,
    onSecondary = Color.White,
    secondaryContainer = MetricSoftBg,
    onSecondaryContainer = InkCharcoal,
    tertiary = ImperialVermilion,
    onTertiary = Color.White,
    tertiaryContainer = ImperialSoftBg,
    onTertiaryContainer = InkCharcoal,
    background = PaperBackground,
    onBackground = InkCharcoal,
    surface = PaperSurface,
    onSurface = InkCharcoal,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = PaperSurfaceVariant,
    surfaceContainerHigh = PaperSurfaceHigh,
    surfaceContainerHighest = PaperSurfaceHigh,
    outline = InkOutlineStrong,
    outlineVariant = InkOutline,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = BananaGold,
    onPrimary = InkCharcoal,
    primaryContainer = Color(0xFF473700),
    onPrimaryContainer = BananaCream,
    secondary = MetricDarkAccent,
    onSecondary = Color(0xFF062527),
    secondaryContainer = MetricDarkBg,
    onSecondaryContainer = MetricDarkAccent,
    tertiary = ImperialDarkAccent,
    onTertiary = Color(0xFF3A0D05),
    tertiaryContainer = ImperialDarkBg,
    onTertiaryContainer = ImperialDarkAccent,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceVariant,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHigh,
    outline = NightOutlineStrong,
    outlineVariant = NightOutline,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun BananaScaleTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkScaleColors else LightScaleColors
  CompositionLocalProvider(LocalScaleColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}

val MaterialTheme.scaleColors: ScaleSemanticColors
  @Composable get() = LocalScaleColors.current
