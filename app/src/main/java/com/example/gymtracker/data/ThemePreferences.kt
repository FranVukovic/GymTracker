package com.example.gymtracker.data

import android.content.Context
import androidx.core.content.edit

class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun isDarkMode(default: Boolean): Boolean = prefs.getBoolean(KEY_DARK_MODE, default)

    fun setDarkMode(isDark: Boolean) {
        prefs.edit { putBoolean(KEY_DARK_MODE, isDark) }
    }

    private companion object {
        const val KEY_DARK_MODE = "dark_mode"
    }
}
