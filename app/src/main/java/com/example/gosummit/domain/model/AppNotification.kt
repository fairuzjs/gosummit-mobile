package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppNotification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "info", // "promo", "announcement", "mountain", "schedule", "ticket", "weather"
    val targetType: String = "all", // "all" or "user"
    val targetUserId: String = "",
    val referenceId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val readByUserIds: List<String> = emptyList(),
    val deletedByUserIds: List<String> = emptyList()
) {
    fun isUnreadBy(userId: String): Boolean {
        return !readByUserIds.contains(userId)
    }

    fun isDeletedBy(userId: String): Boolean {
        return deletedByUserIds.contains(userId)
    }

    fun isVisibleFor(userId: String): Boolean {
        if (isDeletedBy(userId)) return false
        return targetType == "all" || targetUserId == userId
    }
}

@Immutable
data class NotificationSettings(
    val autoNotifyNewMountain: Boolean = true,
    val autoNotifyNewSchedule: Boolean = true,
    val autoNotifyPriceChange: Boolean = true,
    val autoNotifyTicketConfirmed: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

