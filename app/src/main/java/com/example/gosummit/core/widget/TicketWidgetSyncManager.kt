package com.example.gosummit.core.widget

import android.content.Context
import com.example.gosummit.core.common.AppDispatchers
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Ticket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Coordinates updates between in-app payment/booking flows and the Home Screen Widget.
 * Executes SharedPreferences writes and AppWidgetManager Binder IPC off the Main Thread
 * and deduplicates unchanged snapshots so tab switches incur zero widget overhead.
 */
object TicketWidgetSyncManager {

    private val syncScope = CoroutineScope(SupervisorJob())
    private val syncMutex = Mutex()

    fun onPaymentSuccess(context: Context, ticket: Ticket, elevationMeters: Int = 0) {
        val appContext = context.applicationContext
        syncScope.launch {
            syncMutex.withLock {
                withContext(AppDispatchers.io) {
                    TicketWidgetPrefs.saveFromTicket(appContext, ticket, elevationMeters)
                    SummitTicketWidgetProvider.updateAllWidgets(appContext)
                }
            }
        }
    }

    fun syncFromTicketIfActive(context: Context, ticket: Ticket, elevationMeters: Int = 0) {
        if (ticket.ticketStatus != "valid") return
        val countdown = ClimbingCountdownHelper.calculate(ticket.climbingDate)
        if (countdown?.isPast == true) return

        val appContext = context.applicationContext
        syncScope.launch {
            syncMutex.withLock {
                withContext(AppDispatchers.io) {
                    val existing = TicketWidgetPrefs.getActiveTicket(appContext)
                    if (existing == null || existing.bookingId == ticket.bookingId || existing.ticketId == ticket.id) {
                        val changed = TicketWidgetPrefs.saveFromTicketIfChanged(appContext, ticket, elevationMeters)
                        if (changed) {
                            SummitTicketWidgetProvider.updateAllWidgets(appContext)
                        }
                    }
                }
            }
        }
    }

    fun syncFromConfirmedBooking(context: Context, booking: Booking?, elevationMeters: Int = 0) {
        val appContext = context.applicationContext
        syncScope.launch {
            syncMutex.withLock {
                withContext(AppDispatchers.io) {
                    val changed = if (booking != null && booking.bookingStatus == "confirmed") {
                        TicketWidgetPrefs.saveFromBookingIfChanged(appContext, booking, elevationMeters)
                    } else {
                        TicketWidgetPrefs.clearIfNotEmpty(appContext)
                    }
                    if (changed) {
                        SummitTicketWidgetProvider.updateAllWidgets(appContext)
                    }
                }
            }
        }
    }

    fun syncFromBookingsList(context: Context, bookings: List<Booking>) {
        val appContext = context.applicationContext
        syncScope.launch {
            syncMutex.withLock {
                withContext(AppDispatchers.io) {
                    val activeConfirmed = ClimbingCountdownHelper.selectActiveConfirmedBooking(
                        bookings = bookings,
                        today = LocalDate.now()
                    )
                    val changed = if (activeConfirmed != null && activeConfirmed.bookingStatus == "confirmed") {
                        TicketWidgetPrefs.saveFromBookingIfChanged(appContext, activeConfirmed, 0)
                    } else {
                        TicketWidgetPrefs.clearIfNotEmpty(appContext)
                    }
                    if (changed) {
                        SummitTicketWidgetProvider.updateAllWidgets(appContext)
                    }
                }
            }
        }
    }

    fun clearOnLogout(context: Context) {
        val appContext = context.applicationContext
        syncScope.launch {
            syncMutex.withLock {
                withContext(AppDispatchers.io) {
                    TicketWidgetPrefs.clear(appContext)
                    SummitTicketWidgetProvider.updateAllWidgets(appContext)
                }
            }
        }
    }
}
