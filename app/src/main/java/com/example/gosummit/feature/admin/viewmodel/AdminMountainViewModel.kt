package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.MountainDeleteImpact
import com.example.gosummit.domain.model.Schedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AdminMountainUiState(
    val mountains: List<Mountain> = emptyList(),
    val filteredMountains: List<Mountain> = emptyList(),
    val schedules: List<Schedule> = emptyList(),
    val searchQuery: String = "",
    val selectedProvince: String = "Semua",
    val selectedStatus: String = "Semua", // "Semua", "active", "inactive"
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val isInspectingDelete: Boolean = false,
    val isSelectionMode: Boolean = false,
    val selectedMountainIds: Set<String> = emptySet(),
    val mountainToDelete: Mountain? = null,
    val mountainsPendingDelete: List<Mountain>? = null,
    val mountainDeleteImpact: MountainDeleteImpact? = null,
    val blockedMountainNames: List<String> = emptyList(),
    val totalAffectedSchedules: Int = 0,
    val totalActiveBookingsBlocking: Int = 0,
    val totalPreservedHistoryBookings: Int = 0,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val isDeleteBlocked: Boolean get() = totalActiveBookingsBlocking > 0 || blockedMountainNames.isNotEmpty()
    val totalCount: Int get() = mountains.size
    val activeCount: Int get() = mountains.count { it.status == "active" }
    val inactiveCount: Int get() = mountains.count { it.status != "active" }

    fun getActiveScheduleCount(mountain: Mountain): Int {
        return schedules.count { s ->
            (s.mountainId.equals(mountain.id, ignoreCase = true) ||
             (mountain.slug.isNotBlank() && s.mountainId.equals(mountain.slug, ignoreCase = true)) ||
             (s.mountainId.isNotBlank() && mountain.name.contains(s.mountainId, ignoreCase = true))) &&
            s.status == "open"
        }
    }

    fun getStartingPrice(mountain: Mountain): Double? {
        val matching = schedules.filter { s ->
            (s.mountainId.equals(mountain.id, ignoreCase = true) ||
             (mountain.slug.isNotBlank() && s.mountainId.equals(mountain.slug, ignoreCase = true)) ||
             (s.mountainId.isNotBlank() && mountain.name.contains(s.mountainId, ignoreCase = true))) &&
            s.price > 0
        }
        return matching.minOfOrNull { it.price }
    }
}

class AdminMountainViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminMountainUiState())
    val uiState: StateFlow<AdminMountainUiState> = _uiState.asStateFlow()

    init {
        loadMountains()
    }

    fun loadMountains() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            launch {
                adminRepository.getAllMountains().collect { resource ->
                    when (resource) {
                        is Resource.Loading -> Unit
                        is Resource.Success -> {
                            val list = resource.data
                            val activeIds = list.map { it.id }.toSet()
                            _uiState.update { state ->
                                state.copy(
                                    mountains = list,
                                    filteredMountains = applyFilters(list, state.searchQuery, state.selectedProvince, state.selectedStatus),
                                    selectedMountainIds = state.selectedMountainIds.intersect(activeIds),
                                    isLoading = false
                                )
                            }
                        }
                        is Resource.Error -> _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                        else -> Unit
                    }
                }
            }
            launch {
                adminRepository.getAllSchedules().collect { resource ->
                    if (resource is Resource.Success) {
                        _uiState.update { it.copy(schedules = resource.data) }
                    }
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredMountains = applyFilters(state.mountains, query, state.selectedProvince, state.selectedStatus)
            )
        }
    }

    fun onProvinceFilterChanged(province: String) {
        _uiState.update { state ->
            state.copy(
                selectedProvince = province,
                filteredMountains = applyFilters(state.mountains, state.searchQuery, province, state.selectedStatus)
            )
        }
    }

    fun onStatusFilterChanged(status: String) {
        _uiState.update { state ->
            state.copy(
                selectedStatus = status,
                filteredMountains = applyFilters(state.mountains, state.searchQuery, state.selectedProvince, status)
            )
        }
    }

    fun toggleSelectionMode() {
        _uiState.update { state ->
            val nextMode = !state.isSelectionMode
            state.copy(
                isSelectionMode = nextMode,
                selectedMountainIds = if (nextMode) state.selectedMountainIds else emptySet()
            )
        }
    }

    fun toggleMountainSelection(mountainId: String) {
        _uiState.update { state ->
            val nextIds = state.selectedMountainIds.toMutableSet()
            if (mountainId in nextIds) nextIds.remove(mountainId) else nextIds.add(mountainId)
            state.copy(selectedMountainIds = nextIds)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(isSelectionMode = false, selectedMountainIds = emptySet()) }
    }

    fun confirmDeleteMountain(mountain: Mountain) {
        inspectAndPromptMountainsDeletion(listOf(mountain))
    }

    fun confirmDeleteSelectedMountains() {
        val selectedIds = _uiState.value.selectedMountainIds
        val targets = _uiState.value.mountains.filter { it.id in selectedIds }
        if (targets.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Pilih minimal satu data gunung untuk dihapus.") }
            return
        }
        inspectAndPromptMountainsDeletion(targets)
    }

    private fun inspectAndPromptMountainsDeletion(targets: List<Mountain>) {
        _uiState.update {
            it.copy(
                mountainToDelete = if (targets.size == 1) targets.first() else null,
                mountainsPendingDelete = targets,
                mountainDeleteImpact = null,
                blockedMountainNames = emptyList(),
                totalAffectedSchedules = 0,
                totalActiveBookingsBlocking = 0,
                totalPreservedHistoryBookings = 0,
                isInspectingDelete = true
            )
        }

        viewModelScope.launch {
            var totalSchedules = 0
            var totalActive = 0
            var totalHistory = 0
            val blockedNames = mutableListOf<String>()
            var singleImpact: MountainDeleteImpact? = null

            for (m in targets) {
                when (val res = adminRepository.inspectMountainDeletion(m.id)) {
                    is Resource.Success -> {
                        val impact = res.data
                        if (targets.size == 1) singleImpact = impact
                        totalSchedules += impact.totalSchedulesCount
                        totalActive += impact.activeBookingsCount
                        totalHistory += impact.historicalBookingsCount
                        if (impact.isBlocked) {
                            blockedNames.add(impact.mountainName.ifBlank { m.name })
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isInspectingDelete = false, errorMessage = res.message)
                        }
                        return@launch
                    }
                    else -> Unit
                }
            }

            _uiState.update {
                it.copy(
                    mountainDeleteImpact = singleImpact,
                    blockedMountainNames = blockedNames,
                    totalAffectedSchedules = totalSchedules,
                    totalActiveBookingsBlocking = totalActive,
                    totalPreservedHistoryBookings = totalHistory,
                    isInspectingDelete = false
                )
            }
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update {
            it.copy(
                mountainToDelete = null,
                mountainsPendingDelete = null,
                mountainDeleteImpact = null,
                blockedMountainNames = emptyList(),
                totalAffectedSchedules = 0,
                totalActiveBookingsBlocking = 0,
                totalPreservedHistoryBookings = 0,
                isInspectingDelete = false
            )
        }
    }

    fun executeDeleteMountain(reason: String = "Dihapus oleh administrator") {
        val targets = _uiState.value.mountainsPendingDelete
            ?: _uiState.value.mountainToDelete?.let { listOf(it) }
            ?: return
        viewModelScope.launch {
            if (targets.size == 1) {
                val mountain = targets.first()
                adminRepository.deleteMountain(mountain.id, reason).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _uiState.update { it.copy(isDeleting = true) }
                        is Resource.Success -> {
                            _uiState.update {
                                it.copy(
                                    isDeleting = false,
                                    mountainToDelete = null,
                                    mountainsPendingDelete = null,
                                    mountainDeleteImpact = null,
                                    blockedMountainNames = emptyList(),
                                    isSelectionMode = false,
                                    selectedMountainIds = emptySet(),
                                    successMessage = "Gunung ${mountain.name} berhasil dihapus."
                                )
                            }
                        }
                        is Resource.Error -> {
                            _uiState.update {
                                it.copy(
                                    isDeleting = false,
                                    errorMessage = resource.message
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            } else {
                adminRepository.deleteMountainsSelective(targets, reason).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _uiState.update { it.copy(isDeleting = true) }
                        is Resource.Success -> {
                            _uiState.update {
                                it.copy(
                                    isDeleting = false,
                                    mountainToDelete = null,
                                    mountainsPendingDelete = null,
                                    mountainDeleteImpact = null,
                                    blockedMountainNames = emptyList(),
                                    isSelectionMode = false,
                                    selectedMountainIds = emptySet(),
                                    successMessage = "${resource.data} data gunung terpilih berhasil dihapus."
                                )
                            }
                        }
                        is Resource.Error -> {
                            _uiState.update {
                                it.copy(
                                    isDeleting = false,
                                    errorMessage = resource.message
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    fun toggleMountainStatus(mountain: Mountain) {
        val updated = mountain.copy(
            status = if (mountain.status == "active") "inactive" else "active"
        )
        viewModelScope.launch {
            adminRepository.saveMountain(updated).collect { resource ->
                if (resource is Resource.Success) {
                    _uiState.update {
                        it.copy(successMessage = "Status jalur ${mountain.name} diperbarui.")
                    }
                } else if (resource is Resource.Error) {
                    _uiState.update {
                        it.copy(errorMessage = resource.message)
                    }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun applyFilters(
        list: List<Mountain>,
        searchQuery: String,
        province: String,
        status: String
    ): List<Mountain> {
        var result = list
        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim().lowercase()
            result = result.filter {
                it.name.lowercase().contains(q) ||
                it.location.lowercase().contains(q) ||
                it.province.lowercase().contains(q)
            }
        }
        if (province != "Semua") {
            result = result.filter { it.province.equals(province, ignoreCase = true) }
        }
        if (status != "Semua") {
            result = result.filter { it.status.equals(status, ignoreCase = true) }
        }
        return result
    }
}
