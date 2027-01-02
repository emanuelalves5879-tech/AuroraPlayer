package com.aurora.player

import com.aurora.player.database.SqliteLibraryRepository
import com.aurora.player.domain.streaming.EpisodeInfo
import com.aurora.player.domain.streaming.SearchResult
import com.aurora.player.domain.streaming.WorkInfo
import com.aurora.player.domain.streaming.absoluteEpisodes
import com.aurora.player.domain.streaming.confidentMatch
import com.aurora.player.metadata.parseDetails
import com.aurora.player.metadata.parsePosters
import com.aurora.player.metadata.parseSearch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MetadataTest {
    @Test
    fun readsSearchResultsAndDetails() {
        val search = parseSearch(
            """{"results":[{"id":1,"name":"Black Clover","original_name":"x","first_air_date":"2017-10-03","overview":null}]}""",
        )
        assertEquals(listOf(SearchResult(1, "Black Clover", "x", 2017, "")), search)
        val details = parseDetails(
            """{"id":1,"name":"Black Clover","number_of_seasons":1,"vote_average":8.5,"vote_count":10,
               "genres":[{"name":"Animação"}],"external_ids":{"imdb_id":"tt123"},
               "content_ratings":{"results":[{"iso_3166_1":"BR","rating":"14"}]}}""",
            "tv/blackclover",
        )
        assertEquals("tt123", details.imdbId)
        assertEquals("14", details.certification)
        assertEquals(listOf("Animação"), details.genres)
    }

    @Test
    fun onlyAssociatesWhenThereIsNoDoubt() {
        val first = SearchResult(1, "Dark", "Dark", 2017, "")
        assertEquals(first, confidentMatch(listOf(first, SearchResult(2, "Dark Matter", "", 2015, "")), "dark", null))
        assertNull(confidentMatch(listOf(first, first.copy(externalId = 3, year = 1990)), "Dark", null))
        assertNull(confidentMatch(listOf(first), "Dark", 1990))
    }

    @Test
    fun findsEpisodesByAbsoluteNumber() {
        val seasons = mapOf(1 to listOf("a", "b"), 2 to listOf("c", "d"), 3 to listOf("e"))
        val asked = mutableListOf<Int>()
        val found = absoluteEpisodes(setOf(3, 1), 3) { asked += it; seasons.getValue(it) }
        assertEquals(listOf<Pair<Int, String?>>(1 to "a", 3 to "c"), found)
        assertEquals(listOf(1, 2), asked)
        assertEquals(listOf<Pair<Int, String?>>(9 to null), absoluteEpisodes(setOf(9), 3) { seasons.getValue(it) })
    }

    @Test
    fun ordersFanartPostersByLanguageAndLikes() {
        val json = """{"movieposter":[{"url":"http://a/en.jpg","lang":"en","likes":"9"},
            {"url":"http://a/pt.jpg","lang":"pt","likes":"1"},{"url":"http://a/de.jpg","lang":"de","likes":"20"}]}"""
        assertEquals(
            listOf("https://a/pt.jpg", "https://a/en.jpg", "https://a/de.jpg"),
            parsePosters(json, series = false),
        )
    }

    @Test
    fun chosenCoverIsKeptUntilRemoved() {
        val repository = SqliteLibraryRepository(null)
        repository.setCustomCover("tv/dark", "capa.jpg")
        assertEquals(mapOf("tv/dark" to "capa.jpg"), repository.covers())
        repository.setCustomCover("tv/dark", null)
        assertEquals(emptyMap(), repository.covers())
    }

    @Test
    fun metadataIsStoredForOfflineUse() {
        val repository = SqliteLibraryRepository(null)
        val work = WorkInfo("tv/dark", externalId = 1, title = "Dark", genres = listOf("Drama", "Mistério"), rating = 8.5)
        val episode = EpisodeInfo("tv/dark", 1, 1, "Segredos")
        repository.saveWork(work, listOf(episode))
        assertEquals(work, repository.works().getValue("tv/dark"))
        assertEquals(listOf(episode), repository.episodes())
    }
}
