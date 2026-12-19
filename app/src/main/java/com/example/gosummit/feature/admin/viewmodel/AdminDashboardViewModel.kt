package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.domain.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AdminDashboardUiState(
    val selectedPeriod: AdminPeriod = AdminPeriod.TODAY,
    val today: java.time.LocalDate = adminToday(),
    val mountains: List<Mountain> = emptyList(),
    val schedules: List<Schedule> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val mountainsLoaded: Boolean = false,
    val schedulesLoaded: Boolean = false,
    val bookingsLoaded: Boolean = false,
    val mountainsLoading: Boolean = true,
    val schedulesLoading: Boolean = true,
    val bookingsLoading: Boolean = true,
    val mountainsError: String? = null,
    val schedulesError: String? = null,
    val bookingsError: String? = null,
    val nowMs: Long = System.currentTimeMillis(),
    val isSeeding: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val overview get() = summarizeBookings(bookings, selectedPeriod, today, nowMs)
    val weekend get() = summarizeWeekend(mountains, schedules, today)
    val isLoading get() = mountainsLoading || schedulesLoading || bookingsLoading
}

class AdminDashboardViewModel(
    private val adminRepository: AdminRepository = AdminRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState = _uiState.asStateFlow()
    private var dashboardJob: Job? = null
    private val expirationSyncAttemptedIds = mutableSetOf<String>()

    init { loadDashboardData() }

    fun selectPeriod(period: AdminPeriod) { _uiState.update { it.copy(selectedPeriod = period, today = adminToday(), nowMs = System.currentTimeMillis()) } }
    fun updateDate() { _uiState.update { it.copy(today = adminToday(), nowMs = System.currentTimeMillis()) } }

    fun loadDashboardData() {
        dashboardJob?.cancel()
        synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.clear() }
        _uiState.update { it.copy(today = adminToday(), nowMs = System.currentTimeMillis(), mountainsLoading = true, schedulesLoading = true,
            bookingsLoading = true, mountainsError = null, schedulesError = null, bookingsError = null) }
        dashboardJob = viewModelScope.launch {
            launch {
                adminRepository.getAllMountains().collect { result ->
                    when (result) {
                        is Resource.Success -> _uiState.update { it.copy(mountains = result.data, mountainsLoaded = true, mountainsLoading = false, mountainsError = null) }
                        is Resource.Error -> _uiState.update { it.copy(mountainsLoading = false, mountainsError = result.message) }
                        else -> Unit
                    }
                }
            }
            launch {
                adminRepository.getAllSchedules().collect { result ->
                    when (result) {
                        is Resource.Success -> _uiState.update { it.copy(schedules = result.data, schedulesLoaded = true, schedulesLoading = false, schedulesError = null) }
                        is Resource.Error -> _uiState.update { it.copy(schedulesLoading = false, schedulesError = result.message) }
                        else -> Unit
                    }
                }
            }
            launch {
                adminRepository.getAllBookingsAdmin().collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            val nowMs = System.currentTimeMillis()
                            _uiState.update { it.copy(bookings = result.data, bookingsLoaded = true, bookingsLoading = false, bookingsError = null, nowMs = nowMs) }
                            val overdue = result.data.filter {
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
                        is Resource.Error -> _uiState.update { it.copy(bookingsLoading = false, bookingsError = result.message) }
                        else -> Unit
                    }
                }
            }
        }
    }

    fun seedData() {
        if (_uiState.value.isSeeding) return
        viewModelScope.launch {
            adminRepository.seedDefaultData().collect { result ->
                when (result) {
                    is Resource.Loading -> _uiState.update { it.copy(isSeeding = true) }
                    is Resource.Success -> _uiState.update { it.copy(isSeeding = false, successMessage = result.data) }
                    is Resource.Error -> _uiState.update { it.copy(isSeeding = false, errorMessage = result.message) }
                    else -> Unit
                }
            }
        }
    }

    fun clearFeedback() { _uiState.update { it.copy(errorMessage = null, successMessage = null) } }
}
