package com.nuvio.app.features.subtitlelibrary

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The anime folder found for a title among folders named the way the user names them. */
class LibraryFolderMatchTest {
    private val folders = listOf(
        "Hellsing Ultimate",
        "Sousou no Frieren",
        "Tantei wa Mou, Shindeiru",
        "Tongari Boushi no Atelier",
    ).map { LibraryEntry(id = "/Subtitulos/$it", name = it, isFolder = true, path = "/Subtitulos/$it") }

    private fun found(vararg titles: String): String? =
        (LibraryMatcher.animeFolder(folders, titles.toList(), null) as? AnimeFolderMatch.Found)?.folder?.name

    @Test
    fun exact_and_romaji_titles_find_their_folder() {
        assertEquals("Hellsing Ultimate", found("Hellsing Ultimate"))
        assertEquals("Sousou no Frieren", found("Frieren: Beyond Journey's End"))
        assertEquals("Tongari Boushi no Atelier", found("Witch Hat Atelier"))
        assertEquals("Tantei wa Mou, Shindeiru", found("The Detective Is Already Dead", "Tantei wa Mou, Shindeiru"))
    }

    @Test
    fun forced_subtitles_come_after_the_full_ones() {
        assertTrue(LibraryMatcher.isForcedName("Tongari Boushi no Atelier - S01E01.es-419.forced.ass"))
        assertTrue(!LibraryMatcher.isForcedName("Tongari Boushi no Atelier - S01E01.es-419.ass"))
        val folder = LibraryEntry("/a", "a", true)
        val files = listOf(
            EpisodeSubtitle(LibraryEntry("1", "Tongari Boushi no Atelier - S01E01.es-419.forced.ass", false), emptyList(), folder),
            EpisodeSubtitle(LibraryEntry("2", "Tongari Boushi no Atelier - S01E01.es-419.ass", false), emptyList(), folder),
        )
        assertEquals("2", LibraryMatcher.episodeSubtitles(files, 1, 1, null).first().file.id)
    }

    @Test
    fun fansub_folders_inside_season_folders_give_the_right_episode() {
        fun sub(id: String, name: String, vararg path: String) =
            EpisodeSubtitle(LibraryEntry(id, name, false), path.toList(), LibraryEntry("/$id", path.last(), true))
        val files = listOf(
            sub("a1", "Anime - S01E01.es-419 [Fansub A].ass", "Season 1", "Fansub A"),
            sub("a2", "Anime - S01E02.es-419 [Fansub A].ass", "Season 1", "Fansub A"),
            sub("b1", "Anime - S01E01.es-419 [Fansub B].ass", "Season 1", "Fansub B"),
            sub("c1", "Anime - S02E01.es-419 [Fansub].ass", "Season 2", "Fansub"),
        )
        assertEquals(setOf("a1", "b1"), LibraryMatcher.episodeSubtitles(files, 1, 1, null).map { it.file.id }.toSet())
        assertEquals(listOf("c1"), LibraryMatcher.episodeSubtitles(files, 2, 1, null).map { it.file.id })
    }
}
