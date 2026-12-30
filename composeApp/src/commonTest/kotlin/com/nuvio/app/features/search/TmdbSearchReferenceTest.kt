package com.nuvio.app.features.search

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TmdbSearchReferenceTest {
    @Test
    fun idsAndLinksNameATitle() {
        assertEquals(TmdbReference("", 12345), TmdbSearch.parseReference("tmdb:12345"))
        assertEquals(TmdbReference("tv", 12345), TmdbSearch.parseReference("tmdb:tv:12345"))
        assertEquals(TmdbReference("movie", 42), TmdbSearch.parseReference(" TMDB movie 42 "))
        assertEquals(
            TmdbReference("tv", 209867),
            TmdbSearch.parseReference("https://www.themoviedb.org/tv/209867-frieren?language=es"),
        )
        assertEquals(TmdbReference("movie", 129), TmdbSearch.parseReference("themoviedb.org/movie/129"))
    }

    @Test
    fun plainTitlesAreSearched() {
        assertNull(TmdbSearch.parseReference("Tensei shitara Ken deshita"))
        assertNull(TmdbSearch.parseReference("12345"))
    }
}
