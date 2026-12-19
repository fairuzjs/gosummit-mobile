package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.OperationalScope
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.ScheduleDeleteImpact
import com.example.gosummit.domain.model.adminToday
import com.example.gosummit.domain.model.isInWeekend
import com.example.gosummit.domain.model.parseAdminScheduleDate
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ScheduleDateFilter(val label: String) {
    ALL("Semua Tanggal"),
    TODAY("Hari Ini"),
    NEXT_7_DAYS("7 Hari"),
    WEEKEND("Akhir Pekan"),
    SPECIFIC_DATE("Pilih Tanggal")
}

@Immutable
data class AdminScheduleUiState(
    val schedules: List<Schedule> = emptyList(),
    val filteredSchedules: List<Schedule> = emptyList(),
    val mountains: List<Mountain> = emptyList(),
    val operationalScope: OperationalScope = OperationalScope.GlobalAdmin,
    val selectedMountainId: String = "Semua",
    val selectedStatus: String = "Semua",
    val selectedDateFilter: ScheduleDateFilter = ScheduleDateFilter.ALL,
    val selectedSpecificDate: LocalDate? = null,
    val searchQuery: String = "",
    val weekendStart: LocalDate? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val isInspectingDelete: Boolean = false,
    val isSelectionMode: Boolean = false,
    val selectedScheduleIds: Set<String> = emptySet(),
    val scheduleToDelete: Schedule? = null,
    val schedulesPendingDelete: List<Schedule>? = null,
    val scheduleDeleteImpact: ScheduleDeleteImpact? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalCount: Int get() = schedules.size
    val openCount: Int get() = schedules.count { it.status == "open" }
    val fullCount: Int get() = schedules.count { it.status == "full" }
    val closedCount: Int get() = schedules.count { it.status == "closed" }
    val canDeleteSchedules: Boolean get() = operationalScope.isGlobalAdmin
}

class AdminScheduleViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminScheduleUiState())
    val uiState: StateFlow<AdminScheduleUiState> = _uiState.asStateFlow()

    private var mountainJob: Job? = null
    private var scheduleJob: Job? = null
    private var activeMountainIds: Set<String> = emptySet()

    init {
        loadData()
    }

    fun setInitialFilters(mountainId: String?, weekend: String?) {
        val start = weekend?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        _uiState.update { it.copy(selectedMountainId = mountainId ?: "Semua", weekendStart = start) }
        refreshFilters()
    }

    fun clearWeekend() {
        _uiState.update {
            it.copy(
                weekendStart = null,
                selectedDateFilter = if (it.selectedDateFilter == ScheduleDateFilter.WEEKEND) ScheduleDateFilter.ALL else it.selectedDateFilter
            )
        }
        refreshFilters()
    }

    fun onDateFilterChanged(filter: ScheduleDateFilter, specificDate: LocalDate? = _uiState.value.selectedSpecificDate) {
        _uiState.update { state ->
            val updatedSpecific = when (filter) {
                ScheduleDateFilter.SPECIFIC_DATE -> specificDate
                else -> if (filter == ScheduleDateFilter.ALL) null else state.selectedSpecificDate
            }
            val updatedWeekend = if (filter != ScheduleDateFilter.ALL && filter != ScheduleDateFilter.WEEKEND) null else state.weekendStart
            state.copy(
                selectedDateFilter = filter,
                selectedSpecificDate = updatedSpecific,
                weekendStart = updatedWeekend
            )
        }
        refreshFilters()
    }

    fun clearDateFilter() {
        _uiState.update {
            it.copy(
                selectedDateFilter = ScheduleDateFilter.ALL,
                selectedSpecificDate = null,
                weekendStart = null
            )
        }
        refreshFilters()
    }

    private fun refreshFilters() {
        _uiState.update {
            it.copy(
                filteredSchedules = applyFilters(
                    list = it.schedules,
                    mountainId = it.selectedMountainId,
                    status = it.selectedStatus,
                    query = it.searchQuery,
                    dateFilter = it.selectedDateFilter,
                    specificDate = it.selectedSpecificDate,
                    weekendStart = it.weekendStart
                )
            )
        }
    }

    fun loadData(initialMountainId: String? = null) {
        if (!initialMountainId.isNullOrBlank()) {
            _uiState.update { it.copy(selectedMountainId = initialMountainId) }
        }

        mountainJob?.cancel()
        scheduleJob?.cancel()
        mountainJob = viewModelScope.launch {
            val scope = adminRepository.getCurrentOperationalScope() ?: OperationalScope.GlobalAdmin
            _uiState.update { it.copy(operationalScope = scope) }
            adminRepository.getAllMountains().collect { resource ->
                if (resource is Resource.Success) {
                    val scopedMountains = resource.data.filter { scope.allowsMountain(it.id) }
                    activeMountainIds = scopedMountains.filter { it.status == "active" }.map { it.id }.toSet()
                    _uiState.update { state ->
                        val nextSelectedMountain = if (
                            state.selectedMountainId != "Semua" &&
                            !scope.allowsMountain(state.selectedMountainId)
                        ) "Semua" else state.selectedMountainId
                        state.copy(
                            mountains = scopedMountains,
                            selectedMountainId = nextSelectedMountain,
                            filteredSchedules = applyFilters(
                                list = state.schedules,
                                mountainId = nextSelectedMountain,
                                status = state.selectedStatus,
                                query = state.searchQuery,
                                dateFilter = state.selectedDateFilter,
                                specificDate = state.selectedSpecificDate,
                                weekendStart = state.weekendStart
                            )
                        )
                    }
                }
            }
        }

        scheduleJob = viewModelScope.launch {
            val scope = adminRepository.getCurrentOperationalScope() ?: OperationalScope.GlobalAdmin
            _uiState.update { it.copy(operationalScope = scope) }
            adminRepository.getAllSchedules().collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> {
                        val list = resource.data.filter { !it.isPast() && scope.allowsMountain(it.mountainId) }
                        val activeIds = list.map { it.id }.toSet()
                        _uiState.update { state ->
                            state.copy(
                                schedules = list,
                                filteredSchedules = applyFilters(
                                    list = list,
                                    mountainId = state.selectedMountainId,
                                    status = state.selectedStatus,
                                    query = state.searchQuery,
                                    dateFilter = state.selectedDateFilter,
                                    specificDate = state.selectedSpecificDate,
                                    weekendStart = state.weekendStart
                                ),
                                selectedScheduleIds = state.selectedScheduleIds.intersect(activeIds),
                                isLoading = false
                            )
                        }
                    }
                    is Resource.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = resource.message)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredSchedules = applyFilters(
                    list = state.schedules,
                    mountainId = state.selectedMountainId,
                    status = state.selectedStatus,
                    query = query,
                    dateFilter = state.selectedDateFilter,
                    specificDate = state.selectedSpecificDate,
                    weekendStart = state.weekendStart
                )
            )
        }
    }

    fun onMountainFilterChanged(mountainId: String) {
        _uiState.update { state ->
            state.copy(
                selectedMountainId = mountainId,
                filteredSchedules = applyFilters(
                    list = state.schedules,
                    mountainId = mountainId,
                    status = state.selectedStatus,
                    query = state.searchQuery,
                    dateFilter = state.selectedDateFilter,
                    specificDate = state.selectedSpecificDate,
                    weekendStart = state.weekendStart
                )
            )
        }
    }

    fun onStatusFilterChanged(status: String) {
        _uiState.update { state ->
            state.copy(
                selectedStatus = status,
                filteredSchedules = applyFilters(
                    list = state.schedules,
                    mountainId = state.selectedMountainId,
                    status = status,
                    query = state.searchQuery,
                    dateFilter = state.selectedDateFilter,
                    specificDate = state.selectedSpecificDate,
                    weekendStart = state.weekendStart
                )
            )
        }
    }

    fun toggleSelectionMode() {
        _uiState.update { state ->
            val nextMode = !state.isSelectionMode
            state.copy(
                isSelectionMode = nextMode,
                selectedScheduleIds = if (nextMode) state.selectedScheduleIds else emptySet()
            )
        }
    }

    fun toggleScheduleSelection(scheduleId: String) {
        _uiState.update { state ->
            val nextIds = state.selectedScheduleIds.toMutableSet()
            if (scheduleId in nextIds) nextIds.remove(scheduleId) else nextIds.add(scheduleId)
            state.copy(selectedScheduleIds = nextIds)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(isSelectionMode = false, selectedScheduleIds = emptySet()) }
    }

    fun confirmDeleteSchedule(schedule: Schedule) {
        inspectAndPromptSchedulesDeletion(listOf(schedule))
    }

    fun confirmDeleteSelectedSchedules() {
        val selectedIds = _uiState.value.selectedScheduleIds
        val targets = _uiState.value.schedules.filter { it.id in selectedIds }
        if (targets.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Pilih minimal satu jadwal/kuota untuk dihapus.") }
            return
        }
        inspectAndPromptSchedulesDeletion(targets)
    }

    private fun inspectAndPromptSchedulesDeletion(targets: List<Schedule>) {
        _uiState.update {
            it.copy(
                scheduleToDelete = if (targets.size == 1) targets.first() else null,
                schedulesPendingDelete = targets,
                scheduleDeleteImpact = null,
                isInspectingDelete = true
            )
        }
        viewModelScope.launch {
            when (val res = adminRepository.inspectSchedulesDeletion(targets)) {
                is Resource.Success -> _uiState.update {
                    it.copy(scheduleDeleteImpact = res.data, isInspectingDelete = false)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isInspectingDelete = false, errorMessage = res.message)
                }
                else -> Unit
            }
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update {
            it.copy(
                scheduleToDelete = null,
                schedulesPendingDelete = null,
                scheduleDeleteImpact = null,
                isInspectingDelete = false
            )
        }
    }

    fun executeDeleteSchedule(reason: String = "Dihapus oleh administrator") {
        val targets = _uiState.value.schedulesPendingDelete
            ?: _uiState.value.scheduleToDelete?.let { listOf(it) }
            ?: return
        viewModelScope.launch {
            adminRepository.deleteSchedulesSelective(targets, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isDeleting = true) }
                    is Resource.Success -> {
                        val deletedCount = resource.data
                        val msg = if (targets.size == 1) {
                            "Jadwal pendakian berhasil dihapus."
                        } else {
                            "$deletedCount kuota jadwal terpilih berhasil dihapus."
                        }
                        _uiState.update {
                            it.copy(
                                isDeleting = false,
                                scheduleToDelete = null,
                                schedulesPendingDelete = null,
                                scheduleDeleteImpact = null,
                                isSelectionMode = false,
                                selectedScheduleIds = emptySet(),
                                successMessage = msg
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isDeleting = false, errorMessage = resource.message)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    private fun scheduleMatchesDate(s: Schedule, targetDate: LocalDate): Boolean {
        val start = parseAdminScheduleDate(s.startDate)
        val end = parseAdminScheduleDate(s.endDate) ?: start
        if (start != null) {
            return !targetDate.isBefore(start) && !targetDate.isAfter(end ?: start)
        }
        return s.startDate.contains(targetDate.toString())
    }

    private fun scheduleOverlapsRange(s: Schedule, rangeStart: LocalDate, rangeEnd: LocalDate): Boolean {
        val start = parseAdminScheduleDate(s.startDate) ?: return false
        val end = parseAdminScheduleDate(s.endDate) ?: start
        return !end.isBefore(rangeStart) && !start.isAfter(rangeEnd)
    }

    private fun applyFilters(
        list: List<Schedule>,
        mountainId: String,
        status: String,
        query: String = _uiState.value.searchQuery,
        dateFilter: ScheduleDateFilter = _uiState.value.selectedDateFilter,
        specificDate: LocalDate? = _uiState.value.selectedSpecificDate,
        weekendStart: LocalDate? = _uiState.value.weekendStart
    ): List<Schedule> {
        var result = list.filter { !it.isPast() }
        weekendStart?.let { start ->
            result = result.filter {
                it.isInWeekend(start) &&
                it.mountainId in activeMountainIds &&
                (it.status == "open" || it.status == "full")
            }
        }
        val today = adminToday()
        when (dateFilter) {
            ScheduleDateFilter.TODAY -> {
                result = result.filter { scheduleMatchesDate(it, today) }
            }
            ScheduleDateFilter.NEXT_7_DAYS -> {
                result = result.filter { scheduleOverlapsRange(it, today, today.plusDays(6)) }
            }
            ScheduleDateFilter.WEEKEND -> {
                val upcomingSaturday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
                result = result.filter { it.isInWeekend(upcomingSaturday) }
            }
            ScheduleDateFilter.SPECIFIC_DATE -> {
                specificDate?.let { d ->
                    result = result.filter { scheduleMatchesDate(it, d) }
                }
            }
            ScheduleDateFilter.ALL -> Unit
        }
        if (mountainId != "Semua") {
            result = result.filter { it.mountainId == mountainId }
        }
        if (status != "Semua") {
            result = result.filter { it.status.equals(status, ignoreCase = true) }
        }
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            val mountainMap = _uiState.value.mountains.associateBy({ it.id }, { it.name.lowercase() })
            result = result.filter { s ->
                val mName = mountainMap[s.mountainId] ?: ""
                mName.contains(q) ||
                s.startDate.lowercase().contains(q) ||
                s.endDate.lowercase().contains(q) ||
                s.bookingDeadline.lowercase().contains(q)
            }
        }
        return result
    }
}
