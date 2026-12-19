package com.example.gosummit.core.notification

import com.example.gosummit.domain.model.AppNotification

/**
 * Pure filtering & deduplication rules for deciding whether an [AppNotification]
 * from Firestore should be raised as an Android system/device notification.
 */
object NotificationSyncPolicy {

    /**
     * Allows up to 2 minutes of clock difference between the admin's device
     * that created the notification and the hiker's device checking it.
     */
    const val CLOCK_SKEW_TOLERANCE_MS: Long = 2 * 60 * 1000L

    fun shouldShowDeviceNotification(
        notification: AppNotification,
        currentUid: String,
        alreadyShownIds: Set<String>,
        locallyDeletedIds: Set<String>,
        locallyReadIds: Set<String>,
        lastNotifiedAtMs: Long,
        ignoreTimestampCheck: Boolean = false
    ): Boolean {
        if (notification.id.isBlank()) return false
        if (notification.title.isBlank() && notification.message.isBlank()) return false
        if (alreadyShownIds.contains(notification.id)) return false
        if (locallyDeletedIds.contains(notification.id)) return false
        if (locallyReadIds.contains(notification.id)) return false

        val isVisible = when (notification.targetType) {
            "all" -> currentUid.isBlank() || !notification.isDeletedBy(currentUid)
            "user" -> currentUid.isNotBlank() &&
                notification.targetUserId == currentUid &&
                !notification.isDeletedBy(currentUid)
            else -> false
        }
        if (!isVisible) return false

        if (currentUid.isNotBlank() && !notification.isUnreadBy(currentUid)) {
            return false
        }

        if (!ignoreTimestampCheck && lastNotifiedAtMs > 0L) {
            if (notification.createdAt < (lastNotifiedAtMs - CLOCK_SKEW_TOLERANCE_MS)) {
                return false
            }
        }

        return true
    }
}

