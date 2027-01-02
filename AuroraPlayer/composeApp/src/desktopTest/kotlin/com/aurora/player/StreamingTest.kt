package com.aurora.player

import com.aurora.player.database.SqliteLibraryRepository
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.streaming.ContentType
import com.aurora.player.domain.streaming.MediaIdentity
import com.aurora.player.domain.streaming.buildCatalog
import com.aurora.player.domain.streaming.identify
import kotlin.test.Test
import kotlin.test.assertEquals

class StreamingTest {
    private fun summary(path: String) = identify(path).let { listOf(it.type, it.name, it.season, it.episode, it.year) }

    @Test
    fun recognizesCommonNames() {
        val series = ContentType.Series
        assertEquals(listOf(series, "BlackClover", 1, 1, null), summary("C:\\v\\BlackCloverS01E01.mkv"))
        assertEquals(listOf(series, "Black Clover", 1, 2, null), summary("C:\\v\\Black Clover S01E02.mp4"))
        assertEquals(listOf(series, "Black Clover", 1, 3, null), summary("C:\\v\\Black.Clover.1x03.mkv"))
        assertEquals(listOf(series, "Black Clover", null, 12, null), summary("C:\\v\\[Grupo] Black Clover - 12 [1080p].mkv"))
        assertEquals(listOf(series, "Dark", 2, 5, null), summary("C:\\v\\Dark\\Temporada 2\\05 - Perdidos.mkv"))
        assertEquals(
            listOf(ContentType.Movie, "Filme Exemplo", null, null, 2024),
            summary("C:\\v\\Filme.Exemplo.2024.1080p.mkv"),
        )
        assertEquals(ContentType.Other, identify("C:\\v\\aniversario 1920x1080.mp4").type)
    }

    @Test
    fun groupsCopiesAndKeepsManualCorrections() {
        val files = listOf("C:\\a\\BlackCloverS01E01.mkv", "C:\\b\\Black Clover S01E01.mp4", "C:\\a\\video.mp4")
            .map { MediaItem(it, MediaKind.Video, "v") }
        val repository = SqliteLibraryRepository(null)
        repository.saveCorrection(files[2].path, MediaIdentity(ContentType.Series, "Black Clover", 0, 1))
        val show = buildCatalog(files, repository.corrections()).shows.single()
        assertEquals("Black Clover", show.name)
        assertEquals(listOf<Int?>(1, 0), show.seasons)
        assertEquals(2, show.episodesOf(1).single().files.size)
    }
}
