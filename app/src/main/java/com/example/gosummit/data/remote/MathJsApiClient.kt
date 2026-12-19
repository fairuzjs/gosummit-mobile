package com.example.gosummit.data.remote

import com.example.gosummit.core.common.AppDispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object MathJsJson {
    fun buildBatchPayload(expressions: List<String>, precision: Int = 10): String {
        val exprArray = JSONArray()
        expressions.forEach { exprArray.put(it) }
        return JSONObject()
            .put("expr", exprArray)
            .put("precision", precision.coerceIn(1, 14))
            .toString()
    }

    fun parseBatchResponse(raw: String): Result<List<String>> {
        return try {
            val root = JSONObject(raw)
            val error = if (root.has("error") && !root.isNull("error")) {
                root.optString("error", "").trim()
            } else ""
            if (error.isNotBlank()) {
                return Result.failure(IllegalArgumentException(error))
            }
            val resultNode = root.opt("result")
                ?: return Result.failure(IOException("Respons Math.js API tidak memuat hasil."))
            when (resultNode) {
                is JSONArray -> {
                    val list = (0 until resultNode.length()).map { idx ->
                        resultNode.optString(idx, "")
                    }
                    Result.success(list)
                }
                else -> Result.success(listOf(resultNode.toString()))
            }
        } catch (e: Exception) {
            Result.failure(IOException("Gagal membaca respons Math.js API: ${e.message}", e))
        }
    }
}

interface MathJsRemoteService {
    suspend fun evaluateBatch(expressions: List<String>, precision: Int = 10): Result<List<String>>
}

/**
 * HTTP client for the public Math.js Web Service API v4 (`https://api.mathjs.org/v4/`).
 * Supports sequential batch evaluation with shared variable scope, scientific functions,
 * and unit conversions with no API key required.
 */
class MathJsApiClient(
    private val endpointUrl: String = ENDPOINT_V4,
    private val connectTimeoutMs: Int = 4_500,
    private val readTimeoutMs: Int = 6_000
) : MathJsRemoteService {

    companion object {
        const val ENDPOINT_V4 = "https://api.mathjs.org/v4/"
    }

    override suspend fun evaluateBatch(
        expressions: List<String>,
        precision: Int
    ): Result<List<String>> = withContext(AppDispatchers.io) {
        if (expressions.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Daftar ekspresi kosong."))
        }

        val normalized = expressions.map {
            it.trim()
                .replace('×', '*')
                .replace('÷', '/')
                .replace('−', '-')
                .replace('–', '-')
        }.filter { it.isNotBlank() }

        if (normalized.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Daftar ekspresi kosong."))
        }

        var connection: HttpURLConnection? = null
        try {
            val payload = MathJsJson.buildBatchPayload(normalized, precision)
            val bodyBytes = payload.toByteArray(Charsets.UTF_8)

            connection = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                doInput = true
                doOutput = true
                useCaches = false
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "GoSummit-Android/1.0")
            }

            connection.outputStream.use { out ->
                out.write(bodyBytes)
                out.flush()
            }

            ensureActive()
            val statusCode = connection.responseCode
            val responseStream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val rawResponse = responseStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (statusCode in 200..299) {
                MathJsJson.parseBatchResponse(rawResponse)
            } else {
                val parsedErr = runCatching {
                    JSONObject(rawResponse).optString("error", "").takeIf { it.isNotBlank() }
                }.getOrNull()
                if (statusCode == 400 && !parsedErr.isNullOrBlank()) {
                    // Syntax / domain error returned directly by Math.js API
                    Result.failure(MathJsSyntaxException(parsedErr))
                } else {
                    Result.failure(IOException("Math.js API HTTP $statusCode${parsedErr?.let { ": $it" } ?: ""}"))
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}

class MathJsSyntaxException(message: String) : IllegalArgumentException(message)
