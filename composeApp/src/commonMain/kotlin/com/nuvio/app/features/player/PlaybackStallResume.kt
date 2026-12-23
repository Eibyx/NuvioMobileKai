package com.nuvio.app.features.player

import kotlin.math.abs

internal enum class PlaybackSourceFailure {
    None,
    ClosedStream,
    ReadPositionOutOfRange,
}

/**
 * Remembers where a source that already started playing should be reopened.
 * The prepare position is the value written to the player as startPositionMs.
 */
internal class PlaybackReopenSession(
    private val initialPositionMs: Long?,
) {
    var fallbackStartPositionMs: Long? = null
        private set
    var probeAttempted: Boolean = false
        private set
    var resumeGeneration: Int = 0
        private set
    private var resumeAlreadyAttempted: Boolean = false
    private var lastReopenAtMs: Long? = null
    private var sameSpotReopens: Int = 0

    fun onReady() {
        fallbackStartPositionMs = null
        resumeAlreadyAttempted = false
    }

    fun prepareStartPositionMs(decoderFallbackMs: Long? = null): Long? =
        decoderFallbackMs ?: fallbackStartPositionMs ?: initialPositionMs?.takeIf { it > 0L }

    fun isReopening(decoderFallbackMs: Long? = null): Boolean =
        decoderFallbackMs != null || fallbackStartPositionMs != null

    fun onFailure(failure: PlaybackSourceFailure, positionMs: Long, durationMs: Long): Boolean {
        val reopenAtMs = stalledReopenPositionMs(
            failure = failure,
            positionMs = positionMs,
            durationMs = durationMs,
            resumeAlreadyAttempted = resumeAlreadyAttempted,
        ) ?: return false
        // Failing again and again at the same spot replayed the seconds before it in a loop
        // (each reopen starts from the keyframe before): after a few tries the error is shown.
        val previous = lastReopenAtMs
        sameSpotReopens = if (previous != null && abs(reopenAtMs - previous) <= SAME_SPOT_WINDOW_MS) {
            sameSpotReopens + 1
        } else {
            0
        }
        lastReopenAtMs = reopenAtMs
        if (sameSpotReopens >= MAX_SAME_SPOT_REOPENS) return false
        resumeAlreadyAttempted = true
        probeAttempted = true
        fallbackStartPositionMs = reopenAtMs
        resumeGeneration += 1
        return true
    }

    fun markMimeProbe() {
        probeAttempted = true
    }

    private companion object {
        /** Failures this close to the last reopen count as the same spot. */
        const val SAME_SPOT_WINDOW_MS = 10_000L
        /** Reopens at the same spot after the first one before giving up. */
        const val MAX_SAME_SPOT_REOPENS = 2
    }
}

internal fun stalledReopenPositionMs(
    failure: PlaybackSourceFailure,
    positionMs: Long,
    durationMs: Long,
    resumeAlreadyAttempted: Boolean,
): Long? {
    val stalled = failure == PlaybackSourceFailure.ClosedStream ||
        failure == PlaybackSourceFailure.ReadPositionOutOfRange
    if (!stalled || resumeAlreadyAttempted || durationMs <= 0L || positionMs < 0L) return null
    return positionMs
}

internal fun useVodCacheForSource(
    vodCacheEnabled: Boolean,
    youtubeChunked: Boolean,
    adaptive: Boolean,
    loopback: Boolean,
): Boolean = vodCacheEnabled && !youtubeChunked && !adaptive && !loopback
