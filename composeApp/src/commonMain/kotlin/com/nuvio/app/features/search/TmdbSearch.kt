package com.nuvio.app.features.search

import com.nuvio.app.features.addons.httpGetText
import com.nuvio.app.features.catalog.CatalogTarget
import com.nuvio.app.features.home.HomeCatalogSection
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import com.nuvio.app.features.tmdb.buildTmdbUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Whether the search also asks TMDB, kept on the device. */
internal expect object TmdbSearchStorage {
    fun loadEnabled(): Boolean?
    fun saveEnabled(enabled: Boolean)
}

/** A TMDB title named in the search box: `tmdb:123`, `tmdb:tv:123` or a themoviedb.org link. */
internal data class TmdbReference(val mediaType: String, val id: Int)

/**
 * Search results from TMDB, below the addons' own, so titles the metadata addon does not list yet
 * (an anime that premieres today) can still be found. Each result opens as `tmdb:<id>`, which the
 * detail page maps to its IMDb id for the addons and falls back to TMDB for the page itself.
 */
object TmdbSearch {
    private val json = Json { ignoreUnknownKeys = true }
    private val _enabled = MutableStateFlow(true)
    private var loaded = false

    val enabled: StateFlow<Boolean>
        get() {
            ensureLoaded()
            return _enabled.asStateFlow()
        }

    fun isEnabled(): Boolean {
        ensureLoaded()
        return _enabled.value
    }

    fun setEnabled(enabled: Boolean) {
        ensureLoaded()
        _enabled.value = enabled
        runCatching { TmdbSearchStorage.saveEnabled(enabled) }
    }

    private fun ensureLoaded() {
        if (loaded) return
        loaded = true
        _enabled.value = runCatching { TmdbSearchStorage.loadEnabled() }.getOrNull() ?: true
    }

    /** The TMDB title [query] names by id or link, else null. */
    internal fun parseReference(query: String): TmdbReference? {
        val text = query.trim()
        LINK.find(text)?.let { match ->
            val type = if (match.groupValues[1].equals("movie", ignoreCase = true)) "movie" else "tv"
            return match.groupValues[2].toIntOrNull()?.let { TmdbReference(type, it) }
        }
        ID.matchEntire(text)?.let { match ->
            val kind = match.groupValues[1].lowercase()
            val type = when (kind) {
                "movie", "film", "pelicula", "película" -> "movie"
                "tv", "series", "serie", "show" -> "tv"
                else -> ""
            }
            return match.groupValues[2].toIntOrNull()?.let { TmdbReference(type, it) }
        }
        return null
    }

    /** The section for [query]: the title it names, else TMDB's search results. Throws when empty. */
    internal suspend fun section(query: String, title: String): HomeCatalogSection {
        val settings = TmdbSettingsRepository.snapshot()
        val apiKey = TmdbSettingsRepository.effectiveApiKey()
        val language = settings.language
        val reference = parseReference(query)
        val items = if (reference != null) {
            lookUp(reference, apiKey, language)
        } else {
            val url = buildTmdbUrl(
                endpoint = "search/multi",
                apiKey = apiKey,
                query = mapOf("query" to query.trim().encodeQuery(), "language" to language, "include_adult" to "false"),
            )
            json.decodeFromString<TmdbSearchPage>(httpGetText(url)).results.mapNotNull { it.toPreview(null) }
        }
        require(items.isNotEmpty()) { "TMDB: no results" }
        return HomeCatalogSection(
            key = "tmdb-search:${query.trim().lowercase()}",
            title = title,
            subtitle = "TMDB",
            addonName = "TMDB",
            target = CatalogTarget.Library(contentType = "series", sectionType = "tmdb_search"),
            items = items.take(MAX_RESULTS),
        )
    }

    private suspend fun lookUp(reference: TmdbReference, apiKey: String, language: String): List<MetaPreview> {
        // "tmdb:123" without a type may be a show or a film: both are tried.
        val types = if (reference.mediaType.isEmpty()) listOf("tv", "movie") else listOf(reference.mediaType)
        return types.mapNotNull { type ->
            runCatching {
                val url = buildTmdbUrl(endpoint = "$type/${reference.id}", apiKey = apiKey, query = mapOf("language" to language))
                json.decodeFromString<TmdbSearchResult>(httpGetText(url)).toPreview(type)
            }.getOrNull()
        }
    }

    private fun TmdbSearchResult.toPreview(forcedType: String?): MetaPreview? {
        val type = when (forcedType ?: mediaType) {
            "tv" -> "series"
            "movie" -> "movie"
            else -> return null
        }
        val name = (title ?: name ?: originalTitle ?: originalName)?.takeIf(String::isNotBlank) ?: return null
        val date = (releaseDate ?: firstAirDate)?.takeIf(String::isNotBlank)
        val animation = genreIds.contains(ANIMATION_GENRE) || genres.any { it.id == ANIMATION_GENRE }
        return MetaPreview(
            id = "tmdb:$id",
            type = type,
            name = name,
            poster = posterPath?.let { "$IMAGE_BASE/w342$it" },
            banner = backdropPath?.let { "$IMAGE_BASE/w780$it" },
            description = overview?.takeIf(String::isNotBlank),
            releaseInfo = date?.take(4),
            rawReleaseDate = date,
            popularity = popularity,
            voteCount = voteCount,
            imdbRating = voteAverage?.takeIf { it > 0.0 }?.let { ((it * 10).toInt() / 10.0).toString() },
            genres = if (animation) listOf("Animation") else emptyList(),
        )
    }

    private fun String.encodeQuery(): String = buildString {
        this@encodeQuery.encodeToByteArray().forEach { byte ->
            val c = byte.toInt() and 0xFF
            val ch = c.toChar()
            if (ch.isLetterOrDigit() && c < 0x80 || ch in "-_.~") append(ch) else append('%').append(c.toString(16).uppercase().padStart(2, '0'))
        }
    }

    private val LINK = Regex("""themoviedb\.org/(tv|movie)/(\d+)""", RegexOption.IGNORE_CASE)
    private val ID = Regex("""tmdb[:\s]+(?:(movie|film|pel[ií]cula|tv|series?|show)[:\s]+)?(\d+)""", RegexOption.IGNORE_CASE)
    private const val ANIMATION_GENRE = 16
    private const val MAX_RESULTS = 20
    private const val IMAGE_BASE = "https://image.tmdb.org/t/p"
}

@Serializable
private data class TmdbSearchPage(val results: List<TmdbSearchResult> = emptyList())

@Serializable
private data class TmdbGenre(val id: Int = 0)

@Serializable
private data class TmdbSearchResult(
    val id: Int = 0,
    @SerialName("media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("original_name") val originalName: String? = null,
    val overview: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    val popularity: Double? = null,
    @SerialName("vote_count") val voteCount: Int? = null,
    @SerialName("vote_average") val voteAverage: Double? = null,
    @SerialName("genre_ids") val genreIds: List<Int> = emptyList(),
    val genres: List<TmdbGenre> = emptyList(),
)
