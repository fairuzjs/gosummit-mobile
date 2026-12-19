package com.example.gosummit.data.repository

import android.content.Context
import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.domain.model.Earthquake
import com.example.gosummit.domain.model.buildBmkgShakemapUrl
import com.example.gosummit.domain.model.parseBmkgCoordinates
import com.example.gosummit.domain.model.parseBmkgDateTimeMillis
import com.example.gosummit.domain.model.parseBmkgDepthKm
import com.example.gosummit.domain.model.parseFeltAreas
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object EarthquakeJson {
    fun parseLatest(raw: String, fetchedAt: Long): Earthquake {
        val root = JSONObject(raw)
        val info = root.optJSONObject("Infogempa")
            ?: throw IllegalArgumentException("Respons data gempa BMKG tidak valid.")
        val gempaObj = info.optJSONObject("gempa")
            ?: info.optJSONArray("gempa")?.optJSONObject(0)
            ?: throw IllegalArgumentException("Data gempa terbaru tidak ditemukan.")
        return parseEarthquakeObject(gempaObj, fetchedAt)
    }

    fun parseList(raw: String, fetchedAt: Long): List<Earthquake> {
        val root = JSONObject(raw)
        val info = root.optJSONObject("Infogempa")
            ?: throw IllegalArgumentException("Respons daftar gempa BMKG tidak valid.")
        val array = info.optJSONArray("gempa")
        if (array != null) {
            return (0 until array.length()).mapNotNull { idx ->
                array.optJSONObject(idx)?.let { obj ->
                    runCatching { parseEarthquakeObject(obj, fetchedAt) }.getOrNull()
                }
            }
        }
        val single = info.optJSONObject("gempa") ?: return emptyList()
        return listOf(parseEarthquakeObject(single, fetchedAt))
    }

    private fun parseEarthquakeObject(obj: JSONObject, fetchedAt: Long): Earthquake {
        val tanggal = obj.cleanString("Tanggal")
        val jam = obj.cleanString("Jam")
        val dateTimeIso = obj.cleanString("DateTime")
        val coordinatesRaw = obj.cleanString("Coordinates")
        val lintang = obj.cleanString("Lintang")
        val bujur = obj.cleanString("Bujur")
        val magnitudeRaw = obj.cleanString("Magnitude")
        val kedalamanRaw = obj.cleanString("Kedalaman")
        val wilayah = obj.cleanString("Wilayah")
        val potensi = obj.cleanNullableString("Potensi")
        val dirasakanRaw = obj.cleanNullableString("Dirasakan")
        val shakemapFile = obj.cleanNullableString("Shakemap")

        require(wilayah.isNotBlank() || magnitudeRaw.isNotBlank()) {
            "Entri data gempa BMKG tidak lengkap."
        }

        val coords = parseBmkgCoordinates(coordinatesRaw, lintang, bujur)
        val magnitudeValue = magnitudeRaw.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

        return Earthquake(
            tanggal = tanggal,
            jam = jam,
            dateTimeIso = dateTimeIso,
            occurredAtEpochMillis = parseBmkgDateTimeMillis(dateTimeIso),
            coordinatesRaw = coordinatesRaw,
            latitude = coords?.first,
            longitude = coords?.second,
            lintang = lintang,
            bujur = bujur,
            magnitudeRaw = magnitudeRaw,
            magnitudeValue = magnitudeValue,
            kedalamanRaw = kedalamanRaw,
            depthKm = parseBmkgDepthKm(kedalamanRaw),
            wilayah = wilayah.ifBlank { "Wilayah belum tersedia" },
            potensi = potensi,
            dirasakanRaw = dirasakanRaw,
            feltAreas = parseFeltAreas(dirasakanRaw),
            shakemapFile = shakemapFile,
            shakemapUrl = buildBmkgShakemapUrl(shakemapFile),
            fetchedAt = fetchedAt
        )
    }

    private fun JSONObject.cleanString(key: String): String {
        if (!has(key) || isNull(key)) return ""
        val value = optString(key, "").trim()
        return if (value.equals("null", ignoreCase = true)) "" else value
    }

    private fun JSONObject.cleanNullableString(key: String): String? =
        cleanString(key).takeIf { it.isNotBlank() }
}

class EarthquakeRepository(context: Context) {
    private val cacheDir = File(context.applicationContext.cacheDir, CACHE_FOLDER)

    suspend fun cachedLatest(): Earthquake? = withContext(AppDispatchers.io) {
        readCache(CACHE_FILE_LATEST)?.let { (raw, fetchedAt) ->
            runCatching { EarthquakeJson.parseLatest(raw, fetchedAt) }.getOrNull()
        }
    }

    suspend fun fetchLatest(): Earthquake = withContext(AppDispatchers.io) {
        val raw = requestJson(ENDPOINT_AUTOGEMPA)
        ensureActive()
        val now = System.currentTimeMillis()
        val parsed = EarthquakeJson.parseLatest(raw, now)
        writeCache(CACHE_FILE_LATEST, raw, now)
        parsed
    }

    suspend fun cachedMagnitude5Plus(): List<Earthquake>? = withContext(AppDispatchers.io) {
        readCache(CACHE_FILE_M5)?.let { (raw, fetchedAt) ->
            runCatching { EarthquakeJson.parseList(raw, fetchedAt) }.getOrNull()
        }
    }

    suspend fun fetchMagnitude5Plus(): List<Earthquake> = withContext(AppDispatchers.io) {
        val raw = requestJson(ENDPOINT_GEMPA_TERKINI)
        ensureActive()
        val now = System.currentTimeMillis()
        val parsed = EarthquakeJson.parseList(raw, now)
        writeCache(CACHE_FILE_M5, raw, now)
        parsed
    }

    suspend fun cachedFelt(): List<Earthquake>? = withContext(AppDispatchers.io) {
        readCache(CACHE_FILE_FELT)?.let { (raw, fetchedAt) ->
            runCatching { EarthquakeJson.parseList(raw, fetchedAt) }.getOrNull()
        }
    }

    suspend fun fetchFelt(): List<Earthquake> = withContext(AppDispatchers.io) {
        val raw = requestJson(ENDPOINT_GEMPA_DIRASAKAN)
        ensureActive()
        val now = System.currentTimeMillis()
        val parsed = EarthquakeJson.parseList(raw, now)
        writeCache(CACHE_FILE_FELT, raw, now)
        parsed
    }

    private fun readCache(fileName: String): Pair<String, Long>? = runCatching {
        val file = File(cacheDir, fileName)
        if (!file.exists()) return null
        val saved = JSONObject(file.readText())
        val response = saved.getString("response")
        val fetchedAt = saved.getLong("fetchedAt")
        response to fetchedAt
    }.getOrNull()

    private fun writeCache(fileName: String, raw: String, fetchedAt: Long) {
        // Kegagalan penyimpanan cache tidak boleh membatalkan data jaringan yang valid.
        runCatching {
            cacheDir.mkdirs()
            val target = File(cacheDir, fileName)
            val temp = File(cacheDir, "$fileName.tmp")
            temp.writeText(
                JSONObject()
                    .put("fetchedAt", fetchedAt)
                    .put("response", raw)
                    .toString()
            )
            if (!temp.renameTo(target)) {
                target.writeText(temp.readText())
                temp.delete()
            }
        }
    }

    /**
     * BMKG TEWS endpoints return HTTP 301 cross-host redirects (data.bmkg.go.id -> www.bmkg.go.id)
     * and Cloudflare WAF rejects raw Mozilla/5.0 User-Agent strings. Follow redirects explicitly
     * so custom app User-Agent and Accept headers are preserved on every hop.
     */
    private fun requestJson(initialUrl: String): String {
        var currentUrl = URL(initialUrl)
        var redirects = 0
        while (redirects <= MAX_REDIRECTS) {
            val connection = currentUrl.openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.instanceFollowRedirects = false
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = READ_TIMEOUT_MS
                connection.setRequestProperty("User-Agent", USER_AGENT)
                connection.setRequestProperty("Accept", "application/json")

                when (val status = connection.responseCode) {
                    HttpURLConnection.HTTP_OK -> {
                        return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    }
                    HttpURLConnection.HTTP_MOVED_PERM,
                    HttpURLConnection.HTTP_MOVED_TEMP,
                    HttpURLConnection.HTTP_SEE_OTHER,
                    307,
                    308 -> {
                        val location = connection.getHeaderField("Location")
                            ?: throw IOException("Pengalihan layanan BMKG tidak valid.")
                        val nextUrl = URL(currentUrl, location)
                        if (!nextUrl.protocol.equals("https", ignoreCase = true)) {
                            throw IOException("Pengalihan ke protokol tidak aman ditolak.")
                        }
                        currentUrl = nextUrl
                        redirects++
                    }
                    429 -> throw IOException("Batas permintaan data BMKG tercapai. Coba beberapa saat lagi.")
                    403 -> throw IOException("Akses ke layanan BMKG dibatasi sementara (HTTP 403).")
                    else -> throw IOException("Layanan informasi gempa BMKG belum tersedia (HTTP $status).")
                }
            } finally {
                connection.disconnect()
            }
        }
        throw IOException("Terlalu banyak pengalihan saat menghubungi server BMKG.")
    }

    companion object {
        const val ENDPOINT_AUTOGEMPA = "https://data.bmkg.go.id/DataMKG/TEWS/autogempa.json"
        const val ENDPOINT_GEMPA_TERKINI = "https://data.bmkg.go.id/DataMKG/TEWS/gempaterkini.json"
        const val ENDPOINT_GEMPA_DIRASAKAN = "https://data.bmkg.go.id/DataMKG/TEWS/gempadirasakan.json"

        private const val USER_AGENT = "GoSummit-Android/1.0"
        private const val CACHE_FOLDER = "earthquake_v1"
        private const val CACHE_FILE_LATEST = "autogempa.json"
        private const val CACHE_FILE_M5 = "gempaterkini.json"
        private const val CACHE_FILE_FELT = "gempadirasakan.json"
        private const val CONNECT_TIMEOUT_MS = 12_000
        private const val READ_TIMEOUT_MS = 15_000
        private const val MAX_REDIRECTS = 5
    }
}
