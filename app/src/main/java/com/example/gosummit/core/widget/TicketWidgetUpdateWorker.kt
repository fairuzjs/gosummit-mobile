package com.example.gosummit.core.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.gosummit.FirebaseManager
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Ticket
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * Refreshes the countdown numbers on pinned GoSummit widgets every 15 minutes
 * and syncs confirmed bookings & issued tickets from Firestore if authenticated and online.
 */
class TicketWidgetUpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        if (!TicketWidgetPinHelper.hasActiveWidgets(context)) {
            return Result.success()
        }

        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                val uid = FirebaseManager.auth.currentUser?.uid.orEmpty()
                if (uid.isNotBlank()) {
                    val snapshot = FirebaseManager.db.collection("bookings")
                        .whereEqualTo("userId", uid)
                        .get()
                        .await()

                    val bookings = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Booking::class.java)?.copy(id = doc.id)
                    }
                    val activeConfirmed = ClimbingCountdownHelper.selectActiveConfirmedBooking(
                        bookings = bookings,
                        today = LocalDate.now()
                    )
                    if (activeConfirmed != null) {
                        TicketWidgetPrefs.saveFromBooking(context, activeConfirmed)
                        try {
                            val ticketSnap = FirebaseManager.db.collection("tickets")
                                .whereEqualTo("bookingId", activeConfirmed.id)
                                .limit(1)
                                .get()
                                .await()
                            val ticket = ticketSnap.documents.firstOrNull()
                                ?.toObject(Ticket::class.java)
                                ?.copy(id = ticketSnap.documents.first().id)
                            if (ticket != null && ticket.ticketStatus == "valid") {
                                TicketWidgetPrefs.saveFromTicket(context, ticket)
                            }
                        } catch (_: Exception) {
                            // Booking snapshot already cached
                        }
                    } else {
                        TicketWidgetPrefs.clear(context)
                    }
                }
            }
        } catch (_: Exception) {
            // If offline or unreachable, still re-render countdown using cached snapshot
        }

        SummitTicketWidgetProvider.updateAllWidgets(context)
        return Result.success()
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "gosummit_ticket_widget_periodic"
        private const val IMMEDIATE_WORK_NAME = "gosummit_ticket_widget_immediate"

        fun schedulePeriodicUpdate(context: Context) {
            val request = PeriodicWorkRequestBuilder<TicketWidgetUpdateWorker>(
                15, TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun enqueueImmediateSync(context: Context) {
            val request = OneTimeWorkRequestBuilder<TicketWidgetUpdateWorker>().build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun cancelPeriodicUpdate(context: Context) {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(PERIODIC_WORK_NAME)
        }
    }
}
