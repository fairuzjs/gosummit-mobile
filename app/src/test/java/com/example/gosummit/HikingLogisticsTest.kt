package com.example.gosummit

import com.example.gosummit.domain.model.GasCanisterType
import com.example.gosummit.domain.model.HikingLogisticsInput
import com.example.gosummit.domain.model.TrailClimateCondition
import com.example.gosummit.domain.model.calculateHikingLogistics
import com.example.gosummit.domain.model.formatHikingLogisticsShareText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HikingLogisticsTest {

    @Test
    fun calculateHikingLogistics_computesWaterCaloriesAndGasAccurately() {
        val input = HikingLogisticsInput(
            mountainName = "Gunung Merbabu",
            elevationMeters = 3145,
            peopleCount = 4,
            daysCount = 2,
            averageBodyWeightKg = 65.0,
            hikingHoursPerDay = 6.0,
            packWeightKg = 10.0,
            climate = TrailClimateCondition.NORMAL,
            cookingSessionsPerDay = 2,
            gasCanisterType = GasCanisterType.HICOOK_230G
        )

        val result = calculateHikingLogistics(input)

        // Effective MET = 6.0 + 0.15 * 10 = 7.5
        assertEquals(7.5, result.effectiveMet, 0.001)
        assertTrue(result.highAltitudeBoostApplied)

        // Water/person/day = ((0.5 * 6 * 1.0) + 1.2) * 1.15 = 4.83 -> rounded up to 5.0 L
        assertEquals(5.0, result.waterLitersPerPersonPerDay, 0.001)
        assertEquals(4, result.waterBottles1500mlPerPersonPerDay)
        assertEquals(40.0, result.totalTeamWaterLiters, 0.001)
        assertEquals(40.0, result.totalWaterWeightKg, 0.001)

        // Calories > 4000 kcal/day with 6h backpacking + 10kg pack + >2500m boost
        assertTrue("Expected > 4000 kcal, got ${result.caloriesPerPersonPerDay}", result.caloriesPerPersonPerDay > 4000)
        assertEquals(result.caloriesPerPersonPerDay * 4 * 2, result.totalTeamCalories)
        assertTrue(result.carbsGramsPerPersonPerDay > result.proteinGramsPerPersonPerDay)

        // Gas: (22 + 7 * 2) = 36g/session * 2 sessions * 2 days * 1.15 * 1.15 = 190.44 -> 191g -> 1 Hi-Cook 230g
        assertEquals(36.0, result.gasGramsPerSession, 0.001)
        assertEquals(191, result.totalGasGrams)
        assertEquals(1, result.gasCanistersNeeded)
        assertEquals(25_000.0, result.estimatedGasCostRupiah, 0.001)
    }

    @Test
    fun hotClimateIncreasesWaterAndLowElevationDisablesAltitudeBoost() {
        val lowNormal = calculateHikingLogistics(
            HikingLogisticsInput(elevationMeters = 1800, climate = TrailClimateCondition.NORMAL, peopleCount = 2, daysCount = 1)
        )
        val lowHot = calculateHikingLogistics(
            HikingLogisticsInput(elevationMeters = 1800, climate = TrailClimateCondition.HOT, peopleCount = 2, daysCount = 1)
        )

        assertFalse(lowNormal.highAltitudeBoostApplied)
        assertTrue(lowHot.waterLitersPerPersonPerDay > lowNormal.waterLitersPerPersonPerDay)
    }

    @Test
    fun largeGroupScalesCanisterCountAndShareTextIncludesSummary() {
        val input = HikingLogisticsInput(
            mountainName = "Gunung Rinjani",
            elevationMeters = 3726,
            peopleCount = 8,
            daysCount = 4,
            cookingSessionsPerDay = 3,
            gasCanisterType = GasCanisterType.HICOOK_230G
        )
        val res = calculateHikingLogistics(input)
        assertTrue(res.gasCanistersNeeded >= 4)

        val share = formatHikingLogisticsShareText(input, res)
        assertTrue(share.contains("Gunung Rinjani"))
        assertTrue(share.contains("Hi-Cook 230g"))
        assertTrue(share.contains("kkal"))
    }
}
