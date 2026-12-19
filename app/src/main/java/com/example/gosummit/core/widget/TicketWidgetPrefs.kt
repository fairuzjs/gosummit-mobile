package com.example.gosummit.core.widget

import android.content.Context
import android.content.SharedPreferences
import com.example.gosummit.core.common.OriginPostPrefs
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.Ticket

data class WidgetTicketSnapshot(
    val bookingId: String,
    val ticketId: String,
    val ticketCode: String,
    val mountainName: String,
    val climbingDate: String,
    val hikerName: String,
    val ticketQuantity: Int,
    val updatedAt: Long,
    val originPostCode: String = "",
    val originPostName: String = "",
    val originGate: String = "",
    val elevationMeters: Int = 0
) {
    val navigationTicketId: String
        get() = ticketId.ifBlank { bookingId }

    fun hasSameContent(other: WidgetTicketSnapshot?): Boolean {
        if (other == null) return false
        return bookingId == other.bookingId &&
            ticketId == other.ticketId &&
            ticketCode == other.ticketCode &&
            mountainName == other.mountainName &&
            climbingDate == other.climbingDate &&
            hikerName == other.hikerName &&
            ticketQuantity == other.ticketQuantity &&
            originPostCode == other.originPostCode &&
            originPostName == other.originPostName &&
            originGate == other.originGate &&
            elevationMeters == other.elevationMeters
    }
}

/**
 * Fast local SharedPreferences cache for the GoSummit Home Screen Widget.
 * Allows the launcher widget to render immediately without needing an active Firestore listener.
 */
object TicketWidgetPrefs {

    private const val PREF_NAME = "gosummit_ticket_widget_prefs"
    private const val KEY_BOOKING_ID = "booking_id"
    private const val KEY_TICKET_ID = "ticket_id"
    private const val KEY_TICKET_CODE = "ticket_code"
    private const val KEY_MOUNTAIN_NAME = "mountain_name"
    private const val KEY_CLIMBING_DATE = "climbing_date"
    private const val KEY_HIKER_NAME = "hiker_name"
    private const val KEY_TICKET_QUANTITY = "ticket_quantity"
    private const val KEY_UPDATED_AT = "updated_at"
    private const val KEY_ORIGIN_POST_CODE = "origin_post_code"
    private const val KEY_ORIGIN_POST_NAME = "origin_post_name"
    private const val KEY_ORIGIN_GATE = "origin_gate"
    private const val KEY_ELEVATION_METERS = "elevation_meters"

    private val lock = Any()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveSnapshot(context: Context, snapshot: WidgetTicketSnapshot) = synchronized(lock) {
        prefs(context).edit()
            .putString(KEY_BOOKING_ID, snapshot.bookingId)
            .putString(KEY_TICKET_ID, snapshot.ticketId)
            .putString(KEY_TICKET_CODE, snapshot.ticketCode)
            .putString(KEY_MOUNTAIN_NAME, snapshot.mountainName)
            .putString(KEY_CLIMBING_DATE, snapshot.climbingDate)
            .putString(KEY_HIKER_NAME, snapshot.hikerName)
            .putInt(KEY_TICKET_QUANTITY, snapshot.ticketQuantity)
            .putLong(KEY_UPDATED_AT, snapshot.updatedAt)
            .putString(KEY_ORIGIN_POST_CODE, snapshot.originPostCode)
            .putString(KEY_ORIGIN_POST_NAME, snapshot.originPostName)
            .putString(KEY_ORIGIN_GATE, snapshot.originGate)
            .putInt(KEY_ELEVATION_METERS, snapshot.elevationMeters)
            .apply()
    }

    fun saveSnapshotIfChanged(context: Context, snapshot: WidgetTicketSnapshot): Boolean = synchronized(lock) {
        val current = getActiveTicket(context)
        if (snapshot.hasSameContent(current)) return@synchronized false
        saveSnapshot(context, snapshot)
        true
    }

    fun saveFromTicketIfChanged(context: Context, ticket: Ticket, elevationMeters: Int = 0): Boolean {
        if (ticket.ticketStatus != "valid") return false
        val existing = getActiveTicket(context)
        val matched = existing?.takeIf {
            (ticket.bookingId.isNotBlank() && it.bookingId == ticket.bookingId) ||
                (ticket.id.isNotBlank() && it.ticketId == ticket.id)
        }
        val cachedOrigin = OriginPostPrefs.getOriginPost(context, ticket.id, ticket.bookingId)
        val safeMountain = ticket.mountainName.ifBlank { "Gunung Favorit" }

        val resolvedOrigin = OriginPostCatalog.resolveOriginPost(
            mountainName = safeMountain,
            storedCode = ticket.originPostCode
                .ifBlank { cachedOrigin?.code.orEmpty() }
                .ifBlank { matched?.originPostCode.orEmpty() },
            storedName = ticket.originPostName
                .ifBlank { cachedOrigin?.name.orEmpty() }
                .ifBlank { matched?.originPostName.orEmpty() },
            storedGate = ticket.originGate
                .ifBlank { cachedOrigin?.gate.orEmpty() }
                .ifBlank { matched?.originGate.orEmpty() }
        )

        val resolvedElevation = when {
            elevationMeters > 0 -> elevationMeters
            matched != null && matched.elevationMeters > 0 &&
                matched.mountainName.equals(safeMountain, ignoreCase = true) -> matched.elevationMeters
            else -> OriginPostCatalog.resolveDestinationRoute(safeMountain).elevationMeters
        }

        val candidate = WidgetTicketSnapshot(
            bookingId = ticket.bookingId,
            ticketId = ticket.id,
            ticketCode = ticket.ticketCode,
            mountainName = safeMountain,
            climbingDate = ticket.climbingDate,
            hikerName = ticket.hikerName.ifBlank { "Pendaki" },
            ticketQuantity = ticket.ticketQuantity.coerceAtLeast(1),
            updatedAt = System.currentTimeMillis(),
            originPostCode = resolvedOrigin.code,
            originPostName = resolvedOrigin.name,
            originGate = resolvedOrigin.gate,
            elevationMeters = resolvedElevation
        )
        return saveSnapshotIfChanged(context, candidate)
    }

    fun saveFromTicket(context: Context, ticket: Ticket, elevationMeters: Int = 0) {
        saveFromTicketIfChanged(context, ticket, elevationMeters)
    }

    fun saveFromBookingIfChanged(context: Context, booking: Booking, elevationMeters: Int = 0): Boolean {
        if (booking.bookingStatus != "confirmed") return false
        val existing = getActiveTicket(context)
        val matched = existing?.takeIf { it.bookingId == booking.id }
        val preservedTicketId = matched?.ticketId.orEmpty()
        val preservedTicketCode = matched?.ticketCode.orEmpty()
        val cachedOrigin = OriginPostPrefs.getOriginPost(context, preservedTicketId, booking.id)
        val safeMountain = booking.mountainName.ifBlank { "Gunung Favorit" }

        val resolvedOrigin = OriginPostCatalog.resolveOriginPost(
            mountainName = safeMountain,
            storedCode = cachedOrigin?.code?.takeIf { it.isNotBlank() }
                ?: booking.originPostCode.ifBlank { matched?.originPostCode.orEmpty() },
            storedName = cachedOrigin?.name?.takeIf { it.isNotBlank() }
                ?: booking.originPostName.ifBlank { matched?.originPostName.orEmpty() },
            storedGate = cachedOrigin?.gate?.takeIf { it.isNotBlank() }
                ?: booking.originGate.ifBlank { matched?.originGate.orEmpty() }
        )

        val resolvedElevation = when {
            elevationMeters > 0 -> elevationMeters
            matched != null && matched.elevationMeters > 0 &&
                matched.mountainName.equals(safeMountain, ignoreCase = true) -> matched.elevationMeters
            else -> OriginPostCatalog.resolveDestinationRoute(safeMountain).elevationMeters
        }

        val candidate = WidgetTicketSnapshot(
            bookingId = booking.id,
            ticketId = preservedTicketId,
            ticketCode = preservedTicketCode,
            mountainName = safeMountain,
            climbingDate = booking.climbingDate,
            hikerName = booking.hikerName.ifBlank { "Pendaki" },
            ticketQuantity = booking.ticketQuantity.coerceAtLeast(1),
            updatedAt = System.currentTimeMillis(),
            originPostCode = resolvedOrigin.code,
            originPostName = resolvedOrigin.name,
            originGate = resolvedOrigin.gate,
            elevationMeters = resolvedElevation
        )
        return saveSnapshotIfChanged(context, candidate)
    }

    fun saveFromBooking(context: Context, booking: Booking, elevationMeters: Int = 0) {
        saveFromBookingIfChanged(context, booking, elevationMeters)
    }

    fun getActiveTicket(context: Context): WidgetTicketSnapshot? = synchronized(lock) {
        val sp = prefs(context)
        val bookingId = sp.getString(KEY_BOOKING_ID, "").orEmpty()
        val ticketId = sp.getString(KEY_TICKET_ID, "").orEmpty()
        if (bookingId.isBlank() && ticketId.isBlank()) return@synchronized null

        WidgetTicketSnapshot(
            bookingId = bookingId,
            ticketId = ticketId,
            ticketCode = sp.getString(KEY_TICKET_CODE, "").orEmpty(),
            mountainName = sp.getString(KEY_MOUNTAIN_NAME, "").orEmpty(),
            climbingDate = sp.getString(KEY_CLIMBING_DATE, "").orEmpty(),
            hikerName = sp.getString(KEY_HIKER_NAME, "").orEmpty(),
            ticketQuantity = sp.getInt(KEY_TICKET_QUANTITY, 1),
            updatedAt = sp.getLong(KEY_UPDATED_AT, 0L),
            originPostCode = sp.getString(KEY_ORIGIN_POST_CODE, "").orEmpty(),
            originPostName = sp.getString(KEY_ORIGIN_POST_NAME, "").orEmpty(),
            originGate = sp.getString(KEY_ORIGIN_GATE, "").orEmpty(),
            elevationMeters = sp.getInt(KEY_ELEVATION_METERS, 0)
        )
    }

    fun clearIfNotEmpty(context: Context): Boolean = synchronized(lock) {
        if (getActiveTicket(context) == null) return@synchronized false
        prefs(context).edit().clear().apply()
        true
    }

    fun clear(context: Context) = synchronized(lock) {
        prefs(context).edit().clear().apply()
    }
}
