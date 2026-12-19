package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import java.time.Instant
import java.time.ZoneId

@Immutable
data class WeatherLocation(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val elevation: Double? = null,
    val mountainId: String? = null,
    val point: String? = null
) {
    val key: String get() = "$latitude,$longitude,$elevation"
}

fun validCoordinates(latitude: Double?, longitude: Double?): Boolean =
    latitude != null && longitude != null && latitude.isFinite() && longitude.isFinite() &&
        latitude in -90.0..90.0 && longitude in -180.0..180.0

fun Mountain.weatherLocations(): List<WeatherLocation> = buildList {
    if (validCoordinates(basecampLatitude, basecampLongitude)) add(
        WeatherLocation(name, location, basecampLatitude!!, basecampLongitude!!,
            basecampElevation, id, "Basecamp")
    )
    if (validCoordinates(summitLatitude, summitLongitude)) add(
        WeatherLocation(name, location, summitLatitude!!, summitLongitude!!,
            elevationMeters.takeIf { it > 0 }?.toDouble(), id, "Puncak")
    )
}

@Immutable
data class WeatherReading(val time: Long, val values: Map<String, Double?>) {
    operator fun get(variable: String): Double? = values[variable]
    val code: Int? get() = this["weather_code"]?.toInt()
    val isDay: Boolean get() = this["is_day"] != 0.0
}

@Immutable
data class WeatherDay(val time: Long, val values: Map<String, Double?>) {
    operator fun get(variable: String): Double? = values[variable]
}

@Immutable
data class WeatherForecast(
    val timezone: String,
    val elevation: Double?,
    val fetchedAt: Long,
    val current: WeatherReading,
    val hourly: List<WeatherReading>,
    val daily: List<WeatherDay>
) {
    val zone: ZoneId get() = runCatching { ZoneId.of(timezone) }.getOrDefault(ZoneId.of("UTC"))
    fun dayAt(time: Long): WeatherDay? = daily.firstOrNull {
        Instant.ofEpochSecond(it.time).atZone(zone).toLocalDate() ==
            Instant.ofEpochSecond(time).atZone(zone).toLocalDate()
    }
    fun hourAt(time: Long): WeatherReading? = hourly.lastOrNull { it.time <= time && time - it.time < 3600 }
    fun nextHours(): List<WeatherReading> = hourly.filter { it.time + 3600 > current.time }.take(24)
}

fun weatherDescription(code: Int?): String = when (code) {
    0 -> "Cerah"
    1 -> "Cerah berawan"
    2 -> "Berawan sebagian"
    3 -> "Mendung"
    45, 48 -> "Berkabut"
    51, 53, 55 -> "Gerimis"
    56, 57 -> "Gerimis membeku"
    61 -> "Hujan ringan"
    63 -> "Hujan sedang"
    65 -> "Hujan lebat"
    66, 67 -> "Hujan membeku"
    71, 73, 75, 77 -> "Salju"
    80, 81, 82 -> "Hujan lokal"
    85, 86 -> "Hujan salju"
    95, 96, 99 -> "Badai petir"
    else -> "Kondisi belum tersedia"
}

fun windDirection(degrees: Double?): String = degrees?.takeIf { it.isFinite() }?.let {
    listOf("U", "TL", "T", "TG", "S", "BD", "B", "BL")[(((it % 360 + 360) % 360 + 22.5) / 45).toInt() % 8]
} ?: "—"
