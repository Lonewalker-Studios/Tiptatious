package com.lonewalkerstudios.tiptatious

import android.content.Context
import android.graphics.Color
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.graphics.ColorUtils

enum class ThemeMode { SYSTEM, LIGHT, DARK, CUSTOM }

/** Stores the chosen background (system, light, dark or a custom color) and applies it. */
object ThemeSettings {

    private const val PREFS = "settings"
    private const val KEY_MODE = "theme_mode"
    private const val KEY_COLOR = "custom_color"

    const val DEFAULT_CUSTOM_COLOR = 0xFFFFF8E1.toInt()

    /** Swatches offered in Settings: light pastels first, then dark tones. */
    val PRESETS = intArrayOf(
        0xFFFFF8E1.toInt(), 0xFFE3F2FD.toInt(), 0xFFE8F5E9.toInt(),
        0xFFFCE4EC.toInt(), 0xFFF3E5F5.toInt(), 0xFFECEFF1.toInt(),
        0xFF1A237E.toInt(), 0xFF004D40.toInt(), 0xFF3E2723.toInt(),
        0xFF263238.toInt(), 0xFF311B92.toInt(), 0xFF000000.toInt(),
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun mode(context: Context): ThemeMode =
        runCatching { ThemeMode.valueOf(prefs(context).getString(KEY_MODE, null)!!) }
            .getOrDefault(ThemeMode.SYSTEM)

    fun customColor(context: Context): Int =
        prefs(context).getInt(KEY_COLOR, DEFAULT_CUSTOM_COLOR)

    fun setMode(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(KEY_MODE, mode.name).apply()
    }

    fun setCustomColor(context: Context, color: Int) {
        prefs(context).edit().putInt(KEY_COLOR, color or 0xFF000000.toInt()).apply()
    }

    /** The custom background color if one is active, otherwise null (use the theme's). */
    fun backgroundColor(context: Context): Int? =
        if (mode(context) == ThemeMode.CUSTOM) customColor(context) else null

    /** True when light text reads better than dark text on [color]. */
    fun isDark(color: Int): Boolean =
        ColorUtils.calculateContrast(Color.WHITE, color or 0xFF000000.toInt()) >
            ColorUtils.calculateContrast(Color.BLACK, color or 0xFF000000.toInt())

    /** Applies the stored day/night mode; running activities are recreated if it changes. */
    fun applyNightMode(context: Context) {
        AppCompatDelegate.setDefaultNightMode(
            when (mode(context)) {
                ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                ThemeMode.CUSTOM ->
                    if (isDark(customColor(context))) AppCompatDelegate.MODE_NIGHT_YES
                    else AppCompatDelegate.MODE_NIGHT_NO
            }
        )
    }
}
