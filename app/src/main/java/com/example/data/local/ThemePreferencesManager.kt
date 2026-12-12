package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AppThemeMode
import com.example.data.model.ColorPaletteStyle

class ThemePreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getThemeMode(): AppThemeMode {
        val name = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        return try {
            AppThemeMode.valueOf(name)
        } catch (_: Exception) {
            AppThemeMode.SYSTEM
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun getColorPalette(): ColorPaletteStyle {
        val name = prefs.getString(KEY_COLOR_PALETTE, ColorPaletteStyle.MEDICAL_TEAL.name) ?: ColorPaletteStyle.MEDICAL_TEAL.name
        return try {
            ColorPaletteStyle.valueOf(name)
        } catch (_: Exception) {
            ColorPaletteStyle.MEDICAL_TEAL
        }
    }

    fun setColorPalette(palette: ColorPaletteStyle) {
        prefs.edit().putString(KEY_COLOR_PALETTE, palette.name).apply()
    }

    companion object {
        private const val PREF_NAME = "rsud_aeramo_theme_prefs"
        private const val KEY_THEME_MODE = "theme_mode_key"
        private const val KEY_COLOR_PALETTE = "color_palette_key"
    }
}
