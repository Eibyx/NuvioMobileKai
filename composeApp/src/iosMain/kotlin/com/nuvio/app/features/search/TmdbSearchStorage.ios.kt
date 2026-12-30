package com.nuvio.app.features.search

import platform.Foundation.NSUserDefaults

internal actual object TmdbSearchStorage {
    private val defaults get() = NSUserDefaults.standardUserDefaults

    actual fun loadEnabled(): Boolean? =
        if (defaults.objectForKey("nuvio_tmdb_search_enabled") == null) null else defaults.boolForKey("nuvio_tmdb_search_enabled")

    actual fun saveEnabled(enabled: Boolean) {
        defaults.setBool(enabled, forKey = "nuvio_tmdb_search_enabled")
    }
}
