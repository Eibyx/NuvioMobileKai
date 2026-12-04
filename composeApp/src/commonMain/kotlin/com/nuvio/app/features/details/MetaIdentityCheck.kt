package com.nuvio.app.features.details

import kotlin.math.abs

/**
 * Tells when an add-on answered an IMDb id with a different title: AIOMetadata's anime mapping can
 * return another anime for an id (tt2152368, Saint Seiya: The Lost Canvas, came back as Heroines
 * Run the Show). Only a clear case counts: no shared word with any of TMDB's names for the id and a
 * year more than one apart, so a localized or romaji title of the same show is never taken for it.
 */
internal object MetaIdentityCheck {
    private val WORD = Regex("""[\p{L}\p{N}]+""")
    private val STOP_WORDS = setOf(
        "the", "and", "for", "with", "from", "los", "las", "del", "una", "uno", "con", "para", "por",
        "season", "temporada", "part", "parte", "movie", "film", "pelicula", "película", "series", "serie",
        "anime", "tv", "ova", "special", "especial", "edition", "edicion", "edición",
    )

    fun yearOf(text: String?): Int? =
        text?.let { Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull() }

    private fun words(text: String): Set<String> =
        WORD.findAll(text.lowercase()).map { it.value }.filter { it.length >= 3 && it !in STOP_WORDS }.toSet()

    private fun compact(text: String): String = text.lowercase().filter { it.isLetterOrDigit() }

    fun isDifferentTitle(addonName: String, addonYear: Int?, tmdbNames: Collection<String>, tmdbYear: Int?): Boolean {
        if (addonYear == null || tmdbYear == null || abs(addonYear - tmdbYear) <= 1) return false
        val addonWords = words(addonName)
        if (addonWords.isEmpty() || tmdbNames.isEmpty()) return false
        val addonCompact = compact(addonName)
        return tmdbNames.none { name ->
            val compactName = compact(name)
            (compactName.isNotEmpty() && (compactName.contains(addonCompact) || addonCompact.contains(compactName))) ||
                words(name).any { it in addonWords }
        }
    }
}
