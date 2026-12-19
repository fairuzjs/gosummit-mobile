package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class TrailClimateCondition(
    val label: String,
    val waterMultiplier: Double,
    val isColdOrHigh: Boolean
) {
    NORMAL("Sejuk / Normal", 1.0, false),
    HOT("Panas / Terik", 1.25, false),
    COLD("Dingin / Puncak", 0.90, true)
}

enum class GasCanisterType(
    val label: String,
    val netGrams: Int,
    val defaultPriceRupiah: Double
) {
    HICOOK_230G("Hi-Cook 230g", 230, 25_000.0),
    CANISTER_450G("Canister 450g", 450, 75_000.0)
}

@Immutable
data class HikingLogisticsInput(
    val mountainName: String = "Gunung Tujuan",
    val elevationMeters: Int = 2500,
    val peopleCount: Int = 4,
    val daysCount: Int = 2,
    val averageBodyWeightKg: Double = 65.0,
    val hikingHoursPerDay: Double = 6.0,
    val packWeightKg: Double = 10.0,
    val climate: TrailClimateCondition = TrailClimateCondition.NORMAL,
    val cookingSessionsPerDay: Int = 2,
    val gasCanisterType: GasCanisterType = GasCanisterType.HICOOK_230G
)

@Immutable
data class HikingLogisticsResult(
    val effectiveMet: Double,
    val caloriesPerPersonPerDay: Int,
    val totalTeamCalories: Int,
    val carbsGramsPerPersonPerDay: Int,
    val fatGramsPerPersonPerDay: Int,
    val proteinGramsPerPersonPerDay: Int,
    val waterLitersPerPersonPerDay: Double,
    val totalTeamWaterLiters: Double,
    val waterBottles1500mlPerPersonPerDay: Int,
    val totalWaterWeightKg: Double,
    val gasGramsPerSession: Double,
    val totalGasGrams: Int,
    val gasCanistersNeeded: Int,
    val estimatedGasCostRupiah: Double,
    val highAltitudeBoostApplied: Boolean
)

/**
 * Pure mathematical engine for hiking hydration, caloric expenditure (MET + pack weight + altitude),
 * and communal cooking fuel (gas canisters) with safety margins.
 */
fun calculateHikingLogistics(input: HikingLogisticsInput): HikingLogisticsResult {
    val people = input.peopleCount.coerceIn(1, 30)
    val days = input.daysCount.coerceIn(1, 14)
    val bodyWeight = input.averageBodyWeightKg.coerceIn(30.0, 150.0)
    val hikingHours = input.hikingHoursPerDay.coerceIn(1.0, 16.0)
    val packWeight = input.packWeightKg.coerceIn(0.0, 35.0)
    val sessionsPerDay = input.cookingSessionsPerDay.coerceIn(1, 4)

    val highAltitudeBoost = input.elevationMeters >= 2500 || input.climate.isColdOrHigh

    // 1. Caloric expenditure (Compendium MET for backpacking + pack weight + non-hiking camp metabolism)
    val effectiveMet = 6.0 + (0.15 * packWeight)
    val hikingCalories = effectiveMet * bodyWeight * hikingHours
    val campHours = (24.0 - hikingHours).coerceAtLeast(0.0)
    val campCalories = 1.25 * bodyWeight * campHours
    val altitudeCalorieFactor = if (highAltitudeBoost) 1.12 else 1.0
    val caloriesPerPersonPerDay = ((hikingCalories + campCalories) * altitudeCalorieFactor).roundToInt()
    val totalTeamCalories = caloriesPerPersonPerDay * people * days

    // Macro distribution for mountaineering endurance: 55% carbs (4 kcal/g), 25% fat (9 kcal/g), 20% protein (4 kcal/g)
    val carbsGrams = ((caloriesPerPersonPerDay * 0.55) / 4.0).roundToInt()
    val fatGrams = ((caloriesPerPersonPerDay * 0.25) / 9.0).roundToInt()
    val proteinGrams = ((caloriesPerPersonPerDay * 0.20) / 4.0).roundToInt()

    // 2. Hydration & cooking water (0.5 L/hiking hr * climate + 1.2 L camp/cooking + 15% safety margin)
    val rawWaterPerPersonPerDay = ((0.50 * hikingHours * input.climate.waterMultiplier) + 1.20) * 1.15
    val waterPerPersonPerDay = roundUpToHalf(rawWaterPerPersonPerDay)
    val totalTeamWaterLiters = roundUpToHalf(waterPerPersonPerDay * people * days)
    val bottles1500ml = ceil(waterPerPersonPerDay / 1.5).toInt().coerceAtLeast(1)

    // 3. Communal cooking gas consumption (22g base for 1-2 people + 7g per additional hiker)
    val gasPerSession = 22.0 + 7.0 * (people - 2).coerceAtLeast(0)
    val altitudeGasFactor = if (highAltitudeBoost) 1.15 else 1.0
    val totalGasGrams = ceil(gasPerSession * sessionsPerDay * days * altitudeGasFactor * 1.15).toInt()
    val canistersNeeded = ceil(totalGasGrams.toDouble() / input.gasCanisterType.netGrams).toInt().coerceAtLeast(1)
    val estimatedGasCost = canistersNeeded * input.gasCanisterType.defaultPriceRupiah

    return HikingLogisticsResult(
        effectiveMet = effectiveMet,
        caloriesPerPersonPerDay = caloriesPerPersonPerDay,
        totalTeamCalories = totalTeamCalories,
        carbsGramsPerPersonPerDay = carbsGrams,
        fatGramsPerPersonPerDay = fatGrams,
        proteinGramsPerPersonPerDay = proteinGrams,
        waterLitersPerPersonPerDay = waterPerPersonPerDay,
        totalTeamWaterLiters = totalTeamWaterLiters,
        waterBottles1500mlPerPersonPerDay = bottles1500ml,
        totalWaterWeightKg = totalTeamWaterLiters,
        gasGramsPerSession = gasPerSession,
        totalGasGrams = totalGasGrams,
        gasCanistersNeeded = canistersNeeded,
        estimatedGasCostRupiah = estimatedGasCost,
        highAltitudeBoostApplied = highAltitudeBoost
    )
}

private fun roundUpToHalf(value: Double): Double = ceil(value * 2.0) / 2.0

fun formatHikingLogisticsShareText(
    input: HikingLogisticsInput,
    result: HikingLogisticsResult
): String = buildString {
    val idLocale = Locale.forLanguageTag("id-ID")
    appendLine("Rencana Logistik Pendakian — ${input.mountainName}")
    appendLine("Rombongan: ${input.peopleCount} orang · ${input.daysCount} hari (${input.elevationMeters} mdpl)")
    appendLine("---------------------------------")
    appendLine("• Air per orang/hari: ${String.format(idLocale, "%.1f", result.waterLitersPerPersonPerDay)} L (~${result.waterBottles1500mlPerPersonPerDay} botol 1,5 L)")
    appendLine("• Total air rombongan: ${String.format(idLocale, "%.1f", result.totalTeamWaterLiters)} L (${String.format(idLocale, "%.1f", result.totalWaterWeightKg)} kg)")
    appendLine("• Kalori per orang/hari: ${result.caloriesPerPersonPerDay} kkal (Karbo ${result.carbsGramsPerPersonPerDay}g · Lemak ${result.fatGramsPerPersonPerDay}g · Protein ${result.proteinGramsPerPersonPerDay}g)")
    appendLine("• Bahan bakar gas: ${result.totalGasGrams} g → ${result.gasCanistersNeeded} tabung ${input.gasCanisterType.label}")
    append("_Dihitung otomatis via GoSummit_")
}
