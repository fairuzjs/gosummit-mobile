package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import java.time.LocalDate

@Immutable
@IgnoreExtraProperties
data class Schedule(
    val id: String = "",
    val mountainId: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val price: Double = 0.0,
    val capacity: Int = 0,
    val reservedCount: Int = 0,
    val confirmedCount: Int = 0,
    val status: String = "open", // "open", "full", "closed"
    val bookingDeadline: String = "",
    @get:PropertyName("isDeleted") @set:PropertyName("isDeleted")
    var isDeleted: Boolean = false,
    val deletedAt: Long = 0L,
    val deletedBy: String = "",
    val deletionReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val availableQuota: Int
        get() = (capacity - reservedCount - confirmedCount).coerceAtLeast(0)

    val isAvailable: Boolean
        get() = !isDeleted && status == "open" && availableQuota > 0 && !isPast()

    fun isPast(today: LocalDate = adminToday()): Boolean {
        val targetDate = parseAdminScheduleDate(endDate.takeIf { it.isNotBlank() } ?: startDate)
            ?: parseAdminScheduleDate(startDate)
        return targetDate != null && targetDate.isBefore(today)
    }
}
