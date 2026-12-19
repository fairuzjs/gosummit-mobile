package com.example.gosummit.feature.booking.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.domain.model.Booking
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class BookingSummaryUiState(
    val bookingResult: Resource<Booking> = Resource.Loading,
    val isCancelling: Boolean = false,
    val showCancelDialog: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class BookingSummaryViewModel(
    private val bookingRepository: BookingRepository? = null
) : ViewModel() {

    private val repository by lazy { bookingRepository ?: BookingRepository() }

    private val _uiState = MutableStateFlow(BookingSummaryUiState())
    val uiState: StateFlow<BookingSummaryUiState> = _uiState.asStateFlow()

    private var bookingJob: Job? = null
    private val expirationSyncAttemptedIds = mutableSetOf<String>()

    fun loadBooking(bookingId: String) {
        bookingJob?.cancel()
        synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.remove(bookingId) }
        bookingJob = viewModelScope.launch {
            repository.getBookingById(bookingId).collect { res ->
                _uiState.value = _uiState.value.copy(bookingResult = res)
                if (res is Resource.Success) {
                    syncExpiredIfNeeded(res.data)
                }
            }
        }
    }

    fun syncExpiredIfNeeded(
        booking: Booking,
        nowMs: Long = System.currentTimeMillis()
    ) {
        if (booking.id.isBlank() || !booking.isPaymentExpired(nowMs)) return
        val shouldAttempt = synchronized(expirationSyncAttemptedIds) {
            expirationSyncAttemptedIds.add(booking.id)
        }
        if (!shouldAttempt) return

        viewModelScope.launch {
            if (repository.expireBookingIfOverdue(booking, nowMs)) {
                val current = (_uiState.value.bookingResult as? Resource.Success)?.data
                if (current != null && current.id == booking.id && current.isPaymentExpired(nowMs)) {
                    _uiState.value = _uiState.value.copy(
                        bookingResult = Resource.Success(
                            current.copy(bookingStatus = "expired", updatedAt = nowMs)
                        )
                    )
                }
            }
        }
    }

    fun showCancelConfirmation() {
        if (_uiState.value.isCancelling) return
        _uiState.value = _uiState.value.copy(showCancelDialog = true, error = null)
    }

    fun dismissCancelConfirmation() {
        if (_uiState.value.isCancelling) return
        _uiState.value = _uiState.value.copy(showCancelDialog = false)
    }

    fun cancelCurrentBooking(reason: String = "Dibatalkan oleh pengguna") {
        val booking = (_uiState.value.bookingResult as? Resource.Success)?.data ?: return
        if (_uiState.value.isCancelling) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCancelling = true, error = null)
            repository.cancelBooking(booking, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isCancelling = true)
                    }
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isCancelling = false,
                            showCancelDialog = false,
                            message = "Pemesanan berhasil dibatalkan dan kuota jadwal telah dikembalikan."
                        )
                        loadBooking(booking.id)
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isCancelling = false,
                            error = resource.message
                        )
                    }
                    else -> {}
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(message = null, error = null)
    }
}
