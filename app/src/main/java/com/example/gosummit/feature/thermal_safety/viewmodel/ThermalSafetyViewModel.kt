package com.example.gosummit.feature.thermal_safety.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.data.repository.WeatherRepository
import com.example.gosummit.domain.model.KNOWN_INDONESIAN_MOUNTAIN_COORDS
import com.example.gosummit.domain.model.SummitTimeOfDay
import com.example.gosummit.domain.model.ThermalSafetyInput
import com.example.gosummit.domain.model.ThermalSafetyResult
import com.example.gosummit.domain.model.ThermalWeatherCondition
import com.example.gosummit.domain.model.WeatherLocation
import com.example.gosummit.domain.model.calculateThermalSafety
import com.example.gosummit.domain.model.resolveMountainCoordinates
import com.example.gosummit.domain.model.validCoordinates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Immutable
data class ThermalMountainPreset(
    val id: String,
    val name: String,
    val basecampElevationMeters: Int,
    val summitElevationMeters: Int,
    val latitude: Double? = null,
    val longitude: Double? = null
)

private val FALLBACK_THERMAL_MOUNTAINS: List<ThermalMountainPreset> =
    KNOWN_INDONESIAN_MOUNTAIN_COORDS.take(12).map { ref ->
        val defaultBasecamp = (ref.elevationMeters - 1600).coerceIn(800, 2100)
        ThermalMountainPreset(
            id = ref.keyword,
            name = ref.displayName,
            basecampElevationMeters = defaultBasecamp,
            summitElevationMeters = ref.elevationMeters,
            latitude = ref.latitude,
            longitude = ref.longitude
        )
    }

@Immutable
data class ThermalSafetyUiState(
    val mountainPresets: List<ThermalMountainPreset> = FALLBACK_THERMAL_MOUNTAINS,
    val selectedMountainId: String = "rinjani",
    val mountainName: String = "Gunung Rinjani",
    val basecampElevationMeters: Int = 1150,
    val summitElevationMeters: Int = 3726,
    val basecampTempCelsius: Float = 22f,
    val summitWindSpeedKmh: Float = 22f,
    val weatherCondition: ThermalWeatherCondition = ThermalWeatherCondition.CLEAR,
    val timeOfDay: SummitTimeOfDay = SummitTimeOfDay.NIGHT_SUMMIT,
    val fetchingWeather: Boolean = false,
    val weatherSyncMessage: String? = null
) {
    val selectedPreset: ThermalMountainPreset?
        get() = mountainPresets.firstOrNull { it.id == selectedMountainId }

    val canAutoFillWeather: Boolean
        get() = selectedPreset?.let { validCoordinates(it.latitude, it.longitude) } == true

    val input: ThermalSafetyInput
        get() = ThermalSafetyInput(
            mountainName = mountainName,
            basecampElevationMeters = basecampElevationMeters,
            summitElevationMeters = summitElevationMeters,
            basecampTempCelsius = basecampTempCelsius.toDouble(),
            summitWindSpeedKmh = summitWindSpeedKmh.toDouble(),
            weatherCondition = weatherCondition,
            timeOfDay = timeOfDay
        )

    val result: ThermalSafetyResult
        get() = calculateThermalSafety(input)
}

class ThermalSafetyViewModel(application: Application) : AndroidViewModel(application) {
    private val weatherRepository = WeatherRepository(application)
    private val mountainRepository by lazy { MountainRepository() }

    private val _state = MutableStateFlow(ThermalSafetyUiState())
    val state = _state.asStateFlow()

    init {
        observeCatalogMountains()
    }

    private fun observeCatalogMountains() {
        viewModelScope.launch {
            runCatching {
                mountainRepository.getHomeMountains()
                    .catch { }
                    .collect { res ->
                        if (res is Resource.Success && res.data.isNotEmpty()) {
                            val mapped = res.data
                                .filter { !it.isDeleted && it.name.isNotBlank() }
                                .map { m ->
                                    val summit = m.elevationMeters.takeIf { it > 0 } ?: 2800
                                    val base = m.basecampElevation?.roundToInt()?.takeIf { it in 200 until summit }
                                        ?: (summit - 1400).coerceIn(800, 2100)
                                    val coords = resolveMountainCoordinates(m)
                                    val displayName = if (m.name.startsWith("Gunung", ignoreCase = true)) {
                                        m.name.trim()
                                    } else {
                                        "Gunung ${m.name.trim()}"
                                    }
                                    ThermalMountainPreset(
                                        id = m.id,
                                        name = displayName,
                                        basecampElevationMeters = base,
                                        summitElevationMeters = summit,
                                        latitude = coords?.first,
                                        longitude = coords?.second
                                    )
                                }
                            if (mapped.isNotEmpty()) {
                                _state.update { current ->
                                    val match = mapped.firstOrNull { it.id == current.selectedMountainId } ?: mapped.first()
                                    current.copy(
                                        mountainPresets = mapped,
                                        selectedMountainId = match.id,
                                        mountainName = match.name,
                                        basecampElevationMeters = match.basecampElevationMeters,
                                        summitElevationMeters = match.summitElevationMeters
                                    )
                                }
                            }
                        }
                    }
            }
        }
    }

    fun selectMountain(preset: ThermalMountainPreset) {
        _state.update {
            it.copy(
                selectedMountainId = preset.id,
                mountainName = preset.name,
                basecampElevationMeters = preset.basecampElevationMeters,
                summitElevationMeters = preset.summitElevationMeters,
                weatherSyncMessage = null
            )
        }
    }

    fun setBasecampElevation(meters: Int) {
        _state.update { current ->
            val clampedBase = meters.coerceIn(0, 4500)
            val adjustedSummit = current.summitElevationMeters.coerceAtLeast(clampedBase + 100)
            current.copy(
                basecampElevationMeters = clampedBase,
                summitElevationMeters = adjustedSummit,
                weatherSyncMessage = null
            )
        }
    }

    fun setSummitElevation(meters: Int) {
        _state.update { current ->
            val clampedSummit = meters.coerceIn(current.basecampElevationMeters + 100, 5000)
            current.copy(
                summitElevationMeters = clampedSummit,
                weatherSyncMessage = null
            )
        }
    }

    fun setBasecampTemp(celsius: Float) {
        _state.update { it.copy(basecampTempCelsius = celsius.coerceIn(5f, 35f), weatherSyncMessage = null) }
    }

    fun setSummitWindSpeed(kmh: Float) {
        _state.update { it.copy(summitWindSpeedKmh = kmh.coerceIn(0f, 80f), weatherSyncMessage = null) }
    }

    fun selectWeatherCondition(condition: ThermalWeatherCondition) {
        _state.update { it.copy(weatherCondition = condition) }
    }

    fun selectTimeOfDay(timeOfDay: SummitTimeOfDay) {
        _state.update { it.copy(timeOfDay = timeOfDay) }
    }

    fun autoFillFromLiveWeather() {
        val preset = _state.value.selectedPreset ?: return
        val lat = preset.latitude ?: return
        val lon = preset.longitude ?: return
        if (_state.value.fetchingWeather) return

        _state.update { it.copy(fetchingWeather = true, weatherSyncMessage = null) }
        viewModelScope.launch {
            try {
                val location = WeatherLocation(
                    name = preset.name,
                    region = "Indonesia",
                    latitude = lat,
                    longitude = lon,
                    elevation = preset.basecampElevationMeters.toDouble()
                )
                val forecast = weatherRepository.forecast(location)
                val temp = forecast.current["temperature_2m"]?.toFloat()?.coerceIn(5f, 35f)
                val wind = forecast.current["wind_speed_10m"]?.toFloat()?.coerceIn(0f, 80f)
                val code = forecast.current.code
                val inferredWeather = when {
                    code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) ->
                        ThermalWeatherCondition.RAINY
                    code == 45 || code == 48 || code == 3 ->
                        ThermalWeatherCondition.FOGGY
                    else ->
                        ThermalWeatherCondition.CLEAR
                }
                _state.update { current ->
                    current.copy(
                        basecampTempCelsius = temp ?: current.basecampTempCelsius,
                        summitWindSpeedKmh = wind?.let { (it * 1.4f).coerceIn(0f, 80f) } ?: current.summitWindSpeedKmh,
                        weatherCondition = inferredWeather,
                        fetchingWeather = false,
                        weatherSyncMessage = "Data suhu & angin diisi dari prakiraan Open-Meteo terkini."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.update {
                    it.copy(
                        fetchingWeather = false,
                        weatherSyncMessage = "Gagal menarik cuaca online. Gunakan slider manual (100% offline)."
                    )
                }
            }
        }
    }
}
