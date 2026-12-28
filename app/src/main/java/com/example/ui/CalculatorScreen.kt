package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.calculator.CalculatorViewModel
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.CalculatorTopBar
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.HistoryPanelContent
import com.example.ui.theme.CalcTheme
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel,
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val colors = CalcTheme.colors
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val copyAction: (String) -> Unit = remember(context, haptics, snackbarHostState, scope) {
    { textToCopy ->
      val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      clipboard?.setPrimaryClip(ClipData.newPlainText("Calculator Result", textToCopy))
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      scope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(
          message = context.getString(R.string.copied_to_clipboard, textToCopy),
          duration = SnackbarDuration.Short,
        )
      }
    }
  }

  val backgroundBrush = remember(colors.canvasTop, colors.canvasBottom) {
    Brush.verticalGradient(
      colors = listOf(colors.canvasTop, colors.canvasBottom),
    )
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .background(backgroundBrush),
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          shape = RoundedCornerShape(16.dp),
          containerColor = colors.elevatedPanel,
          contentColor = colors.displayText,
          modifier = Modifier.padding(bottom = 12.dp),
        )
      }
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      val isWideLayout = maxWidth >= 600.dp

      if (isWideLayout) {
        Row(modifier = Modifier.fillMaxSize()) {
          Column(
            modifier = Modifier
              .weight(0.62f)
              .fillMaxHeight(),
          ) {
            CalculatorTopBar(
              hasHistory = state.history.isNotEmpty(),
              isDarkTheme = isDarkTheme,
              showHistoryButton = false,
              onHistoryClick = {},
              onThemeToggleClick = { viewModel.toggleTheme(isDarkTheme) },
            )
            CalculatorDisplay(
              state = state,
              onCopyResult = copyAction,
              modifier = Modifier
                .weight(0.36f)
                .fillMaxWidth(),
            )
            CalculatorKeypad(
              canClearAll = state.canClearAll,
              activeOperator = state.activeOperator,
              onKeyPressed = viewModel::onKeyPressed,
              onClearAllLongPress = viewModel::clearAll,
              modifier = Modifier
                .weight(0.64f)
                .fillMaxWidth(),
            )
          }

          VerticalDivider(
            thickness = 1.dp,
            color = colors.subtleDivider.copy(alpha = 0.7f),
          )

          Box(
            modifier = Modifier
              .weight(0.38f)
              .fillMaxHeight()
              .padding(12.dp)
              .clip(RoundedCornerShape(24.dp))
              .background(colors.elevatedPanel.copy(alpha = 0.72f)),
          ) {
            HistoryPanelContent(
              history = state.history,
              onClearHistory = viewModel::clearHistory,
              onSelectEntry = viewModel::restoreHistoryEntry,
              onClose = null,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      } else {
        Column(modifier = Modifier.fillMaxSize()) {
          CalculatorTopBar(
            hasHistory = state.history.isNotEmpty(),
            isDarkTheme = isDarkTheme,
            showHistoryButton = true,
            onHistoryClick = { viewModel.toggleHistorySheet(true) },
            onThemeToggleClick = { viewModel.toggleTheme(isDarkTheme) },
          )
          CalculatorDisplay(
            state = state,
            onCopyResult = copyAction,
            modifier = Modifier
              .weight(0.36f)
              .fillMaxWidth(),
          )
          CalculatorKeypad(
            canClearAll = state.canClearAll,
            activeOperator = state.activeOperator,
            onKeyPressed = viewModel::onKeyPressed,
            onClearAllLongPress = viewModel::clearAll,
            modifier = Modifier
              .weight(0.64f)
              .fillMaxWidth(),
          )
        }

        if (state.isHistoryVisible) {
          HistoryBottomSheet(
            history = state.history,
            onDismiss = { viewModel.toggleHistorySheet(false) },
            onClearHistory = viewModel::clearHistory,
            onSelectEntry = viewModel::restoreHistoryEntry,
          )
        }
      }
    }
  }
}
