package com.aurora.player

import com.aurora.player.application.library.LibraryController
import com.aurora.player.application.library.MusicArtController
import com.aurora.player.database.SqliteLibraryRepository
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.model.FileStamp
import com.aurora.player.domain.repository.MediaScanner
import com.aurora.player.domain.repository.MusicArtProvider
import com.aurora.player.domain.repository.MusicIdentifier
import com.aurora.player.domain.music.TrackName
import com.aurora.player.domain.music.parseTrackName
import com.aurora.player.metadata.parseLookup
import com.aurora.player.metadata.parseReleaseGroups
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class MusicArtTest {
    @Test
    fun readsArtistAndTitleFromFileName() {
        assertEquals(TrackName("Legião Urbana", "Tempo Perdido"), parseTrackName("03 - Legião Urbana - Tempo Perdido (Official Video)"))
        assertEquals(TrackName(null, "Faixa sem artista"), parseTrackName("01. Faixa sem artista"))
    }

    @Test
    fun acceptsOnlySureAlbumMatches() {
        val json = """{"release-groups":[
            {"id":"a","score":100,"title":"Dois","artist-credit":[{"name":"Legião Urbana"}]},
            {"id":"b","score":100,"title":"Dois","artist-credit":[{"name":"Outra banda"}]},
            {"id":"c","score":50,"title":"Dois","artist-credit":[{"name":"Legião Urbana"}]}]}"""
        assertEquals(listOf("a"), parseReleaseGroups(json, "legião urbana", "Dois"))
    }

    @Test
    fun identifiesOnlyNearlyCertainResults() {
        val json = """{"status":"ok","results":[{"score":0.97,"recordings":[
            {"title":"Errada","sources":1,"artists":[{"name":"X"}]},
            {"title":"Tempo Perdido","sources":40,"artists":[{"name":"Legião Urbana"}]}]}]}"""
        assertEquals(TrackName("Legião Urbana", "Tempo Perdido"), parseLookup(json))
        assertEquals(null, parseLookup(json.replace("0.97", "0.5")))
    }

    @Test
    fun namesUnknownSongsOnceAndKeepsTheFileUntouched() {
        val repository = SqliteLibraryRepository(null)
        val scanner = object : MediaScanner {
            override fun list(folder: String) = listOf(FileStamp("C:\\m\\faixa01.mp3", 1, 1))
            override fun read(file: FileStamp) = MediaItem(file.path, MediaKind.Audio, "faixa01", size = 1, modified = 1)
            override fun thumbnail(path: String): String? = null
        }
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val library = LibraryController(repository, scanner, scope, Dispatchers.Unconfined)
        library.addFolder("C:\\m")
        val provider = object : MusicArtProvider {
            override fun albumCover(artist: String, album: String): String? = null
            override fun songCover(artist: String, title: String): String? = null
            override fun artistPhoto(artist: String, key: String): String? = null
        }
        var calls = 0
        val identifier = object : MusicIdentifier {
            override fun identify(path: String, appKey: String, userKey: String): TrackName {
                calls++
                return TrackName("Legião Urbana", "Tempo Perdido")
            }
        }
        val controller = MusicArtController(
            library, repository, repository, provider, identifier, { "" }, { true }, scope, Dispatchers.Unconfined,
        )
        controller.changeAppKey("a")
        controller.changeUserKey("u")
        assertEquals(0, calls)
        controller.changeIdentifying(true)
        controller.sync()
        assertEquals(1, calls)
        assertEquals("Legião Urbana", library.items.single().artist)
        assertEquals("Tempo Perdido", library.items.single().title)
        assertEquals("C:\\m\\faixa01.mp3", library.items.single().path)
    }

    @Test
    fun remembersWhatWasNotFound() {
        val repository = SqliteLibraryRepository(null)
        repository.saveMusicArt("artist|x", null)
        assertEquals(mapOf<String, String?>("artist|x" to null), repository.musicArt())
    }
}
