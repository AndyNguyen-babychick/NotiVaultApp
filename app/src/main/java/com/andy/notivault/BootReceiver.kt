package com.andy.notivault

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            DailySnapshotReceiver.scheduleDaily(context)

            if (AppRefreshPrefs.isEnabled(context)) {
                BackgroundRefreshReceiver.scheduleNext(context)
            }

            try {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, KeepAliveService::class.java)
                )
            } catch (_: Exception) {}
        }
    }
}
