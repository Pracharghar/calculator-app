package com.example

import com.example.calculator.CalculatorKey
import com.example.calculator.CalculatorViewModel
import com.example.calculator.EvalError
import com.example.calculator.EvalResult
import com.example.calculator.ExpressionEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

  @Test
  fun evaluatesDecimalAdditionWithoutFloatingPointArtifacts() {
    val result = ExpressionEvaluator.evaluate("0.1+0.2") as EvalResult.Success
    assertEquals("0.3", result.formatted)
  }

  @Test
  fun respectsOperatorPrecedence() {
    val result = ExpressionEvaluator.evaluate("2+3×4−6÷2") as EvalResult.Success
    assertEquals("11", result.formatted)
  }

  @Test
  fun evaluatesPercentagesCorrectly() {
    assertEquals("0.5", (ExpressionEvaluator.evaluate("50%") as EvalResult.Success).formatted)
    assertEquals("115", (ExpressionEvaluator.evaluate("100+15%") as EvalResult.Success).formatted)
    assertEquals("180", (ExpressionEvaluator.evaluate("200−10%") as EvalResult.Success).formatted)
    assertEquals("20", (ExpressionEvaluator.evaluate("200×10%") as EvalResult.Success).formatted)
  }

  @Test
  fun formatsLargeNumbersWithCommas() {
    val result = ExpressionEvaluator.evaluate("1234567+1") as EvalResult.Success
    assertEquals("1,234,568", result.formatted)
    assertEquals("1,234,567 + 89", ExpressionEvaluator.formatExpressionForDisplay("1234567+89"))
  }

  @Test
  fun detectsDivideByZero() {
    val result = ExpressionEvaluator.evaluate("42÷0") as EvalResult.Error
    assertEquals(EvalError.DIVIDE_BY_ZERO, result.error)
  }

  @Test
  fun handlesNegativeAndWrappedOperands() {
    val result = ExpressionEvaluator.evaluate("10+(−4)×2") as EvalResult.Success
    assertEquals("2", result.formatted)
  }

  @Test
  fun viewModelLivePreviewAndEqualsAddsHistory() {
    val vm = CalculatorViewModel()
    vm.onKeyPressed(CalculatorKey.Digit('1'))
    vm.onKeyPressed(CalculatorKey.Digit('2'))
    vm.onKeyPressed(CalculatorKey.Operator('×'))
    vm.onKeyPressed(CalculatorKey.Digit('5'))

    assertTrue(vm.uiState.value.isLivePreview)
    assertEquals("60", vm.uiState.value.displayResult)
    assertTrue(vm.uiState.value.history.isEmpty())

    vm.onKeyPressed(CalculatorKey.Equals)
    assertTrue(vm.uiState.value.isResultFinal)
    assertFalse(vm.uiState.value.isLivePreview)
    assertEquals("60", vm.uiState.value.displayResult)
    assertEquals(1, vm.uiState.value.history.size)
    assertEquals("12 × 5", vm.uiState.value.history.first().expression)
  }

  @Test
  fun viewModelChainingAfterEqualsWorks() {
    val vm = CalculatorViewModel()
    vm.onKeyPressed(CalculatorKey.Digit('8'))
    vm.onKeyPressed(CalculatorKey.Operator('+'))
    vm.onKeyPressed(CalculatorKey.Digit('2'))
    vm.onKeyPressed(CalculatorKey.Equals)
    vm.onKeyPressed(CalculatorKey.Operator('×'))
    vm.onKeyPressed(CalculatorKey.Digit('3'))
    vm.onKeyPressed(CalculatorKey.Equals)

    assertEquals("30", vm.uiState.value.displayResult)
    assertEquals(2, vm.uiState.value.history.size)
  }

  @Test
  fun viewModelToggleSignAndDecimalGuards() {
    val vm = CalculatorViewModel()
    vm.onKeyPressed(CalculatorKey.Decimal)
    vm.onKeyPressed(CalculatorKey.Decimal)
    vm.onKeyPressed(CalculatorKey.Digit('5'))
    assertEquals("0.5", vm.uiState.value.expression)

    vm.onKeyPressed(CalculatorKey.ToggleSign)
    assertEquals("−0.5", vm.uiState.value.expression)

    vm.onKeyPressed(CalculatorKey.ToggleSign)
    assertEquals("0.5", vm.uiState.value.expression)
  }

  @Test
  fun viewModelDivideByZeroRecoversOnDigitTap() {
    val vm = CalculatorViewModel()
    vm.onKeyPressed(CalculatorKey.Digit('9'))
    vm.onKeyPressed(CalculatorKey.Operator('÷'))
    vm.onKeyPressed(CalculatorKey.Digit('0'))
    vm.onKeyPressed(CalculatorKey.Equals)

    assertEquals(EvalError.DIVIDE_BY_ZERO, vm.uiState.value.error)

    vm.onKeyPressed(CalculatorKey.Digit('4'))
    assertNull(vm.uiState.value.error)
    assertEquals("4", vm.uiState.value.expression)
  }
}
