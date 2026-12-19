package com.example.gosummit.core.notification

import android.content.Context
import com.example.gosummit.FirebaseManager
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.AppNotification
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

/**
 * Listens to Firestore `notifications` in real time while the app process is alive
 * and raises device notifications for any newly arriving notification created from
 * the Admin Dashboard or automatic triggers.
 */
object DeviceNotificationSyncManager {

    private var listenerRegistration: ListenerRegistration? = null
    private var isInitialSnapshot = true

    @Synchronized
    fun start(context: Context) {
        val appContext = context.applicationContext
        NotificationSyncPrefs.setSyncEnabled(appContext, true)
        NotificationWorkScheduler.schedulePeriodicSync(appContext)

        if (listenerRegistration != null) return

        val hasFirebase = try {
            FirebaseApp.getApps(appContext).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
        if (!hasFirebase) return

        isInitialSnapshot = true
        try {
            listenerRegistration = FirebaseManager.db.collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener

                    val currentUid = try {
                        FirebaseManager.auth.currentUser?.uid.orEmpty()
                    } catch (_: Throwable) {
                        ""
                    }

                    if (isInitialSnapshot) {
                        isInitialSnapshot = false
                        val initialDocs = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(AppNotification::class.java)?.copy(id = doc.id)
                        }
                        if (!NotificationSyncPrefs.hasCompletedInitialSync(appContext)) {
                            NotificationSyncPrefs.seedInitialSnapshot(
                                context = appContext,
                                existingIds = initialDocs.map { it.id }
                            )
                        } else {
                            // Catch up notifications that arrived while the app was closed
                            // before WorkManager picked them up.
                            val shownIds = NotificationSyncPrefs.getShownIds(appContext)
                            val lastNotifiedAt = NotificationSyncPrefs.getLastNotifiedAt(appContext)

                            initialDocs.sortedBy { it.createdAt }.forEach { notif ->
                                val shouldShow = NotificationSyncPolicy.shouldShowDeviceNotification(
                                    notification = notif,
                                    currentUid = currentUid,
                                    alreadyShownIds = shownIds,
                                    locallyDeletedIds = NotificationRepository.localDeletedNotifIds,
                                    locallyReadIds = NotificationRepository.localReadNotifIds,
                                    lastNotifiedAtMs = lastNotifiedAt,
                                    ignoreTimestampCheck = false
                                )
                                if (shouldShow) {
                                    DeviceNotificationHelper.showNotification(appContext, notif)
                                    NotificationSyncPrefs.markNotified(appContext, notif.id, notif.createdAt)
                                }
                            }
                            NotificationSyncPrefs.markIdsSeen(appContext, initialDocs.map { it.id })
                        }
                        return@addSnapshotListener
                    }

                    // Real-time additions while the app is active: ignore clock skew
                    val addedDocs = snapshot.documentChanges
                        .filter { it.type == DocumentChange.Type.ADDED }
                        .map { change ->
                            change.document.toObject(AppNotification::class.java).copy(id = change.document.id)
                        }
                        .sortedBy { it.createdAt }

                    addedDocs.forEach { notif ->
                        val shownIds = NotificationSyncPrefs.getShownIds(appContext)
                        val shouldShow = NotificationSyncPolicy.shouldShowDeviceNotification(
                            notification = notif,
                            currentUid = currentUid,
                            alreadyShownIds = shownIds,
                            locallyDeletedIds = NotificationRepository.localDeletedNotifIds,
                            locallyReadIds = NotificationRepository.localReadNotifIds,
                            lastNotifiedAtMs = NotificationSyncPrefs.getLastNotifiedAt(appContext),
                            ignoreTimestampCheck = true
                        )
                        if (shouldShow) {
                            DeviceNotificationHelper.showNotification(appContext, notif)
                            NotificationSyncPrefs.markNotified(appContext, notif.id, notif.createdAt)
                        } else {
                            NotificationSyncPrefs.markIdsSeen(appContext, listOf(notif.id))
                        }
                    }
                }
        } catch (_: Throwable) {
            listenerRegistration = null
        }
    }

    @Synchronized
    fun stop(context: Context? = null, isLogout: Boolean = false) {
        try {
            listenerRegistration?.remove()
        } catch (_: Throwable) {
        }
        listenerRegistration = null
        isInitialSnapshot = true

        if (context != null && isLogout) {
            val appContext = context.applicationContext
            NotificationSyncPrefs.resetSessionOnLogout(appContext)
            NotificationWorkScheduler.cancelSync(appContext)
        }
    }
}

