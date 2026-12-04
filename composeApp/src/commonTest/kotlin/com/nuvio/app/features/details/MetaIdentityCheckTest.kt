package com.nuvio.app.features.details

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MetaIdentityCheckTest {
    private val lostCanvas = listOf(
        "Saint Seiya: The Lost Canvas",
        "聖闘士星矢 THE LOST CANVAS 冥王神話",
        "Saint Seiya: The Lost Canvas - Meiou Shinwa",
    )

    @Test
    fun anotherAnimeForTheIdIsCaught() {
        assertTrue(MetaIdentityCheck.isDifferentTitle("La heroína dirige el espectáculo", 2022, lostCanvas, 2009))
    }

    @Test
    fun aRomajiTitleOfTheSameShowIsKept() {
        // TMDB's Spanish name differs completely, but the year matches.
        assertFalse(
            MetaIdentityCheck.isDifferentTitle("Seitokai ni mo Ana wa Aru!", 2025, listOf("¡El consejo estudiantil también tiene agujeros!"), 2025),
        )
    }

    @Test
    fun aSharedWordKeepsIt() {
        assertFalse(MetaIdentityCheck.isDifferentTitle("Saint Seiya: Lost Canvas 2", 2011, lostCanvas, 2009))
    }

    @Test
    fun noYearMeansNoVerdict() {
        assertFalse(MetaIdentityCheck.isDifferentTitle("La heroína dirige el espectáculo", null, lostCanvas, 2009))
    }

    @Test
    fun yearParsing() {
        assertTrue(MetaIdentityCheck.yearOf("2009–2011") == 2009)
        assertTrue(MetaIdentityCheck.yearOf("2022-04-10") == 2022)
    }
}
