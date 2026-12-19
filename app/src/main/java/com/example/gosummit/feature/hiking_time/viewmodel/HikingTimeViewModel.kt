package com.example.gosummit.feature.hiking_time.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.example.gosummit.domain.model.HikerPaceProfile
import com.example.gosummit.domain.model.HikingTimeInput
import com.example.gosummit.domain.model.HikingTimeMethod
import com.example.gosummit.domain.model.HikingTimeResult
import com.example.gosummit.domain.model.INDONESIAN_TRAIL_PRESETS
import com.example.gosummit.domain.model.PackLoadCategory
import com.example.gosummit.domain.model.SchedulePlanMode
import com.example.gosummit.domain.model.TrailPreset
import com.example.gosummit.domain.model.TrailSurfaceCondition
import com.example.gosummit.domain.model.calculateHikingTime
import com.example.gosummit.domain.model.normalizeMinutesOfDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class HikingTimeUiState(
    val presets: List<TrailPreset> = INDONESIAN_TRAIL_PRESETS,
    val selectedPresetId: String = INDONESIAN_TRAIL_PRESETS.first().id,
    val trailName: String = "${INDONESIAN_TRAIL_PRESETS.first().name} (${INDONESIAN_TRAIL_PRESETS.first().trailSubtitle})",
    val oneWayDistanceKm: Float = INDONESIAN_TRAIL_PRESETS.first().oneWayDistanceKm.toFloat(),
    val elevationGainMeters: Int = INDONESIAN_TRAIL_PRESETS.first().elevationGainMeters,
    val method: HikingTimeMethod = HikingTimeMethod.NAISMITH,
    val pace: HikerPaceProfile = HikerPaceProfile.NORMAL,
    val packLoad: PackLoadCategory = PackLoadCategory.MEDIUM,
    val terrain: TrailSurfaceCondition = TrailSurfaceCondition.GOOD,
    val restMinutesPerHour: Int = 10,
    val summitBreakMinutes: Int = 45,
    val scheduleMode: SchedulePlanMode = SchedulePlanMode.FROM_DEPARTURE,
    val anchorTimeMinutesOfDay: Int = 7 * 60
) {
    val input: HikingTimeInput
        get() = HikingTimeInput(
            trailName = trailName,
            oneWayDistanceKm = oneWayDistanceKm.toDouble(),
            elevationGainMeters = elevationGainMeters,
            method = method,
            pace = pace,
            packLoad = packLoad,
            terrain = terrain,
            restMinutesPerHour = restMinutesPerHour,
            summitBreakMinutes = summitBreakMinutes,
            scheduleMode = scheduleMode,
            anchorTimeMinutesOfDay = anchorTimeMinutesOfDay
        )

    val result: HikingTimeResult
        get() = calculateHikingTime(input)
}

class HikingTimeViewModel : ViewModel() {
    private val _state = MutableStateFlow(HikingTimeUiState())
    val state: StateFlow<HikingTimeUiState> = _state.asStateFlow()

    fun selectPreset(preset: TrailPreset) {
        _state.update {
            it.copy(
                selectedPresetId = preset.id,
                trailName = "${preset.name} (${preset.trailSubtitle})",
                oneWayDistanceKm = preset.oneWayDistanceKm.toFloat(),
                elevationGainMeters = preset.elevationGainMeters
            )
        }
    }

    fun setDistanceKm(km: Float) {
        _state.update { it.copy(oneWayDistanceKm = km.coerceIn(0.5f, 35f)) }
    }

    fun setElevationGain(meters: Int) {
        _state.update { it.copy(elevationGainMeters = meters.coerceIn(100, 3200)) }
    }

    fun selectMethod(method: HikingTimeMethod) = _state.update { it.copy(method = method) }
    fun selectPace(pace: HikerPaceProfile) = _state.update { it.copy(pace = pace) }
    fun selectPackLoad(load: PackLoadCategory) = _state.update { it.copy(packLoad = load) }
    fun selectTerrain(terrain: TrailSurfaceCondition) = _state.update { it.copy(terrain = terrain) }
    fun selectRestMinutesPerHour(minutes: Int) = _state.update { it.copy(restMinutesPerHour = minutes.coerceIn(0, 30)) }
    fun selectSummitBreakMinutes(minutes: Int) = _state.update { it.copy(summitBreakMinutes = minutes.coerceIn(0, 120)) }

    fun selectScheduleMode(mode: SchedulePlanMode) {
        _state.update { current ->
            val suggestedAnchor = when (mode) {
                SchedulePlanMode.FROM_DEPARTURE -> 7 * 60 // 07:00
                SchedulePlanMode.FOR_SUNRISE_TARGET -> 5 * 60 + 30 // 05:30 Sunrise
            }
            current.copy(scheduleMode = mode, anchorTimeMinutesOfDay = suggestedAnchor)
        }
    }

    fun adjustAnchorMinutes(deltaMinutes: Int) {
        _state.update { current ->
            current.copy(anchorTimeMinutesOfDay = normalizeMinutesOfDay(current.anchorTimeMinutesOfDay + deltaMinutes))
        }
    }

    fun setAnchorTime(hour: Int, minute: Int) {
        _state.update { it.copy(anchorTimeMinutesOfDay = normalizeMinutesOfDay(hour * 60 + minute)) }
    }
}
