package com.example.gosummit.data.repository

import android.content.Context
import com.example.gosummit.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

object WeatherJson {
    val currentVariables = listOf("temperature_2m", "relative_humidity_2m", "apparent_temperature",
        "is_day", "precipitation", "weather_code", "cloud_cover", "surface_pressure",
        "wind_speed_10m", "wind_direction_10m", "wind_gusts_10m")
    val hourlyVariables = currentVariables + listOf("precipitation_probability", "visibility", "uv_index", "dew_point_2m")
    val dailyVariables = listOf("weather_code", "temperature_2m_max", "temperature_2m_min",
        "sunrise", "sunset", "precipitation_sum", "precipitation_probability_max",
        "wind_speed_10m_max", "wind_gusts_10m_max", "uv_index_max")

    private fun JSONObject.number(key: String): Double? = optDouble(key, Double.NaN).takeIf { it.isFinite() }

    fun parse(raw: String, fetchedAt: Long): WeatherForecast {
        val root = JSONObject(raw)
        require(!root.optBoolean("error")) { "Respons cuaca tidak valid" }
        val current = root.getJSONObject("current")
        val hours = root.getJSONObject("hourly")
        val days = root.getJSONObject("daily")
        fun rows(obj: JSONObject, keys: List<String>): List<Pair<Long, Map<String, Double?>>> {
            val times = obj.getJSONArray("time")
            return (0 until times.length()).map { index ->
                times.getLong(index) to keys.associateWith { key ->
                    obj.optJSONArray(key)?.optDouble(index, Double.NaN)?.takeIf { it.isFinite() }
                }
            }
        }
        return WeatherForecast(root.getString("timezone"), root.number("elevation"), fetchedAt,
            WeatherReading(current.getLong("time"), currentVariables.associateWith { current.number(it) }),
            rows(hours, hourlyVariables).map { WeatherReading(it.first, it.second) },
            rows(days, dailyVariables).map { WeatherDay(it.first, it.second) })
    }

    fun locationJson(location: WeatherLocation): JSONObject = JSONObject().apply {
        put("name", location.name); put("region", location.region)
        put("latitude", location.latitude); put("longitude", location.longitude)
        put("elevation", location.elevation); put("mountainId", location.mountainId); put("point", location.point)
    }

    fun location(obj: JSONObject): WeatherLocation? {
        val lat = obj.number("latitude")
        val lon = obj.number("longitude")
        if (!validCoordinates(lat, lon)) return null
        return WeatherLocation(obj.optString("name"), obj.optString("region"), lat!!, lon!!,
            obj.number("elevation"), obj.optString("mountainId").takeIf { it.isNotBlank() },
            obj.optString("point").takeIf { it.isNotBlank() })
    }
}

class WeatherRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("weather_preferences", Context.MODE_PRIVATE)
    private val cache = File(context.applicationContext.cacheDir, "weather_v1")

    suspend fun lastLocation(): WeatherLocation? = withContext(Dispatchers.IO) {
        runCatching { preferences.getString("location", null)?.let { WeatherJson.location(JSONObject(it)) } }.getOrNull()
    }

    suspend fun rememberLocation(location: WeatherLocation) = withContext(Dispatchers.IO) {
        preferences.edit().putString("location", WeatherJson.locationJson(location).toString()).apply()
    }

    private fun cacheFile(location: WeatherLocation): File {
        val hash = MessageDigest.getInstance("SHA-256").digest(location.key.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return File(cache, "$hash.json")
    }

    suspend fun cached(location: WeatherLocation): WeatherForecast? = withContext(Dispatchers.IO) {
        runCatching {
            val saved = JSONObject(cacheFile(location).readText())
            WeatherJson.parse(saved.getString("response"), saved.getLong("fetchedAt"))
        }.getOrNull()
    }

    suspend fun forecast(location: WeatherLocation): WeatherForecast = withContext(Dispatchers.IO) {
        require(validCoordinates(location.latitude, location.longitude))
        val parameters = linkedMapOf(
            "latitude" to location.latitude.toString(), "longitude" to location.longitude.toString(),
            "current" to WeatherJson.currentVariables.joinToString(","),
            "hourly" to WeatherJson.hourlyVariables.joinToString(","),
            "daily" to WeatherJson.dailyVariables.joinToString(","),
            "timezone" to "auto", "timeformat" to "unixtime", "forecast_days" to "7",
            "temperature_unit" to "celsius", "wind_speed_unit" to "kmh", "precipitation_unit" to "mm"
        )
        location.elevation?.let { parameters["elevation"] = it.toString() }
        val raw = request("https://api.open-meteo.com/v1/forecast", parameters)
        ensureActive()
        val now = System.currentTimeMillis()
        val result = WeatherJson.parse(raw, now)
        // A cache failure must not discard a successful network response.
        runCatching {
            cache.mkdirs()
            val target = cacheFile(location)
            val temp = File(cache, "${target.name}.tmp")
            temp.writeText(JSONObject().put("fetchedAt", now).put("response", raw).toString())
            if (!temp.renameTo(target)) { target.writeText(temp.readText()); temp.delete() }
            cache.listFiles()?.filter { it.extension == "json" }?.sortedByDescending { it.lastModified() }
                ?.drop(12)?.forEach { it.delete() }
        }
        result
    }

    suspend fun search(query: String): List<WeatherLocation> = withContext(Dispatchers.IO) {
        val raw = request("https://geocoding-api.open-meteo.com/v1/search", mapOf(
            "name" to query.trim(), "count" to "10", "language" to "id", "format" to "json"
        ))
        ensureActive()
        val results = JSONObject(raw).optJSONArray("results") ?: return@withContext emptyList()
        (0 until results.length()).mapNotNull { index ->
            val item = results.getJSONObject(index)
            item.put("region", listOf(item.optString("admin1"), item.optString("country"))
                .filter { it.isNotBlank() }.joinToString(", "))
            WeatherJson.location(item)
        }
    }

    private fun request(endpoint: String, parameters: Map<String, String>): String {
        val query = parameters.entries.joinToString("&") { (key, value) -> "$key=${URLEncoder.encode(value, "UTF-8")}" }
        val connection = URL("$endpoint?$query").openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 12_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("Accept", "application/json")
            when (val status = connection.responseCode) {
                200 -> connection.inputStream.bufferedReader().use { it.readText() }
                429 -> throw IOException("Batas permintaan cuaca tercapai. Coba beberapa saat lagi.")
                else -> throw IOException("Layanan cuaca belum tersedia (HTTP $status).")
            }
        } finally { connection.disconnect() }
    }
}
