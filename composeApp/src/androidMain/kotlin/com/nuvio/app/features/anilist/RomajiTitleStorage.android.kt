package com.nuvio.app.features.anilist

import android.content.Context
import android.content.SharedPreferences

internal actual object RomajiTitleStorage {
    private var preferences: SharedPreferences? = null

    fun initialize(context: Context) {
        preferences = context.getSharedPreferences("nuvio_romaji_titles", Context.MODE_PRIVATE)
    }

    actual fun loadTitles(): String? = preferences?.getString("titles", null)

    actual fun saveTitles(value: String) {
        preferences?.edit()?.putString("titles", value)?.apply()
    }

    actual fun loadEnabled(): Boolean? =
        preferences?.takeIf { it.contains("enabled") }?.getBoolean("enabled", true)

    actual fun saveEnabled(enabled: Boolean) {
        preferences?.edit()?.putBoolean("enabled", enabled)?.apply()
    }
}
