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
data class CalculatorColors(
  val canvasTop: Color,
  val canvasBottom: Color,
  val digitKey: Color,
  val digitKeyPressed: Color,
  val digitKeyText: Color,
  val utilityKey: Color,
  val utilityKeyText: Color,
  val operatorKey: Color,
  val operatorKeyActive: Color,
  val operatorKeyText: Color,
  val operatorKeyActiveText: Color,
  val equalsKey: Color,
  val equalsKeyText: Color,
  val displayText: Color,
  val expressionText: Color,
  val subtleDivider: Color,
  val elevatedPanel: Color,
  val isDark: Boolean,
)

private val LightCalculatorColors = CalculatorColors(
  canvasTop = LightCanvas,
  canvasBottom = LightCanvasBottom,
  digitKey = LightKeyDigit,
  digitKeyPressed = LightKeyDigitPressed,
  digitKeyText = LightInk,
  utilityKey = LightKeyUtility,
  utilityKeyText = LightKeyUtilityText,
  operatorKey = LightKeyOperator,
  operatorKeyActive = LightKeyOperatorActive,
  operatorKeyText = LightKeyOperatorText,
  operatorKeyActiveText = Color.White,
  equalsKey = LightAccent,
  equalsKeyText = Color.White,
  displayText = LightInk,
  expressionText = LightInkMuted,
  subtleDivider = LightOutline,
  elevatedPanel = LightSurfaceElevated,
  isDark = false,
)

private val DarkCalculatorColors = CalculatorColors(
  canvasTop = DarkCanvas,
  canvasBottom = DarkCanvasBottom,
  digitKey = DarkKeyDigit,
  digitKeyPressed = DarkKeyDigitPressed,
  digitKeyText = DarkInk,
  utilityKey = DarkKeyUtility,
  utilityKeyText = DarkKeyUtilityText,
  operatorKey = DarkKeyOperator,
  operatorKeyActive = DarkKeyOperatorActive,
  operatorKeyText = DarkKeyOperatorText,
  operatorKeyActiveText = Color(0xFF1A0D07),
  equalsKey = DarkAccent,
  equalsKeyText = Color.White,
  displayText = DarkInk,
  expressionText = DarkInkMuted,
  subtleDivider = DarkOutline,
  elevatedPanel = DarkSurfaceElevated,
  isDark = true,
)

val LocalCalculatorColors = staticCompositionLocalOf { LightCalculatorColors }

private val DarkColorScheme = darkColorScheme(
  primary = DarkAccent,
  onPrimary = Color.White,
  primaryContainer = DarkKeyOperator,
  onPrimaryContainer = DarkKeyOperatorText,
  secondary = DarkKeyUtility,
  onSecondary = DarkKeyUtilityText,
  background = DarkCanvas,
  onBackground = DarkInk,
  surface = DarkSurfaceElevated,
  onSurface = DarkInk,
  surfaceVariant = DarkKeyDigit,
  onSurfaceVariant = DarkInkMuted,
  outline = DarkOutline,
  error = DarkError,
  errorContainer = DarkErrorContainer,
  onErrorContainer = DarkOnErrorContainer,
)

private val LightColorScheme = lightColorScheme(
  primary = LightAccent,
  onPrimary = Color.White,
  primaryContainer = LightKeyOperator,
  onPrimaryContainer = LightKeyOperatorText,
  secondary = LightKeyUtility,
  onSecondary = LightKeyUtilityText,
  background = LightCanvas,
  onBackground = LightInk,
  surface = LightSurfaceElevated,
  onSurface = LightInk,
  surfaceVariant = LightKeyDigit,
  onSurfaceVariant = LightInkMuted,
  outline = LightOutline,
  error = LightError,
  errorContainer = LightErrorContainer,
  onErrorContainer = LightOnErrorContainer,
)

val CalculatorShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(28.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun CalculatorTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val calcColors = if (darkTheme) DarkCalculatorColors else LightCalculatorColors

  CompositionLocalProvider(LocalCalculatorColors provides calcColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CalculatorTypography,
      shapes = CalculatorShapes,
      content = content,
    )
  }
}

object CalcTheme {
  val colors: CalculatorColors
    @Composable
    get() = LocalCalculatorColors.current
}
