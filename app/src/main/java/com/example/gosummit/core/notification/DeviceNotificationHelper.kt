package com.example.gosummit.core.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.gosummit.MainActivity
import com.example.gosummit.R
import com.example.gosummit.domain.model.AppNotification

data class NotificationNavAction(
    val notificationId: String,
    val type: String,
    val referenceId: String
)

object DeviceNotificationHelper {

    const val CHANNEL_TICKET = "gosummit_ticket"
    const val CHANNEL_TRAIL_WEATHER = "gosummit_trail_weather"
    const val CHANNEL_BROADCAST = "gosummit_broadcast"

    const val EXTRA_NOTIF_ID = "extra_gosummit_notif_id"
    const val EXTRA_NOTIF_TYPE = "extra_gosummit_notif_type"
    const val EXTRA_NOTIF_REF_ID = "extra_gosummit_notif_ref_id"

    private const val ACCENT_COLOR_INT = 0xFF1E56A0.toInt()

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val ticketChannel = NotificationChannel(
            CHANNEL_TICKET,
            "Tiket & Booking",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Konfirmasi tiket pendakian dan pembaruan status booking"
            enableVibration(true)
        }

        val trailWeatherChannel = NotificationChannel(
            CHANNEL_TRAIL_WEATHER,
            "Info Jalur & Cuaca",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Informasi pembukaan jalur, kuota pendakian, gunung baru, dan cuaca"
            enableVibration(true)
        }

        val broadcastChannel = NotificationChannel(
            CHANNEL_BROADCAST,
            "Pengumuman & Promo",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Siaran pengumuman resmi dan promo GoSummit dari admin"
            enableVibration(true)
        }

        manager.createNotificationChannels(
            listOf(ticketChannel, trailWeatherChannel, broadcastChannel)
        )
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun extractNavAction(intent: Intent?): NotificationNavAction? {
        if (intent == null) return null
        val type = intent.getStringExtra(EXTRA_NOTIF_TYPE) ?: return null
        val notifId = intent.getStringExtra(EXTRA_NOTIF_ID).orEmpty()
        val refId = intent.getStringExtra(EXTRA_NOTIF_REF_ID).orEmpty()
        return NotificationNavAction(
            notificationId = notifId,
            type = type,
            referenceId = refId
        )
    }

    fun clearNavExtras(intent: Intent?) {
        intent?.removeExtra(EXTRA_NOTIF_ID)
        intent?.removeExtra(EXTRA_NOTIF_TYPE)
        intent?.removeExtra(EXTRA_NOTIF_REF_ID)
    }

    @SuppressLint("MissingPermission")
    fun showNotification(context: Context, notification: AppNotification) {
        if (!hasNotificationPermission(context)) return

        val appContext = context.applicationContext
        createChannels(appContext)

        val channelId = when (notification.type) {
            "ticket" -> CHANNEL_TICKET
            "weather", "mountain", "schedule" -> CHANNEL_TRAIL_WEATHER
            else -> CHANNEL_BROADCAST
        }

        val stableIntId = notification.id.hashCode()
        val tapIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTIF_ID, notification.id)
            putExtra(EXTRA_NOTIF_TYPE, notification.type)
            putExtra(EXTRA_NOTIF_REF_ID, notification.referenceId)
        }

        val pendingIntent = PendingIntent.getActivity(
            appContext,
            stableIntId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = notification.title.ifBlank { "GoSummit" }
        val message = notification.message.ifBlank { "Ada pembaruan informasi pendakian untuk Anda." }

        val builder = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ACCENT_COLOR_INT)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(appContext).notify(stableIntId, builder.build())
        } catch (_: SecurityException) {
            // Ignored if permission was revoked concurrently
        }
    }
}

