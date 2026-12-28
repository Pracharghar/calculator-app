package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class EvalError {
  DIVIDE_BY_ZERO,
  INVALID_EXPRESSION,
  OVERFLOW,
}

sealed interface EvalResult {
  data class Success(val value: BigDecimal, val formatted: String) : EvalResult
  data class Error(val error: EvalError) : EvalResult
}

object ExpressionEvaluator {

  private val MATH_CONTEXT = MathContext.DECIMAL128
  private val HUNDRED = BigDecimal("100")
  private val MAX_ABS_VALUE = BigDecimal("1E100")
  private val MIN_NON_ZERO_ABS = BigDecimal("1E-15")
  private const val MAX_PLAIN_DIGITS = 12
  private const val MAX_DISPLAY_SCALE = 10

  const val OP_ADD = '+'
  const val OP_SUB = '−'
  const val OP_MUL = '×'
  const val OP_DIV = '÷'
  const val OP_PCT = '%'

  fun isBinaryOperator(c: Char): Boolean =
    c == OP_ADD || c == OP_SUB || c == OP_MUL || c == OP_DIV

  fun evaluate(rawExpression: String): EvalResult {
    val sanitized = rawExpression
      .replace(",", "")
      .replace(" ", "")
      .replace('-', OP_SUB)
      .replace('*', OP_MUL)
      .replace('/', OP_DIV)

    if (sanitized.isBlank()) {
      return EvalResult.Success(BigDecimal.ZERO, "0")
    }

    return try {
      val tokens = tokenize(sanitized)
      if (tokens.isEmpty()) {
        return EvalResult.Error(EvalError.INVALID_EXPRESSION)
      }
      val value = parseExpression(tokens)
      val normalized = normalizeNumber(value)
      if (normalized.abs() > MAX_ABS_VALUE) {
        return EvalResult.Error(EvalError.OVERFLOW)
      }
      EvalResult.Success(normalized, formatNumber(normalized))
    } catch (_: ArithmeticException) {
      EvalResult.Error(EvalError.DIVIDE_BY_ZERO)
    } catch (_: IllegalArgumentException) {
      EvalResult.Error(EvalError.INVALID_EXPRESSION)
    } catch (_: NumberFormatException) {
      EvalResult.Error(EvalError.INVALID_EXPRESSION)
    }
  }

  /**
   * Formats the live typed expression with thousand separators on number tokens
   * while preserving operators, decimals, and trailing zeros as the user types.
   */
  fun formatExpressionForDisplay(rawExpression: String): String {
    if (rawExpression.isEmpty()) return ""
    val sb = StringBuilder()
    var i = 0
    while (i < rawExpression.length) {
      val c = rawExpression[i]
      if (c.isDigit() || c == '.') {
        val start = i
        while (i < rawExpression.length && (rawExpression[i].isDigit() || rawExpression[i] == '.')) {
          i++
        }
        val numToken = rawExpression.substring(start, i)
        sb.append(formatTypedNumber(numToken))
      } else if (isBinaryOperator(c)) {
        // Distinguish unary minus from binary minus
        val prev = if (i > 0) rawExpression[i - 1] else null
        val isUnary = c == OP_SUB && (prev == null || prev == '(' || isBinaryOperator(prev))
        if (isUnary) {
          sb.append(OP_SUB)
        } else {
          sb.append(' ').append(c).append(' ')
        }
        i++
      } else {
        sb.append(c)
        i++
      }
    }
    return sb.toString()
  }

  /**
   * Returns true if the expression contains at least one operator or percent sign
   * and therefore benefits from a live preview value.
   */
  fun hasOperatorOrPercent(expression: String): Boolean {
    if (expression.isBlank()) return false
    var i = 0
    while (i < expression.length) {
      val c = expression[i]
      if (c == OP_PCT) return true
      if (isBinaryOperator(c)) {
        val prev = if (i > 0) expression[i - 1] else null
        val isUnary = c == OP_SUB && (prev == null || prev == '(' || isBinaryOperator(prev))
        if (!isUnary) return true
      }
      i++
    }
    return false
  }

  /**
   * Checks whether the expression currently ends with a complete operand or percent/closing paren
   * (so it can be evaluated without syntax error).
   */
  fun canEvaluateLive(expression: String): Boolean {
    if (expression.isBlank()) return false
    val trimmed = expression.trimEnd()
    if (trimmed.isEmpty()) return false
    val last = trimmed.last()
    if (isBinaryOperator(last) || last == '(') return false
    if (last == '.') {
      // Allow e.g. "2 + 3." to preview as 5 if there's a digit before the dot
      return trimmed.length >= 2 && trimmed[trimmed.length - 2].isDigit()
    }
    return true
  }

  private fun formatTypedNumber(token: String): String {
    val dotIndex = token.indexOf('.')
    val intPart = if (dotIndex >= 0) token.substring(0, dotIndex) else token
    val fracPart = if (dotIndex >= 0) token.substring(dotIndex) else ""
    val groupedInt = if (intPart.isEmpty()) {
      ""
    } else {
      buildString {
        var count = 0
        for (idx in intPart.length - 1 downTo 0) {
          if (count > 0 && count % 3 == 0) append(',')
          append(intPart[idx])
          count++
        }
      }.reversed()
    }
    return groupedInt + fracPart
  }

  fun formatNumber(value: BigDecimal): String {
    val normalized = normalizeNumber(value)
    if (normalized.compareTo(BigDecimal.ZERO) == 0) return "0"

    val absVal = normalized.abs()
    val integerDigits = normalized.precision() - normalized.scale()
    val useScientific = integerDigits > MAX_PLAIN_DIGITS ||
      (absVal < MIN_NON_ZERO_ABS && absVal.compareTo(BigDecimal.ZERO) != 0)

    if (useScientific) {
      val symbols = DecimalFormatSymbols(Locale.US)
      val sci = DecimalFormat("0.######E0", symbols)
      return sci.format(normalized).replace("-", OP_SUB.toString())
    }

    val rounded = normalized.setScale(MAX_DISPLAY_SCALE, RoundingMode.HALF_UP)
      .stripTrailingZeros()
    val plain = if (rounded.compareTo(BigDecimal.ZERO) == 0) {
      "0"
    } else {
      rounded.toPlainString()
    }

    val isNegative = plain.startsWith('-')
    val unsigned = if (isNegative) plain.substring(1) else plain
    val grouped = formatTypedNumber(unsigned)
    return if (isNegative) "$OP_SUB$grouped" else grouped
  }

  fun toRawEditableString(value: BigDecimal): String {
    val normalized = normalizeNumber(value)
    if (normalized.compareTo(BigDecimal.ZERO) == 0) return "0"
    val rounded = normalized.setScale(MAX_DISPLAY_SCALE, RoundingMode.HALF_UP)
      .stripTrailingZeros()
    return rounded.toPlainString().replace('-', OP_SUB)
  }

  private fun normalizeNumber(value: BigDecimal): BigDecimal {
    val stripped = value.round(MATH_CONTEXT).stripTrailingZeros()
    return if (stripped.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else stripped
  }

  private sealed interface Token {
    data class NumberToken(val value: BigDecimal, val isPercent: Boolean = false) : Token
    data class OpToken(val op: Char) : Token
    data object LeftParen : Token
    data object RightParen : Token
    data object PercentToken : Token
  }

  private fun tokenize(input: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    while (i < input.length) {
      val c = input[i]
      when {
        c.isDigit() || c == '.' -> {
          val start = i
          var dotCount = 0
          while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
            if (input[i] == '.') dotCount++
            i++
          }
          if (dotCount > 1) throw IllegalArgumentException("Multiple decimal points")
          val numStr = input.substring(start, i)
          if (numStr == ".") throw IllegalArgumentException("Lone decimal point")
          val cleanNumStr = if (numStr.startsWith('.')) "0$numStr" else numStr
          val normalizedNum = cleanNumStr.trimEnd('.')
          tokens.add(Token.NumberToken(BigDecimal(normalizedNum)))
        }
        c == '(' -> {
          // Implicit multiplication: e.g. 2(3) -> 2 × (3)
          if (tokens.isNotEmpty() && (tokens.last() is Token.NumberToken || tokens.last() is Token.RightParen || tokens.last() is Token.PercentToken)) {
            tokens.add(Token.OpToken(OP_MUL))
          }
          tokens.add(Token.LeftParen)
          i++
        }
        c == ')' -> {
          tokens.add(Token.RightParen)
          i++
        }
        c == OP_PCT -> {
          tokens.add(Token.PercentToken)
          i++
        }
        isBinaryOperator(c) -> {
          tokens.add(Token.OpToken(c))
          i++
        }
        c == 'E' || c == 'e' -> {
          // Support scientific notation when reusing a very large/small result
          val prev = tokens.lastOrNull() as? Token.NumberToken
            ?: throw IllegalArgumentException("Unexpected exponent")
          i++
          var expSign = 1
          if (i < input.length && (input[i] == OP_ADD || input[i] == '+' || input[i] == OP_SUB || input[i] == '-')) {
            if (input[i] == OP_SUB || input[i] == '-') expSign = -1
            i++
          }
          val expStart = i
          while (i < input.length && input[i].isDigit()) i++
          if (expStart == i) throw IllegalArgumentException("Missing exponent")
          val expVal = input.substring(expStart, i).toInt() * expSign
          tokens[tokens.lastIndex] = Token.NumberToken(prev.value.scaleByPowerOfTen(expVal))
        }
        else -> throw IllegalArgumentException("Unexpected character: $c")
      }
    }
    return tokens
  }

  /**
   * Recursive descent parser with calculator-friendly percentage semantics:
   * - `a + b%` => `a + (a * b / 100)`
   * - `a − b%` => `a - (a * b / 100)`
   * - `a × b%` => `a * (b / 100)`
   * - `a ÷ b%` => `a / (b / 100)`
   * - standalone `b%` => `b / 100`
   */
  private class Parser(private val tokens: List<Token>) {
    private var pos = 0

    private fun peek(): Token? = tokens.getOrNull(pos)
    private fun consume(): Token = tokens[pos++]

    fun parse(): BigDecimal {
      val result = parseAdditive()
      if (pos != tokens.size) {
        throw IllegalArgumentException("Unexpected trailing tokens")
      }
      return result
    }

    private fun parseAdditive(): BigDecimal {
      var left = parseMultiplicative()
      while (true) {
        val tok = peek()
        if (tok is Token.OpToken && (tok.op == OP_ADD || tok.op == OP_SUB)) {
          consume()
          val termStart = pos
          val rightRaw = parseMultiplicative()
          // Check if the right term was a simple percentage (e.g., "100 + 15%")
          val isSimplePercent = isSinglePercentTerm(termStart, pos)
          val right = if (isSimplePercent) {
            left.multiply(rightRaw, MATH_CONTEXT)
          } else {
            rightRaw
          }
          left = if (tok.op == OP_ADD) {
            left.add(right, MATH_CONTEXT)
          } else {
            left.subtract(right, MATH_CONTEXT)
          }
        } else {
          break
        }
      }
      return left
    }

    private fun isSinglePercentTerm(start: Int, end: Int): Boolean {
      if (end - start == 2 && tokens[start] is Token.NumberToken && tokens[start + 1] is Token.PercentToken) {
        return true
      }
      // Handle wrapped negative percent e.g. (-10)% or (-10%)
      return false
    }

    private fun parseMultiplicative(): BigDecimal {
      var left = parseUnary()
      while (true) {
        val tok = peek()
        if (tok is Token.OpToken && (tok.op == OP_MUL || tok.op == OP_DIV)) {
          consume()
          val right = parseUnary()
          left = if (tok.op == OP_MUL) {
            left.multiply(right, MATH_CONTEXT)
          } else {
            if (right.compareTo(BigDecimal.ZERO) == 0) {
              throw ArithmeticException("Division by zero")
            }
            left.divide(right, MATH_CONTEXT)
          }
        } else {
          break
        }
      }
      return left
    }

    private fun parseUnary(): BigDecimal {
      val tok = peek()
      if (tok is Token.OpToken && tok.op == OP_SUB) {
        consume()
        return parseUnary().negate(MATH_CONTEXT)
      }
      if (tok is Token.OpToken && tok.op == OP_ADD) {
        consume()
        return parseUnary()
      }
      return parsePostfix()
    }

    private fun parsePostfix(): BigDecimal {
      var value = parsePrimary()
      while (peek() is Token.PercentToken) {
        consume()
        value = value.divide(HUNDRED, MATH_CONTEXT)
      }
      return value
    }

    private fun parsePrimary(): BigDecimal {
      return when (val tok = peek()) {
        is Token.NumberToken -> {
          consume()
          tok.value
        }
        is Token.LeftParen -> {
          consume()
          val value = parseAdditive()
          if (peek() !is Token.RightParen) {
            throw IllegalArgumentException("Unclosed parenthesis")
          }
          consume()
          value
        }
        else -> throw IllegalArgumentException("Expected number or '('")
      }
    }
  }

  private fun parseExpression(tokens: List<Token>): BigDecimal {
    return Parser(tokens).parse()
  }
}
