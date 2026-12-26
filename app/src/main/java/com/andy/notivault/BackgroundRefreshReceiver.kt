package com.andy.notivault

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BackgroundRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (AppRefreshPrefs.isEnabled(context) && !AppRefreshPrefs.isInDndWindow(context)) {
            performRefresh(context)
        }
        if (AppRefreshPrefs.isEnabled(context)) {
            scheduleNext(context)
        }
    }

    companion object {
        private const val REQ_CODE = 2002

        fun performRefresh(context: Context): Int {
            val pkgs = AppRefreshPrefs.getSelectedPackages(context)
            var count = 0
            val pm = context.packageManager
            for (pkg in pkgs) {
                try {
                    val launch = pm.getLaunchIntentForPackage(pkg)
                    if (launch != null) {
                        count++
                    }
                } catch (_: Exception) {}
            }
            return count
        }

        fun scheduleNext(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, BackgroundRefreshReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context, REQ_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val intervalMs = AppRefreshPrefs.getIntervalMin(context) * 60_000L
            val triggerAt = System.currentTimeMillis() + intervalMs
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }

        fun cancel(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, BackgroundRefreshReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context, REQ_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
        }
    }
}
