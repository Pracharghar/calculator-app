package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorKey
import com.example.calculator.ExpressionEvaluator
import com.example.ui.theme.CalcTheme
import com.example.ui.theme.SpaceGroteskFontFamily

private enum class KeyStyle {
  DIGIT,
  UTILITY,
  OPERATOR,
  EQUALS,
}

private data class KeySpec(
  val label: String,
  val key: CalculatorKey,
  val style: KeyStyle,
  val testTag: String,
  val contentDesc: String,
  val isBackspace: Boolean = false,
)

@Composable
fun CalculatorKeypad(
  canClearAll: Boolean,
  activeOperator: Char?,
  onKeyPressed: (CalculatorKey) -> Unit,
  onClearAllLongPress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyGap = 11.dp
  val clearLabel = stringResource(if (canClearAll) R.string.key_ac else R.string.key_c)
  val cdClear = stringResource(R.string.cd_clear)
  val cdBackspace = stringResource(R.string.cd_backspace)
  val cdPercent = stringResource(R.string.cd_percent)
  val cdDivide = stringResource(R.string.cd_divide)
  val cdMultiply = stringResource(R.string.cd_multiply)
  val cdSubtract = stringResource(R.string.cd_subtract)
  val cdAdd = stringResource(R.string.cd_add)
  val cdToggleSign = stringResource(R.string.cd_toggle_sign)
  val cdDecimal = stringResource(R.string.cd_decimal)
  val cdEquals = stringResource(R.string.cd_equals)

  val rows = remember(clearLabel, cdClear, cdBackspace, cdPercent, cdDivide, cdMultiply, cdSubtract, cdAdd, cdToggleSign, cdDecimal, cdEquals) {
    listOf(
      listOf(
        KeySpec(clearLabel, CalculatorKey.Clear, KeyStyle.UTILITY, "key_clear", cdClear),
        KeySpec("⌫", CalculatorKey.Backspace, KeyStyle.UTILITY, "key_backspace", cdBackspace, isBackspace = true),
        KeySpec("%", CalculatorKey.Percent, KeyStyle.UTILITY, "key_percent", cdPercent),
        KeySpec(ExpressionEvaluator.OP_DIV.toString(), CalculatorKey.Operator(ExpressionEvaluator.OP_DIV), KeyStyle.OPERATOR, "key_divide", cdDivide),
      ),
      listOf(
        KeySpec("7", CalculatorKey.Digit('7'), KeyStyle.DIGIT, "key_7", "7"),
        KeySpec("8", CalculatorKey.Digit('8'), KeyStyle.DIGIT, "key_8", "8"),
        KeySpec("9", CalculatorKey.Digit('9'), KeyStyle.DIGIT, "key_9", "9"),
        KeySpec(ExpressionEvaluator.OP_MUL.toString(), CalculatorKey.Operator(ExpressionEvaluator.OP_MUL), KeyStyle.OPERATOR, "key_multiply", cdMultiply),
      ),
      listOf(
        KeySpec("4", CalculatorKey.Digit('4'), KeyStyle.DIGIT, "key_4", "4"),
        KeySpec("5", CalculatorKey.Digit('5'), KeyStyle.DIGIT, "key_5", "5"),
        KeySpec("6", CalculatorKey.Digit('6'), KeyStyle.DIGIT, "key_6", "6"),
        KeySpec(ExpressionEvaluator.OP_SUB.toString(), CalculatorKey.Operator(ExpressionEvaluator.OP_SUB), KeyStyle.OPERATOR, "key_subtract", cdSubtract),
      ),
      listOf(
        KeySpec("1", CalculatorKey.Digit('1'), KeyStyle.DIGIT, "key_1", "1"),
        KeySpec("2", CalculatorKey.Digit('2'), KeyStyle.DIGIT, "key_2", "2"),
        KeySpec("3", CalculatorKey.Digit('3'), KeyStyle.DIGIT, "key_3", "3"),
        KeySpec(ExpressionEvaluator.OP_ADD.toString(), CalculatorKey.Operator(ExpressionEvaluator.OP_ADD), KeyStyle.OPERATOR, "key_add", cdAdd),
      ),
      listOf(
        KeySpec("+/−", CalculatorKey.ToggleSign, KeyStyle.DIGIT, "key_sign", cdToggleSign),
        KeySpec("0", CalculatorKey.Digit('0'), KeyStyle.DIGIT, "key_0", "0"),
        KeySpec(".", CalculatorKey.Decimal, KeyStyle.DIGIT, "key_decimal", cdDecimal),
        KeySpec("=", CalculatorKey.Equals, KeyStyle.EQUALS, "key_equals", cdEquals),
      ),
    )
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(keyGap),
  ) {
    rows.forEach { row ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(keyGap),
      ) {
        row.forEach { spec ->
          val isActiveOperator = spec.key is CalculatorKey.Operator &&
            activeOperator == spec.key.symbol
          CalculatorKeyButton(
            spec = spec,
            isActiveOperator = isActiveOperator,
            onClick = { onKeyPressed(spec.key) },
            onLongClick = if (spec.isBackspace) onClearAllLongPress else null,
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalculatorKeyButton(
  spec: KeySpec,
  isActiveOperator: Boolean,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val colors = CalcTheme.colors
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.93f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessHigh,
    ),
    label = "keyScale",
  )

  val targetContainer = when (spec.style) {
    KeyStyle.DIGIT -> if (isPressed) colors.digitKeyPressed else colors.digitKey
    KeyStyle.UTILITY -> colors.utilityKey
    KeyStyle.OPERATOR -> if (isActiveOperator) colors.operatorKeyActive else colors.operatorKey
    KeyStyle.EQUALS -> colors.equalsKey
  }

  val containerColor by animateColorAsState(
    targetValue = targetContainer,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "keyBg",
  )

  val targetContent = when (spec.style) {
    KeyStyle.DIGIT -> colors.digitKeyText
    KeyStyle.UTILITY -> colors.utilityKeyText
    KeyStyle.OPERATOR -> if (isActiveOperator) colors.operatorKeyActiveText else colors.operatorKeyText
    KeyStyle.EQUALS -> colors.equalsKeyText
  }

  val contentColor by animateColorAsState(
    targetValue = targetContent,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "keyContent",
  )

  val shape = RoundedCornerShape(24.dp)
  val elevation = if (!colors.isDark && spec.style == KeyStyle.DIGIT) 1.5.dp else 0.dp

  Box(
    modifier = modifier
      .heightIn(min = 52.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .then(
        if (elevation > 0.dp) {
          Modifier.shadow(elevation = elevation, shape = shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.12f))
        } else {
          Modifier
        },
      )
      .clip(shape)
      .background(containerColor)
      .combinedClickable(
        interactionSource = interactionSource,
        indication = ripple(color = contentColor.copy(alpha = 0.16f)),
        role = Role.Button,
        onClick = {
          haptics.performHapticFeedback(
            if (spec.style == KeyStyle.EQUALS) HapticFeedbackType.LongPress
            else HapticFeedbackType.TextHandleMove,
          )
          onClick()
        },
        onLongClick = onLongClick?.let { action ->
          {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            action()
          }
        },
      )
      .testTag(spec.testTag)
      .semantics { contentDescription = spec.contentDesc },
    contentAlignment = Alignment.Center,
  ) {
    if (spec.isBackspace) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(24.dp),
      )
    } else {
      val fontSize = when (spec.style) {
        KeyStyle.OPERATOR, KeyStyle.EQUALS -> 30.sp
        KeyStyle.UTILITY -> if (spec.label.length > 1) 19.sp else 23.sp
        KeyStyle.DIGIT -> if (spec.label.length > 1) 20.sp else 27.sp
      }
      val fontWeight = when (spec.style) {
        KeyStyle.OPERATOR, KeyStyle.EQUALS -> FontWeight.Medium
        KeyStyle.UTILITY -> FontWeight.Medium
        KeyStyle.DIGIT -> FontWeight.Normal
      }
      Text(
        text = spec.label,
        style = MaterialTheme.typography.headlineMedium.copy(
          fontFamily = SpaceGroteskFontFamily,
          fontSize = fontSize,
          fontWeight = fontWeight,
          fontFeatureSettings = "tnum",
        ),
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}
