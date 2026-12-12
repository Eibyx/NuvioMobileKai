package com.nuvio.app.features.player

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PlaybackReadAheadStatusTest {
    @AfterTest fun clear() { PlaybackReadAheadStatus.active = null }

    @Test
    fun readAheadBytesExtendTheBufferAtTheAverageBitrate() {
        val owner = Any()
        // 1,000 MB over 1,000 s: 100 MB queued is 100 s more than ExoPlayer's 60 s.
        PlaybackReadAheadStatus.active = PlaybackReadAheadStatus.Entry(owner, { 100_000_000L }, 1_000_000_000L)
        assertEquals(160_000L, PlaybackReadAheadStatus.bufferedPositionMs(60_000L, 1_000_000L))
        // Never past the end.
        assertEquals(1_000_000L, PlaybackReadAheadStatus.bufferedPositionMs(950_000L, 1_000_000L))
    }

    @Test
    fun withoutReadAheadOrSizeTheBufferIsExoPlayers() {
        assertEquals(60_000L, PlaybackReadAheadStatus.bufferedPositionMs(60_000L, 1_000_000L))
        val owner = Any()
        PlaybackReadAheadStatus.active = PlaybackReadAheadStatus.Entry(owner, { 100L }, -1L)
        assertEquals(60_000L, PlaybackReadAheadStatus.bufferedPositionMs(60_000L, 1_000_000L))
        PlaybackReadAheadStatus.clearIf(Any())
        assertEquals(owner, PlaybackReadAheadStatus.active?.owner)
        PlaybackReadAheadStatus.clearIf(owner)
        assertEquals(null, PlaybackReadAheadStatus.active)
    }
}
