package com.andy.notivault

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.PowerManager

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
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NotiVault:RefreshWakeLock")
            var count = 0
            try {
                // Giữ CPU tỉnh ngắn (5 giây) để đánh thức kết nối/tiến trình của các app đã chọn
                wakeLock.acquire(5_000L)
                val pkgs = AppRefreshPrefs.getSelectedPackages(context)
                val pkgMgr = context.packageManager
                for (pkg in pkgs) {
                    try {
                        // Kiểm tra và gửi broadcast kích hoạt nhẹ (không làm phiền người dùng)
                        val info = pkgMgr.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES)
                        if (info != null) {
                            val ping = Intent("android.intent.action.SYNC").apply {
                                setPackage(pkg)
                            }
                            context.sendBroadcast(ping)
                            count++
                        }
                    } catch (_: Exception) {}
                }
            } finally {
                if (wakeLock.isHeld) wakeLock.release()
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
