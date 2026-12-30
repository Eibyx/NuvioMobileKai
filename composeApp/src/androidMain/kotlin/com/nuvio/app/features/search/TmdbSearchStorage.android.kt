package com.nuvio.app.features.search

import android.content.Context
import android.content.SharedPreferences

internal actual object TmdbSearchStorage {
    private var preferences: SharedPreferences? = null

    fun initialize(context: Context) {
        preferences = context.getSharedPreferences("nuvio_tmdb_search", Context.MODE_PRIVATE)
    }

    actual fun loadEnabled(): Boolean? =
        preferences?.takeIf { it.contains("enabled") }?.getBoolean("enabled", true)

    actual fun saveEnabled(enabled: Boolean) {
        preferences?.edit()?.putBoolean("enabled", enabled)?.apply()
    }
}
