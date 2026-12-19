package com.example.gosummit.core.common

import android.content.Context
import android.content.SharedPreferences
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.ResolvedOriginPost

/**
 * Local SharedPreferences cache for user-customized Posko Asal (origin basecamp & gate),
 * keyed by ticketId and bookingId so customizations persist even in demo/offline sessions.
 */
object OriginPostPrefs {

    private const val PREF_NAME = "gosummit_origin_post_prefs"
    private val lock = Any()
    private val memoryCache = HashMap<String, ResolvedOriginPost?>()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveOriginPost(
        context: Context,
        ticketId: String,
        bookingId: String,
        post: ResolvedOriginPost
    ) = synchronized(lock) {
        val normalized = ResolvedOriginPost(
            code = OriginPostCatalog.sanitizeThreeLetterCode(post.code).ifBlank {
                OriginPostCatalog.suggestThreeLetterCode(post.name)
            },
            name = post.name.trim(),
            gate = post.gate.trim().uppercase().ifBlank { "POSKO 01" }
        )

        if (ticketId.isNotBlank()) memoryCache["ticket_$ticketId"] = normalized
        if (bookingId.isNotBlank()) memoryCache["booking_$bookingId"] = normalized

        val editor = prefs(context).edit()
        val payload = listOf(normalized.code, normalized.name, normalized.gate).joinToString("|")

        if (ticketId.isNotBlank()) editor.putString("ticket_$ticketId", payload)
        if (bookingId.isNotBlank()) editor.putString("booking_$bookingId", payload)
        editor.apply()
    }

    fun getOriginPost(
        context: Context,
        ticketId: String,
        bookingId: String
    ): ResolvedOriginPost? = synchronized(lock) {
        val ticketKey = if (ticketId.isNotBlank()) "ticket_$ticketId" else null
        val bookingKey = if (bookingId.isNotBlank()) "booking_$bookingId" else null

        if (ticketKey != null && memoryCache.containsKey(ticketKey)) {
            val cached = memoryCache[ticketKey]
            if (cached != null) return@synchronized cached
        }
        if (bookingKey != null && memoryCache.containsKey(bookingKey)) {
            return@synchronized memoryCache[bookingKey]
        }

        val sp = prefs(context)
        val matchedFromTicket = ticketKey?.let { sp.getString(it, null) }
        val matchedFromBooking = bookingKey?.let { sp.getString(it, null) }
        val raw = matchedFromTicket ?: matchedFromBooking
        if (raw == null) {
            if (ticketKey != null) memoryCache[ticketKey] = null
            if (bookingKey != null) memoryCache[bookingKey] = null
            return@synchronized null
        }

        val parts = raw.split("|", limit = 3)
        if (parts.size < 3) return@synchronized null
        val code = parts[0].trim()
        val name = parts[1].trim()
        val gate = parts[2].trim()
        if (name.isBlank()) return@synchronized null

        val resolved = ResolvedOriginPost(
            code = code.ifBlank { OriginPostCatalog.suggestThreeLetterCode(name) },
            name = name,
            gate = gate.ifBlank { "POSKO 01" }
        )
        if (ticketKey != null) memoryCache[ticketKey] = resolved
        if (bookingKey != null) memoryCache[bookingKey] = resolved
        resolved
    }
}

