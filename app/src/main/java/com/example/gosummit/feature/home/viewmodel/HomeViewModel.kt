package com.example.gosummit.feature.home.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.core.common.Resource
import com.example.gosummit.core.widget.ClimbingCountdownHelper
import com.example.gosummit.data.repository.AuthRepository
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.data.repository.ReviewRepository
import com.example.gosummit.domain.model.*
import com.example.gosummit.feature.explore.ui.components.getMountainPrice
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

@Immutable
data class HomeUiState(
    val userProfile: UserProfile? = null,
    val userId: String? = null,
    val recommendedMountains: Resource<List<Mountain>> = Resource.Loading,
    val allMountains: List<Mountain> = emptyList(),
    val reviews: Resource<List<CommunityReview>> = Resource.Loading,
    val mountainRatings: Map<String, Double> = emptyMap(),
    val mountainReviewCounts: Map<String, Int> = emptyMap(),
    val startingPrices: Map<String, Double> = emptyMap(),
    val availableQuotas: Map<String, Int> = emptyMap(),
    val searchQuery: String = "",
    val searchResults: List<Mountain> = emptyList(),
    val selectedDifficulty: String = "Semua",
    val activeBooking: Booking? = null,
    val confirmedWidgetBooking: Booking? = null,
    val bookingsLoaded: Boolean = false,
    val bookingError: String? = null,
    val today: LocalDate = LocalDate.now(),
    val notifications: List<AppNotification> = emptyList(),
    val unreadCount: Int = 0
) {
    val hasConfirmedBooking: Boolean get() = activeBooking != null
    val latestConfirmedBookingId: String? get() = activeBooking?.id
    val isSearching: Boolean get() = false
    val pinnedReviews: List<CommunityReview> get() = (reviews as? Resource.Success)?.data.orEmpty()

    fun getPriceForMountain(mountain: Mountain): Double {
        val schedulePrice = startingPrices[mountain.id]
            ?: startingPrices[mountain.id.lowercase()]
            ?: startingPrices[mountain.slug.lowercase()]
            ?: startingPrices[mountain.name.lowercase()]
        return if (schedulePrice != null && schedulePrice > 0) {
            schedulePrice
        } else {
            getMountainPrice(mountain).toDouble()
        }
    }

    fun getRatingForMountain(mountain: Mountain): Double {
        mountainRatings[mountain.id]?.let { return it }
        mountainRatings[mountain.name.lowercase()]?.let { return it }
        if (mountainRatings.isNotEmpty()) return 0.0

        val reviewList = (reviews as? Resource.Success)?.data.orEmpty()
        val matching = reviewList.filter { r ->
            r.mountainId.equals(mountain.id, ignoreCase = true) ||
            (r.mountainName.isNotBlank() && (r.mountainName.contains(mountain.name, ignoreCase = true) || mountain.name.contains(r.mountainName, ignoreCase = true)))
        }
        return if (matching.isNotEmpty()) matching.map { it.rating }.average() else 0.0
    }

    fun getReviewCountForMountain(mountain: Mountain): Int {
        mountainReviewCounts[mountain.id]?.let { return it }
        mountainReviewCounts[mountain.name.lowercase()]?.let { return it }
        if (mountainReviewCounts.isNotEmpty()) return 0

        val reviewList = (reviews as? Resource.Success)?.data.orEmpty()
        return reviewList.count { r ->
            r.mountainId.equals(mountain.id, ignoreCase = true) ||
            (r.mountainName.isNotBlank() && (r.mountainName.contains(mountain.name, ignoreCase = true) || mountain.name.contains(r.mountainName, ignoreCase = true)))
        }
    }

    fun getQuotaForMountain(mountain: Mountain): Int? {
        return availableQuotas[mountain.id]
            ?: availableQuotas[mountain.id.lowercase()]
            ?: availableQuotas[mountain.slug.lowercase()]
            ?: availableQuotas[mountain.name.lowercase()]
    }

    fun findMountainForBooking(booking: Booking): Mountain? {
        return allMountains.firstOrNull { m ->
            m.id.equals(booking.mountainId, ignoreCase = true) ||
            (m.slug.isNotBlank() && m.slug.equals(booking.mountainId, ignoreCase = true)) ||
            (booking.mountainName.isNotBlank() && (
                m.name.equals(booking.mountainName, ignoreCase = true) ||
                m.name.contains(booking.mountainName, ignoreCase = true) ||
                booking.mountainName.contains(m.name, ignoreCase = true)
            ))
        }
    }
}

class HomeViewModel(
    private val authRepository: AuthRepository? = null,
    private val mountainRepository: MountainRepository? = null,
    private val bookingRepository: BookingRepository? = null,
    private val reviewRepository: ReviewRepository? = null,
    private val notificationRepository: NotificationRepository? = null
) : ViewModel() {
    private val authRepo by lazy { authRepository ?: AuthRepository() }
    private val mountainRepo by lazy { mountainRepository ?: MountainRepository() }
    private val bookingRepo by lazy { bookingRepository ?: BookingRepository() }
    private val reviewRepo by lazy { reviewRepository ?: ReviewRepository() }
    private val notificationRepo by lazy { notificationRepository ?: NotificationRepository() }
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var dataJob: Job? = null
    private var filterJob: Job? = null
    private var searchDebounceJob: Job? = null
    private var reviewStatsJob: Job? = null
    private var notifJob: Job? = null
    private var bookings = emptyList<Booking>()
    private var schedules = emptyList<Schedule>()
    private var rawNotifications = emptyList<AppNotification>()
    private val expirationSyncAttemptedIds = mutableSetOf<String>()

    init { loadData() }

    fun loadData() {
        dataJob?.cancel()
        synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.clear() }
        dataJob = viewModelScope.launch {
            val uid = authRepo.currentUid
            bookings = emptyList()
            schedules = emptyList()
            _uiState.update { it.copy(userId = uid, activeBooking = null, confirmedWidgetBooking = null, bookingsLoaded = false, bookingError = null,
                recommendedMountains = Resource.Loading, reviews = Resource.Loading, mountainRatings = emptyMap(), mountainReviewCounts = emptyMap(),
                startingPrices = emptyMap(), availableQuotas = emptyMap()) }
            if (uid != null) {
                launch {
                    authRepo.getUserProfile(uid).catch { }.collect { result ->
                        if (result is Resource.Success) _uiState.update { it.copy(userProfile = result.data) }
                    }
                }
                launch {
                    bookingRepo.getUserBookings(uid).catch { emit(Resource.Error("Pemesanan belum dapat dimuat.")) }
                        .collect { result ->
                            if (result is Resource.Success) {
                                bookings = result.data
                                _uiState.update { it.copy(bookingsLoaded = true, bookingError = null) }
                                refreshTimeSensitiveData()
                            } else if (result is Resource.Error) {
                                _uiState.update { it.copy(bookingError = result.message) }
                            }
                        }
                }
            }
            launch {
                mountainRepo.getHomeMountains().catch { emit(Resource.Error("Rekomendasi belum dapat dimuat.")) }
                    .collect { result ->
                        if (result is Resource.Success) {
                            val all = result.data
                            val recommended = all.filter { it.isRecommended }.ifEmpty { all }.take(8)
                            _uiState.update { it.copy(allMountains = all, recommendedMountains = Resource.Success(recommended)) }
                            filterSearch()
                            refreshReviewStats()
                            refreshTimeSensitiveData()
                        } else _uiState.update { it.copy(recommendedMountains = result) }
                    }
            }
            launch {
                mountainRepo.getAllSchedules().catch { emit(Resource.Error("Harga belum tersedia.")) }.collect { result ->
                    schedules = (result as? Resource.Success)?.data.orEmpty()
                    refreshTimeSensitiveData()
                }
            }
            launch {
                reviewRepo.getHomeReviews().catch { emit(Resource.Error("Cerita pendaki belum dapat dimuat.")) }
                    .collect { result ->
                        _uiState.update { it.copy(reviews = result) }
                        if (result is Resource.Success) {
                            refreshReviewStats()
                        }
                    }
            }
            launch {
                notificationRepo.getNotifications().catch { }.collect { result ->
                    if (result is Resource.Success) {
                        rawNotifications = result.data
                        refreshNotifications()
                    }
                }
            }
            launch {
                while (true) {
                    refreshTimeSensitiveData()
                    val nowMs = System.currentTimeMillis()
                    val nextDeadline = bookings
                        .filter { it.bookingStatus == "pending_payment" && it.paymentDeadline > nowMs }
                        .minOfOrNull { it.paymentDeadline }
                    val waitMs = if (nextDeadline != null) {
                        minOf(60_000L, (nextDeadline - nowMs + 50L).coerceAtLeast(100L))
                    } else {
                        60_000L
                    }
                    delay(waitMs)
                }
            }
        }
    }

    private fun refreshReviewStats() {
        val mountainsSnapshot = _uiState.value.allMountains
        val reviewList = (_uiState.value.reviews as? Resource.Success)?.data.orEmpty()
        if (mountainsSnapshot.isEmpty()) return

        reviewStatsJob?.cancel()
        reviewStatsJob = viewModelScope.launch {
            val (ratings, counts) = withContext(AppDispatchers.default) {
                val rMap = mutableMapOf<String, Double>()
                val cMap = mutableMapOf<String, Int>()
                for (m in mountainsSnapshot) {
                    var sum = 0
                    var count = 0
                    for (r in reviewList) {
                        val matches = r.mountainId.equals(m.id, ignoreCase = true) ||
                            (r.mountainName.isNotBlank() && (
                                r.mountainName.contains(m.name, ignoreCase = true) ||
                                m.name.contains(r.mountainName, ignoreCase = true)
                            ))
                        if (matches) {
                            sum += r.rating
                            count++
                        }
                    }
                    val avg = if (count > 0) sum.toDouble() / count else 0.0
                    val lower = m.name.lowercase()
                    rMap[m.id] = avg
                    rMap[lower] = avg
                    cMap[m.id] = count
                    cMap[lower] = count
                }
                rMap to cMap
            }
            _uiState.update {
                it.copy(
                    mountainRatings = ratings,
                    mountainReviewCounts = counts
                )
            }
        }
    }

    private suspend fun refreshTimeSensitiveData() {
        val currentBookings = bookings
        val currentSchedules = schedules
        val all = _uiState.value.allMountains
        val nowMs = System.currentTimeMillis()
        syncExpiredBookings(currentBookings, nowMs)
        val computed = withContext(AppDispatchers.default) {
            val today = LocalDate.now()
            val active = selectHomeBooking(currentBookings, today, nowMs)
            val widgetBooking = ClimbingCountdownHelper.selectActiveConfirmedBooking(currentBookings, today)
            val prices = computeHomePrices(all, currentSchedules)
            val quotas = computeHomeQuotas(all, currentSchedules, today)
            Triple(today, active to widgetBooking, prices to quotas)
        }
        val (today, bookingPair, mapPair) = computed
        _uiState.update { it.copy(
            today = today,
            activeBooking = bookingPair.first,
            confirmedWidgetBooking = bookingPair.second,
            startingPrices = mapPair.first,
            availableQuotas = mapPair.second
        ) }
        refreshNotifications()
    }

    private fun syncExpiredBookings(list: List<Booking>, nowMs: Long) {
        val overdue = list.filter {
            it.id.isNotBlank() &&
                it.isPaymentExpired(nowMs) &&
                synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.add(it.id) }
        }
        if (overdue.isEmpty()) return
        viewModelScope.launch {
            for (booking in overdue) {
                bookingRepo.expireBookingIfOverdue(booking, nowMs)
            }
        }
    }

    private fun refreshNotifications() {
        val uid = _uiState.value.userId ?: ""
        val activeBooking = _uiState.value.activeBooking
        val rawSnapshot = rawNotifications
        notifJob?.cancel()
        notifJob = viewModelScope.launch {
            val (visible, unread) = withContext(AppDispatchers.default) {
                val list = mutableListOf<AppNotification>()
                if (activeBooking != null) {
                    val cleanName = if (activeBooking.mountainName.startsWith("Gunung", ignoreCase = true)) {
                        activeBooking.mountainName
                    } else {
                        "Gunung ${activeBooking.mountainName}"
                    }
                    val ticketNotif = AppNotification(
                        id = "ticket_${activeBooking.id}",
                        title = "Tiket Resmi Dikonfirmasi",
                        message = "Tiket resmi untuk $cleanName jadwal ${activeBooking.climbingDate} siap digunakan.",
                        type = "ticket",
                        targetType = "user",
                        targetUserId = activeBooking.userId,
                        referenceId = activeBooking.id,
                        createdAt = System.currentTimeMillis() - 120_000
                    )
                    if (rawSnapshot.none { it.id == ticketNotif.id || (it.referenceId == activeBooking.id && it.type == "ticket") }) {
                        list.add(ticketNotif)
                    }
                }
                list.addAll(rawSnapshot)

                val visibleList = list.filter { notif ->
                    !NotificationRepository.localDeletedNotifIds.contains(notif.id) &&
                    notif.isVisibleFor(uid)
                }
                val unreadCount = visibleList.count { notif ->
                    !NotificationRepository.localReadNotifIds.contains(notif.id) &&
                    notif.isUnreadBy(uid)
                }
                visibleList to unreadCount
            }
            _uiState.update { it.copy(notifications = visible, unreadCount = unread) }
        }
    }

    fun markNotificationAsRead(notificationId: String) {
        val uid = _uiState.value.userId ?: ""
        NotificationRepository.localReadNotifIds.add(notificationId)
        val updatedNotifications = _uiState.value.notifications.map { notif ->
            if (notif.id == notificationId) {
                if (uid.isNotBlank() && !notif.readByUserIds.contains(uid)) {
                    notif.copy(readByUserIds = notif.readByUserIds + uid)
                } else notif
            } else notif
        }
        val unread = updatedNotifications.count { notif ->
            !NotificationRepository.localReadNotifIds.contains(notif.id) &&
            notif.isUnreadBy(uid)
        }
        _uiState.update { it.copy(notifications = updatedNotifications, unreadCount = unread) }
        viewModelScope.launch {
            notificationRepo.markAsRead(notificationId, uid)
        }
    }

    fun markAllNotificationsAsRead() {
        val uid = _uiState.value.userId ?: ""
        val ids = _uiState.value.notifications.map { it.id }
        NotificationRepository.localReadNotifIds.addAll(ids)
        val updatedNotifications = _uiState.value.notifications.map { notif ->
            if (uid.isNotBlank() && !notif.readByUserIds.contains(uid)) {
                notif.copy(readByUserIds = notif.readByUserIds + uid)
            } else notif
        }
        _uiState.update { it.copy(notifications = updatedNotifications, unreadCount = 0) }
        viewModelScope.launch {
            notificationRepo.markAllAsRead(uid, ids)
        }
    }

    fun deleteNotification(notificationId: String) {
        val uid = _uiState.value.userId ?: ""
        NotificationRepository.localDeletedNotifIds.add(notificationId)
        val updatedNotifications = _uiState.value.notifications.filter { it.id != notificationId }
        val unread = updatedNotifications.count { notif ->
            !NotificationRepository.localReadNotifIds.contains(notif.id) &&
            notif.isUnreadBy(uid)
        }
        _uiState.update { it.copy(notifications = updatedNotifications, unreadCount = unread) }
        viewModelScope.launch {
            notificationRepo.deleteNotificationForUser(notificationId, uid)
        }
    }

    private fun computeHomePrices(mountains: List<Mountain>, schedules: List<Schedule>): Map<String, Double> {
        val priceMap = mutableMapOf<String, Double>()
        for (m in mountains) {
            val matchingSchedules = schedules.filter { s ->
                s.mountainId.equals(m.id, ignoreCase = true) ||
                (s.mountainId.isNotBlank() && s.mountainId.equals(m.slug, ignoreCase = true)) ||
                (s.mountainId.isNotBlank() && m.name.contains(s.mountainId, ignoreCase = true)) ||
                (s.mountainId.isNotBlank() && s.mountainId.contains(m.name, ignoreCase = true))
            }
            val minPrice = matchingSchedules.map { it.price }.filter { it > 0 }.minOrNull()
            if (minPrice != null && minPrice > 0) {
                priceMap[m.id] = minPrice
                priceMap[m.name.lowercase()] = minPrice
                if (m.slug.isNotBlank()) priceMap[m.slug.lowercase()] = minPrice
            } else {
                val fallback = getMountainPrice(m).toDouble()
                priceMap[m.id] = fallback
                priceMap[m.name.lowercase()] = fallback
                if (m.slug.isNotBlank()) priceMap[m.slug.lowercase()] = fallback
            }
        }
        for (s in schedules) {
            if (s.mountainId.isNotBlank() && s.price > 0) {
                val existing = priceMap[s.mountainId]
                if (existing == null || s.price < existing) {
                    priceMap[s.mountainId] = s.price
                    priceMap[s.mountainId.lowercase()] = s.price
                }
            }
        }
        return priceMap
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        if (query.isBlank()) {
            filterSearch()
        } else {
            searchDebounceJob = viewModelScope.launch {
                delay(120)
                filterSearch()
            }
        }
    }

    fun selectDifficulty(difficulty: String) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
        filterSearch()
    }

    fun clearSearch() {
        searchDebounceJob?.cancel()
        _uiState.update { it.copy(searchQuery = "", selectedDifficulty = "Semua") }
        filterSearch()
    }

    private fun filterSearch() {
        val state = _uiState.value
        val mountainsSnapshot = state.allMountains
        val query = state.searchQuery.trim()
        val difficulty = state.selectedDifficulty
        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            val matched = withContext(AppDispatchers.default) {
                mountainsSnapshot.filter {
                    (query.isBlank() || it.name.contains(query, true) || it.location.contains(query, true) || it.province.contains(query, true)) &&
                        (difficulty == "Semua" || it.difficulty == difficulty)
                }
            }
            _uiState.update { it.copy(searchResults = matched) }
        }
    }
}

internal fun computeHomeQuotas(
    mountains: List<Mountain>,
    schedules: List<Schedule>,
    today: LocalDate
): Map<String, Int> {
    val quotaMap = mutableMapOf<String, Int>()
    for (m in mountains) {
        val matchingSchedules = schedules.filter { s ->
            s.mountainId.equals(m.id, ignoreCase = true) ||
            (s.mountainId.isNotBlank() && s.mountainId.equals(m.slug, ignoreCase = true)) ||
            (s.mountainId.isNotBlank() && m.name.contains(s.mountainId, ignoreCase = true)) ||
            (s.mountainId.isNotBlank() && s.mountainId.contains(m.name, ignoreCase = true))
        }
        if (matchingSchedules.isNotEmpty()) {
            val upcoming = matchingSchedules.filter { !it.isPast(today) }
            val relevant = if (upcoming.isNotEmpty()) upcoming else matchingSchedules
            val remaining = relevant
                .filter { it.status == "open" }
                .sumOf { it.availableQuota }
            quotaMap[m.id] = remaining
            quotaMap[m.id.lowercase()] = remaining
            quotaMap[m.name.lowercase()] = remaining
            if (m.slug.isNotBlank()) quotaMap[m.slug.lowercase()] = remaining
        }
    }
    return quotaMap
}
