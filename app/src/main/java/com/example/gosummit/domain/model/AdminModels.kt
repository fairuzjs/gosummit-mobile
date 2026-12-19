package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties

@Immutable
data class DashboardStats(
    val totalMountains: Int = 0,
    val activeMountains: Int = 0,
    val inactiveMountains: Int = 0,
    val totalSchedules: Int = 0,
    val openSchedules: Int = 0,
    val fullSchedules: Int = 0,
    val closedSchedules: Int = 0,
    val totalCapacity: Int = 0,
    val totalBooked: Int = 0,
    val totalAvailableQuota: Int = 0,
    val bookingStats: AdminBookingStats = AdminBookingStats()
)

@Immutable
data class AdminBookingStats(
    val totalBookings: Int = 0,
    val pendingCount: Int = 0,
    val confirmedCount: Int = 0,
    val cancelledCount: Int = 0,
    val expiredCount: Int = 0,
    val totalRevenue: Double = 0.0
)

@Immutable
sealed interface OperationalScope {
    data object GlobalAdmin : OperationalScope

    @Immutable
    data class Basecamp(
        val managedMountainIds: Set<String>
    ) : OperationalScope

    val isGlobalAdmin: Boolean
        get() = this is GlobalAdmin

    val isBasecamp: Boolean
        get() = this is Basecamp

    fun allowsMountain(mountainId: String): Boolean = when (this) {
        GlobalAdmin -> true
        is Basecamp -> mountainId.isNotBlank() && mountainId in managedMountainIds
    }
}

@Immutable
data class TicketVerificationLookup(
    val ticket: Ticket,
    val booking: Booking? = null,
    val isAllowedInScope: Boolean = true,
    val isDateMismatchWarning: Boolean = false,
    val dateWarningMessage: String? = null
)

@Immutable
@IgnoreExtraProperties
data class AdminAuditLog(
    val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val actorName: String = "",
    val actorRole: String = "admin", // "admin" or "basecamp_manager"
    val mountainId: String = "",
    val action: String = "", // e.g., "DELETE_BOOKING", "CHECKIN_TICKET", "CHECKOUT_TICKET", "ASSIGN_BASECAMP_ROLE"
    val targetType: String = "", // "booking", "mountain", "schedule", "user", "ticket"
    val targetId: String = "",
    val targetLabel: String = "",
    val reason: String = "",
    val metadata: Map<String, String> = emptyMap(),
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
data class BookingDeleteImpact(
    val bookingIds: List<String> = emptyList(),
    val pendingCount: Int = 0,
    val confirmedCount: Int = 0,
    val completedCount: Int = 0,
    val cancelledOrExpiredCount: Int = 0,
    val totalQuotaToRelease: Int = 0,
    val linkedTicketsCount: Int = 0
)

@Immutable
data class MountainDeleteImpact(
    val mountainId: String = "",
    val mountainName: String = "",
    val totalSchedulesCount: Int = 0,
    val activeBookingsCount: Int = 0,
    val historicalBookingsCount: Int = 0
) {
    val isBlocked: Boolean get() = activeBookingsCount > 0
}

@Immutable
data class ScheduleDeleteImpact(
    val scheduleIds: List<String> = emptyList(),
    val blockedScheduleIds: List<String> = emptyList(),
    val totalReservedAndConfirmedQuota: Int = 0,
    val activeBookingsCount: Int = 0,
    val historicalBookingsCount: Int = 0
) {
    val isBlocked: Boolean get() = totalReservedAndConfirmedQuota > 0 || activeBookingsCount > 0 || blockedScheduleIds.isNotEmpty()
}

@Immutable
data class UserDeleteImpact(
    val userId: String = "",
    val totalBookings: Int = 0,
    val activePendingCount: Int = 0,
    val activeConfirmedCount: Int = 0,
    val completedCount: Int = 0,
    val cancelledOrExpiredCount: Int = 0,
    val totalQuotaToRelease: Int = 0
) {
    val activeBookingsCount: Int get() = activePendingCount + activeConfirmedCount
}

object AdminConstants {
    val USER_STATUS_FILTERS = listOf(
        "all" to "Semua",
        "active" to "Aktif",
        "banned" to "Dibanned",
        "deleted" to "Dihapus",
        "basecamp_manager" to "Basecamp",
        "admin" to "Admin"
    )

    val INDONESIA_PROVINCES = listOf(
        "Aceh",
        "Sumatera Utara",
        "Sumatera Barat",
        "Riau",
        "Kepulauan Riau",
        "Jambi",
        "Sumatera Selatan",
        "Bangka Belitung",
        "Bengkulu",
        "Lampung",
        "DKI Jakarta",
        "Jawa Barat",
        "Banten",
        "Jawa Tengah",
        "DI Yogyakarta",
        "Jawa Timur",
        "Bali",
        "Nusa Tenggara Barat",
        "Nusa Tenggara Timur",
        "Kalimantan Barat",
        "Kalimantan Tengah",
        "Kalimantan Selatan",
        "Kalimantan Timur",
        "Kalimantan Utara",
        "Sulawesi Utara",
        "Gorontalo",
        "Sulawesi Tengah",
        "Sulawesi Barat",
        "Sulawesi Selatan",
        "Sulawesi Tenggara",
        "Maluku",
        "Maluku Utara",
        "Papua",
        "Papua Barat",
        "Papua Selatan",
        "Papua Tengah",
        "Papua Pegunungan",
        "Papua Barat Daya"
    )

    val DIFFICULTIES = listOf("Mudah", "Sedang", "Sangat Sulit")

    val SCHEDULE_STATUSES = listOf(
        "open" to "Buka (Open)",
        "full" to "Penuh (Full)",
        "closed" to "Tutup (Closed)"
    )

    val BOOKING_STATUSES = listOf(
        "Semua" to "Semua",
        "pending_payment" to "Menunggu Bayar",
        "confirmed" to "Terkonfirmasi",
        "completed" to "Selesai",
        "cancelled" to "Dibatalkan",
        "expired" to "Kedaluwarsa"
    )
}
