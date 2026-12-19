package com.example.gosummit

import com.example.gosummit.core.notification.NotificationSyncPolicy
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.AppNotification
import com.example.gosummit.domain.model.NotificationSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NotificationSystemTest {

    @Before
    fun setUp() {
        NotificationRepository.localReadNotifIds.clear()
        NotificationRepository.localDeletedNotifIds.clear()
    }

    @Test
    fun testNotificationVisibilityForUsers() {
        val publicNotif = AppNotification(
            id = "notif_public",
            title = "Promo Tiket",
            message = "Diskon akhir pekan",
            targetType = "all"
        )
        val privateNotif = AppNotification(
            id = "notif_user1",
            title = "Tiket Terkonfirmasi",
            message = "Tiket Anda aktif",
            targetType = "user",
            targetUserId = "user_1"
        )

        // Public notif visible for user_1 and user_2
        assertTrue(publicNotif.isVisibleFor("user_1"))
        assertTrue(publicNotif.isVisibleFor("user_2"))

        // Private notif visible only for target user
        assertTrue(privateNotif.isVisibleFor("user_1"))
        assertFalse(privateNotif.isVisibleFor("user_2"))
    }

    @Test
    fun testNotificationReadAndBadgeCounting() {
        val userId = "user_123"
        val notif1 = AppNotification(id = "n1", title = "N1", message = "M1", readByUserIds = emptyList())
        val notif2 = AppNotification(id = "n2", title = "N2", message = "M2", readByUserIds = emptyList())
        val notifs = listOf(notif1, notif2)

        // Initially both are unread
        val initialUnread = notifs.count { it.isUnreadBy(userId) && !NotificationRepository.localReadNotifIds.contains(it.id) }
        assertEquals(2, initialUnread)

        // Mark notif1 as read locally
        NotificationRepository.localReadNotifIds.add("n1")
        val updatedUnread1 = notifs.count { it.isUnreadBy(userId) && !NotificationRepository.localReadNotifIds.contains(it.id) }
        assertEquals(1, updatedUnread1)

        // Mark remaining as read (Tandai semua dibaca)
        NotificationRepository.localReadNotifIds.add("n2")
        val updatedUnread2 = notifs.count { it.isUnreadBy(userId) && !NotificationRepository.localReadNotifIds.contains(it.id) }
        assertEquals(0, updatedUnread2) // Badge dot disappears when 0!
    }

    @Test
    fun testNotificationDeletionForUser() {
        val userId = "user_123"
        val notif = AppNotification(
            id = "notif_del",
            title = "Pemberitahuan",
            message = "Isi pesan",
            deletedByUserIds = listOf(userId)
        )

        assertFalse(notif.isVisibleFor(userId))
        assertTrue(notif.isDeletedBy(userId))
    }

    @Test
    fun testNotificationSettingsDefaultValues() {
        val settings = NotificationSettings()
        assertTrue("Auto notify new mountain should be enabled by default", settings.autoNotifyNewMountain)
        assertTrue("Auto notify new schedule should be enabled by default", settings.autoNotifyNewSchedule)
        assertTrue("Auto notify price change should be enabled by default", settings.autoNotifyPriceChange)
        assertTrue("Auto notify ticket confirmed should be enabled by default", settings.autoNotifyTicketConfirmed)
    }

    @Test
    fun testIndonesianFormattingForMountainPrefix() {
        val mountainName1 = "Gunung Agung"
        val cleanName1 = if (mountainName1.startsWith("Gunung", ignoreCase = true)) mountainName1 else "Gunung $mountainName1"
        assertEquals("Gunung Agung", cleanName1) // Prevent duplicate "Gunung Gunung Agung"

        val mountainName2 = "Merbabu"
        val cleanName2 = if (mountainName2.startsWith("Gunung", ignoreCase = true)) mountainName2 else "Gunung $mountainName2"
        assertEquals("Gunung Merbabu", cleanName2)
    }

    @Test
    fun testDeviceNotificationPolicyBroadcastAndDeduplication() {
        val now = 1_700_000_000_000L
        val broadcast = AppNotification(
            id = "bc_1",
            title = "Info Jalur",
            message = "Jalur Selo dibuka",
            type = "mountain",
            targetType = "all",
            createdAt = now
        )

        // New broadcast after baseline should show
        assertTrue(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = broadcast,
                currentUid = "user_1",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now - 10_000L
            )
        )

        // Same ID already shown should be skipped (no duplicate)
        assertFalse(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = broadcast,
                currentUid = "user_1",
                alreadyShownIds = setOf("bc_1"),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now - 10_000L
            )
        )

        // Broadcast visible for guest user (blank uid) too
        assertTrue(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = broadcast,
                currentUid = "",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now - 10_000L
            )
        )
    }

    @Test
    fun testDeviceNotificationPolicyTargetUserAndReadDeletedChecks() {
        val now = 1_700_000_000_000L
        val userNotif = AppNotification(
            id = "ticket_1",
            title = "Tiket Aktif",
            message = "Booking dikonfirmasi",
            type = "ticket",
            targetType = "user",
            targetUserId = "user_A",
            createdAt = now
        )

        // Matches target user
        assertTrue(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = userNotif,
                currentUid = "user_A",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now
            )
        )

        // Does NOT show for another user or blank uid
        assertFalse(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = userNotif,
                currentUid = "user_B",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now
            )
        )
        assertFalse(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = userNotif,
                currentUid = "",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now
            )
        )

        // Does NOT show if already read on server or locally deleted
        val readNotif = userNotif.copy(readByUserIds = listOf("user_A"))
        assertFalse(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = readNotif,
                currentUid = "user_A",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now
            )
        )
        assertFalse(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = userNotif,
                currentUid = "user_A",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = setOf("ticket_1"),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = now
            )
        )
    }

    @Test
    fun testDeviceNotificationPolicyClockSkewAndRealtimeOverride() {
        val deviceTime = 1_700_000_000_000L

        // Within 2 min tolerance -> still allowed
        val slightlyBehind = AppNotification(
            id = "n_skew",
            title = "Promo",
            message = "Diskon",
            targetType = "all",
            createdAt = deviceTime - 60_000L
        )
        assertTrue(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = slightlyBehind,
                currentUid = "u1",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = deviceTime,
                ignoreTimestampCheck = false
            )
        )

        // Very old notification -> blocked when ignoreTimestampCheck = false
        val oldNotif = slightlyBehind.copy(id = "n_old", createdAt = deviceTime - 10 * 60_000L)
        assertFalse(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = oldNotif,
                currentUid = "u1",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = deviceTime,
                ignoreTimestampCheck = false
            )
        )

        // Real-time Firestore ADDED event overrides timestamp check
        assertTrue(
            NotificationSyncPolicy.shouldShowDeviceNotification(
                notification = oldNotif,
                currentUid = "u1",
                alreadyShownIds = emptySet(),
                locallyDeletedIds = emptySet(),
                locallyReadIds = emptySet(),
                lastNotifiedAtMs = deviceTime,
                ignoreTimestampCheck = true
            )
        )
    }
}

