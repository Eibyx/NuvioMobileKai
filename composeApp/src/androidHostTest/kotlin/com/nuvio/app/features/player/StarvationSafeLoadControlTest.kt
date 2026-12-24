package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StarvationSafeLoadControlTest {
    private val heap = 512L * 1024 * 1024

    @Test
    fun starvedPlayerKeepsLoadingWithMemoryToSpare() {
        assertTrue(keepLoadingWhenStarved(1_000_000L, 64L * 1024 * 1024, heap / 4, heap))
    }

    @Test
    fun enoughAheadDefersToTheNormalCap() {
        assertFalse(keepLoadingWhenStarved(STARVED_BUFFER_US, 0L, 0L, heap))
    }

    @Test
    fun starvedLoadingStopsAtHalfTheHeap() {
        assertFalse(keepLoadingWhenStarved(1_000_000L, heap / 2, heap / 4, heap))
    }

    @Test
    fun starvedLoadingStopsWhenTheHeapIsNearlyFull() {
        assertFalse(keepLoadingWhenStarved(1_000_000L, 64L * 1024 * 1024, heap / 4 * 3, heap))
    }
}
