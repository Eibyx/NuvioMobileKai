package com.nuvio.app.features.subtitlelibrary

import com.nuvio.app.features.cloudstorage.CloudReleaseParser
import com.nuvio.app.features.cloudstorage.titleKey
import kotlinx.serialization.Serializable

/** A file or folder in one of the user's subtitle folders, whatever the origin. */
@Serializable
data class LibraryEntry(
    /** Origin-specific id: a cloud file id, a TeraBox path or a document id. */
    val id: String,
    val name: String,
    val isFolder: Boolean,
    val sizeBytes: Long = 0,
    val modifiedEpochMs: Long = 0,
    /** Cloud path (TeraBox needs it with the id to make a download link); empty elsewhere. */
    val path: String = "",
)

/** A subtitle file found for the episode, with the folder it sits in (for its fonts). */
internal data class EpisodeSubtitle(
    val file: LibraryEntry,
    /** Names of the folders between the anime folder and the file (`["Temporada 2"]`), possibly empty. */
    val subfolders: List<String>,
    val folder: LibraryEntry,
)

internal sealed interface AnimeFolderMatch {
    data class Found(val folder: LibraryEntry, val linked: Boolean) : AnimeFolderMatch
    /** Several folders fit equally well: the user links one ("Vincular carpeta…"). */
    data class Ambiguous(val folders: List<LibraryEntry>) : AnimeFolderMatch
    data object None : AnimeFolderMatch
}

/**
 * Finds the anime's folder by its title and aliases, and the episode's subtitles in it.
 * Ported from NuvioArcKai (GPL-3.0); it uses Mobile's own release parser and title keys.
 */
internal object LibraryMatcher {
    val SUBTITLE_EXTENSIONS = setOf("ass", "ssa", "srt", "vtt")
    private val FONT_FOLDER_NAMES = setOf("fonts", "fuentes", "attachments", "font", "fuente")

    /** Blu-ray extras (NCOP, NCED, PV, CM, Menu, Preview, Trailer): never an episode. */
    private val EXTRA_TOKEN = Regex(
        """(?<![A-Za-z0-9])((?i:ncop|nced|creditless|menu|preview|trailer|teaser)|PV|CM)(?=\d|[^A-Za-z0-9]|$)""",
    )

    private val SEASON_WORDS = Regex("""(?i)\b(season|temporada|part|parte|cour)\s*\d+\b|\bs\d{1,2}\b|\b\d+(st|nd|rd|th)\s+season\b""")

    private val COMMON_WORDS = setOf(
        "season", "temporada", "part", "parte", "movie", "film", "pelicula", "anime", "series", "serie",
        "the", "and", "with", "from", "world", "another", "story", "girl", "girls", "boy", "love",
        "academy", "school", "special", "ultimate", "complete", "edition", "kimi", "boku", "watashi",
    )

    private fun isTellingWord(word: String): Boolean = word.length >= 6 && word !in COMMON_WORDS && !word.all(Char::isDigit)

    fun isSubtitleName(name: String): Boolean = name.substringAfterLast('.', "").lowercase() in SUBTITLE_EXTENSIONS

    fun isAssName(name: String): Boolean = name.substringAfterLast('.', "").lowercase() in setOf("ass", "ssa")

    /** `Fonts`, `Fuentes`, `Attachments`, and names that contain them (`[Group] Fonts`, `Fonts S2`). */
    fun isFontFolder(name: String): Boolean {
        val lower = name.trim().lowercase()
        return lower in FONT_FOLDER_NAMES || FONT_FOLDER_WORD.containsMatchIn(lower)
    }

    private val FONT_FOLDER_WORD = Regex("""(?<![a-z])(fonts?|fuentes?|attachments?|tipograf[ií]as?)(?![a-z])""")

    fun isExtra(stem: String): Boolean = EXTRA_TOKEN.containsMatchIn(stem)

    /**
     * The anime's folder among the root's folders: the linked one if it still exists, otherwise the
     * single folder whose name matches the title or one of its aliases. Never guesses between two.
     */
    fun animeFolder(folders: List<LibraryEntry>, titles: List<String>, linkedFolderId: String?): AnimeFolderMatch {
        val candidates = folders.filter { it.isFolder }
        if (linkedFolderId != null) {
            candidates.firstOrNull { it.id == linkedFolderId }?.let { return AnimeFolderMatch.Found(it, linked = true) }
        }
        val keys = titles.mapNotNull { it.titleKey() }
        if (keys.isEmpty()) return AnimeFolderMatch.None
        val matched = candidates.filter { folder ->
            val folderKeys = listOfNotNull(
                folder.name.titleKey(),
                CloudReleaseParser.parse(folder.name).title.titleKey(),
            )
            folderKeys.any { folderKey -> keys.any { it.matches(folderKey) } }
        }
        if (matched.isEmpty()) {
            // Folder names often add a season or more words than the catalogue's title
            // ("Title Season 2", "Title - Subtitle [BD]"): the title inside the name still counts.
            val titleCompacts = keys.map { it.compact }.filter { it.length >= 5 }
            val loose = candidates.filter { folder ->
                val compact = SEASON_WORDS.replace(CloudReleaseParser.parse(folder.name).title, " ").titleKey()?.compact
                    ?: return@filter false
                compact.length >= 5 && titleCompacts.any { title -> compact.startsWith(title) || title.startsWith(compact) }
            }
            if (loose.size == 1) return AnimeFolderMatch.Found(loose.single(), linked = false)
            if (loose.isEmpty()) {
                // A romaji folder for an English title ("Tongari Boushi no Atelier" for "Witch Hat
                // Atelier", "Sousou no Frieren" for "Frieren: Beyond Journey's End"): a long, telling
                // word they share, when only one folder has it.
                val titleWords = keys.flatMap { it.tokens }.filter(::isTellingWord).toSet()
                val sharing = candidates.filter { folder ->
                    val words = CloudReleaseParser.parse(folder.name).title.titleKey()?.tokens.orEmpty()
                    words.any { it in titleWords && isTellingWord(it) }
                }
                if (sharing.size == 1) return AnimeFolderMatch.Found(sharing.single(), linked = false)
            }
            if (loose.size > 1) {
                // The closest in length to a title wins; a tie is left to the user.
                val best = loose.groupBy { folder ->
                    val compact = folder.name.titleKey()?.compact.orEmpty()
                    titleCompacts.minOf { kotlin.math.abs(it.length - compact.length) }
                }.minBy { it.key }.value
                return if (best.size == 1) AnimeFolderMatch.Found(best.single(), linked = false) else AnimeFolderMatch.Ambiguous(loose)
            }
        }
        return when (matched.size) {
            0 -> AnimeFolderMatch.None
            1 -> AnimeFolderMatch.Found(matched.single(), linked = false)
            else -> {
                // An exact compact match beats a fuzzy one.
                val exact = matched.filter { folder ->
                    val compact = folder.name.titleKey()?.compact
                    keys.any { it.compact == compact }
                }
                if (exact.size == 1) AnimeFolderMatch.Found(exact.single(), linked = false) else AnimeFolderMatch.Ambiguous(matched)
            }
        }
    }

    /** Season number of a subfolder (`Temporada 2`, `Season 2`, `S2`), or null for any other folder. */
    fun seasonOfFolder(name: String): Int? = CloudReleaseParser.folderSeason(name)

    /**
     * The subtitle files for [season]/[episode] (or the absolute number) in the anime folder's tree.
     * [files] are every subtitle in the anime folder and its season folders.
     */
    fun episodeSubtitles(
        files: List<EpisodeSubtitle>,
        season: Int?,
        episode: Int?,
        absoluteEpisode: Int?,
    ): List<EpisodeSubtitle> {
        if (episode == null) return emptyList()
        val hasSeasonFolders = files.any { file -> file.subfolders.any { seasonOfFolder(it) != null } }
        return files.filter { candidate ->
            if (!isSubtitleName(candidate.file.name)) return@filter false
            val folderSeason = candidate.subfolders.firstNotNullOfOrNull(::seasonOfFolder)
            val stem = candidate.file.name.substringBeforeLast('.')
            if (isExtra(stem)) return@filter false
            val parsed = CloudReleaseParser.parse(stem, candidate.subfolders)
            val fileEpisode = parsed.episode ?: return@filter false
            val fileSeason = folderSeason ?: parsed.season
            when {
                season == null -> fileEpisode == episode
                fileSeason != null && fileSeason == season && fileEpisode == episode -> true
                fileSeason != null && fileSeason != season -> false
                // No season anywhere: season 1, or the absolute number for later seasons.
                fileSeason == null && !hasSeasonFolders && season == 1 -> fileEpisode == episode
                fileSeason == null && absoluteEpisode != null -> fileEpisode == absoluteEpisode
                else -> false
            }
        }.sortedWith(compareBy({ isForcedName(it.file.name) }, { it.subfolders.size }, { it.file.name.lowercase() }))
    }

    private val FORCED = Regex("""(?i)(?<![a-z])(forced|forzados?|forzadas?|signs?(?:[ ._&-]*songs?)?|carteles|songs only)(?![a-z])""")

    /** A forced, signs-only or songs-only subtitle: chosen only when there is no full one. */
    fun isForcedName(name: String): Boolean = FORCED.containsMatchIn(name.substringBeforeLast('.'))

    /** A language code from tags in the file name (`.es.ass`, `[Spanish]`, `Español`), or null. */
    fun languageOf(fileName: String): String? {
        val stem = fileName.substringBeforeLast('.').lowercase()
        val suffix = stem.substringAfterLast('.', "").takeIf { it.length in 2..6 && it.all { c -> c.isLetter() || c == '-' } }
        LANGUAGE_TAGS[suffix]?.let { return it }
        val words = stem.split { !it.isLetter() }.filter { it.isNotBlank() }
        return words.firstNotNullOfOrNull { LANGUAGE_WORDS[it] }
    }

    private fun String.split(isSeparator: (Char) -> Boolean): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        forEach { char ->
            if (isSeparator(char)) {
                if (current.isNotEmpty()) parts += current.toString()
                current.clear()
            } else {
                current.append(char)
            }
        }
        if (current.isNotEmpty()) parts += current.toString()
        return parts
    }

    private val LANGUAGE_TAGS = mapOf(
        "es" to "es", "spa" to "es", "esp" to "es", "es-419" to "es", "es-es" to "es", "lat" to "es", "latino" to "es",
        "en" to "en", "eng" to "en", "pt" to "pt", "por" to "pt", "pt-br" to "pt", "ja" to "ja", "jpn" to "ja",
        "fr" to "fr", "fre" to "fr", "fra" to "fr", "de" to "de", "ger" to "de", "deu" to "de", "it" to "it", "ita" to "it",
    )
    private val LANGUAGE_WORDS = mapOf(
        "español" to "es", "espanol" to "es", "spanish" to "es", "castellano" to "es", "latino" to "es",
        "english" to "en", "inglés" to "en", "ingles" to "en", "portugues" to "pt", "português" to "pt",
        "japanese" to "ja", "japonés" to "ja", "french" to "fr", "francés" to "fr", "german" to "de", "italian" to "it",
    )
}
