package com.example.gosummit.core.notification

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists device notification sync state so historical notifications are not spammed
 * on first launch and the same notification ID is never raised twice across
 * foreground listener and background WorkManager runs.
 */
object NotificationSyncPrefs {

    private const val PREF_NAME = "gosummit_device_notif_sync"
    private const val KEY_SYNC_ENABLED = "sync_enabled"
    private const val KEY_INITIAL_SYNC_DONE = "initial_sync_done"
    private const val KEY_LAST_NOTIFIED_AT = "last_notified_at"
    private const val KEY_SHOWN_IDS = "shown_notif_ids"
    private const val MAX_STORED_IDS = 150
    private const val DELIMITER = "|"

    private val lock = Any()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isSyncEnabled(context: Context): Boolean = synchronized(lock) {
        prefs(context).getBoolean(KEY_SYNC_ENABLED, false)
    }

    fun setSyncEnabled(context: Context, enabled: Boolean) = synchronized(lock) {
        prefs(context).edit().putBoolean(KEY_SYNC_ENABLED, enabled).apply()
    }

    fun hasCompletedInitialSync(context: Context): Boolean = synchronized(lock) {
        prefs(context).getBoolean(KEY_INITIAL_SYNC_DONE, false)
    }

    fun getLastNotifiedAt(context: Context): Long = synchronized(lock) {
        prefs(context).getLong(KEY_LAST_NOTIFIED_AT, 0L)
    }

    fun getShownIds(context: Context): Set<String> = synchronized(lock) {
        readOrderedIds(prefs(context)).toSet()
    }

    fun seedInitialSnapshot(
        context: Context,
        existingIds: Collection<String>,
        nowMs: Long = System.currentTimeMillis()
    ) = synchronized(lock) {
        val sp = prefs(context)
        val ordered = readOrderedIds(sp).toMutableList()
        existingIds.forEach { id ->
            if (id.isNotBlank() && !ordered.contains(id)) {
                ordered.add(id)
            }
        }
        val trimmed = ordered.takeLast(MAX_STORED_IDS)
        val currentLast = sp.getLong(KEY_LAST_NOTIFIED_AT, 0L)
        sp.edit()
            .putBoolean(KEY_INITIAL_SYNC_DONE, true)
            .putLong(KEY_LAST_NOTIFIED_AT, maxOf(currentLast, nowMs))
            .putString(KEY_SHOWN_IDS, trimmed.joinToString(DELIMITER))
            .apply()
    }

    fun markIdsSeen(context: Context, ids: Collection<String>) = synchronized(lock) {
        if (ids.isEmpty()) return@synchronized
        val sp = prefs(context)
        val ordered = readOrderedIds(sp).toMutableList()
        var changed = false
        ids.forEach { id ->
            if (id.isNotBlank() && !ordered.contains(id)) {
                ordered.add(id)
                changed = true
            }
        }
        if (changed) {
            val trimmed = ordered.takeLast(MAX_STORED_IDS)
            sp.edit().putString(KEY_SHOWN_IDS, trimmed.joinToString(DELIMITER)).apply()
        }
    }

    fun markNotified(
        context: Context,
        notificationId: String,
        createdAtMs: Long
    ) = synchronized(lock) {
        val sp = prefs(context)
        val ordered = readOrderedIds(sp).toMutableList()
        if (notificationId.isNotBlank()) {
            ordered.remove(notificationId)
            ordered.add(notificationId)
        }
        val trimmed = ordered.takeLast(MAX_STORED_IDS)
        val currentLast = sp.getLong(KEY_LAST_NOTIFIED_AT, 0L)
        sp.edit()
            .putBoolean(KEY_INITIAL_SYNC_DONE, true)
            .putLong(KEY_LAST_NOTIFIED_AT, maxOf(currentLast, createdAtMs, System.currentTimeMillis()))
            .putString(KEY_SHOWN_IDS, trimmed.joinToString(DELIMITER))
            .apply()
    }

    fun resetSessionOnLogout(context: Context) = synchronized(lock) {
        prefs(context).edit()
            .putBoolean(KEY_SYNC_ENABLED, false)
            .putBoolean(KEY_INITIAL_SYNC_DONE, false)
            .putLong(KEY_LAST_NOTIFIED_AT, 0L)
            .remove(KEY_SHOWN_IDS)
            .apply()
    }

    private fun readOrderedIds(sp: SharedPreferences): List<String> {
        val raw = sp.getString(KEY_SHOWN_IDS, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(DELIMITER).filter { it.isNotBlank() }
    }
}

