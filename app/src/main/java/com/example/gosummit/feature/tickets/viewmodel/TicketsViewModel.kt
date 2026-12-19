package com.example.gosummit.feature.tickets.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.CommunityReview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class TicketsUiState(
    val bookingsResult: Resource<List<Booking>> = Resource.Loading,
    val isCancelling: Boolean = false,
    val bookingToCancel: Booking? = null,
    val isSubmittingReview: Boolean = false,
    val cancellationSuccess: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

class TicketsViewModel(
    private val bookingRepository: BookingRepository? = null,
    private val authRepository: AuthRepository? = null,
    private val reviewRepository: ReviewRepository? = null
) : ViewModel() {

    private val bookingRepo by lazy { bookingRepository ?: BookingRepository() }
    private val authRepo by lazy { authRepository ?: AuthRepository() }
    private val reviewRepo by lazy { reviewRepository ?: ReviewRepository() }

    private val _uiState = MutableStateFlow(TicketsUiState())
    val uiState: StateFlow<TicketsUiState> = _uiState.asStateFlow()

    private var bookingsJob: Job? = null
    private var loadedForUid: String? = null
    private val expirationSyncAttemptedIds = mutableSetOf<String>()

    init {
        loadUserBookings()
    }

    fun loadUserBookings(forceRefresh: Boolean = false) {
        val currentUid = authRepo.currentUid ?: ""
        if (!forceRefresh && bookingsJob?.isActive == true && loadedForUid == currentUid) {
            return
        }
        if (forceRefresh) {
            synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.clear() }
        }
        bookingsJob?.cancel()
        loadedForUid = currentUid
        bookingsJob = viewModelScope.launch {
            bookingRepo.getUserBookings(currentUid).collect { resource ->
                _uiState.value = _uiState.value.copy(bookingsResult = resource)
                if (resource is Resource.Success) {
                    syncExpiredBookings(resource.data)
                }
            }
        }
    }

    fun refreshIfInMemoryMode() {
        val currentUid = authRepo.currentUid ?: ""
        val offlineList = bookingRepo.getDemoBookingsSnapshotIfOffline(currentUid) ?: return
        _uiState.value = _uiState.value.copy(bookingsResult = Resource.Success(offlineList))
        syncExpiredBookings(offlineList)
    }

    fun syncExpiredBookings(
        bookings: List<Booking>,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val overdue = bookings.filter {
            it.id.isNotBlank() &&
                it.isPaymentExpired(nowMs) &&
                synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.add(it.id) }
        }
        if (overdue.isEmpty()) return

        viewModelScope.launch {
            val expiredIds = mutableSetOf<String>()
            for (booking in overdue) {
                if (bookingRepo.expireBookingIfOverdue(booking, nowMs)) {
                    expiredIds.add(booking.id)
                }
            }
            if (expiredIds.isNotEmpty()) {
                val currentRes = _uiState.value.bookingsResult
                if (currentRes is Resource.Success) {
                    val updatedList = currentRes.data.map { item ->
                        if (item.id in expiredIds && item.isPaymentExpired(nowMs)) {
                            item.copy(bookingStatus = "expired", updatedAt = nowMs)
                        } else {
                            item
                        }
                    }
                    _uiState.value = _uiState.value.copy(bookingsResult = Resource.Success(updatedList))
                }
            }
        }
    }

    fun requestCancelBooking(booking: Booking) {
        if (_uiState.value.isCancelling) return
        _uiState.value = _uiState.value.copy(
            bookingToCancel = booking,
            error = null
        )
    }

    fun dismissCancelDialog() {
        if (_uiState.value.isCancelling) return
        _uiState.value = _uiState.value.copy(bookingToCancel = null)
    }

    fun confirmCancelBooking(reason: String = "Dibatalkan oleh pengguna") {
        val booking = _uiState.value.bookingToCancel ?: return
        if (_uiState.value.isCancelling) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCancelling = true, error = null)
            bookingRepo.cancelBooking(booking, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isCancelling = true)
                    }
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isCancelling = false,
                            bookingToCancel = null,
                            cancellationSuccess = true,
                            message = "Pemesanan berhasil dibatalkan dan kuota telah dikembalikan."
                        )
                        loadUserBookings(forceRefresh = true)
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

    fun submitReview(
        booking: Booking,
        rating: Int,
        storyText: String,
        photosBytes: List<ByteArray> = emptyList()
    ) {
        if (_uiState.value.isSubmittingReview) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmittingReview = true)

            // 1. Upload photos to Cloudinary if available
            val uploadedUrls = if (photosBytes.isNotEmpty()) {
                reviewRepo.uploadReviewPhotos(photosBytes)
            } else {
                emptyList()
            }

            val uid = authRepo.currentUid ?: booking.userId
            val userName = booking.hikerName.ifBlank { "Pendaki" }
            val review = CommunityReview(
                id = "rev_${booking.id}",
                bookingId = booking.id,
                userId = uid,
                userName = userName,
                mountainId = booking.mountainId,
                mountainName = booking.mountainName,
                trailName = "",
                rating = rating,
                storyText = storyText,
                photoUrls = uploadedUrls,
                climbingDate = booking.climbingDate,
                isPinned = false
            )

            reviewRepo.submitReview(review).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.value = _uiState.value.copy(isSubmittingReview = true)
                    }
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSubmittingReview = false,
                            message = "Terima kasih! Ulasan dan dokumentasi foto Anda berhasil dikirim."
                        )
                        loadUserBookings(forceRefresh = true)
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isSubmittingReview = false,
                            error = resource.message
                        )
                    }
                    else -> {}
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(message = null, error = null, cancellationSuccess = false)
    }
}
