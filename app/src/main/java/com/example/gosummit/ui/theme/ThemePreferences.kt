package com.example.gosummit.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * User-selectable application appearance mode.
 * Splash Screen and Auth flows intentionally stay Dark regardless of selection.
 */
enum class ThemeMode(
    val storageKey: String,
    val label: String,
    val subtitle: String
) {
    DARK(
        storageKey = "dark",
        label = "Gelap (Alpine Blue)",
        subtitle = "Tema gelap khas GoSummit, nyaman di malam hari & hemat daya"
    ),
    LIGHT(
        storageKey = "light",
        label = "Terang",
        subtitle = "Tampilan terang bersih & kontras tinggi untuk penggunaan luar ruangan"
    ),
    SYSTEM(
        storageKey = "system",
        label = "Ikuti Sistem",
        subtitle = "Menyesuaikan otomatis dengan pengaturan tema perangkat Android Anda"
    );

    companion object {
        fun fromStorageKey(key: String?): ThemeMode {
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: DARK
        }
    }
}

fun resolveIsDarkTheme(mode: ThemeMode, systemInDarkTheme: Boolean): Boolean {
    return when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemInDarkTheme
    }
}

object ThemeManager {
    private const val PREF_NAME = "gosummit_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    private val lock = Any()

    @Volatile
    private var initialized = false

    private val _themeModeFlow = MutableStateFlow(ThemeMode.DARK)
    val themeModeFlow: StateFlow<ThemeMode> = _themeModeFlow.asStateFlow()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun init(context: Context) {
        if (initialized) return
        synchronized(lock) {
            if (initialized) return
            val stored = prefs(context).getString(KEY_THEME_MODE, ThemeMode.DARK.storageKey)
            _themeModeFlow.value = ThemeMode.fromStorageKey(stored)
            initialized = true
        }
    }

    fun getCurrentMode(context: Context): ThemeMode {
        init(context)
        return _themeModeFlow.value
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        synchronized(lock) {
            _themeModeFlow.value = mode
            initialized = true
            prefs(context).edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
        }
    }
}

data class ThemeModeController(
    val currentMode: ThemeMode,
    val onSelectMode: (ThemeMode) -> Unit
)

val LocalThemeModeController = staticCompositionLocalOf<ThemeModeController?> { null }

