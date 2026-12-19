package com.example.gosummit.feature.hiking_cost.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.domain.model.GasCanisterType
import com.example.gosummit.domain.model.HikingLogisticsInput
import com.example.gosummit.domain.model.HikingLogisticsResult
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.TrailClimateCondition
import com.example.gosummit.domain.model.calculateHikingLogistics
import com.example.gosummit.feature.explore.ui.components.getMountainPrice
import com.example.gosummit.feature.home.ui.HikingCostCalculationResult
import com.example.gosummit.feature.home.ui.calculateHikingCost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class HikingMountainOption(
    val id: String,
    val name: String,
    val ticketPrice: Double,
    val elevationMeters: Int
)

private val FALLBACK_HIKING_MOUNTAINS = listOf(
    HikingMountainOption("merbabu", "Gunung Merbabu", 175_000.0, 3145),
    HikingMountainOption("rinjani", "Gunung Rinjani", 250_000.0, 3726),
    HikingMountainOption("semeru", "Gunung Semeru", 180_000.0, 3676),
    HikingMountainOption("prau", "Gunung Prau", 50_000.0, 2565),
    HikingMountainOption("gede", "Gunung Gede Pangrango", 60_000.0, 2958),
    HikingMountainOption("sindoro", "Gunung Sindoro", 75_000.0, 3153)
)

@Immutable
data class HikingCostUiState(
    val selectedTab: Int = 0, // 0: Estimasi Biaya, 1: Air, Kalori & Gas
    val isLoading: Boolean = true,
    val mountainOptions: List<HikingMountainOption> = FALLBACK_HIKING_MOUNTAINS,
    val selectedMountainId: String = "merbabu",
    val peopleCount: Int = 4,
    val daysCount: Int = 2,
    // Tab 0: Biaya
    val transportMode: Int = 1, // 0: Motor, 1: Mobil, 2: Elf
    val extraTransportText: String = "60000",
    val foodCostPerDayText: String = "50000",
    val rentTent: Boolean = false,
    val rentCooking: Boolean = false,
    val rentPorter: Boolean = false,
    val includeEstimatedGas: Boolean = true,
    // Tab 1: Air, Kalori & Gas
    val averageBodyWeightKg: Int = 65,
    val hikingHoursPerDay: Int = 6,
    val packWeightKg: Int = 10,
    val climate: TrailClimateCondition = TrailClimateCondition.NORMAL,
    val cookingSessionsPerDay: Int = 2,
    val gasCanisterType: GasCanisterType = GasCanisterType.HICOOK_230G
) {
    val currentMountain: HikingMountainOption?
        get() = mountainOptions.find { it.id == selectedMountainId } ?: mountainOptions.firstOrNull()

    val logisticsInput: HikingLogisticsInput
        get() = HikingLogisticsInput(
            mountainName = currentMountain?.name ?: "Gunung Tujuan",
            elevationMeters = currentMountain?.elevationMeters?.takeIf { it > 0 } ?: 2500,
            peopleCount = peopleCount,
            daysCount = daysCount,
            averageBodyWeightKg = averageBodyWeightKg.toDouble(),
            hikingHoursPerDay = hikingHoursPerDay.toDouble(),
            packWeightKg = packWeightKg.toDouble(),
            climate = climate,
            cookingSessionsPerDay = cookingSessionsPerDay,
            gasCanisterType = gasCanisterType
        )

    val logisticsResult: HikingLogisticsResult
        get() = calculateHikingLogistics(logisticsInput)

    val costResult: HikingCostCalculationResult
        get() {
            val ticketPrice = currentMountain?.ticketPrice ?: 100_000.0
            val transportBaseCost = when (transportMode) {
                0 -> 100_000.0
                1 -> 450_000.0
                else -> 1_200_000.0
            }
            val extraTransport = extraTransportText.toDoubleOrNull() ?: 0.0
            val foodPerDay = foodCostPerDayText.toDoubleOrNull() ?: 0.0

            val tentCost = if (rentTent) 80_000.0 else 0.0
            val cookingCost = (if (rentCooking) 30_000.0 else 0.0) +
                (if (includeEstimatedGas) logisticsResult.estimatedGasCostRupiah else 0.0)
            val porterCost = if (rentPorter) 350_000.0 else 0.0

            return calculateHikingCost(
                ticketPrice = ticketPrice,
                peopleCount = peopleCount,
                daysCount = daysCount,
                transportBaseCost = transportBaseCost,
                extraTransportCost = extraTransport,
                foodCostPerDay = foodPerDay,
                tentCost = tentCost,
                cookingCost = cookingCost,
                porterCost = porterCost
            )
        }
}

class HikingCostViewModel(
    private val mountainRepository: MountainRepository? = null
) : ViewModel() {

    private val repository by lazy { mountainRepository ?: MountainRepository() }

    private val _uiState = MutableStateFlow(HikingCostUiState())
    val uiState: StateFlow<HikingCostUiState> = _uiState.asStateFlow()

    private var allLoadedMountains: List<Mountain> = emptyList()
    private var allLoadedSchedules: List<Schedule> = emptyList()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            launch {
                runCatching {
                    repository.getMountains()
                        .catch { _uiState.update { it.copy(isLoading = false) } }
                        .collect { res ->
                            if (res is Resource.Success) {
                                allLoadedMountains = res.data
                                mergeMountainsAndSchedules()
                            } else if (res is Resource.Error) {
                                _uiState.update { it.copy(isLoading = false) }
                            }
                        }
                }
            }
            launch {
                runCatching {
                    repository.getAllSchedules()
                        .catch { }
                        .collect { res ->
                            if (res is Resource.Success) {
                                allLoadedSchedules = res.data
                                mergeMountainsAndSchedules()
                            }
                        }
                }
            }
        }
    }

    private fun mergeMountainsAndSchedules() {
        if (allLoadedMountains.isEmpty()) {
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        val options = allLoadedMountains.map { m ->
            val matchingSchedules = allLoadedSchedules.filter { s ->
                s.mountainId.equals(m.id, ignoreCase = true) ||
                    (s.mountainId.isNotBlank() && s.mountainId.equals(m.slug, ignoreCase = true)) ||
                    (s.mountainId.isNotBlank() && m.name.contains(s.mountainId, ignoreCase = true))
            }
            val minAdminPrice = matchingSchedules.map { it.price }.filter { it > 0 }.minOrNull()
            val effectivePrice = if (minAdminPrice != null && minAdminPrice > 0) {
                minAdminPrice
            } else {
                getMountainPrice(m).toDouble()
            }
            HikingMountainOption(
                id = m.id,
                name = m.name,
                ticketPrice = effectivePrice,
                elevationMeters = m.elevationMeters.takeIf { it > 0 } ?: 2500
            )
        }

        _uiState.update { state ->
            val validSelected = if (options.any { it.id == state.selectedMountainId }) {
                state.selectedMountainId
            } else {
                options.firstOrNull()?.id ?: ""
            }
            state.copy(
                isLoading = false,
                mountainOptions = options,
                selectedMountainId = validSelected
            )
        }
    }

    fun selectTab(tabIndex: Int) = _uiState.update { it.copy(selectedTab = tabIndex) }
    fun selectMountain(mountainId: String) = _uiState.update { it.copy(selectedMountainId = mountainId) }
    fun adjustPeople(delta: Int) = _uiState.update { it.copy(peopleCount = (it.peopleCount + delta).coerceIn(1, 20)) }
    fun adjustDays(delta: Int) = _uiState.update { it.copy(daysCount = (it.daysCount + delta).coerceIn(1, 7)) }
    fun selectTransportMode(mode: Int) = _uiState.update { it.copy(transportMode = mode) }
    fun onExtraTransportChange(value: String) = _uiState.update { it.copy(extraTransportText = value.filter(Char::isDigit)) }
    fun onFoodCostChange(value: String) = _uiState.update { it.copy(foodCostPerDayText = value.filter(Char::isDigit)) }
    fun toggleRentTent(checked: Boolean) = _uiState.update { it.copy(rentTent = checked) }
    fun toggleRentCooking(checked: Boolean) = _uiState.update { it.copy(rentCooking = checked) }
    fun toggleRentPorter(checked: Boolean) = _uiState.update { it.copy(rentPorter = checked) }
    fun toggleIncludeEstimatedGas(checked: Boolean) = _uiState.update { it.copy(includeEstimatedGas = checked) }

    // Tab 1: Logistics inputs
    fun adjustBodyWeight(delta: Int) = _uiState.update { it.copy(averageBodyWeightKg = (it.averageBodyWeightKg + delta).coerceIn(35, 130)) }
    fun adjustHikingHours(delta: Int) = _uiState.update { it.copy(hikingHoursPerDay = (it.hikingHoursPerDay + delta).coerceIn(1, 14)) }
    fun adjustPackWeight(delta: Int) = _uiState.update { it.copy(packWeightKg = (it.packWeightKg + delta).coerceIn(2, 25)) }
    fun selectClimate(climate: TrailClimateCondition) = _uiState.update { it.copy(climate = climate) }
    fun selectCookingSessions(sessions: Int) = _uiState.update { it.copy(cookingSessionsPerDay = sessions.coerceIn(1, 3)) }
    fun selectGasType(type: GasCanisterType) = _uiState.update { it.copy(gasCanisterType = type) }
}
