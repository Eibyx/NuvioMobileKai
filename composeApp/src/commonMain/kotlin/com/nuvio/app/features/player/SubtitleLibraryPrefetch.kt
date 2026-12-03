package com.nuvio.app.features.player

import com.nuvio.app.core.logging.InAppLogger
import com.nuvio.app.features.subtitlelibrary.LibraryQuery
import com.nuvio.app.features.subtitlelibrary.LibrarySearchResult
import com.nuvio.app.features.subtitlelibrary.SubtitleLibraryPlatform
import com.nuvio.app.features.subtitlelibrary.SubtitleLibraryStore
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Looks for the episode in the user's subtitle folders while its streams are being fetched, so the
 * subtitle and its fonts are in the cache when the player opens. One episode at a time: opening
 * another one cancels the previous search. Only started from the streams screen, never on its own.
 */
internal object SubtitleLibraryPrefetch {
    private const val TAG = "Subtitles/Folders"
    private const val VALID_MS = 10 * 60 * 1000L
    /** Opening the streams again after this long searches again. */
    private const val RESTART_AFTER_MS = 30 * 1000L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** A search under way or done: [partial] has the subtitles found so far, folder by folder. */
    class Pending(
        val videoId: String,
        val fingerprint: String,
        val startedAtMs: Long,
        val partial: StateFlow<LibrarySearchResult?>,
        val work: Deferred<Pair<LibraryQuery, LibrarySearchResult>?>,
    )

    /**
     * The folders and the choices a search depends on: adding a folder or picking a file makes an
     * earlier search of the same episode stale.
     */
    private fun fingerprint(): String = SubtitleLibraryStore.current().let { settings ->
        "${settings.enabledFolders.map { it.id }}|${settings.picks.hashCode()}|${settings.links.hashCode()}"
    }

    private var pending: Pending? = null

    private fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    fun start(
        type: String,
        videoId: String,
        parentMetaId: String,
        title: String,
        season: Int?,
        episode: Int?,
        isMovie: Boolean,
    ) {
        if (!SubtitleLibraryPlatform.isSupported || type == "live" || videoId.isBlank()) return
        if (SubtitleLibraryStore.current().enabledFolders.isEmpty()) return
        // Only a search started moments ago is reused: files may have changed since an older one.
        running(videoId)?.takeIf { nowMs() - it.startedAtMs < RESTART_AFTER_MS }?.let { return }
        pending?.work?.cancel()
        val preferredLanguage = PlayerSettingsRepository.uiState.value.preferredSubtitleLanguage
        launch(videoId) {
            buildLibraryQuery(type, videoId, parentMetaId, title, season, episode, isMovie, preferredLanguage)
        }
        InAppLogger.info(TAG, "prefetch started while the streams load")
    }

    /** Starts a search for [videoId] (replacing any other) with the query [buildQuery] makes. */
    fun launch(videoId: String, buildQuery: suspend () -> LibraryQuery): Pending {
        pending?.work?.cancel()
        val partial = MutableStateFlow<LibrarySearchResult?>(null)
        return Pending(
            videoId = videoId,
            fingerprint = fingerprint(),
            startedAtMs = nowMs(),
            partial = partial,
            work = scope.async {
                try {
                    val query = buildQuery()
                    query to SubtitleLibraryPlatform.search(query) { partial.value = it }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    InAppLogger.warn(TAG, "search failed: ${error::class.simpleName}")
                    null
                }
            },
        ).also { pending = it }
    }

    /** The search for [videoId] that is still valid (running or recent, same folders and picks). */
    fun running(videoId: String): Pending? {
        val current = pending ?: return null
        if (current.videoId != videoId || nowMs() - current.startedAtMs > VALID_MS) return null
        if (current.work.isCancelled || current.fingerprint != fingerprint()) return null
        return current
    }
}
