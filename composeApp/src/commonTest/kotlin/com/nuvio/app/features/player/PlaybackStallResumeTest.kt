package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlaybackStallResumeTest {

    @Test
    fun closedStreamAfterPlaybackKeepsTheStalledPositionForTheNextPrepare() {
        val initialPositionMs = 1_193_023L
        val stalledPositionMs = 1_245_041L
        val session = PlaybackReopenSession(initialPositionMs)

        assertEquals(initialPositionMs, session.prepareStartPositionMs())
        session.onReady()

        val reopened = session.onFailure(
            failure = PlaybackSourceFailure.ClosedStream,
            positionMs = stalledPositionMs,
            durationMs = 2_721_803L,
        )

        assertTrue(reopened)
        assertEquals(stalledPositionMs, session.prepareStartPositionMs())
        assertTrue(session.probeAttempted)

        val adoptedRewoundPosition = session.onFailure(
            failure = PlaybackSourceFailure.ReadPositionOutOfRange,
            positionMs = initialPositionMs,
            durationMs = 2_721_803L,
        )

        assertFalse(adoptedRewoundPosition)
        assertEquals(stalledPositionMs, session.prepareStartPositionMs())
        assertFalse(
            useVodCacheForSource(
                vodCacheEnabled = true,
                youtubeChunked = false,
                adaptive = false,
                loopback = true,
            ),
        )
    }

    @Test
    fun startupFailureDoesNotReplaceTheInitialPosition() {
        val session = PlaybackReopenSession(initialPositionMs = 1_193_023L)

        val reopened = session.onFailure(
            failure = PlaybackSourceFailure.ClosedStream,
            positionMs = 0L,
            durationMs = 0L,
        )

        assertFalse(reopened)
        assertEquals(1_193_023L, session.prepareStartPositionMs())
        assertFalse(session.probeAttempted)
    }

    @Test
    fun failingAgainAndAgainAtTheSameSpotStopsReopening() {
        val session = PlaybackReopenSession(initialPositionMs = null)
        val durationMs = 1_440_000L

        session.onReady()
        assertTrue(session.onFailure(PlaybackSourceFailure.ClosedStream, positionMs = 600_000L, durationMs = durationMs))
        session.onReady()
        assertTrue(session.onFailure(PlaybackSourceFailure.ClosedStream, positionMs = 601_500L, durationMs = durationMs))
        session.onReady()
        assertFalse(session.onFailure(PlaybackSourceFailure.ClosedStream, positionMs = 599_000L, durationMs = durationMs))
    }

    @Test
    fun failuresFarApartKeepReopening() {
        val session = PlaybackReopenSession(initialPositionMs = null)
        val durationMs = 1_440_000L

        for (positionMs in listOf(100_000L, 300_000L, 500_000L, 700_000L)) {
            session.onReady()
            assertTrue(session.onFailure(PlaybackSourceFailure.ClosedStream, positionMs = positionMs, durationMs = durationMs))
        }
    }
}
