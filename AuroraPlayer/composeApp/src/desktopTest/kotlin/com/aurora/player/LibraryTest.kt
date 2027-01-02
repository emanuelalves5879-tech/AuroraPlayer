package com.aurora.player

import com.aurora.player.application.library.LibraryController
import com.aurora.player.application.library.search
import com.aurora.player.application.player.PlaybackSession
import com.aurora.player.application.player.RepeatMode
import com.aurora.player.application.settings.PlaybackPreferences
import com.aurora.player.application.settings.SettingsController
import com.aurora.player.design.theme.ThemeMode
import com.aurora.player.database.SqliteLibraryRepository
import com.aurora.player.domain.model.FileStamp
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.repository.MediaScanner
import com.aurora.player.filesystem.CoverExtractor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

private class FakeScanner : MediaScanner {
    var files = listOf(FileStamp("C:\\m\\a.mp3", 1, 1), FileStamp("C:\\m\\b.mp3", 1, 1))
    override fun list(folder: String) = files
    override fun read(file: FileStamp) =
        MediaItem(file.path, MediaKind.Audio, "Canção ${file.path.takeLast(5)}", size = file.size, modified = file.modified)
}

class LibraryTest {
    private val repository = SqliteLibraryRepository(null)
    private val scanner = FakeScanner()
    private val library = LibraryController(repository, scanner, CoroutineScope(Dispatchers.Unconfined), Dispatchers.Unconfined)

    @Test
    fun hiddenFilesStayHiddenAndDeletedFilesLeave() {
        library.addFolder("C:\\m")
        assertEquals(2, library.items.size)
        library.hide(library.items.first { it.path.endsWith("a.mp3") })
        scanner.files = scanner.files.map { it.copy(modified = 2) }
        library.rescan()
        assertEquals(listOf("C:\\m\\b.mp3"), library.items.map { it.path })
        scanner.files = emptyList()
        library.rescan()
        assertEquals(emptyList(), repository.stamps())
    }

    @Test
    fun favoritesSurviveARescan() {
        library.addFolder("C:\\m")
        library.toggleFavorite(library.items.first())
        scanner.files = scanner.files.map { it.copy(modified = 2) }
        library.rescan()
        assertEquals(1, library.items.count { it.favorite })
    }

    @Test
    fun playlistsKeepTheChosenOrder() {
        library.addFolder("C:\\m")
        val (a, b) = library.items.map { it.path }.sorted()
        library.createPlaylist("  Treino  ", a)
        val id = library.playlists.single().id
        library.addToPlaylist(id, b)
        library.addToPlaylist(id, b)
        library.swapInPlaylist(id, a, b)
        assertEquals("Treino", library.playlists.single().name)
        assertEquals(listOf(b, a), repository.playlists().single().paths)
        library.removeFromPlaylist(id, b)
        assertEquals(listOf(a), library.playlists.single().paths)
        library.deletePlaylist(id)
        assertEquals(emptyList(), repository.playlists())
    }

    @Test
    fun preferencesAreRestoredAndBadValuesFallBack() {
        SettingsController(repository).apply {
            changeTheme(ThemeMode.Light)
            savePlayback(PlaybackPreferences(0.4f, RepeatMode.All, shuffle = true))
        }
        assertEquals(ThemeMode.Light, SettingsController(repository).theme)
        assertEquals(PlaybackPreferences(0.4f, RepeatMode.All, true), SettingsController(repository).playback())
        repository.setPreference("volume", "abc")
        assertEquals(1f, SettingsController(repository).playback().volume)
    }

    @Test
    fun videosReceiveAThumbnailOnRescan() {
        val videos = object : MediaScanner {
            var image: String? = null
            var size = 1L
            override fun list(folder: String) = listOf(FileStamp("C:\\v\\a.mp4", size, 1))
            override fun read(file: FileStamp) = MediaItem(file.path, MediaKind.Video, "Vídeo", size = file.size, modified = 1)
            override fun thumbnail(path: String) = image
        }
        val controller = LibraryController(repository, videos, CoroutineScope(Dispatchers.Unconfined), Dispatchers.Unconfined)
        controller.addFolder("C:\\v")
        assertEquals(null, controller.items.single().cover)
        videos.image = "quadro.jpg"
        controller.rescan()
        // O mesmo arquivo não é tentado de novo; um arquivo alterado é.
        assertEquals(null, controller.items.single().cover)
        videos.size = 2
        controller.rescan()
        assertEquals("quadro.jpg", controller.items.single().cover)
    }

    @Test
    fun theSessionIsRestored() {
        val settings = SettingsController(repository)
        assertEquals(null, settings.session())
        val session = PlaybackSession(listOf("C:\\m\\a.mp3", "C:\\m\\b.mp3"), 1, 42_000)
        settings.saveSession(session)
        assertEquals(session, SettingsController(repository).session())
        settings.saveSession(PlaybackSession(emptyList(), 0, 0))
        assertEquals(null, settings.session())
    }

    @Test
    fun thePositionSurvivesARescan() {
        library.addFolder("C:\\m")
        val path = library.items.first().path
        library.savePosition(path, 30_000)
        scanner.files = scanner.files.map { it.copy(modified = 2) }
        library.rescan()
        assertEquals(30_000, library.items.first { it.path == path }.positionMs)
    }

    @Test
    fun clearingTheCacheKeepsFavoritesAndPositions() {
        library.addFolder("C:\\m")
        val item = library.items.first()
        library.toggleFavorite(item)
        library.savePosition(item.path, 5_000)
        var deleted = false
        library.clearCache { deleted = true }
        val restored = library.items.first { it.path == item.path }
        assertEquals(true, deleted)
        assertEquals(true, restored.favorite)
        assertEquals(5_000L, restored.positionMs)
        assertEquals(1L, restored.modified)
    }

    @Test
    fun playedFilesEnterTheHistory() {
        library.addFolder("C:\\m")
        library.markPlayed(library.items.first().path)
        assertEquals(1, library.items.count { it.lastPlayed > 0 })
    }

    @Test
    fun searchIgnoresAccentsAndCase() {
        library.addFolder("C:\\m")
        assertEquals(2, search(library.items, "CANCAO").size)
        assertEquals(1, search(library.items, "cancao b.mp3").size)
    }

    @Test
    fun readsTheCoverFromAnId3Tag() {
        val image = byteArrayOf(1, 2, 3, 4)
        val body = byteArrayOf(0) + "image/png".toByteArray() + byteArrayOf(0, 3, 0) + image
        val frame = "APIC".toByteArray() + byteArrayOf(0, 0, 0, body.size.toByte(), 0, 0) + body
        val file = File.createTempFile("capa", ".mp3").apply { deleteOnExit() }
        file.writeBytes("ID3".toByteArray() + byteArrayOf(3, 0, 0, 0, 0, 0, frame.size.toByte()) + frame)
        assertContentEquals(image, CoverExtractor.extract(file))
    }
}
