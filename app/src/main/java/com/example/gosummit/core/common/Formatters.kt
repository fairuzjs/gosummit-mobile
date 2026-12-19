package com.example.gosummit.core.common

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

/**
 * Thread-safe cached number and date formatters to avoid repeated Locale/NumberFormat
 * allocations inside Composable lists and ViewModel mapping loops.
 */
object Formatters {
    val idLocale: Locale = Locale.forLanguageTag("id-ID")

    val displayDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", idLocale)

    private val integerFormatThreadLocal: ThreadLocal<NumberFormat> = ThreadLocal.withInitial {
        NumberFormat.getIntegerInstance(idLocale)
    }

    private val currencyFormatThreadLocal: ThreadLocal<NumberFormat> = ThreadLocal.withInitial {
        NumberFormat.getCurrencyInstance(idLocale)
    }

    private val timeWibFormatThreadLocal: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("HH:mm 'WIB'", idLocale)
    }

    private val shortDateFormatThreadLocal: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM yyyy", idLocale)
    }

    fun formatIntegerId(value: Number): String {
        return try {
            integerFormatThreadLocal.get()?.format(value) ?: value.toString()
        } catch (_: Exception) {
            value.toString()
        }
    }

    fun formatCurrencyId(value: Double): String {
        return try {
            currencyFormatThreadLocal.get()?.format(value) ?: "Rp ${value.toLong()}"
        } catch (_: Exception) {
            "Rp ${value.toLong()}"
        }
    }

    fun formatCompactRupiah(value: Double): String {
        return "Rp ${formatIntegerId(value.toLong())}"
    }

    fun formatTimeWib(epochMillis: Long): String {
        return try {
            timeWibFormatThreadLocal.get()?.format(Date(epochMillis)) ?: "2 Jam"
        } catch (_: Exception) {
            "2 Jam"
        }
    }

    fun formatShortDateId(epochMillis: Long): String {
        return try {
            shortDateFormatThreadLocal.get()?.format(Date(epochMillis)) ?: ""
        } catch (_: Exception) {
            ""
        }
    }
}
