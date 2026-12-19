package com.example.gosummit.feature.admin.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.AdminRepository
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.AppNotification
import com.example.gosummit.domain.model.AdminPeriod
import com.example.gosummit.domain.model.adminToday
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.BookingDeleteImpact
import com.example.gosummit.domain.model.CommunityReview
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.OperationalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AdminBookingUiState(
    val bookings: List<Booking> = emptyList(),
    val filteredBookings: List<Booking> = emptyList(),
    val mountains: List<Mountain> = emptyList(),
    val operationalScope: OperationalScope = OperationalScope.GlobalAdmin,
    val searchQuery: String = "",
    val selectedPeriod: AdminPeriod = AdminPeriod.ALL,
    val selectedStatus: String = "Semua",
    val selectedMountainId: String = "Semua",
    val selectedBookingDetail: Booking? = null,
    val bookingToConfirm: Booking? = null,
    val bookingToCancel: Booking? = null,
    val bookingToComplete: Booking? = null,
    val isSelectionMode: Boolean = false,
    val selectedBookingIds: Set<String> = emptySet(),
    val bookingsPendingDelete: List<Booking>? = null,
    val bookingDeleteImpact: BookingDeleteImpact? = null,
    val allReviews: List<CommunityReview> = emptyList(),
    val isReviewSheetOpen: Boolean = false,
    val isLoading: Boolean = false,
    val isActionLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val canDeleteBookings: Boolean get() = operationalScope.isGlobalAdmin
    val canManageReviews: Boolean get() = operationalScope.isGlobalAdmin
}

class AdminBookingViewModel(
    private val adminRepository: AdminRepository = AdminRepository(),
    private val reviewRepository: ReviewRepository = ReviewRepository(),
    private val notificationRepository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminBookingUiState())
    val uiState: StateFlow<AdminBookingUiState> = _uiState.asStateFlow()

    private val expirationSyncAttemptedIds = mutableSetOf<String>()

    init {
        loadData()
    }

    fun loadData() {
        synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.clear() }
        // Resolve scope and load Mountains for filtering
        viewModelScope.launch {
            val scope = adminRepository.getCurrentOperationalScope() ?: OperationalScope.GlobalAdmin
            _uiState.update { it.copy(operationalScope = scope) }
            if (scope.isGlobalAdmin) {
                loadReviews()
            }
            adminRepository.getAllMountains().collect { resource ->
                if (resource is Resource.Success) {
                    val scopedMountains = resource.data.filter { scope.allowsMountain(it.id) }
                    _uiState.update { state ->
                        state.copy(mountains = scopedMountains)
                    }
                }
            }
        }

        // Load Bookings real-time
        viewModelScope.launch {
            adminRepository.getAllBookingsAdmin().collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                    is Resource.Success -> {
                        val list = resource.data
                        syncExpiredBookings(list)
                        _uiState.update { state ->
                            val currentDetail = state.selectedBookingDetail
                            val updatedDetail = if (currentDetail != null) {
                                list.find { it.id == currentDetail.id }
                            } else null
                            val activeIds = list.map { it.id }.toSet()

                            state.copy(
                                bookings = list,
                                filteredBookings = applyFilters(list, state.searchQuery, state.selectedStatus, state.selectedMountainId),
                                selectedBookingDetail = updatedDetail,
                                selectedBookingIds = state.selectedBookingIds.intersect(activeIds),
                                isLoading = false
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = resource.message)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun loadReviews() {
        viewModelScope.launch {
            reviewRepository.getAllReviewsAdmin().collect { resource ->
                if (resource is Resource.Success) {
                    _uiState.update { it.copy(allReviews = resource.data) }
                }
            }
        }
    }

    fun syncExpiredBookings(
        list: List<Booking>,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val overdue = list.filter {
            it.id.isNotBlank() &&
                it.isPaymentExpired(nowMs) &&
                synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.add(it.id) }
        }
        if (overdue.isEmpty()) return

        viewModelScope.launch {
            for (booking in overdue) {
                adminRepository.expireBookingIfOverdue(booking, nowMs)
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredBookings = applyFilters(state.bookings, query, state.selectedStatus, state.selectedMountainId)
            )
        }
    }

    fun onStatusFilterChanged(status: String) {
        _uiState.update { state ->
            state.copy(
                selectedStatus = status,
                filteredBookings = applyFilters(state.bookings, state.searchQuery, status, state.selectedMountainId)
            )
        }
    }

    fun onMountainFilterChanged(mountainId: String) {
        _uiState.update { state ->
            state.copy(
                selectedMountainId = mountainId,
                filteredBookings = applyFilters(state.bookings, state.searchQuery, state.selectedStatus, mountainId)
            )
        }
    }

    fun selectBookingForDetail(booking: Booking) {
        _uiState.update { it.copy(selectedBookingDetail = booking) }
    }

    fun dismissBookingDetail() {
        _uiState.update { it.copy(selectedBookingDetail = null) }
    }

    fun promptConfirmBooking(booking: Booking) {
        _uiState.update { it.copy(bookingToConfirm = booking) }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(bookingToConfirm = null) }
    }

    fun executeConfirmBooking() {
        val booking = _uiState.value.bookingToConfirm ?: return
        viewModelScope.launch {
            adminRepository.confirmBookingByAdmin(booking).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isActionLoading = false,
                                bookingToConfirm = null,
                                successMessage = "Pembayaran booking atas nama ${booking.hikerName} berhasil dikonfirmasi lunas."
                            )
                        }
                        if (NotificationRepository.cachedSettings.autoNotifyTicketConfirmed) {
                            launch {
                                val cleanName = if (booking.mountainName.startsWith("Gunung", ignoreCase = true)) booking.mountainName else "Gunung ${booking.mountainName}"
                                val notif = AppNotification(
                                    title = "Tiket Resmi Dikonfirmasi",
                                    message = "Tiket pendakian Anda untuk $cleanName jadwal ${booking.climbingDate} telah berhasil dikonfirmasi dan aktif!",
                                    type = "ticket",
                                    targetType = "user",
                                    targetUserId = booking.userId,
                                    referenceId = booking.id
                                )
                                notificationRepository.sendNotification(notif).collect { }
                            }
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isActionLoading = false, errorMessage = resource.message)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun promptCancelBooking(booking: Booking) {
        _uiState.update { it.copy(bookingToCancel = booking) }
    }

    fun dismissCancelDialog() {
        _uiState.update { it.copy(bookingToCancel = null) }
    }

    fun executeCancelBooking(reason: String) {
        val booking = _uiState.value.bookingToCancel ?: return
        viewModelScope.launch {
            adminRepository.cancelBookingByAdmin(booking, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isActionLoading = false,
                                bookingToCancel = null,
                                successMessage = "Booking atas nama ${booking.hikerName} berhasil dibatalkan dan kuota telah dikembalikan."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isActionLoading = false, errorMessage = resource.message)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    // Selective Booking Deletion
    fun toggleSelectionMode() {
        _uiState.update { state ->
            val nextMode = !state.isSelectionMode
            state.copy(
                isSelectionMode = nextMode,
                selectedBookingIds = if (nextMode) state.selectedBookingIds else emptySet()
            )
        }
    }

    fun toggleBookingSelection(bookingId: String) {
        _uiState.update { state ->
            val nextIds = state.selectedBookingIds.toMutableSet()
            if (bookingId in nextIds) nextIds.remove(bookingId) else nextIds.add(bookingId)
            state.copy(selectedBookingIds = nextIds)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(isSelectionMode = false, selectedBookingIds = emptySet()) }
    }

    fun promptDeleteBooking(booking: Booking) {
        val targets = listOf(booking)
        val impact = adminRepository.inspectBookingsDeletion(targets)
        _uiState.update {
            it.copy(
                bookingsPendingDelete = targets,
                bookingDeleteImpact = impact
            )
        }
    }

    fun promptDeleteSelectedBookings() {
        val selectedIds = _uiState.value.selectedBookingIds
        val targets = _uiState.value.bookings.filter { it.id in selectedIds }
        if (targets.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Pilih minimal satu data booking yang ingin dihapus.") }
            return
        }
        val impact = adminRepository.inspectBookingsDeletion(targets)
        _uiState.update {
            it.copy(
                bookingsPendingDelete = targets,
                bookingDeleteImpact = impact
            )
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(bookingsPendingDelete = null, bookingDeleteImpact = null) }
    }

    fun executeDeleteBookings(reason: String) {
        val targets = _uiState.value.bookingsPendingDelete ?: return
        viewModelScope.launch {
            adminRepository.deleteBookingsSelective(targets, reason).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> {
                        val deletedCount = resource.data
                        val deletedIds = targets.map { it.id }.toSet()
                        val msg = if (targets.size == 1) {
                            "Booking #${targets.first().id.takeLast(8).uppercase()} berhasil dihapus."
                        } else {
                            "$deletedCount data booking terpilih berhasil dihapus."
                        }
                        _uiState.update { state ->
                            state.copy(
                                isActionLoading = false,
                                bookingsPendingDelete = null,
                                bookingDeleteImpact = null,
                                isSelectionMode = false,
                                selectedBookingIds = emptySet(),
                                selectedBookingDetail = if (state.selectedBookingDetail?.id in deletedIds) null else state.selectedBookingDetail,
                                successMessage = msg
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isActionLoading = false, errorMessage = resource.message)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    // Complete Booking
    fun promptCompleteBooking(booking: Booking) {
        _uiState.update { it.copy(bookingToComplete = booking) }
    }

    fun dismissCompleteDialog() {
        _uiState.update { it.copy(bookingToComplete = null) }
    }

    fun executeCompleteBooking() {
        val booking = _uiState.value.bookingToComplete ?: return
        viewModelScope.launch {
            adminRepository.completeBookingByAdmin(booking).collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.update { it.copy(isActionLoading = true) }
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isActionLoading = false,
                                bookingToComplete = null,
                                successMessage = "Pendakian atas nama ${booking.hikerName} telah ditandai Selesai. Pendaki kini dapat menulis ulasan & rating."
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isActionLoading = false, errorMessage = resource.message)
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    // Review Management
    fun openReviewManagement() {
        loadReviews()
        _uiState.update { it.copy(isReviewSheetOpen = true) }
    }

    fun closeReviewManagement() {
        _uiState.update { it.copy(isReviewSheetOpen = false) }
    }

    fun togglePinReview(review: CommunityReview) {
        val newPinned = !review.isPinned
        viewModelScope.launch {
            reviewRepository.togglePinReview(review.id, newPinned).collect { resource ->
                if (resource is Resource.Success) {
                    _uiState.update { state ->
                        val updated = state.allReviews.map {
                            if (it.id == review.id) it.copy(isPinned = newPinned) else it
                        }
                        state.copy(
                            allReviews = updated,
                            successMessage = if (newPinned) "Ulasan disematkan ke Beranda!" else "Ulasan dilepas dari sematan Beranda."
                        )
                    }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun onPeriodChanged(period: AdminPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        refreshPeriod()
    }

    fun refreshPeriod() {
        syncExpiredBookings(_uiState.value.bookings)
        _uiState.update { state -> state.copy(filteredBookings = applyFilters(
            state.bookings, state.searchQuery, state.selectedStatus, state.selectedMountainId)) }
    }

    private fun applyFilters(
        list: List<Booking>,
        query: String,
        status: String,
        mountainId: String
    ): List<Booking> {
        val today = adminToday()
        val nowMs = System.currentTimeMillis()
        var result = list.filter { _uiState.value.selectedPeriod.contains(it.createdAt, today) }

        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            result = result.filter {
                it.id.lowercase().contains(q) ||
                it.hikerName.lowercase().contains(q) ||
                it.hikerIdNumber.lowercase().contains(q) ||
                it.hikerPhone.lowercase().contains(q) ||
                it.hikerEmail.lowercase().contains(q) ||
                it.mountainName.lowercase().contains(q)
            }
        }

        if (status != "Semua") {
            result = result.filter { it.resolveEffectiveStatus(nowMs).equals(status, ignoreCase = true) }
        }

        if (mountainId != "Semua") {
            result = result.filter { it.mountainId == mountainId }
        }

        return result
    }
}
