package com.andy.notivault

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotiListenerService : NotificationListenerService() {

    private val lastSeen = HashMap<String, Long>()

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return

        // 1. Tiết kiệm pin: Bỏ qua thông báo chạy liên tục (ongoing) như AccuBattery, tốc độ mạng
        if (sbn.isOngoing) return

        // 2. Chế độ chỉ theo dõi các app đã chọn (Whitelist)
        if (!AppFilterPrefs.shouldTrack(applicationContext, pkg)) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim() ?: ""

        if (title.isBlank() && text.isBlank()) return

        // 3. Chống ghi trùng trong 5 giây
        val now = System.currentTimeMillis()
        val key = "$pkg|$title|$text"
        val prev = lastSeen[key]
        if (prev != null && now - prev < 5000L) return
        lastSeen[key] = now
        if (lastSeen.size > 100) lastSeen.clear()

        val pm = applicationContext.packageManager
        val appName = try {
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        } catch (_: Exception) {
            pkg
        }

        StorageManager.saveNotification(applicationContext, pkg, appName, title, text)
        // Lưu PendingIntent để bấm vào nhảy thẳng tới đoạn chat
        val all = StorageManager.loadAllNotifications(applicationContext)
        if (all.isNotEmpty()) {
            IntentCache.put(all.first().timestamp, pkg, sbn.notification.contentIntent)
        }
    }
}
