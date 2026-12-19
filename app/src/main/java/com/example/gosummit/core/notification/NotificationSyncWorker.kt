package com.example.gosummit.core.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.gosummit.FirebaseManager
import com.example.gosummit.data.repository.NotificationRepository
import com.example.gosummit.domain.model.AppNotification
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/**
 * Periodically checks Firestore `notifications` in the background (when the app is closed)
 * and raises Android device notifications for unread broadcasts or personal alerts.
 */
class NotificationSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        if (!NotificationSyncPrefs.isSyncEnabled(context)) {
            return Result.success()
        }
        if (!DeviceNotificationHelper.hasNotificationPermission(context)) {
            return Result.success()
        }

        return try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            if (FirebaseApp.getApps(context).isEmpty()) {
                return Result.success()
            }

            val currentUid = try {
                FirebaseManager.auth.currentUser?.uid.orEmpty()
            } catch (_: Throwable) {
                ""
            }

            val snapshot = FirebaseManager.db.collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .await()

            val docs = snapshot.documents.mapNotNull { doc ->
                doc.toObject(AppNotification::class.java)?.copy(id = doc.id)
            }

            if (!NotificationSyncPrefs.hasCompletedInitialSync(context)) {
                NotificationSyncPrefs.seedInitialSnapshot(
                    context = context,
                    existingIds = docs.map { it.id }
                )
                return Result.success()
            }

            val shownIds = NotificationSyncPrefs.getShownIds(context)
            val lastNotifiedAt = NotificationSyncPrefs.getLastNotifiedAt(context)

            docs.sortedBy { it.createdAt }.forEach { notif ->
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
                    DeviceNotificationHelper.showNotification(context, notif)
                    NotificationSyncPrefs.markNotified(context, notif.id, notif.createdAt)
                }
            }

            NotificationSyncPrefs.markIdsSeen(context, docs.map { it.id })
            Result.success()
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.success()
        }
    }
}

object NotificationWorkScheduler {

    private const val UNIQUE_WORK_NAME = "gosummit_periodic_notification_sync"

    fun schedulePeriodicSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<NotificationSyncWorker>(
            15, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelSync(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(UNIQUE_WORK_NAME)
    }
}

