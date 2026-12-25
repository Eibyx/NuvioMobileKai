package com.nuvio.app.features.anilist

import platform.Foundation.NSUserDefaults

internal actual object RomajiTitleStorage {
    private val defaults get() = NSUserDefaults.standardUserDefaults

    actual fun loadTitles(): String? = defaults.stringForKey("nuvio_romaji_titles")

    actual fun saveTitles(value: String) {
        defaults.setObject(value, forKey = "nuvio_romaji_titles")
    }

    actual fun loadEnabled(): Boolean? =
        if (defaults.objectForKey("nuvio_romaji_enabled") == null) null else defaults.boolForKey("nuvio_romaji_enabled")

    actual fun saveEnabled(enabled: Boolean) {
        defaults.setBool(enabled, forKey = "nuvio_romaji_enabled")
    }
}
