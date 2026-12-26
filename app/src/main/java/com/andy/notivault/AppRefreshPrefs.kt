package com.andy.notivault

import android.content.Context
import java.util.Calendar

object AppRefreshPrefs {
    private const val PREF = "notivault_app_refresh"
    private const val KEY_ENABLED = "refresh_enabled"
    private const val KEY_INTERVAL = "refresh_interval_min"
    private const val KEY_SELECTED = "selected_refresh_pkgs"
    private const val KEY_DND_ENABLED = "dnd_enabled"
    private const val KEY_DND_START_H = "dnd_start_h"
    private const val KEY_DND_START_M = "dnd_start_m"
    private const val KEY_DND_END_H = "dnd_end_h"
    private const val KEY_DND_END_M = "dnd_end_m"

    private fun sp(ctx: Context) = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    fun isEnabled(ctx: Context) = sp(ctx).getBoolean(KEY_ENABLED, false)
    fun setEnabled(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(KEY_ENABLED, v).apply()

    fun getIntervalMin(ctx: Context) = sp(ctx).getInt(KEY_INTERVAL, 15).coerceIn(5, 60)
    fun setIntervalMin(ctx: Context, min: Int) =
        sp(ctx).edit().putInt(KEY_INTERVAL, min.coerceIn(5, 60)).apply()

    fun getSelectedPackages(ctx: Context): Set<String> =
        sp(ctx).getStringSet(KEY_SELECTED, emptySet())?.toSet() ?: emptySet()

    fun setSelectedPackages(ctx: Context, pkgs: Set<String>) =
        sp(ctx).edit().putStringSet(KEY_SELECTED, pkgs).apply()

    fun isDndEnabled(ctx: Context) = sp(ctx).getBoolean(KEY_DND_ENABLED, true)
    fun setDndEnabled(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(KEY_DND_ENABLED, v).apply()

    fun getDndStart(ctx: Context): Pair<Int, Int> =
        sp(ctx).getInt(KEY_DND_START_H, 23) to sp(ctx).getInt(KEY_DND_START_M, 0)

    fun setDndStart(ctx: Context, h: Int, m: Int) =
        sp(ctx).edit().putInt(KEY_DND_START_H, h).putInt(KEY_DND_START_M, m).apply()

    fun getDndEnd(ctx: Context): Pair<Int, Int> =
        sp(ctx).getInt(KEY_DND_END_H, 6) to sp(ctx).getInt(KEY_DND_END_M, 30)

    fun setDndEnd(ctx: Context, h: Int, m: Int) =
        sp(ctx).edit().putInt(KEY_DND_END_H, h).putInt(KEY_DND_END_M, m).apply()

    fun isInDndWindow(ctx: Context): Boolean {
        if (!isDndEnabled(ctx)) return false
        val now = Calendar.getInstance()
        val cur = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val (sh, sm) = getDndStart(ctx)
        val (eh, em) = getDndEnd(ctx)
        val start = sh * 60 + sm
        val end = eh * 60 + em
        return if (start <= end) {
            cur in start until end
        } else {
            cur >= start || cur < end
        }
    }
}
