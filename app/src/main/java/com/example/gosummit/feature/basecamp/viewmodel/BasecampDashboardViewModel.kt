package com.example.gosummit.feature.basecamp.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.domain.model.AdminPeriod
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.OperationalScope
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.adminToday
import com.example.gosummit.domain.model.summarizeBookings
import com.example.gosummit.domain.model.summarizeWeekend
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

@Immutable
data class BasecampDashboardUiState(
    val selectedPeriod: AdminPeriod = AdminPeriod.TODAY,
    val today: LocalDate = adminToday(),
    val operationalScope: OperationalScope = OperationalScope.Basecamp(emptySet()),
    val managedMountains: List<Mountain> = emptyList(),
    val schedules: List<Schedule> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = true,
    val nowMs: Long = System.currentTimeMillis(),
    val errorMessage: String? = null
) {
    val overview get() = summarizeBookings(bookings, selectedPeriod, today, nowMs)
    val weekend get() = summarizeWeekend(managedMountains, schedules, today)
    val activeCheckedInCount: Int
        get() = bookings.count { !it.isDeleted && it.bookingStatus == "confirmed" && it.isCheckedIn }
    val activeCheckedInPax: Int
        get() = bookings
            .filter { !it.isDeleted && it.bookingStatus == "confirmed" && it.isCheckedIn }
            .sumOf { it.ticketQuantity }
    val managedMountainNamesLabel: String
        get() = when {
            managedMountains.isNotEmpty() -> managedMountains.joinToString(", ") { it.name }
            operationalScope is OperationalScope.Basecamp && operationalScope.managedMountainIds.isNotEmpty() ->
                operationalScope.managedMountainIds.joinToString(", ")
            else -> "Belum ada gunung ditugaskan"
        }
}

class BasecampDashboardViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BasecampDashboardUiState())
    val uiState: StateFlow<BasecampDashboardUiState> = _uiState.asStateFlow()

    private var dashboardJob: Job? = null
    private val expirationSyncAttemptedIds = mutableSetOf<String>()

    init {
        loadDashboardData()
    }

    fun selectPeriod(period: AdminPeriod) {
        _uiState.update {
            it.copy(
                selectedPeriod = period,
                today = adminToday(),
                nowMs = System.currentTimeMillis()
            )
        }
    }

    fun updateDate() {
        _uiState.update { it.copy(today = adminToday(), nowMs = System.currentTimeMillis()) }
    }

    fun loadDashboardData() {
        dashboardJob?.cancel()
        synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.clear() }
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                today = adminToday(),
                nowMs = System.currentTimeMillis()
            )
        }
        dashboardJob = viewModelScope.launch {
            val scope = adminRepository.getCurrentOperationalScope()
            if (scope == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Akses Pengelola Basecamp tidak aktif atau belum ditugaskan ke gunung mana pun."
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(operationalScope = scope) }

            launch {
                adminRepository.getAllMountains().collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            val scoped = result.data.filter { scope.allowsMountain(it.id) }
                            _uiState.update { it.copy(managedMountains = scoped, isLoading = false) }
                        }
                        is Resource.Error -> _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                        else -> Unit
                    }
                }
            }

            launch {
                adminRepository.getAllSchedules().collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            val scoped = result.data.filter { scope.allowsMountain(it.mountainId) }
                            _uiState.update { it.copy(schedules = scoped, isLoading = false) }
                        }
                        is Resource.Error -> _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                        else -> Unit
                    }
                }
            }

            launch {
                adminRepository.getAllBookingsAdmin().collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            val nowMs = System.currentTimeMillis()
                            val scoped = result.data.filter { scope.allowsMountain(it.mountainId) }
                            _uiState.update {
                                it.copy(
                                    bookings = scoped,
                                    isLoading = false,
                                    nowMs = nowMs
                                )
                            }
                            val overdue = scoped.filter {
                                it.id.isNotBlank() &&
                                    it.isPaymentExpired(nowMs) &&
                                    synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.add(it.id) }
                            }
                            if (overdue.isNotEmpty()) {
                                launch {
                                    overdue.forEach { adminRepository.expireBookingIfOverdue(it, nowMs) }
                                }
                            }
                        }
                        is Resource.Error -> _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.message)
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
