package com.andy.notivault

import android.app.PendingIntent
import java.util.concurrent.ConcurrentHashMap

object IntentCache {
    private val map = ConcurrentHashMap<String, PendingIntent>()

    fun put(timestamp: Long, pkg: String, intent: PendingIntent?) {
        if (intent == null) return
        if (map.size > 300) map.clear()
        map["$timestamp|$pkg"] = intent
    }

    fun get(timestamp: Long, pkg: String): PendingIntent? {
        return map["$timestamp|$pkg"]
    }
}
