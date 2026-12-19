package com.example.gosummit.data.repository

import com.example.gosummit.FirebaseManager
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.AppNotification
import com.example.gosummit.domain.model.NotificationSettings
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

open class NotificationRepository(
    private val firestore: FirebaseFirestore? = null
) {
    private val db: FirebaseFirestore
        get() = firestore ?: FirebaseManager.db

    companion object {
        // Local in-memory caches to guarantee instant responsiveness
        val localReadNotifIds = mutableSetOf<String>()
        val localDeletedNotifIds = mutableSetOf<String>()
        var cachedSettings = NotificationSettings()
    }

    open fun getNotifications(): Flow<Resource<List<AppNotification>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("notifications")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Fallback to initial default notifications if error or offline
                    trySend(Resource.Success(getInitialNotifications()))
                } else {
                    val list = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(AppNotification::class.java)?.copy(id = doc.id)
                    }.orEmpty()

                    if (list.isEmpty()) {
                        trySend(Resource.Success(getInitialNotifications()))
                    } else {
                        trySend(Resource.Success(list))
                    }
                }
            }
        awaitClose { listener.remove() }
    }

    open fun getNotificationSettings(): Flow<Resource<NotificationSettings>> = callbackFlow {
        val listener = db.collection("settings").document("notifications")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) {
                    trySend(Resource.Success(cachedSettings))
                } else {
                    val settings = snapshot.toObject(NotificationSettings::class.java) ?: NotificationSettings()
                    cachedSettings = settings
                    trySend(Resource.Success(settings))
                }
            }
        awaitClose { listener.remove() }
    }

    open fun saveNotificationSettings(settings: NotificationSettings): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            cachedSettings = settings
            db.collection("settings").document("notifications")
                .set(settings.copy(updatedAt = System.currentTimeMillis()))
                .await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal menyimpan pengaturan notifikasi", e))
        }
    }

    open fun sendNotification(notification: AppNotification): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        try {
            val docRef = if (notification.id.isNotBlank()) {
                db.collection("notifications").document(notification.id)
            } else {
                db.collection("notifications").document()
            }
            val toSave = notification.copy(
                id = docRef.id,
                createdAt = if (notification.createdAt > 0) notification.createdAt else System.currentTimeMillis()
            )
            docRef.set(toSave).await()
            emit(Resource.Success(docRef.id))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal mengirim notifikasi", e))
        }
    }

    open suspend fun markAsRead(notificationId: String, userId: String) {
        localReadNotifIds.add(notificationId)
        if (userId.isNotBlank()) {
            runCatching {
                db.collection("notifications").document(notificationId)
                    .update("readByUserIds", FieldValue.arrayUnion(userId))
                    .await()
            }
        }
    }

    open suspend fun markAllAsRead(userId: String, notificationIds: List<String>) {
        localReadNotifIds.addAll(notificationIds)
        if (userId.isNotBlank()) {
            notificationIds.forEach { id ->
                runCatching {
                    db.collection("notifications").document(id)
                        .update("readByUserIds", FieldValue.arrayUnion(userId))
                        .await()
                }
            }
        }
    }

    open suspend fun deleteNotificationForUser(notificationId: String, userId: String) {
        localDeletedNotifIds.add(notificationId)
        if (userId.isNotBlank()) {
            runCatching {
                db.collection("notifications").document(notificationId)
                    .update("deletedByUserIds", FieldValue.arrayUnion(userId))
                    .await()
            }
        }
    }

    open fun deleteNotificationByAdmin(notificationId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            db.collection("notifications").document(notificationId).delete().await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal menghapus notifikasi", e))
        }
    }

    private fun getInitialNotifications(): List<AppNotification> {
        val now = System.currentTimeMillis()
        return listOf(
            AppNotification(
                id = "init_weather_1",
                title = "Pembaruan Cuaca",
                message = "Pantau suhu puncak dan kecepatan angin sebelum mendaki",
                type = "weather",
                targetType = "all",
                createdAt = now - (24 * 60 * 1000) // 24 minutes ago
            ),
            AppNotification(
                id = "init_trail_1",
                title = "Jalur & Kuota Baru",
                message = "Kuota resmi Merbabu via Selo telah dibuka untuk musim ini",
                type = "mountain",
                targetType = "all",
                createdAt = now - (60 * 60 * 1000) // 1 hour ago
            ),
            AppNotification(
                id = "init_sop_1",
                title = "SOP Kelestarian Alam",
                message = "Wajib patuhi aturan Leave No Trace dan bawa sampah Anda turun",
                type = "announcement",
                targetType = "all",
                createdAt = now - (4 * 24 * 60 * 60 * 1000) // 4 days ago
            )
        )
    }
}

