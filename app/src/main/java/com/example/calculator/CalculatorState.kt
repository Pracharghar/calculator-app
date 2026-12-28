package com.example.calculator

import androidx.compose.runtime.Immutable

@Immutable
data class HistoryEntry(
  val id: Long,
  val expression: String,
  val result: String,
  val rawResult: String,
)

@Immutable
data class CalculatorUiState(
  val expression: String = "",
  val formattedExpression: String = "",
  val displayResult: String = "0",
  val isLivePreview: Boolean = false,
  val isResultFinal: Boolean = false,
  val error: EvalError? = null,
  val activeOperator: Char? = null,
  val history: List<HistoryEntry> = emptyList(),
  val isHistoryVisible: Boolean = false,
  val darkThemeOverride: Boolean? = null,
) {
  val canClearAll: Boolean
    get() = expression.isEmpty() || isResultFinal
}

sealed interface CalculatorKey {
  data class Digit(val value: Char) : CalculatorKey
  data object Decimal : CalculatorKey
  data class Operator(val symbol: Char) : CalculatorKey
  data object Percent : CalculatorKey
  data object ToggleSign : CalculatorKey
  data object Backspace : CalculatorKey
  data object Clear : CalculatorKey
  data object Equals : CalculatorKey
}
