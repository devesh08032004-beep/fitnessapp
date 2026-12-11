package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PeakDarkColorScheme =
  darkColorScheme(
    primary = GainEmerald,
    onPrimary = DeepObsidian,
    primaryContainer = GainEmeraldContainer,
    onPrimaryContainer = GainEmeraldBright,
    secondary = LossCoral,
    onSecondary = DeepObsidian,
    secondaryContainer = LossCoralContainer,
    onSecondaryContainer = LossCoralBright,
    tertiary = CyanPulse,
    onTertiary = DeepObsidian,
    background = DeepObsidian,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = SlateBorder,
    error = RoseAlert,
    onError = TextPrimaryDark,
    errorContainer = RoseAlertContainer,
    onErrorContainer = Color(0xFFFDA4AF),
  )

private val PeakLightColorScheme =
  lightColorScheme(
    primary = GainEmeraldDark,
    onPrimary = CrispWhite,
    primaryContainer = GainEmeraldTint,
    onPrimaryContainer = GainEmeraldDark,
    secondary = LossCoralDark,
    onSecondary = CrispWhite,
    secondaryContainer = LossCoralTint,
    onSecondaryContainer = LossCoralDark,
    tertiary = Color(0xFF0284C7),
    onTertiary = CrispWhite,
    background = IvoryBackground,
    onBackground = TextPrimaryLight,
    surface = CrispWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftSlateLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFE11D48),
    onError = CrispWhite,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF9F1239),
  )

val PeakShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun PeakFormTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) PeakDarkColorScheme else PeakLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = PeakShapes,
    content = content,
  )
}
