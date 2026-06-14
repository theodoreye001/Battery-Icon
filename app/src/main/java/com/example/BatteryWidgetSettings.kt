package com.example

import android.content.Context
import android.content.SharedPreferences

class BatteryWidgetSettings(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var showPercent: Boolean
        get() = prefs.getBoolean(KEY_SHOW_PERCENT, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_PERCENT, value).apply()

    var showIcon: Boolean
        get() = prefs.getBoolean(KEY_SHOW_ICON, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_ICON, value).apply()

    var themeStyle: Int
        get() = prefs.getInt(KEY_THEME_STYLE, 0) // 0: Dynamic, 1: Neon Green, 2: Cyber Pink, 3: Cool Blue, 4: Luxury Gold
        set(value) = prefs.edit().putInt(KEY_THEME_STYLE, value).apply()

    var lowBatteryThreshold: Int
        get() = prefs.getInt(KEY_LOW_BATTERY_THRESHOLD, 20) // Default: 20%
        set(value) = prefs.edit().putInt(KEY_LOW_BATTERY_THRESHOLD, value).apply()

    companion object {
        private const val PREFS_NAME = "battery_capsule_widget_prefs"
        private const val KEY_SHOW_PERCENT = "show_percent"
        private const val KEY_SHOW_ICON = "show_icon"
        private const val KEY_THEME_STYLE = "theme_style"
        private const val KEY_LOW_BATTERY_THRESHOLD = "low_battery_threshold"
    }
}
