package com.example.gosummit.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Cloudinary Unsigned Image Uploader.
 * Allows 100% free direct image hosting without requiring Firebase Storage or API secrets.
 */
object CloudinaryUploader {
    const val CLOUD_NAME = "qxfxevfv"
    const val UPLOAD_PRESET = "gosummit"
    private const val UPLOAD_URL = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"

    suspend fun uploadImage(
        bytes: ByteArray,
        filename: String = "photo_${UUID.randomUUID().toString().take(8)}.jpg"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (bytes.isEmpty()) {
                return@withContext Result.failure(Exception("File foto kosong atau tidak dapat dibaca."))
            }

            val boundary = "Boundary-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(6)}"
            val lineEnd = "\r\n"
            val twoHyphens = "--"

            val url = URL(UPLOAD_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doInput = true
                doOutput = true
                useCaches = false
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("Connection", "Keep-Alive")
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            }

            val outputStream = DataOutputStream(connection.outputStream)

            // Parameter: upload_preset (Unsigned)
            outputStream.writeBytes("$twoHyphens$boundary$lineEnd")
            outputStream.writeBytes("Content-Disposition: form-data; name=\"upload_preset\"$lineEnd$lineEnd")
            outputStream.writeBytes(UPLOAD_PRESET)
            outputStream.writeBytes(lineEnd)

            // Parameter: file
            outputStream.writeBytes("$twoHyphens$boundary$lineEnd")
            outputStream.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"$filename\"$lineEnd")
            outputStream.writeBytes("Content-Type: image/jpeg$lineEnd$lineEnd")
            outputStream.write(bytes)
            outputStream.writeBytes(lineEnd)

            // Closing delimiter
            outputStream.writeBytes("$twoHyphens$boundary$twoHyphens$lineEnd")
            outputStream.flush()
            outputStream.close()

            val responseCode = connection.responseCode
            val responseStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseText = responseStream.bufferedReader().use { it.readText() }

            if (responseCode in 200..299) {
                val json = JSONObject(responseText)
                val secureUrl = json.optString("secure_url")
                if (secureUrl.isNotBlank()) {
                    Result.success(secureUrl)
                } else {
                    Result.failure(Exception("Respon Cloudinary tidak memuat tautan secure_url."))
                }
            } else {
                val errorMsg = try {
                    val errJson = JSONObject(responseText)
                    errJson.optJSONObject("error")?.optString("message") ?: responseText
                } catch (_: Exception) {
                    responseText
                }
                Result.failure(Exception("Cloudinary ($responseCode): $errorMsg"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

