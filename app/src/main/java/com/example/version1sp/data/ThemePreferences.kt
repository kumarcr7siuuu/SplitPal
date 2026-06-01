package com.example.version1sp.data

import android.content.Context
import android.content.SharedPreferences

object ThemePreferences {
    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_IS_DARK_THEME = "is_dark_theme"
    private const val KEY_THEME_SET = "theme_set"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun setDarkTheme(context: Context, isDark: Boolean) {
        getPrefs(context).edit()
            .putBoolean(KEY_IS_DARK_THEME, isDark)
            .putBoolean(KEY_THEME_SET, true)
            .apply()
    }

    fun isDarkTheme(context: Context, defaultTheme: Boolean): Boolean {
        val prefs = getPrefs(context)
        return if (prefs.getBoolean(KEY_THEME_SET, false)) {
            prefs.getBoolean(KEY_IS_DARK_THEME, false)
        } else {
            defaultTheme
        }
    }
}
