package com.example

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.BatteryManager
import android.view.View
import android.widget.RemoteViews

class BatteryWidgetProvider : AppWidgetProvider() {

    private fun startUpdateService(context: Context) {
        try {
            val serviceIntent = Intent(context, BatteryUpdateService::class.java)
            context.startService(serviceIntent)
        } catch (e: Exception) {
            // Fallback for background execution limits if activity is not open
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        startUpdateService(context)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        startUpdateService(context)
        val batteryInfo = getBatteryInfo(context)
        val settings = BatteryWidgetSettings(context)
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId, batteryInfo, settings)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        startUpdateService(context)
        // Dynamic respond to battery, screen, or setting adjustments
        if (intent.action == Intent.ACTION_BATTERY_CHANGED ||
            intent.action == Intent.ACTION_SCREEN_ON ||
            intent.action == Intent.ACTION_USER_PRESENT ||
            intent.action == Intent.ACTION_POWER_CONNECTED ||
            intent.action == Intent.ACTION_POWER_DISCONNECTED ||
            intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.BOOT_COMPLETED" ||
            intent.action == ACTION_SETTINGS_CHANGED) {
            
            val batteryInfo = getBatteryInfo(context)
            val settings = BatteryWidgetSettings(context)
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, BatteryWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId, batteryInfo, settings)
            }
        }
    }

    companion object {
        const val ACTION_SETTINGS_CHANGED = "com.example.ACTION_SETTINGS_CHANGED"

        fun getBatteryInfo(context: Context): Pair<Int, Boolean> {
            val batteryStatus = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val percentage = if (level >= 0 && scale > 0) (level * 100) / scale else 50
            
            val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            return Pair(percentage, isCharging)
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            batteryInfo: Pair<Int, Boolean>,
            settings: BatteryWidgetSettings
        ) {
            val (percentage, isCharging) = batteryInfo
            val views = RemoteViews(context.packageName, R.layout.widget_battery_capsule)

            // 1. Label Text
            val textStr = if (settings.showPercent) "$percentage%" else "$percentage"
            views.setTextViewText(R.id.widget_battery_text, textStr)

            // 2. Icon Status indicator configuration
            if (settings.showIcon) {
                views.setViewVisibility(R.id.widget_battery_icon, View.VISIBLE)
                if (isCharging) {
                    views.setImageViewResource(R.id.widget_battery_icon, R.drawable.ic_widget_charging)
                } else {
                    views.setImageViewResource(R.id.widget_battery_icon, R.drawable.ic_widget_battery)
                }
            } else {
                views.setViewVisibility(R.id.widget_battery_icon, View.GONE)
            }

            // 3. ProgressBar filling percent
            views.setProgressBar(R.id.widget_progress, 100, percentage, false)

            // 4. Color tint representation based on user settings
            val color = getThemeColor(percentage, isCharging, settings)
            views.setColorStateList(R.id.widget_progress, "setProgressTintList", android.content.res.ColorStateList.valueOf(color))
            if (settings.showIcon) {
                views.setColorStateList(R.id.widget_battery_icon, "setImageTintList", android.content.res.ColorStateList.valueOf(Color.WHITE))
            }

            // 5. Open the MainActivity upon touch
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.capsule_container, pendingIntent)

            // Commit Widget Frame Updates
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun getThemeColor(percentage: Int, isCharging: Boolean, settings: BatteryWidgetSettings): Int {
            if (isCharging) {
                return Color.parseColor("#34C759") // iOS Charging Green
            }
            
            return when (settings.themeStyle) {
                0 -> { // Dynamic theme
                    val threshold = settings.lowBatteryThreshold
                    when {
                        percentage <= threshold -> Color.parseColor("#FF3B30") // Glowing Red Alert
                        percentage <= 40 -> Color.parseColor("#FFCC00") // Warn Golden Yellow
                        else -> Color.parseColor("#34C759") // Classic iOS Green
                    }
                }
                1 -> Color.parseColor("#34C759") // Neon Green
                2 -> Color.parseColor("#FF2D55") // Cyber Pink
                3 -> Color.parseColor("#007AFF") // Cool Blue
                4 -> Color.parseColor("#FFCC00") // Luxury Gold
                else -> Color.parseColor("#34C759")
            }
        }
    }
}
