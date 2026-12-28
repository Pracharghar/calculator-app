package com.example.calculator

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private var nextHistoryId = 1L
  private var lastRawResult: String = "0"

  companion object {
    private const val MAX_EXPRESSION_LENGTH = 64
    private const val MAX_OPERAND_LENGTH = 15
    private const val MAX_HISTORY_ITEMS = 50
  }

  fun onKeyPressed(key: CalculatorKey) {
    when (key) {
      is CalculatorKey.Digit -> appendDigit(key.value)
      CalculatorKey.Decimal -> appendDecimal()
      is CalculatorKey.Operator -> appendOperator(key.symbol)
      CalculatorKey.Percent -> appendPercent()
      CalculatorKey.ToggleSign -> toggleSign()
      CalculatorKey.Backspace -> backspace()
      CalculatorKey.Clear -> clearAll()
      CalculatorKey.Equals -> evaluateFinal()
    }
  }

  fun toggleHistorySheet(visible: Boolean) {
    _uiState.update { it.copy(isHistoryVisible = visible) }
  }

  fun clearHistory() {
    _uiState.update { it.copy(history = emptyList()) }
  }

  fun restoreHistoryEntry(entry: HistoryEntry) {
    lastRawResult = entry.rawResult
    _uiState.update {
      it.copy(
        expression = entry.rawResult,
        formattedExpression = ExpressionEvaluator.formatExpressionForDisplay(entry.rawResult),
        displayResult = entry.result,
        isLivePreview = false,
        isResultFinal = true,
        error = null,
        activeOperator = null,
        isHistoryVisible = false,
      )
    }
  }

  fun toggleTheme(currentlyDark: Boolean) {
    _uiState.update { it.copy(darkThemeOverride = !currentlyDark) }
  }

  fun clearAll() {
    lastRawResult = "0"
    _uiState.update {
      it.copy(
        expression = "",
        formattedExpression = "",
        displayResult = "0",
        isLivePreview = false,
        isResultFinal = false,
        error = null,
        activeOperator = null,
      )
    }
  }

  private fun appendDigit(digit: Char) {
    _uiState.update { state ->
      val baseExpr = if (state.isResultFinal || state.error != null) "" else state.expression
      if (baseExpr.length >= MAX_EXPRESSION_LENGTH) return@update state

      // Prevent adding digits directly after closing paren or percent without operator
      val nextExpr = when {
        baseExpr.endsWith(')') || baseExpr.endsWith(ExpressionEvaluator.OP_PCT) -> {
          baseExpr + ExpressionEvaluator.OP_MUL + digit
        }
        else -> {
          val trailingOperand = currentOperandSlice(baseExpr)
          val rawDigits = trailingOperand.value.filter { it.isDigit() }
          if (rawDigits.length >= MAX_OPERAND_LENGTH) return@update state
          if (trailingOperand.value == "0") {
            baseExpr.dropLast(1) + digit
          } else {
            baseExpr + digit
          }
        }
      }
      buildTypingState(state, nextExpr)
    }
  }

  private fun appendDecimal() {
    _uiState.update { state ->
      val baseExpr = if (state.isResultFinal || state.error != null) "" else state.expression
      if (baseExpr.length >= MAX_EXPRESSION_LENGTH) return@update state

      val nextExpr = when {
        baseExpr.isEmpty() -> "0."
        baseExpr.endsWith(')') || baseExpr.endsWith(ExpressionEvaluator.OP_PCT) -> {
          baseExpr + ExpressionEvaluator.OP_MUL + "0."
        }
        ExpressionEvaluator.isBinaryOperator(baseExpr.last()) || baseExpr.last() == '(' -> {
          baseExpr + "0."
        }
        else -> {
          val trailing = currentOperandSlice(baseExpr)
          if (trailing.value.contains('.')) return@update state
          baseExpr + '.'
        }
      }
      buildTypingState(state, nextExpr)
    }
  }

  private fun appendOperator(op: Char) {
    _uiState.update { state ->
      if (state.error != null) {
        return@update state
      }
      val baseExpr = if (state.isResultFinal) lastRawResult else state.expression

      if (baseExpr.isEmpty()) {
        // Allow starting with negative sign only
        if (op == ExpressionEvaluator.OP_SUB) {
          return@update buildTypingState(state, op.toString()).copy(activeOperator = op)
        }
        return@update state
      }

      if (baseExpr.length >= MAX_EXPRESSION_LENGTH && !ExpressionEvaluator.isBinaryOperator(baseExpr.last())) {
        return@update state
      }

      // Close an unclosed negative wrapper before applying a new binary operator
      val normalizedBase = autoCloseParens(baseExpr)

      val nextExpr = when {
        normalizedBase == ExpressionEvaluator.OP_SUB.toString() -> {
          if (op == ExpressionEvaluator.OP_SUB) normalizedBase else ""
        }
        normalizedBase.endsWith('.') -> {
          normalizedBase.dropLast(1) + op
        }
        ExpressionEvaluator.isBinaryOperator(normalizedBase.last()) -> {
          normalizedBase.dropLast(1) + op
        }
        else -> normalizedBase + op
      }

      buildTypingState(state, nextExpr).copy(
        activeOperator = if (nextExpr.isNotEmpty() && ExpressionEvaluator.isBinaryOperator(nextExpr.last())) op else null,
      )
    }
  }

  private fun appendPercent() {
    _uiState.update { state ->
      if (state.error != null) return@update state
      val baseExpr = if (state.isResultFinal) lastRawResult else state.expression
      if (baseExpr.isEmpty()) return@update state
      if (baseExpr.length >= MAX_EXPRESSION_LENGTH) return@update state

      val last = baseExpr.last()
      if (ExpressionEvaluator.isBinaryOperator(last) || last == '(' || last == ExpressionEvaluator.OP_PCT) {
        return@update state
      }
      val cleanBase = if (last == '.') baseExpr.dropLast(1) else baseExpr
      val nextExpr = cleanBase + ExpressionEvaluator.OP_PCT
      buildTypingState(state, nextExpr)
    }
  }

  private fun toggleSign() {
    _uiState.update { state ->
      if (state.error != null) return@update state

      if (state.isResultFinal) {
        val toggled = toggleStandaloneSign(lastRawResult)
        val eval = ExpressionEvaluator.evaluate(toggled)
        return@update if (eval is EvalResult.Success) {
          lastRawResult = ExpressionEvaluator.toRawEditableString(eval.value)
          state.copy(
            expression = lastRawResult,
            formattedExpression = ExpressionEvaluator.formatExpressionForDisplay(lastRawResult),
            displayResult = eval.formatted,
            isLivePreview = false,
            isResultFinal = true,
            error = null,
            activeOperator = null,
          )
        } else state
      }

      val expr = state.expression
      if (expr.isEmpty()) {
        return@update buildTypingState(state, "${ExpressionEvaluator.OP_SUB}")
      }
      if (expr == "${ExpressionEvaluator.OP_SUB}") {
        return@update buildTypingState(state, "")
      }

      // If expression ends with a wrapped negative operand like (−5), unwrap it to 5
      val wrappedRegex = Regex("""\(−([0-9.]+)\)$""")
      val wrappedMatch = wrappedRegex.find(expr)
      if (wrappedMatch != null) {
        val nextExpr = expr.substring(0, wrappedMatch.range.first) + wrappedMatch.groupValues[1]
        return@update buildTypingState(state, nextExpr)
      }

      // If expression ends with an operator, start a negative number
      if (ExpressionEvaluator.isBinaryOperator(expr.last())) {
        val nextExpr = "$expr(${ExpressionEvaluator.OP_SUB}"
        return@update buildTypingState(state, nextExpr)
      }

      // If expression is a single negative number like −42, remove the minus
      if (expr.startsWith(ExpressionEvaluator.OP_SUB) &&
        !expr.drop(1).any { ExpressionEvaluator.isBinaryOperator(it) || it == '(' || it == ')' }
      ) {
        val nextExpr = expr.drop(1)
        return@update buildTypingState(state, nextExpr)
      }

      // If expression is currently typing an unclosed negative like 5+(−4, unwrap it
      val openNegRegex = Regex("""\(−([0-9.]*)$""")
      val openNegMatch = openNegRegex.find(expr)
      if (openNegMatch != null) {
        val nextExpr = expr.substring(0, openNegMatch.range.first) + openNegMatch.groupValues[1]
        return@update buildTypingState(state, nextExpr)
      }

      // Otherwise wrap the trailing positive operand
      val slice = currentOperandSlice(expr)
      if (slice.value.isEmpty()) return@update state
      val prefix = expr.substring(0, slice.start)
      val nextExpr = if (prefix.isEmpty()) {
        "${ExpressionEvaluator.OP_SUB}${slice.value}"
      } else {
        "$prefix(${ExpressionEvaluator.OP_SUB}${slice.value})"
      }
      buildTypingState(state, nextExpr)
    }
  }

  private fun toggleStandaloneSign(raw: String): String {
    if (raw == "0" || raw.isEmpty()) return "0"
    return if (raw.startsWith(ExpressionEvaluator.OP_SUB)) {
      raw.drop(1)
    } else {
      "${ExpressionEvaluator.OP_SUB}$raw"
    }
  }

  private fun backspace() {
    _uiState.update { state ->
      if (state.error != null) {
        return@update state.copy(
          expression = "",
          formattedExpression = "",
          displayResult = "0",
          isLivePreview = false,
          isResultFinal = false,
          error = null,
          activeOperator = null,
        )
      }
      if (state.isResultFinal) {
        return@update state.copy(
          expression = "",
          formattedExpression = "",
          displayResult = "0",
          isLivePreview = false,
          isResultFinal = false,
          activeOperator = null,
        )
      }
      if (state.expression.isEmpty()) return@update state

      // If ending with "(−" remove both chars cleanly
      val nextExpr = if (state.expression.endsWith("(${ExpressionEvaluator.OP_SUB}")) {
        state.expression.dropLast(2)
      } else {
        state.expression.dropLast(1)
      }
      buildTypingState(state, nextExpr)
    }
  }

  private fun evaluateFinal() {
    _uiState.update { state ->
      if (state.expression.isBlank() || state.isResultFinal) return@update state

      val closedExpr = autoCloseParens(state.expression)
      // Don't record a lone number without operator as history
      val hasOp = ExpressionEvaluator.hasOperatorOrPercent(closedExpr)
      if (!ExpressionEvaluator.canEvaluateLive(closedExpr)) {
        // Gracefully ignore dangling operator if user hits equals accidentally
        return@update state
      }

      when (val eval = ExpressionEvaluator.evaluate(closedExpr)) {
        is EvalResult.Success -> {
          val rawResult = ExpressionEvaluator.toRawEditableString(eval.value)
          lastRawResult = rawResult
          val displayExpr = ExpressionEvaluator.formatExpressionForDisplay(closedExpr)
          val updatedHistory = if (hasOp) {
            val entry = HistoryEntry(
              id = nextHistoryId++,
              expression = displayExpr,
              result = eval.formatted,
              rawResult = rawResult,
            )
            (listOf(entry) + state.history).take(MAX_HISTORY_ITEMS)
          } else {
            state.history
          }
          state.copy(
            expression = closedExpr,
            formattedExpression = displayExpr,
            displayResult = eval.formatted,
            isLivePreview = false,
            isResultFinal = true,
            error = null,
            activeOperator = null,
            history = updatedHistory,
          )
        }
        is EvalResult.Error -> {
          state.copy(
            displayResult = "",
            isLivePreview = false,
            isResultFinal = false,
            error = eval.error,
            activeOperator = null,
          )
        }
      }
    }
  }

  private fun buildTypingState(current: CalculatorUiState, nextExpr: String): CalculatorUiState {
    if (nextExpr.isEmpty()) {
      return current.copy(
        expression = "",
        formattedExpression = "",
        displayResult = "0",
        isLivePreview = false,
        isResultFinal = false,
        error = null,
        activeOperator = null,
      )
    }

    val closedForEval = autoCloseParens(nextExpr)
    val formatted = ExpressionEvaluator.formatExpressionForDisplay(nextExpr)
    val trailingOp = nextExpr.lastOrNull()?.takeIf { ExpressionEvaluator.isBinaryOperator(it) }
    val showLive = ExpressionEvaluator.hasOperatorOrPercent(closedForEval) &&
      ExpressionEvaluator.canEvaluateLive(closedForEval)

    if (!showLive) {
      return current.copy(
        expression = nextExpr,
        formattedExpression = formatted,
        displayResult = "",
        isLivePreview = false,
        isResultFinal = false,
        error = null,
        activeOperator = trailingOp,
      )
    }

    return when (val eval = ExpressionEvaluator.evaluate(closedForEval)) {
      is EvalResult.Success -> current.copy(
        expression = nextExpr,
        formattedExpression = formatted,
        displayResult = eval.formatted,
        isLivePreview = true,
        isResultFinal = false,
        error = null,
        activeOperator = trailingOp,
      )
      is EvalResult.Error -> current.copy(
        expression = nextExpr,
        formattedExpression = formatted,
        displayResult = "",
        isLivePreview = false,
        isResultFinal = false,
        // Don't interrupt typing with divide-by-zero until equals is tapped,
        // just hide the preview cleanly
        error = null,
        activeOperator = trailingOp,
      )
    }
  }

  private fun autoCloseParens(expr: String): String {
    val openCount = expr.count { it == '(' }
    val closeCount = expr.count { it == ')' }
    val missing = openCount - closeCount
    return if (missing > 0) expr + ")".repeat(missing) else expr
  }

  private data class OperandSlice(val start: Int, val value: String)

  private fun currentOperandSlice(expr: String): OperandSlice {
    var idx = expr.length - 1
    while (idx >= 0 && (expr[idx].isDigit() || expr[idx] == '.')) {
      idx--
    }
    return OperandSlice(idx + 1, expr.substring(idx + 1))
  }
}
