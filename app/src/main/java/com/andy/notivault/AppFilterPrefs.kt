package com.andy.notivault

import android.content.Context

object AppFilterPrefs {
    private const val PREF_NAME = "notivault_app_filter"
    private const val KEY_MODE_WHITELIST = "mode_whitelist"
    private const val KEY_SELECTED_PKGS = "selected_pkgs"

    fun isWhitelistEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_MODE_WHITELIST, false)
    }

    fun setWhitelistEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MODE_WHITELIST, enabled).apply()
    }

    fun getSelectedPackages(context: Context): Set<String> {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_SELECTED_PKGS, emptySet())?.toSet() ?: emptySet()
    }

    fun setSelectedPackages(context: Context, pkgs: Set<String>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putStringSet(KEY_SELECTED_PKGS, pkgs).apply()
    }

    fun shouldTrack(context: Context, pkg: String): Boolean {
        if (!isWhitelistEnabled(context)) return true
        return getSelectedPackages(context).contains(pkg)
    }
}
