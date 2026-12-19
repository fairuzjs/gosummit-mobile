package com.example.gosummit.domain.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure-Kotlin offline fallback evaluator mirroring Math.js v4 sequential batch evaluation:
 * - Sequential multi-line variable assignments in a shared scope (`a = 150000 * 4`, `b = a / 2`)
 * - Arithmetic precedence, parentheses, unary minus, exponentiation (`^`), modulo (`%`)
 * - Scientific functions (`sqrt`, `abs`, `sin`, `cos`, `tan`, `asin`, `acos`, `atan`, `exp`, `log`, `log10`, `round`, `ceil`, `floor`, `pow`, `min`, `max`, `mean`, `sum`)
 * - Common hiking unit conversions (`m to ft`, `km to mile`, `kg to lb`, `degC to degF`, `cm to inch`)
 */
object LocalMathExpressionEvaluator {

    private val ASSIGNMENT_REGEX = Regex("^([a-zA-Z_][a-zA-Z0-9_]*)\\s*=\\s*(.+)$")
    private val UNIT_CONVERSION_REGEX = Regex(
        "^(.+?)\\s+([a-zA-Z°/]+)\\s+(?:to|in)\\s+([a-zA-Z°/]+)$",
        RegexOption.IGNORE_CASE
    )

    fun evaluateBatch(
        expressions: List<String>,
        precision: Int = 10
    ): Result<List<String>> {
        val cleaned = expressions.map { normalizeUnicodeOperators(it.trim()) }.filter { it.isNotBlank() }
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Masukkan minimal satu ekspresi matematika."))
        }

        val scope = mutableMapOf(
            "pi" to PI,
            "PI" to PI,
            "e" to kotlin.math.E,
            "E" to kotlin.math.E
        )
        val results = mutableListOf<String>()

        for ((index, line) in cleaned.withIndex()) {
            val lineNum = index + 1
            try {
                val assignment = ASSIGNMENT_REGEX.matchEntire(line)
                if (assignment != null) {
                    val varName = assignment.groupValues[1]
                    val rhs = assignment.groupValues[2].trim()
                    val conv = tryEvaluateUnitConversion(rhs, scope, precision)
                    if (conv != null) {
                        scope[varName] = conv.first
                        results.add(conv.second)
                    } else {
                        val value = Parser(rhs, scope).parseExpression()
                        validateFinite(value, lineNum)
                        scope[varName] = value
                        results.add(formatNumber(value, precision))
                    }
                } else {
                    val conv = tryEvaluateUnitConversion(line, scope, precision)
                    if (conv != null) {
                        results.add(conv.second)
                    } else {
                        val value = Parser(line, scope).parseExpression()
                        validateFinite(value, lineNum)
                        results.add(formatNumber(value, precision))
                    }
                }
            } catch (e: Exception) {
                return Result.failure(
                    IllegalArgumentException("Baris $lineNum (\"$line\"): ${e.message ?: "Ekspresi tidak valid"}")
                )
            }
        }
        return Result.success(results)
    }

    private fun validateFinite(value: Double, lineNum: Int) {
        if (value.isNaN() || value.isInfinite()) {
            throw ArithmeticException("Hasil tidak terdefinisi (pembagian dengan nol atau overflow) pada baris $lineNum")
        }
    }

    private fun normalizeUnicodeOperators(raw: String): String =
        raw.replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace('–', '-')

    private fun tryEvaluateUnitConversion(
        expr: String,
        scope: Map<String, Double>,
        precision: Int
    ): Pair<Double, String>? {
        val match = UNIT_CONVERSION_REGEX.matchEntire(expr.trim()) ?: return null
        val lhsExpr = match.groupValues[1].trim()
        val fromRaw = match.groupValues[2].trim()
        val toRaw = match.groupValues[3].trim()

        val fromUnit = canonicalUnit(fromRaw) ?: return null
        val toUnit = canonicalUnit(toRaw) ?: return null

        val value = Parser(lhsExpr, scope).parseExpression()
        if (!value.isFinite()) throw ArithmeticException("Nilai konversi tidak valid.")

        val converted = convertUnit(value, fromUnit, toUnit)
            ?: throw IllegalArgumentException("Konversi satuan '$fromRaw' ke '$toRaw' tidak didukung offline.")

        return converted to "${formatNumber(converted, precision)} ${displayUnitLabel(toUnit)}"
    }

    private fun canonicalUnit(raw: String): String? = when (raw.lowercase(Locale.ROOT).replace("°", "")) {
        "m", "meter", "meters" -> "m"
        "km", "kilometer", "kilometers" -> "km"
        "cm", "centimeter", "centimeters" -> "cm"
        "mm", "millimeter", "millimeters" -> "mm"
        "ft", "foot", "feet" -> "ft"
        "in", "inch", "inches" -> "inch"
        "mi", "mile", "miles" -> "mile"
        "kg", "kilogram", "kilograms" -> "kg"
        "g", "gram", "grams" -> "g"
        "lb", "lbs", "pound", "pounds" -> "lb"
        "oz", "ounce", "ounces" -> "oz"
        "c", "degc", "celsius" -> "degC"
        "f", "degf", "fahrenheit" -> "degF"
        "k", "kelvin" -> "K"
        "km/h", "kmh", "kph" -> "km/h"
        "m/s", "ms" -> "m/s"
        "mph" -> "mph"
        else -> null
    }

    private fun displayUnitLabel(unit: String): String = when (unit) {
        "degC" -> "degC"
        "degF" -> "degF"
        else -> unit
    }

    private fun convertUnit(value: Double, from: String, to: String): Double? {
        if (from == to) return value

        // Length (base: meters)
        val lengthToMeters = mapOf(
            "m" to 1.0,
            "km" to 1000.0,
            "cm" to 0.01,
            "mm" to 0.001,
            "ft" to 0.3048,
            "inch" to 0.0254,
            "mile" to 1609.344
        )
        if (from in lengthToMeters && to in lengthToMeters) {
            return (value * lengthToMeters.getValue(from)) / lengthToMeters.getValue(to)
        }

        // Mass (base: kilograms)
        val massToKg = mapOf(
            "kg" to 1.0,
            "g" to 0.001,
            "lb" to 0.45359237,
            "oz" to 0.028349523125
        )
        if (from in massToKg && to in massToKg) {
            return (value * massToKg.getValue(from)) / massToKg.getValue(to)
        }

        // Speed (base: m/s)
        val speedToMs = mapOf(
            "m/s" to 1.0,
            "km/h" to (1.0 / 3.6),
            "mph" to 0.44704
        )
        if (from in speedToMs && to in speedToMs) {
            return (value * speedToMs.getValue(from)) / speedToMs.getValue(to)
        }

        // Temperature
        val tempUnits = setOf("degC", "degF", "K")
        if (from in tempUnits && to in tempUnits) {
            val celsius = when (from) {
                "degC" -> value
                "degF" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> return null
            }
            return when (to) {
                "degC" -> celsius
                "degF" -> (celsius * 9.0 / 5.0) + 32.0
                "K" -> celsius + 273.15
                else -> null
            }
        }

        return null
    }

    internal fun formatNumber(value: Double, precision: Int = 10): String {
        if (abs(value) < 1e-12) return "0"
        val safePrecision = precision.coerceIn(2, 14)
        val bd = BigDecimal.valueOf(value)
            .round(MathContext(safePrecision, RoundingMode.HALF_UP))
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    private class Parser(
        private val input: String,
        private val scope: Map<String, Double>
    ) {
        private var pos = 0

        fun parseExpression(): Double {
            val result = parseAddSub()
            skipWhitespace()
            if (pos < input.length) {
                throw IllegalArgumentException("Karakter tak terduga '${input[pos]}' pada posisi ${pos + 1}")
            }
            return result
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        private fun peek(): Char? {
            skipWhitespace()
            return if (pos < input.length) input[pos] else null
        }

        private fun consume(expected: Char): Boolean {
            skipWhitespace()
            if (pos < input.length && input[pos] == expected) {
                pos++
                return true
            }
            return false
        }

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (true) {
                left = when (peek()) {
                    '+' -> {
                        pos++
                        left + parseMulDiv()
                    }
                    '-' -> {
                        pos++
                        left - parseMulDiv()
                    }
                    else -> return left
                }
            }
        }

        private fun parseMulDiv(): Double {
            var left = parseUnary()
            while (true) {
                left = when (peek()) {
                    '*' -> {
                        pos++
                        left * parseUnary()
                    }
                    '/' -> {
                        pos++
                        val right = parseUnary()
                        if (right == 0.0) throw ArithmeticException("Tidak dapat membagi dengan nol")
                        left / right
                    }
                    '%' -> {
                        pos++
                        val right = parseUnary()
                        if (right == 0.0) throw ArithmeticException("Modulo dengan nol tidak valid")
                        left % right
                    }
                    else -> return left
                }
            }
        }

        private fun parseUnary(): Double {
            return when (peek()) {
                '+' -> {
                    pos++
                    parseUnary()
                }
                '-' -> {
                    pos++
                    -parseUnary()
                }
                else -> parsePower()
            }
        }

        private fun parsePower(): Double {
            val base = parsePrimary()
            return if (consume('^')) {
                val exponent = parseUnary()
                base.pow(exponent)
            } else {
                base
            }
        }

        private fun parsePrimary(): Double {
            skipWhitespace()
            if (pos >= input.length) {
                throw IllegalArgumentException("Ekspresi tidak lengkap")
            }

            if (consume('(')) {
                val inner = parseAddSub()
                if (!consume(')')) {
                    throw IllegalArgumentException("Kurung tutup ')' tidak ditemukan")
                }
                return inner
            }

            val ch = input[pos]
            if (ch.isDigit() || ch == '.') {
                return parseNumber()
            }

            if (ch.isLetter() || ch == '_') {
                val start = pos
                while (pos < input.length && (input[pos].isLetterOrDigit() || input[pos] == '_')) {
                    pos++
                }
                val ident = input.substring(start, pos)
                if (consume('(')) {
                    val args = mutableListOf<Double>()
                    if (peek() != ')') {
                        do {
                            args.add(parseAddSub())
                        } while (consume(','))
                    }
                    if (!consume(')')) {
                        throw IllegalArgumentException("Kurung tutup ')' fungsi $ident tidak ditemukan")
                    }
                    return evaluateFunction(ident, args)
                }
                return scope[ident]
                    ?: throw IllegalArgumentException("Variabel '$ident' belum didefinisikan")
            }

            throw IllegalArgumentException("Token tidak dikenali '$ch'")
        }

        private fun parseNumber(): Double {
            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else if ((c == 'e' || c == 'E') && pos > start) {
                    pos++
                    if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
                } else {
                    break
                }
            }
            val token = input.substring(start, pos)
            return token.toDoubleOrNull()
                ?: throw IllegalArgumentException("Angka tidak valid '$token'")
        }

        private fun evaluateFunction(name: String, args: List<Double>): Double {
            fun requireCount(n: Int) {
                if (args.size != n) throw IllegalArgumentException("Fungsi $name membutuhkan $n argumen")
            }
            fun requireAtLeast(n: Int) {
                if (args.size < n) throw IllegalArgumentException("Fungsi $name membutuhkan minimal $n argumen")
            }

            return when (name.lowercase(Locale.ROOT)) {
                "sqrt" -> {
                    requireCount(1)
                    if (args[0] < 0.0) throw ArithmeticException("sqrt dari bilangan negatif tidak didukung offline")
                    sqrt(args[0])
                }
                "abs" -> { requireCount(1); abs(args[0]) }
                "sin" -> { requireCount(1); sin(args[0]) }
                "cos" -> { requireCount(1); cos(args[0]) }
                "tan" -> { requireCount(1); tan(args[0]) }
                "asin" -> { requireCount(1); asin(args[0]) }
                "acos" -> { requireCount(1); acos(args[0]) }
                "atan" -> { requireCount(1); atan(args[0]) }
                "exp" -> { requireCount(1); exp(args[0]) }
                "ln", "log" -> {
                    requireAtLeast(1)
                    if (args[0] <= 0.0) throw ArithmeticException("log harus > 0")
                    if (args.size == 2) ln(args[0]) / ln(args[1]) else ln(args[0])
                }
                "log10" -> {
                    requireCount(1)
                    if (args[0] <= 0.0) throw ArithmeticException("log10 harus > 0")
                    log10(args[0])
                }
                "log2" -> {
                    requireCount(1)
                    if (args[0] <= 0.0) throw ArithmeticException("log2 harus > 0")
                    log2(args[0])
                }
                "ceil" -> { requireCount(1); ceil(args[0]) }
                "floor" -> { requireCount(1); floor(args[0]) }
                "round" -> {
                    requireAtLeast(1)
                    if (args.size == 2) {
                        val factor = 10.0.pow(args[1].toInt().coerceIn(0, 10))
                        round(args[0] * factor) / factor
                    } else {
                        round(args[0])
                    }
                }
                "pow" -> { requireCount(2); args[0].pow(args[1]) }
                "min" -> { requireAtLeast(1); args.min() }
                "max" -> { requireAtLeast(1); args.max() }
                "sum" -> { requireAtLeast(1); args.sum() }
                "mean", "avg" -> { requireAtLeast(1); args.average() }
                else -> throw IllegalArgumentException("Fungsi '$name' belum didukung pada mode offline")
            }
        }
    }
}
