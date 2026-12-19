package com.example.gosummit.data.repository

import androidx.compose.runtime.Immutable
import com.example.gosummit.data.remote.MathJsApiClient
import com.example.gosummit.data.remote.MathJsRemoteService
import com.example.gosummit.data.remote.MathJsSyntaxException
import com.example.gosummit.domain.math.LocalMathExpressionEvaluator

enum class MathExecutionSource(val badgeLabel: String) {
    MATHJS_API("Online · Math.js API v4"),
    LOCAL_FALLBACK("Offline · Fallback Lokal")
}

@Immutable
data class MathStepResult(
    val stepNumber: Int,
    val expression: String,
    val output: String
)

@Immutable
data class MathBatchEvaluation(
    val steps: List<MathStepResult>,
    val finalResult: String,
    val source: MathExecutionSource,
    val fallbackNote: String? = null
)

/**
 * Coordinates sequential mathematical expression evaluation:
 * 1. Tries Math.js Web Service API v4 (`POST https://api.mathjs.org/v4/`) first.
 * 2. Automatically falls back to [LocalMathExpressionEvaluator] if offline, timed out,
 *    or if the remote endpoint is unavailable.
 */
class MathCalculationRepository(
    private val remoteService: MathJsRemoteService = MathJsApiClient(),
    private val forceOfflineMode: Boolean = false
) {
    suspend fun evaluateExpressions(
        rawMultilineInput: String,
        precision: Int = 10
    ): Result<MathBatchEvaluation> {
        val lines = rawMultilineInput
            .replace("\r\n", "\n")
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("#") && !it.startsWith("//") }

        if (lines.isEmpty()) {
            return Result.failure(IllegalArgumentException("Masukkan minimal satu baris perhitungan matematika."))
        }

        if (!forceOfflineMode) {
            val remoteRes = remoteService.evaluateBatch(lines, precision)
            if (remoteRes.isSuccess) {
                val outputs = remoteRes.getOrThrow()
                if (outputs.size == lines.size) {
                    val steps = lines.mapIndexed { idx, expr ->
                        MathStepResult(
                            stepNumber = idx + 1,
                            expression = expr,
                            output = outputs[idx]
                        )
                    }
                    return Result.success(
                        MathBatchEvaluation(
                            steps = steps,
                            finalResult = steps.last().output,
                            source = MathExecutionSource.MATHJS_API
                        )
                    )
                }
            } else {
                val remoteError = remoteRes.exceptionOrNull()
                // If Math.js API explicitly reported a syntax/math error (HTTP 400),
                // still verify locally only if local cannot parse; otherwise surface the clean error
                if (remoteError is MathJsSyntaxException) {
                    return Result.failure(IllegalArgumentException("Kesalahan ekspresi: ${remoteError.message}"))
                }
            }
        }

        // Automatic Local Fallback
        val localRes = LocalMathExpressionEvaluator.evaluateBatch(lines, precision)
        return localRes.fold(
            onSuccess = { outputs ->
                val steps = lines.mapIndexed { idx, expr ->
                    MathStepResult(
                        stepNumber = idx + 1,
                        expression = expr,
                        output = outputs[idx]
                    )
                }
                val note = if (forceOfflineMode) {
                    "Mode lokal aktif — dihitung langsung di perangkat."
                } else {
                    "Math.js API sedang tidak terjangkau; hasil otomatis dihitung oleh mesin fallback lokal."
                }
                Result.success(
                    MathBatchEvaluation(
                        steps = steps,
                        finalResult = steps.last().output,
                        source = MathExecutionSource.LOCAL_FALLBACK,
                        fallbackNote = note
                    )
                )
            },
            onFailure = { localErr ->
                Result.failure(localErr)
            }
        )
    }
}
