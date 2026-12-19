package com.example.gosummit.core.common

import android.content.Context
import android.content.SharedPreferences

enum class UtilityFeatureId {
    WEATHER,
    NEWS,
    HIKING_COST,
    CALCULATOR,
    BASECAMP_CONTACT,
    EARTHQUAKE,
    THERMAL_SAFETY,
    HIKING_TIME
}

const val MAX_HOME_PINNED_UTILITIES = 4

val DEFAULT_PINNED_UTILITIES: List<UtilityFeatureId> = listOf(
    UtilityFeatureId.WEATHER,
    UtilityFeatureId.NEWS,
    UtilityFeatureId.HIKING_COST,
    UtilityFeatureId.BASECAMP_CONTACT
)

fun sanitizePinnedUtilities(ids: List<UtilityFeatureId>): List<UtilityFeatureId> {
    val clean = ids.distinct().take(MAX_HOME_PINNED_UTILITIES)
    return clean.ifEmpty { DEFAULT_PINNED_UTILITIES }
}

fun serializePinnedUtilities(ids: List<UtilityFeatureId>): String =
    sanitizePinnedUtilities(ids).joinToString(",") { it.name }

fun parsePinnedUtilities(raw: String?): List<UtilityFeatureId> {
    if (raw == null) return DEFAULT_PINNED_UTILITIES
    val parsed = raw.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .mapNotNull { token -> UtilityFeatureId.entries.firstOrNull { it.name == token } }
        .distinct()
        .take(MAX_HOME_PINNED_UTILITIES)
    return parsed.ifEmpty { DEFAULT_PINNED_UTILITIES }
}

fun movePinnedUtility(
    current: List<UtilityFeatureId>,
    index: Int,
    delta: Int
): List<UtilityFeatureId> {
    val targetIndex = index + delta
    if (index !in current.indices || targetIndex !in current.indices || index == targetIndex) {
        return current
    }
    val mutable = current.toMutableList()
    val item = mutable.removeAt(index)
    mutable.add(targetIndex, item)
    return mutable
}

fun removePinnedUtility(
    current: List<UtilityFeatureId>,
    id: UtilityFeatureId
): List<UtilityFeatureId> {
    if (current.size <= 1 || id !in current) return current
    return current.filterNot { it == id }
}

fun addPinnedUtility(
    current: List<UtilityFeatureId>,
    id: UtilityFeatureId
): List<UtilityFeatureId> {
    if (id in current || current.size >= MAX_HOME_PINNED_UTILITIES) return current
    return current + id
}

/**
 * Local SharedPreferences persistence for user-customized Home utility shortcuts.
 * Stores up to [MAX_HOME_PINNED_UTILITIES] ordered feature IDs so the user can
 * choose which utilities appear alongside "Lihat Semua" on HomeScreen.
 */
object HomeUtilityPrefs {
    private const val PREF_NAME = "gosummit_home_utility_prefs"
    private const val KEY_PINNED_IDS = "pinned_utility_ids"

    private val lock = Any()
    @Volatile
    private var cachedPinned: List<UtilityFeatureId>? = null

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getPinnedUtilities(context: Context): List<UtilityFeatureId> = synchronized(lock) {
        cachedPinned?.let { return@synchronized it }
        val raw = runCatching { prefs(context).getString(KEY_PINNED_IDS, null) }.getOrNull()
        val resolved = parsePinnedUtilities(raw)
        cachedPinned = resolved
        resolved
    }

    fun savePinnedUtilities(
        context: Context,
        ids: List<UtilityFeatureId>
    ): List<UtilityFeatureId> = synchronized(lock) {
        val sanitized = sanitizePinnedUtilities(ids)
        cachedPinned = sanitized
        runCatching {
            prefs(context).edit()
                .putString(KEY_PINNED_IDS, serializePinnedUtilities(sanitized))
                .apply()
        }
        sanitized
    }

    fun resetToDefault(context: Context): List<UtilityFeatureId> =
        savePinnedUtilities(context, DEFAULT_PINNED_UTILITIES)
}
