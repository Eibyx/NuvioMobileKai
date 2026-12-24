@file:OptIn(UnstableApi::class)

package com.nuvio.app.features.player

import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.analytics.PlayerId
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.TrackGroupArray
import androidx.media3.exoplayer.trackselection.ExoTrackSelection
import androidx.media3.exoplayer.upstream.Allocator

/**
 * Keeps loading while almost nothing is buffered ahead, even with the byte cap reached.
 *
 * The cap counts the back buffer too, so with the libmpv buffer sizes (a long back buffer) it
 * could be full while nothing was left ahead: DefaultLoadControl then stopped loading ("Target
 * buffer size reached with less than 500ms of buffered media data") and the player stayed on the
 * loading circle for good. Past a few seconds ahead the cap applies again as before.
 */
internal class StarvationSafeLoadControl(private val delegate: LoadControl) : LoadControl {

    override fun shouldContinueLoading(parameters: LoadControl.Parameters): Boolean {
        if (delegate.shouldContinueLoading(parameters)) return true
        val runtime = Runtime.getRuntime()
        return keepLoadingWhenStarved(
            bufferedPlayoutUs = Util.getPlayoutDurationForMediaDuration(
                parameters.bufferedDurationUs,
                parameters.playbackSpeed,
            ),
            allocatedBytes = delegate.allocator.totalBytesAllocated.toLong(),
            usedHeapBytes = runtime.totalMemory() - runtime.freeMemory(),
            maxHeapBytes = runtime.maxMemory(),
        )
    }

    override fun shouldStartPlayback(parameters: LoadControl.Parameters): Boolean =
        delegate.shouldStartPlayback(parameters)

    override fun onPrepared(playerId: PlayerId) = delegate.onPrepared(playerId)

    override fun onTracksSelected(
        parameters: LoadControl.Parameters,
        trackGroups: TrackGroupArray,
        trackSelections: Array<out ExoTrackSelection?>,
    ) = delegate.onTracksSelected(parameters, trackGroups, trackSelections)

    override fun onStopped(playerId: PlayerId) = delegate.onStopped(playerId)

    override fun onReleased(playerId: PlayerId) = delegate.onReleased(playerId)

    override fun getAllocator(): Allocator = delegate.allocator

    override fun getBackBufferDurationUs(playerId: PlayerId): Long = delegate.getBackBufferDurationUs(playerId)

    override fun retainBackBufferFromKeyframe(playerId: PlayerId): Boolean =
        delegate.retainBackBufferFromKeyframe(playerId)

    override fun shouldContinuePreloading(
        timeline: Timeline,
        mediaPeriodId: MediaSource.MediaPeriodId,
        bufferedDurationUs: Long,
    ): Boolean = delegate.shouldContinuePreloading(timeline, mediaPeriodId, bufferedDurationUs)
}

/** Below this much media ahead, loading goes on whatever the byte cap says. */
internal const val STARVED_BUFFER_US = 5_000_000L

/**
 * Loading past the byte cap is bounded too: a file whose audio and video sit far apart could
 * otherwise keep filling memory with "less than 5 s ahead" until the app ran out of it and closed.
 * It stops once the buffer holds half the heap, or the heap is three quarters full.
 */
internal fun keepLoadingWhenStarved(
    bufferedPlayoutUs: Long,
    allocatedBytes: Long,
    usedHeapBytes: Long,
    maxHeapBytes: Long,
): Boolean {
    if (bufferedPlayoutUs >= STARVED_BUFFER_US) return false
    if (allocatedBytes >= maxHeapBytes / STARVED_BUFFER_HEAP_DIVISOR) return false
    return usedHeapBytes < maxHeapBytes / 4 * 3
}

/** The starved buffer may grow to at most 1/this of the heap. */
private const val STARVED_BUFFER_HEAP_DIVISOR = 2L
