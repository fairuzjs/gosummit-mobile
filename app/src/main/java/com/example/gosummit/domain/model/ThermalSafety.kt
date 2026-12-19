package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import java.util.Locale
import kotlin.math.floor
import kotlin.math.pow

enum class ThermalWeatherCondition(
    val label: String,
    val lapseRatePer100m: Double,
    val wetnessRiskStep: Int
) {
    CLEAR("Cerah / Kering", 0.65, 0),
    FOGGY("Berkabut / Lembap", 0.55, 0),
    RAINY("Hujan / Basah", 0.55, 1)
}

enum class SummitTimeOfDay(
    val label: String,
    val nightCoolingCelsius: Double
) {
    DAY("Siang Hari", 0.0),
    NIGHT_SUMMIT("Malam / Summit Attack", 4.0)
}

enum class HypothermiaRiskLevel(
    val label: String,
    val summary: String
) {
    LOW(
        label = "Risiko Rendah",
        summary = "Kondisi relatif nyaman. Tetap bawa jaket windbreaker untuk antisipasi perubahan cuaca gunung."
    ),
    MODERATE(
        label = "Waspada Dingin",
        summary = "Suhu mulai dingin dan berpotensi menguras panas tubuh saat berhenti atau terkena angin."
    ),
    HIGH(
        label = "Risiko Tinggi",
        summary = "Dingin tajam dengan faktor angin/basah signifikan. Wajib sistem 3-layer lengkap dan pakaian kering cadangan."
    ),
    CRITICAL(
        label = "Kritis / Ekstrem",
        summary = "Suhu terasa mendekati atau di bawah titik beku. Risiko hipotermia cepat jika berhenti terlalu lama atau pakaian basah."
    )
}

@Immutable
data class ElevationTempPoint(
    val label: String,
    val elevationMeters: Int,
    val airTempCelsius: Double,
    val windChillCelsius: Double
)

@Immutable
data class ThermalSafetyInput(
    val mountainName: String = "Gunung Rinjani",
    val basecampElevationMeters: Int = 1150,
    val summitElevationMeters: Int = 3726,
    val basecampTempCelsius: Double = 22.0,
    val summitWindSpeedKmh: Double = 22.0,
    val weatherCondition: ThermalWeatherCondition = ThermalWeatherCondition.CLEAR,
    val timeOfDay: SummitTimeOfDay = SummitTimeOfDay.NIGHT_SUMMIT
)

@Immutable
data class ThermalSafetyResult(
    val elevationGainMeters: Int,
    val summitAirTempCelsius: Double,
    val windChillCelsius: Double,
    val riskLevel: HypothermiaRiskLevel,
    val recommendedSleepingBagComfortCelsius: Int,
    val layeringChecklist: List<String>,
    val elevationProfile: List<ElevationTempPoint>
)

/**
 * Environmental Lapse Rate + NWS Wind Chill Index + Hypothermia risk classification.
 */
fun calculateThermalSafety(input: ThermalSafetyInput): ThermalSafetyResult {
    val baseElev = input.basecampElevationMeters.coerceIn(0, 6000)
    val summitElev = input.summitElevationMeters.coerceIn(baseElev, 9000)
    val windKmh = input.summitWindSpeedKmh.coerceIn(0.0, 150.0)
    val gain = (summitElev - baseElev).coerceAtLeast(0)

    val summitAir = estimateAirTempAtElevation(
        baseTempCelsius = input.basecampTempCelsius,
        baseElevationMeters = baseElev,
        targetElevationMeters = summitElev,
        lapseRatePer100m = input.weatherCondition.lapseRatePer100m,
        nightCoolingCelsius = input.timeOfDay.nightCoolingCelsius
    )
    val windChill = calculateWindChillCelsius(summitAir, windKmh)

    val baseRiskOrdinal = when {
        windChill > 12.0 -> 0
        windChill > 5.0 -> 1
        windChill > 0.0 -> 2
        else -> 3
    }
    val adjustedOrdinal = (baseRiskOrdinal + input.weatherCondition.wetnessRiskStep)
        .coerceIn(0, HypothermiaRiskLevel.entries.lastIndex)
    val riskLevel = HypothermiaRiskLevel.entries[adjustedOrdinal]

    val sleepingBagComfort = floor(summitAir - 3.0).toInt().coerceIn(-20, 15)

    val midElev = baseElev + (gain / 2)
    val baseAirAdjusted = input.basecampTempCelsius - (input.timeOfDay.nightCoolingCelsius * 0.5)
    val midAir = estimateAirTempAtElevation(
        baseTempCelsius = input.basecampTempCelsius,
        baseElevationMeters = baseElev,
        targetElevationMeters = midElev,
        lapseRatePer100m = input.weatherCondition.lapseRatePer100m,
        nightCoolingCelsius = input.timeOfDay.nightCoolingCelsius * 0.75
    )

    val profile = listOf(
        ElevationTempPoint(
            label = "Basecamp",
            elevationMeters = baseElev,
            airTempCelsius = baseAirAdjusted,
            windChillCelsius = calculateWindChillCelsius(baseAirAdjusted, windKmh * 0.35)
        ),
        ElevationTempPoint(
            label = "Pos Camp Tengah",
            elevationMeters = midElev,
            airTempCelsius = midAir,
            windChillCelsius = calculateWindChillCelsius(midAir, windKmh * 0.65)
        ),
        ElevationTempPoint(
            label = "Puncak / Target",
            elevationMeters = summitElev,
            airTempCelsius = summitAir,
            windChillCelsius = windChill
        )
    )

    return ThermalSafetyResult(
        elevationGainMeters = gain,
        summitAirTempCelsius = summitAir,
        windChillCelsius = windChill,
        riskLevel = riskLevel,
        recommendedSleepingBagComfortCelsius = sleepingBagComfort,
        layeringChecklist = buildLayeringChecklist(riskLevel, input.weatherCondition),
        elevationProfile = profile
    )
}

fun estimateAirTempAtElevation(
    baseTempCelsius: Double,
    baseElevationMeters: Int,
    targetElevationMeters: Int,
    lapseRatePer100m: Double,
    nightCoolingCelsius: Double
): Double {
    val deltaMeters = (targetElevationMeters - baseElevationMeters).coerceAtLeast(0)
    return baseTempCelsius - (deltaMeters / 100.0) * lapseRatePer100m - nightCoolingCelsius
}

/**
 * Standard NWS / Environment Canada Wind Chill formula valid for T <= 10°C and V > 4.8 km/h.
 */
fun calculateWindChillCelsius(tempCelsius: Double, windSpeedKmh: Double): Double {
    if (tempCelsius > 10.0 || windSpeedKmh <= 4.8) return tempCelsius
    val vPow = windSpeedKmh.pow(0.16)
    return 13.12 + 0.6215 * tempCelsius - 11.37 * vPow + 0.3965 * tempCelsius * vPow
}

private fun buildLayeringChecklist(
    risk: HypothermiaRiskLevel,
    weather: ThermalWeatherCondition
): List<String> = buildList {
    add("Base Layer: Kaos cepat kering (polyester/merino wool), hindari katun murni.")
    if (risk.ordinal >= HypothermiaRiskLevel.MODERATE.ordinal) {
        add("Mid Layer: Jaket fleece atau polar penahan panas tubuh.")
    }
    if (risk.ordinal >= HypothermiaRiskLevel.HIGH.ordinal) {
        add("Insulasi Ekstra: Jaket bulu angsa / synthetic down untuk istirahat & summit.")
        add("Aksesori Termal: Kupluk (beanie), buff, sarung tangan insulated, & kaus kaki wol kering.")
    }
    if (weather == ThermalWeatherCondition.RAINY) {
        add("Outer Waterproof: Jas hujan / jaket hardshell kedap air + drybag untuk pakaian tidur.")
    } else {
        add("Outer Shell: Jaket windproof untuk memutus efek wind chill di punggungan terbuka.")
    }
    if (risk == HypothermiaRiskLevel.CRITICAL) {
        add("Perlengkapan Darurat: Emergency blanket (thermal foil), heat pack, & termos air hangat.")
    }
}

fun formatThermalSafetyShareText(
    input: ThermalSafetyInput,
    result: ThermalSafetyResult
): String = buildString {
    val idLocale = Locale.forLanguageTag("id-ID")
    appendLine("Analisis Suhu Puncak & Hipotermia — ${input.mountainName}")
    appendLine("Elevasi: ${input.basecampElevationMeters} → ${input.summitElevationMeters} mdpl (${input.timeOfDay.label})")
    appendLine("---------------------------------")
    appendLine("• Suhu Udara Puncak: ${String.format(idLocale, "%.1f", result.summitAirTempCelsius)}°C")
    appendLine("• Suhu Terasa (Wind Chill): ${String.format(idLocale, "%.1f", result.windChillCelsius)}°C (angin ${input.summitWindSpeedKmh.toInt()} km/jam)")
    appendLine("• Status Risiko: ${result.riskLevel.label}")
    appendLine("• Rekomendasi Sleeping Bag: Comfort Rating ≤ ${result.recommendedSleepingBagComfortCelsius}°C")
    append("_Dihitung otomatis via GoSummit_")
}
