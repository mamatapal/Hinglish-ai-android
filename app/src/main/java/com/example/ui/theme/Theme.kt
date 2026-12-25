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
data class AssistantSemanticColors(
  val noticeBanner: Color,
  val noticeText: Color,
  val noticeBorder: Color,
  val cardBorder: Color,
)

private val LightSemanticColors = AssistantSemanticColors(
  noticeBanner = NoticeBannerLight,
  noticeText = NoticeTextLight,
  noticeBorder = NoticeBorderLight,
  cardBorder = HairlineOutlineLight,
)

private val DarkSemanticColors = AssistantSemanticColors(
  noticeBanner = NoticeBannerDark,
  noticeText = NoticeTextDark,
  noticeBorder = NoticeBorderDark,
  cardBorder = HairlineOutlineDark,
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
  primary = TealPrimaryLight,
  onPrimary = OnTealPrimaryLight,
  primaryContainer = TealContainerLight,
  onPrimaryContainer = OnTealContainerLight,
  secondary = TerracottaSecondaryLight,
  onSecondary = OnTerracottaSecondaryLight,
  secondaryContainer = TerracottaContainerLight,
  onSecondaryContainer = OnTerracottaContainerLight,
  tertiary = SageTertiaryLight,
  onTertiary = OnSageTertiaryLight,
  tertiaryContainer = SageContainerLight,
  onTertiaryContainer = OnSageContainerLight,
  background = IvoryBackgroundLight,
  onBackground = InkOnBackgroundLight,
  surface = CardSurfaceLight,
  onSurface = InkOnBackgroundLight,
  surfaceVariant = SurfaceMutedLight,
  onSurfaceVariant = SubtleOnSurfaceLight,
  surfaceContainerLowest = CardSurfaceLight,
  surfaceContainerLow = IvoryBackgroundLight,
  surfaceContainer = SurfaceMutedLight,
  surfaceContainerHigh = SurfaceHighLight,
  surfaceContainerHighest = SurfaceHighLight,
  outline = HairlineOutlineLight,
  outlineVariant = HairlineOutlineLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = TealPrimaryDark,
  onPrimary = OnTealPrimaryDark,
  primaryContainer = TealContainerDark,
  onPrimaryContainer = OnTealContainerDark,
  secondary = TerracottaSecondaryDark,
  onSecondary = OnTerracottaSecondaryDark,
  secondaryContainer = TerracottaContainerDark,
  onSecondaryContainer = OnTerracottaContainerDark,
  tertiary = SageTertiaryDark,
  onTertiary = OnSageTertiaryDark,
  tertiaryContainer = SageContainerDark,
  onTertiaryContainer = OnSageContainerDark,
  background = SlateBackgroundDark,
  onBackground = InkOnBackgroundDark,
  surface = CardSurfaceDark,
  onSurface = InkOnBackgroundDark,
  surfaceVariant = SurfaceMutedDark,
  onSurfaceVariant = SubtleOnSurfaceDark,
  surfaceContainerLowest = SlateBackgroundDark,
  surfaceContainerLow = CardSurfaceDark,
  surfaceContainer = SurfaceMutedDark,
  surfaceContainerHigh = SurfaceHighDark,
  surfaceContainerHighest = SurfaceHighDark,
  outline = HairlineOutlineDark,
  outlineVariant = HairlineOutlineDark,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HinglishAssistantTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
