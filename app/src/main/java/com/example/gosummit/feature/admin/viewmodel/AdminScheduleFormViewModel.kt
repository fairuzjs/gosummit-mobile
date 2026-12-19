package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.AppNotification
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.OperationalScope
import com.example.gosummit.domain.model.Schedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class ScheduleFormState(
    val id: String = "",
    val mountainId: String = "",
    val selectedDates: Set<String> = emptySet(),
    val startDate: String = "",
    val endDate: String = "",
    val bookingDeadline: String = "",
    val price: String = "150000",
    val capacity: String = "50",
    val reservedCount: String = "0",
    val confirmedCount: String = "0",
    val status: String = "open",
    val mountains: List<Mountain> = emptyList(),
    val isEditMode: Boolean = false,
    val isLoadingData: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSavedSuccess: Boolean = false
)

class AdminScheduleFormViewModel(
    private val adminRepository: AdminRepository = AdminRepository(),
    private val notificationRepository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    private val _formState = MutableStateFlow(ScheduleFormState())
    val formState: StateFlow<ScheduleFormState> = _formState.asStateFlow()

    fun initForm(scheduleId: String?, preselectedMountainId: String?) {
        viewModelScope.launch {
            val scope = adminRepository.getCurrentOperationalScope() ?: OperationalScope.GlobalAdmin
            adminRepository.getAllMountains().collect { resource ->
                if (resource is Resource.Success) {
                    val mList = resource.data.filter { scope.allowsMountain(it.id) }
                    _formState.update { state ->
                        val allowedPreselected = preselectedMountainId?.takeIf { scope.allowsMountain(it) }
                        state.copy(
                            mountains = mList,
                            mountainId = if (state.mountainId.isBlank() || !scope.allowsMountain(state.mountainId)) {
                                allowedPreselected ?: mList.firstOrNull()?.id ?: ""
                            } else state.mountainId
                        )
                    }
                }
            }
        }

        if (!scheduleId.isNullOrBlank()) {
            _formState.update { it.copy(id = scheduleId, isEditMode = true, isLoadingData = true) }
            viewModelScope.launch {
                adminRepository.getScheduleById(scheduleId).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _formState.update { it.copy(isLoadingData = true) }
                        is Resource.Success -> {
                            val s = resource.data
                            _formState.update {
                                it.copy(
                                    id = s.id,
                                    mountainId = s.mountainId,
                                    selectedDates = if (s.startDate.isNotBlank()) setOf(s.startDate) else emptySet(),
                                    startDate = s.startDate,
                                    endDate = s.endDate,
                                    bookingDeadline = s.bookingDeadline,
                                    price = s.price.toInt().toString(),
                                    capacity = s.capacity.toString(),
                                    reservedCount = s.reservedCount.toString(),
                                    confirmedCount = s.confirmedCount.toString(),
                                    status = s.status,
                                    isEditMode = true,
                                    isLoadingData = false
                                )
                            }
                        }
                        is Resource.Error -> {
                            _formState.update {
                                it.copy(isLoadingData = false, errorMessage = resource.message)
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    fun onMountainIdChange(id: String) = _formState.update { it.copy(mountainId = id) }

    fun onDateToggled(dateStr: String) {
        _formState.update { state ->
            if (state.isEditMode) {
                state.copy(
                    selectedDates = setOf(dateStr),
                    startDate = dateStr,
                    endDate = dateStr,
                    bookingDeadline = dateStr
                )
            } else {
                val updated = if (state.selectedDates.contains(dateStr)) {
                    state.selectedDates - dateStr
                } else {
                    state.selectedDates + dateStr
                }
                val firstDate = updated.sorted().firstOrNull() ?: ""
                state.copy(
                    selectedDates = updated,
                    startDate = firstDate,
                    endDate = firstDate,
                    bookingDeadline = firstDate
                )
            }
        }
    }

    fun onDatesBatchAdded(newDates: Set<String>) {
        _formState.update { state ->
            val updated = state.selectedDates + newDates
            val firstDate = updated.sorted().firstOrNull() ?: ""
            state.copy(
                selectedDates = updated,
                startDate = firstDate,
                endDate = firstDate,
                bookingDeadline = firstDate
            )
        }
    }

    fun onRemoveDate(dateStr: String) {
        _formState.update { state ->
            val updated = state.selectedDates - dateStr
            val firstDate = updated.sorted().firstOrNull() ?: ""
            state.copy(
                selectedDates = updated,
                startDate = firstDate,
                endDate = firstDate,
                bookingDeadline = firstDate
            )
        }
    }

    fun onClearAllDates() {
        _formState.update {
            it.copy(
                selectedDates = emptySet(),
                startDate = "",
                endDate = "",
                bookingDeadline = ""
            )
        }
    }

    fun onStartDateChange(value: String) = _formState.update { it.copy(startDate = value) }
    fun onEndDateChange(value: String) = _formState.update { it.copy(endDate = value) }
    fun onBookingDeadlineChange(value: String) = _formState.update { it.copy(bookingDeadline = value) }
    fun onPriceChange(value: String) = _formState.update { it.copy(price = value.filter { c -> c.isDigit() }) }
    fun onCapacityChange(value: String) = _formState.update { it.copy(capacity = value.filter { c -> c.isDigit() }) }
    fun onReservedCountChange(value: String) = _formState.update { it.copy(reservedCount = value.filter { c -> c.isDigit() }) }
    fun onConfirmedCountChange(value: String) = _formState.update { it.copy(confirmedCount = value.filter { c -> c.isDigit() }) }
    fun onStatusChange(value: String) = _formState.update { it.copy(status = value) }

    fun saveSchedule() {
        val state = _formState.value

        if (state.mountainId.isBlank()) {
            _formState.update { it.copy(errorMessage = "Pilih gunung terlebih dahulu.") }
            return
        }

        val priceVal = state.price.toDoubleOrNull() ?: 0.0
        val capacityVal = state.capacity.toIntOrNull() ?: 0

        if (capacityVal <= 0) {
            _formState.update { it.copy(errorMessage = "Kapasitas kuota pendaki harus lebih besar dari 0.") }
            return
        }

        if (state.isEditMode) {
            // Edit existing single schedule
            val targetDate = state.startDate.ifBlank { state.selectedDates.firstOrNull() ?: "" }
            if (targetDate.isBlank()) {
                _formState.update { it.copy(errorMessage = "Tanggal pendakian wajib dipilih.") }
                return
            }

            val schedule = Schedule(
                id = state.id,
                mountainId = state.mountainId,
                startDate = targetDate.trim(),
                endDate = state.endDate.ifBlank { targetDate }.trim(),
                bookingDeadline = state.bookingDeadline.trim().ifBlank { targetDate.trim() },
                price = priceVal,
                capacity = capacityVal,
                reservedCount = state.reservedCount.toIntOrNull() ?: 0,
                confirmedCount = state.confirmedCount.toIntOrNull() ?: 0,
                status = state.status
            )

            viewModelScope.launch {
                adminRepository.saveSchedule(schedule).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _formState.update { it.copy(isSaving = true) }
                        is Resource.Success -> {
                            _formState.update {
                                it.copy(
                                    isSaving = false,
                                    isSavedSuccess = true,
                                    successMessage = "Jadwal berhasil diperbarui."
                                )
                            }
                            if (NotificationRepository.cachedSettings.autoNotifyPriceChange) {
                                launch {
                                    val mName = state.mountains.find { it.id == state.mountainId }?.name ?: "Gunung"
                                    val cleanName = if (mName.startsWith("Gunung", ignoreCase = true)) mName else "Gunung $mName"
                                    val notif = AppNotification(
                                        title = "Pembaruan Tarif Tiket",
                                        message = "Tarif pendaftaran pendakian $cleanName telah disesuaikan menjadi Rp ${state.price}.",
                                        type = "promo",
                                        targetType = "all",
                                        referenceId = state.mountainId
                                    )
                                    notificationRepository.sendNotification(notif).collect { }
                                }
                            }
                        }
                        is Resource.Error -> {
                            _formState.update {
                                it.copy(isSaving = false, errorMessage = resource.message)
                            }
                        }
                        else -> Unit
                    }
                }
            }
        } else {
            // Batch create multiple schedules from multi-select calendar
            if (state.selectedDates.isEmpty()) {
                _formState.update { it.copy(errorMessage = "Pilih minimal 1 tanggal pada kalender pendakian.") }
                return
            }

            val schedulesToSave = state.selectedDates.sorted().map { dateStr ->
                Schedule(
                    mountainId = state.mountainId,
                    startDate = dateStr.trim(),
                    endDate = dateStr.trim(), // Single entry date model
                    bookingDeadline = dateStr.trim(),
                    price = priceVal,
                    capacity = capacityVal,
                    reservedCount = 0,
                    confirmedCount = 0,
                    status = state.status
                )
            }

            viewModelScope.launch {
                adminRepository.saveBatchSchedules(schedulesToSave).collect { resource ->
                    when (resource) {
                        is Resource.Loading -> _formState.update { it.copy(isSaving = true) }
                        is Resource.Success -> {
                            _formState.update {
                                it.copy(
                                    isSaving = false,
                                    isSavedSuccess = true,
                                    successMessage = "${schedulesToSave.size} jadwal pendakian berhasil dibuat sekaligus."
                                )
                            }
                            if (NotificationRepository.cachedSettings.autoNotifyNewSchedule) {
                                launch {
                                    val mName = state.mountains.find { it.id == state.mountainId }?.name ?: "Gunung"
                                    val cleanName = if (mName.startsWith("Gunung", ignoreCase = true)) mName else "Gunung $mName"
                                    val notif = AppNotification(
                                        title = "Jadwal & Kuota Terbuka!",
                                        message = "Jadwal pendakian $cleanName telah dibuka untuk ${schedulesToSave.size} tanggal dengan kuota ${state.capacity} tiket.",
                                        type = "mountain",
                                        targetType = "all",
                                        referenceId = state.mountainId
                                    )
                                    notificationRepository.sendNotification(notif).collect { }
                                }
                            }
                        }
                        is Resource.Error -> {
                            _formState.update {
                                it.copy(isSaving = false, errorMessage = resource.message)
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    fun clearFeedback() {
        _formState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
