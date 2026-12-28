package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorUiState
import com.example.calculator.EvalError
import com.example.ui.theme.CalcTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun CalculatorTopBar(
  hasHistory: Boolean,
  isDarkTheme: Boolean,
  showHistoryButton: Boolean,
  onHistoryClick: () -> Unit,
  onThemeToggleClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = CalcTheme.colors
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Subtle typographic wordmark + orange indicator dot
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(start = 8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(8.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = SpaceGroteskFontFamily,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = (-0.2).sp,
        ),
        color = colors.expressionText,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (showHistoryButton) {
        IconButton(
          onClick = onHistoryClick,
          modifier = Modifier.testTag("history_button"),
        ) {
          Box {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = stringResource(R.string.cd_history),
              tint = colors.displayText.copy(alpha = 0.85f),
              modifier = Modifier.size(22.dp),
            )
            if (hasHistory) {
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .align(Alignment.TopEnd)
                  .offset(x = 2.dp, y = (-1).dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary),
              )
            }
          }
        }
      }

      IconButton(
        onClick = onThemeToggleClick,
        modifier = Modifier.testTag("theme_toggle_button"),
      ) {
        Icon(
          imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
          contentDescription = stringResource(R.string.cd_toggle_theme),
          tint = colors.displayText.copy(alpha = 0.85f),
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
fun CalculatorDisplay(
  state: CalculatorUiState,
  onCopyResult: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = CalcTheme.colors
  val exprScrollState = rememberScrollState()
  val resultScrollState = rememberScrollState()

  val isShowingSingleEntry = state.expression.isNotEmpty() && !state.isResultFinal &&
    !state.isLivePreview && state.error == null && state.displayResult.isEmpty()

  val primaryText = when {
    state.error != null -> ""
    state.expression.isEmpty() -> "0"
    isShowingSingleEntry -> state.formattedExpression
    state.displayResult.isNotEmpty() -> state.displayResult
    else -> state.formattedExpression
  }

  val secondaryText = when {
    state.error != null -> state.formattedExpression
    state.isResultFinal -> state.formattedExpression
    state.isLivePreview -> state.formattedExpression
    else -> ""
  }

  val canCopy = state.error == null && primaryText.isNotEmpty() && primaryText != "0"

  LaunchedEffect(state.formattedExpression) {
    exprScrollState.animateScrollTo(exprScrollState.maxValue)
    if (isShowingSingleEntry) {
      resultScrollState.animateScrollTo(resultScrollState.maxValue)
    }
  }

  LaunchedEffect(primaryText) {
    if (!isShowingSingleEntry) {
      resultScrollState.animateScrollTo(resultScrollState.maxValue)
    }
  }

  val resultFontSize: TextUnit = calculateAdaptiveDisplaySize(primaryText.length)
  val resultColor by animateColorAsState(
    targetValue = when {
      state.isLivePreview -> colors.displayText.copy(alpha = 0.62f)
      state.expression.isEmpty() -> colors.displayText.copy(alpha = 0.45f)
      else -> colors.displayText
    },
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "resultColor",
  )

  val resultScale by animateFloatAsState(
    targetValue = if (state.isResultFinal) 1f else if (state.isLivePreview) 0.88f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "resultScale",
  )

  val expressionLabel = stringResource(R.string.label_expression)
  val resultLabel = stringResource(R.string.label_result)
  val copyHint = stringResource(R.string.cd_copy_result)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp),
    verticalArrangement = Arrangement.Bottom,
    horizontalAlignment = Alignment.End,
  ) {
    // Secondary expression line (history context or live formula)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(40.dp),
      contentAlignment = Alignment.BottomEnd,
    ) {
      androidx.compose.animation.AnimatedVisibility(
        visible = secondaryText.isNotEmpty(),
        enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)),
        exit = fadeOut(spring(stiffness = Spring.StiffnessHigh)),
      ) {
        Text(
          text = secondaryText,
          modifier = Modifier
            .horizontalScroll(exprScrollState)
            .testTag("expression_text")
            .semantics { contentDescription = "$expressionLabel: $secondaryText" },
          style = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = if (secondaryText.length > 18) 17.sp else 21.sp,
            fontFeatureSettings = "tnum",
          ),
          color = colors.expressionText,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.End,
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Error banner OR main result display
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(78.dp),
      contentAlignment = Alignment.CenterEnd,
    ) {
      if (state.error != null) {
        val errorMessage = when (state.error) {
          EvalError.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
          EvalError.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
          EvalError.OVERFLOW -> stringResource(R.string.error_overflow)
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("error_banner")
            .semantics { liveRegion = LiveRegionMode.Assertive },
        ) {
          Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = errorMessage,
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onErrorContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      } else {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.End,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
              enabled = canCopy,
              onClick = { onCopyResult(primaryText) },
            )
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .semantics {
              contentDescription = if (canCopy) {
                "$resultLabel: $primaryText. $copyHint"
              } else {
                "$resultLabel: $primaryText"
              }
              liveRegion = LiveRegionMode.Polite
            },
        ) {
          if (state.isLivePreview) {
            Text(
              text = "=",
              style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontSize = (resultFontSize.value * 0.65f).sp,
                color = colors.expressionText.copy(alpha = 0.6f),
              ),
              modifier = Modifier.padding(end = 6.dp),
            )
          }

          AnimatedContent(
            targetState = state.isResultFinal,
            transitionSpec = {
              (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                scaleIn(initialScale = 0.96f, animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessHigh)))
            },
            label = "resultFinalTransition",
          ) { _ ->
            Text(
              text = primaryText,
              modifier = Modifier
                .horizontalScroll(resultScrollState)
                .graphicsLayer {
                  scaleX = resultScale
                  scaleY = resultScale
                  transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0.5f)
                }
                .testTag("display_result"),
              style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontSize = resultFontSize,
                lineHeight = (resultFontSize.value * 1.15f).sp,
                fontWeight = if (state.isResultFinal) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = (-1.5).sp,
                fontFeatureSettings = "tnum",
              ),
              color = resultColor,
              maxLines = 1,
              softWrap = false,
              textAlign = TextAlign.End,
            )
          }
        }
      }
    }

    // Subtle copy affordance caption when a final result is ready
    Box(
      modifier = Modifier
        .height(22.dp)
        .fillMaxWidth(),
      contentAlignment = Alignment.CenterEnd,
    ) {
      androidx.compose.animation.AnimatedVisibility(
        visible = state.isResultFinal && state.error == null && primaryText != "0",
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier
            .padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint = colors.expressionText.copy(alpha = 0.65f),
            modifier = Modifier.size(12.dp),
          )
          Text(
            text = stringResource(R.string.cd_copy_result),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = colors.expressionText.copy(alpha = 0.65f),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    HorizontalDivider(
      thickness = 1.dp,
      color = colors.subtleDivider.copy(alpha = 0.7f),
    )
  }
}

private fun calculateAdaptiveDisplaySize(length: Int): TextUnit = when {
  length <= 8 -> 58.sp
  length <= 10 -> 50.sp
  length <= 12 -> 42.sp
  length <= 15 -> 36.sp
  length <= 19 -> 31.sp
  else -> 27.sp
}
