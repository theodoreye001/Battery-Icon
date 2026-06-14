package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BatteryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Restart the background listener service if killed by OS
        try {
            val serviceIntent = Intent(context, BatteryUpdateService::class.java)
            context.startService(serviceIntent)
        } catch (e: Exception) {
            // Ignore if disallowed
        }

        // Forward allowed system broadcasts directly to the BatteryWidgetProvider
        val updateIntent = Intent(context, BatteryWidgetProvider::class.java).apply {
            action = intent.action
        }
        context.sendBroadcast(updateIntent)
    }
}
