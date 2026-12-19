package com.example.gosummit

import com.example.gosummit.domain.model.HypothermiaRiskLevel
import com.example.gosummit.domain.model.SummitTimeOfDay
import com.example.gosummit.domain.model.ThermalSafetyInput
import com.example.gosummit.domain.model.ThermalWeatherCondition
import com.example.gosummit.domain.model.calculateThermalSafety
import com.example.gosummit.domain.model.calculateWindChillCelsius
import com.example.gosummit.domain.model.formatThermalSafetyShareText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThermalSafetyTest {

    @Test
    fun lapseRateAndWindChill_computeRinjaniNightSummitAccurately() {
        val input = ThermalSafetyInput(
            mountainName = "Gunung Rinjani",
            basecampElevationMeters = 1150,
            summitElevationMeters = 3726, // gain = 2576 m
            basecampTempCelsius = 22.0,
            summitWindSpeedKmh = 30.0,
            weatherCondition = ThermalWeatherCondition.CLEAR,
            timeOfDay = SummitTimeOfDay.NIGHT_SUMMIT
        )

        val result = calculateThermalSafety(input)

        // Air temp = 22 - (2576/100)*0.65 - 4.0 = 22 - 16.744 - 4 = 1.256°C
        assertEquals(2576, result.elevationGainMeters)
        assertEquals(1.256, result.summitAirTempCelsius, 0.01)
        // Wind chill at 1.256°C with 30 km/h wind must be sub-zero -> CRITICAL risk
        assertTrue("Expected sub-zero wind chill, got ${result.windChillCelsius}", result.windChillCelsius < 0.0)
        assertEquals(HypothermiaRiskLevel.CRITICAL, result.riskLevel)
        assertEquals(-2, result.recommendedSleepingBagComfortCelsius)
        assertEquals(3, result.elevationProfile.size)
        assertTrue(result.layeringChecklist.any { it.contains("Emergency blanket") })
    }

    @Test
    fun windChill_onlyAppliesWhenTempAtOrBelow10AndWindAboveThreshold() {
        assertEquals(18.0, calculateWindChillCelsius(18.0, 40.0), 0.001)
        assertEquals(5.0, calculateWindChillCelsius(5.0, 3.0), 0.001)
        val chilly = calculateWindChillCelsius(5.0, 25.0)
        assertTrue("Expected wind chill < 5.0°C, got $chilly", chilly < 1.5)
    }

    @Test
    fun rainyConditionEscalatesHypothermiaRiskByOneLevel() {
        val foggy = calculateThermalSafety(
            ThermalSafetyInput(
                basecampElevationMeters = 1500,
                summitElevationMeters = 2500,
                basecampTempCelsius = 20.0,
                summitWindSpeedKmh = 10.0,
                weatherCondition = ThermalWeatherCondition.FOGGY,
                timeOfDay = SummitTimeOfDay.DAY
            )
        )
        val rainy = calculateThermalSafety(
            ThermalSafetyInput(
                basecampElevationMeters = 1500,
                summitElevationMeters = 2500,
                basecampTempCelsius = 20.0,
                summitWindSpeedKmh = 10.0,
                weatherCondition = ThermalWeatherCondition.RAINY,
                timeOfDay = SummitTimeOfDay.DAY
            )
        )

        assertEquals(foggy.summitAirTempCelsius, rainy.summitAirTempCelsius, 0.001)
        assertEquals(foggy.riskLevel.ordinal + 1, rainy.riskLevel.ordinal)
        assertTrue(rainy.layeringChecklist.any { it.contains("Waterproof") })

        val share = formatThermalSafetyShareText(ThermalSafetyInput(), rainy)
        assertTrue(share.contains("Wind Chill"))
        assertTrue(share.contains("Sleeping Bag"))
    }
}
