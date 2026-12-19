package com.example.gosummit

import com.example.gosummit.data.repository.WeatherJson
import com.example.gosummit.domain.model.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant

class WeatherTest {
    private fun epoch(iso: String) = Instant.parse(iso).epochSecond
    private val fixture = """
        {
          "timezone":"Asia/Makassar", "elevation":1500,
          "current":{"time":1793981700,"temperature_2m":18.5,"weather_code":null,"is_day":0},
          "hourly":{"time":[1793980800,1793984400,1793988000],
                    "temperature_2m":[18.5,null,17],"precipitation_probability":[0,85],
                    "visibility":[12000,4000,1500],"is_day":[0,0,0]},
          "daily":{"time":[1793894400,1793980800],"temperature_2m_max":[20,22],
                   "sunrise":[1793914200,1794000600]}
        }
    """.trimIndent()

    @Test fun missingValuesRemainUnknownAndZeroRemainsAValue() {
        val forecast = WeatherJson.parse(fixture, 1234)
        assertNull(forecast.current.code)
        assertNull(forecast.current["relative_humidity_2m"])
        assertNull(forecast.hourly[1]["temperature_2m"])
        assertNull(forecast.hourly[2]["precipitation_probability"])
        assertEquals(0.0, forecast.hourly[0]["precipitation_probability"]!!, 0.0)
        assertEquals(12000.0, forecast.hourly[0]["visibility"]!!, 0.0)
        assertEquals(1234L, forecast.fetchedAt)
        assertFalse(forecast.current.isDay)
    }

    @Test fun hourlySelectionIncludesCurrentHourAndStopsAt24() {
        val first = epoch("2026-11-06T16:00:00Z")
        val forecast = WeatherForecast("Asia/Makassar", null, 0,
            WeatherReading(first + 900, emptyMap()),
            (0..48).map { WeatherReading(first + it * 3600, emptyMap()) }, emptyList())
        assertEquals(24, forecast.nextHours().size)
        assertEquals(first, forecast.nextHours().first().time)
        assertEquals(first + 23 * 3600, forecast.nextHours().last().time)
        assertEquals(first, forecast.hourAt(first + 3599)?.time)
        assertEquals(first + 3600, forecast.hourAt(first + 3600)?.time)
        assertNull(forecast.hourAt(first - 1))
    }

    @Test fun dailyMatchingUsesLocationTimezoneAcrossMidnight() {
        val midnight = epoch("2026-11-06T16:00:00Z") // 7 Nov, midnight WITA
        val today = WeatherDay(midnight, emptyMap())
        val forecast = WeatherForecast("Asia/Makassar", null, 0,
            WeatherReading(midnight, emptyMap()), emptyList(), listOf(today))
        assertEquals(today, forecast.dayAt(midnight + 60))
        assertEquals(today, forecast.dayAt(midnight + 86399))
        assertNull(forecast.dayAt(midnight - 1))
        assertNull(forecast.dayAt(midnight + 86400))
    }

    @Test fun coordinatesRejectIncompleteOutOfRangeAndNonFiniteValues() {
        assertFalse(validCoordinates(null, 110.0))
        assertFalse(validCoordinates(-7.0, null))
        assertFalse(validCoordinates(91.0, 110.0))
        assertFalse(validCoordinates(-7.0, -181.0))
        assertFalse(validCoordinates(Double.NaN, 110.0))
        assertFalse(validCoordinates(-7.0, Double.POSITIVE_INFINITY))
        assertTrue(validCoordinates(0.0, 0.0))
    }

    @Test fun oldMountainsHaveNoInventedWeatherPoints() {
        assertTrue(Mountain(name = "Merbabu").weatherLocations().isEmpty())
        val mountain = Mountain(id = "merbabu", name = "Merbabu", elevationMeters = 3145,
            basecampLatitude = -7.4, basecampLongitude = 110.4, basecampElevation = 1800.0,
            summitLatitude = -7.45, summitLongitude = 110.44)
        val points = mountain.weatherLocations()
        assertEquals(listOf("Basecamp", "Puncak"), points.map { it.point })
        assertEquals(1800.0, points.first().elevation!!, 0.0)
        assertEquals(3145.0, points.last().elevation!!, 0.0)
        assertNotEquals(points.first().key, points.last().key)
    }

    @Test fun cachedLocationRetainsPointAndElevation() {
        val original = WeatherLocation("Merbabu", "Jawa Tengah", -7.45, 110.44, 3145.0, "merbabu", "Puncak")
        assertEquals(original, WeatherJson.location(WeatherJson.locationJson(original)))
        assertNull(WeatherJson.location(JSONObject("""{"latitude":999,"longitude":110}""")))
        val city = WeatherLocation("Bandung", "Jawa Barat", -6.9, 107.6)
        assertEquals(city, WeatherJson.location(WeatherJson.locationJson(city)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun apiErrorsCannotBeDisplayedAsWeather() {
        WeatherJson.parse("""{"error":true,"reason":"invalid coordinates"}""", 0)
    }

    @Test fun windAndWeatherLabelsHandleUnknownValues() {
        assertEquals("U", windDirection(360.0))
        assertEquals("TG", windDirection(135.0))
        assertEquals("—", windDirection(null))
        assertEquals("Kondisi belum tersedia", weatherDescription(null))
        assertEquals("Badai petir", weatherDescription(95))
    }
}
