package com.nuvio.app.features.anilist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.nuvio.app.features.tracking.buildTrackingMediaReference
import com.nuvio.app.features.tracking.parseAnimeIdRef
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The romaji titles found so far and the on/off switch, on the device. */
internal expect object RomajiTitleStorage {
    fun loadTitles(): String?
    fun saveTitles(value: String)
    fun loadEnabled(): Boolean?
    fun saveEnabled(enabled: Boolean)
}

/** A looked-up title: [title] is null when AniList has no entry, so it is not asked again for a while. */
@Serializable
internal data class StoredRomajiTitle(
    val title: String? = null,
    val checkedAtMs: Long = 0L,
)

/**
 * Anime titles in romaji ("Tensei shitara Ken deshita") in place of the metadata addon's translated
 * name. The title comes from the user's AniList list when it has the show, else from one AniList
 * lookup per title, kept on the device. Shows that are not anime keep their name.
 */
object RomajiTitles {
    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Mutex()
    private val queued = mutableSetOf<String>()
    private val requests = Channel<Request>(Channel.UNLIMITED)
    private var loaded = false

    private val _enabled = MutableStateFlow(true)
    private val _titles = MutableStateFlow<Map<String, StoredRomajiTitle>>(emptyMap())

    val enabled: StateFlow<Boolean>
        get() {
            ensureLoaded()
            return _enabled.asStateFlow()
        }

    internal val titles: StateFlow<Map<String, StoredRomajiTitle>>
        get() {
            ensureLoaded()
            return _titles.asStateFlow()
        }

    private data class Request(val id: String, val type: String, val name: String)

    init {
        scope.launch {
            for (request in requests) {
                try {
                    lookUp(request)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Throwable) {
                    // Offline or rate-limited: asked again the next time the title shows.
                }
                lock.withLock { queued.remove(request.id.key()) }
            }
        }
    }

    private fun ensureLoaded() {
        if (loaded) return
        loaded = true
        _enabled.value = runCatching { RomajiTitleStorage.loadEnabled() }.getOrNull() ?: true
        val stored = runCatching { RomajiTitleStorage.loadTitles() }.getOrNull()
        if (!stored.isNullOrBlank()) {
            _titles.value = runCatching {
                json.decodeFromString<Map<String, StoredRomajiTitle>>(stored)
            }.getOrDefault(emptyMap())
        }
    }

    fun setEnabled(enabled: Boolean) {
        ensureLoaded()
        _enabled.value = enabled
        runCatching { RomajiTitleStorage.saveEnabled(enabled) }
    }

    /** The romaji title already known for [id], or null. */
    fun cached(id: String): String? {
        ensureLoaded()
        if (!_enabled.value) return null
        return _titles.value[id.key()]?.title ?: listTitle(id)
    }

    /**
     * Starts finding [id]'s romaji title when it is unknown. [looksLikeAnime] keeps live-action
     * shows from being looked up; titles with an anime id (kitsu, mal, anilist) always are.
     */
    fun request(id: String, type: String, name: String, looksLikeAnime: Boolean) {
        ensureLoaded()
        if (!_enabled.value || id.isBlank()) return
        val key = id.key()
        val known = _titles.value[key]
        if (known?.title != null) return
        if (known != null && now() - known.checkedAtMs < RETRY_MISS_MS) return
        if (listTitle(id) != null) return
        if (!looksLikeAnime && parseAnimeIdRef(id) == null) return
        scope.launch {
            val fresh = lock.withLock { queued.add(key) }
            if (fresh) requests.send(Request(id, type, name))
        }
    }

    /** The title in the user's AniList list, earliest season of the franchise first. */
    private fun listTitle(id: String): String? {
        val projection = runCatching { AniListTracker.sync.currentProjection() }.getOrNull() ?: return null
        val group = projection.franchiseMediaIds(id).ifEmpty { listOfNotNull(projection.mediaIdFor(id)) }
        val media = group.mapNotNull { projection.entryByMediaId[it]?.media }
        return media.minByOrNull { it.startKey() }?.romajiTitle()
    }

    private suspend fun lookUp(request: Request) {
        val isMovie = request.type.equals("movie", ignoreCase = true)
        val reference = buildTrackingMediaReference(
            contentType = request.type,
            parentMetaId = request.id,
            title = request.name,
            seasonNumber = if (isMovie) null else 1,
            episodeNumber = if (isMovie) null else 1,
        )
        val ids0 = reference.ids
        // Only ids AniList maps exactly (anime ids, or IMDb through the anime table): a title
        // search could pick an unrelated anime for a western cartoon.
        val exact = parseAnimeIdRef(request.id) != null || ids0.imdb != null ||
            ids0.mal != null || ids0.anilist != null || ids0.kitsu != null || ids0.anidb != null
        val link = if (exact) AniListTracker.linkForTitle(reference) else null
        val ids = link?.parts?.map(AniListLinkPart::mediaId).orEmpty()
        val romaji = if (ids.isEmpty()) {
            null
        } else {
            AniListTracker.api.mediaPage(null, ids).minByOrNull { it.startKey() }?.romajiTitle()
        }
        _titles.update { it + (request.id.key() to StoredRomajiTitle(romaji, now())) }
        runCatching { RomajiTitleStorage.saveTitles(json.encodeToString(_titles.value)) }
    }

    private fun AniListMedia.romajiTitle(): String? = title?.romaji?.trim()?.takeIf(String::isNotBlank)

    private fun String.key(): String = trim().lowercase()

    private fun now(): Long = kotlin.time.Clock.System.now().toEpochMilliseconds()

    /** A title AniList did not find is asked again after a week, in case it was added since. */
    private const val RETRY_MISS_MS = 7L * 24 * 60 * 60 * 1000
}

/**
 * [name] in romaji when the option is on and AniList knows the show, else [name] unchanged.
 * Looking the title up starts the first time it is shown.
 */
@Composable
fun romajiDisplayName(id: String, type: String, name: String, looksLikeAnime: Boolean): String {
    val enabled by RomajiTitles.enabled.collectAsState()
    if (!enabled) return name
    val titles by RomajiTitles.titles.collectAsState()
    LaunchedEffect(id, enabled) { RomajiTitles.request(id, type, name, looksLikeAnime) }
    return titles[id.trim().lowercase()]?.title ?: RomajiTitles.cached(id) ?: name
}

/** [name] in romaji for a title of the given [genres] (empty when unknown); see [romajiDisplayName]. */
@Composable
fun romajiName(id: String, type: String, name: String, genres: List<String> = emptyList()): String {
    val looksLikeAnime = remember(id, genres) {
        looksLikeAnimeGenres(genres) || runCatching {
            AniListTracker.looksLikeAnime(buildTrackingMediaReference(contentType = type, parentMetaId = id, title = name))
        }.getOrDefault(false)
    }
    return romajiDisplayName(id, type, name, looksLikeAnime)
}

/** Whether a catalog item looks like anime, from its genres. */
fun looksLikeAnimeGenres(genres: List<String>): Boolean =
    genres.any { it.equals("Anime", ignoreCase = true) || it.equals("Animation", ignoreCase = true) || it.equals("Animación", ignoreCase = true) }
